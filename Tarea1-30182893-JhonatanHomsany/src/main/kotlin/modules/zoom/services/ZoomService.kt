package modules.zoom.services

import core.enums.OperationType
import core.services.OperationsManager
import modules.zoom.enums.ZoomMode
import shared.utils.ColorUtils
import java.awt.image.BufferedImage
import kotlin.math.floor

class ZoomService {
    fun applyZoom(
        zoomFactor: Double,
        zoomMode: ZoomMode,
    ) {
        if (zoomFactor == 1.0 || zoomFactor <= 0.0) {
            OperationsManager.removeOperation(OperationType.ZOOM)
            return
        }

        OperationsManager.setTransformOperation(OperationType.ZOOM) { image ->
            changeZoom(image, zoomFactor, zoomMode)
        }
    }

    fun changeZoom(
        image: BufferedImage,
        factor: Double,
        mode: ZoomMode,
    ): BufferedImage {
        val newWidth = (image.width * factor).toInt().coerceAtLeast(1)
        val newHeight = (image.height * factor).toInt().coerceAtLeast(1)
        val newImage = BufferedImage(newWidth, newHeight, image.type)

        for (y in 0 until newHeight) {
            for (x in 0 until newWidth) {
                val pixel =
                    when (mode) {
                        ZoomMode.NEAREST_NEIGHBOUR -> {
                            sampleNearestNeighbour(image, x, y, factor)
                        }

                        ZoomMode.BILINEAR_INTERPOLATION -> {
                            sampleBilinear(image, x, y, factor)
                        }

                        ZoomMode.BICUBIC_INTERPOLATION -> {
                            sampleBicubic(image, x, y, factor)
                        }

                        ZoomMode.UNIFORM_SUPERSAMPLING -> {
                            sampleUniformSupersampling(image, x, y, factor)
                        }
                    }
                newImage.setRGB(x, y, pixel)
            }
        }

        return newImage
    }

    fun disableZoom() {
        OperationsManager.removeOperation(OperationType.ZOOM)
    }

    private fun sampleNearestNeighbour(
        image: BufferedImage,
        x: Int,
        y: Int,
        factor: Double,
    ): Int {
        val f1 = x / factor
        val f2 = y / factor

        val newPixelX = floor(f1 + 0.5).toInt().coerceIn(0, image.width - 1)
        val newPixelY = floor(f2 + 0.5).toInt().coerceIn(0, image.height - 1)

        return image.getRGB(newPixelX, newPixelY)
    }

    private inline fun interpolateChannel(
        w00: Double,
        w10: Double,
        w01: Double,
        w11: Double,
        p00: Int,
        p10: Int,
        p01: Int,
        p11: Int,
        channel: (Int) -> Int,
    ): Int =
        (w00 * channel(p00) + w10 * channel(p10) + w01 * channel(p01) + w11 * channel(p11))
            .toInt()
            .coerceIn(0, 255)

    private fun sampleBilinear(
        image: BufferedImage,
        x: Int,
        y: Int,
        factor: Double,
    ): Int {
        val px = x / factor
        val py = y / factor

        val i = floor(px).toInt().coerceIn(0, image.width - 1)
        val d = (i + 1).coerceAtMost(image.width - 1)
        val s = floor(py).toInt().coerceIn(0, image.height - 1)
        val r = (s + 1).coerceAtMost(image.height - 1)

        val a = px - i
        val b = py - s

        val w00 = (1.0 - a) * (1.0 - b)
        val w10 = a * (1.0 - b)
        val w01 = (1.0 - a) * b
        val w11 = a * b

        val p00 = image.getRGB(i, s)
        val p10 = image.getRGB(d, s)
        val p01 = image.getRGB(i, r)
        val p11 = image.getRGB(d, r)

        val newA = interpolateChannel(w00, w10, w01, w11, p00, p10, p01, p11, ColorUtils::alpha)
        val newR = interpolateChannel(w00, w10, w01, w11, p00, p10, p01, p11, ColorUtils::red)
        val newG = interpolateChannel(w00, w10, w01, w11, p00, p10, p01, p11, ColorUtils::green)
        val newB = interpolateChannel(w00, w10, w01, w11, p00, p10, p01, p11, ColorUtils::blue)

        return ColorUtils.packArgb(newR, newG, newB, newA)
    }

    private fun cubicInterpolation(
        i: Int,
        y1: Double,
        y2: Double,
        y3: Double,
        y4: Double,
        x: Double,
    ): Double {
        val a = (-y1 + 3.0 * y2 - 3.0 * y3 + y4) / 6.0
        val b = (y1 - 2.0 * y2 + y3) / 2.0 - 3.0 * i * a
        val c = (y2 - y1) - (3.0 * i * i - 3.0 * i + 1.0) * a - (2.0 * i - 1.0) * b
        val d = y2 - i * i * i * a - i * i * b - i * c

        return a * x * x * x + b * x * x + c * x + d
    }

    private fun sampleBicubic(
        image: BufferedImage,
        x: Int,
        y: Int,
        factor: Double,
    ): Int {
        val px = x / factor
        val py = y / factor
        val i = floor(px).toInt()
        val j = floor(py).toInt()

        val newA = bicubicChannel(image, i, j, px, py, ColorUtils::alpha)
        val newR = bicubicChannel(image, i, j, px, py, ColorUtils::red)
        val newG = bicubicChannel(image, i, j, px, py, ColorUtils::green)
        val newB = bicubicChannel(image, i, j, px, py, ColorUtils::blue)

        return ColorUtils.packArgb(newR, newG, newB, newA)
    }

    private inline fun bicubicChannel(
        image: BufferedImage,
        i: Int,
        j: Int,
        px: Double,
        py: Double,
        channel: (Int) -> Int,
    ): Int {
        val width = image.width
        val height = image.height

        val col = DoubleArray(4)
        for (rowOffset in -1..2) {
            val sy = (j + rowOffset).coerceIn(0, height - 1)
            val y1 = channel(image.getRGB((i - 1).coerceIn(0, width - 1), sy)).toDouble()
            val y2 = channel(image.getRGB(i.coerceIn(0, width - 1), sy)).toDouble()
            val y3 = channel(image.getRGB((i + 1).coerceIn(0, width - 1), sy)).toDouble()
            val y4 = channel(image.getRGB((i + 2).coerceIn(0, width - 1), sy)).toDouble()
            col[rowOffset + 1] = cubicInterpolation(i, y1, y2, y3, y4, px)
        }

        return cubicInterpolation(j, col[0], col[1], col[2], col[3], py)
            .toInt()
            .coerceIn(0, 255)
    }

    private fun sampleUniformSupersampling(
        image: BufferedImage,
        x: Int,
        y: Int,
        factor: Double,
    ): Int {
        val width = image.width
        val height = image.height

        val startX = (x / factor).toInt().coerceIn(0, width - 1)
        val endX = (((x + 1) / factor).toInt()).coerceIn(startX + 1, width)
        val startY = (y / factor).toInt().coerceIn(0, height - 1)
        val endY = (((y + 1) / factor).toInt()).coerceIn(startY + 1, height)

        var sumA = 0.0
        var sumR = 0.0
        var sumG = 0.0
        var sumB = 0.0
        var count = 0

        for (sy in startY until endY) {
            for (sx in startX until endX) {
                val pixel = image.getRGB(sx, sy)
                sumA += ColorUtils.alpha(pixel)
                sumR += ColorUtils.red(pixel)
                sumG += ColorUtils.green(pixel)
                sumB += ColorUtils.blue(pixel)
                count++
            }
        }

        val newA = (sumA / count).toInt().coerceIn(0, 255)
        val newR = (sumR / count).toInt().coerceIn(0, 255)
        val newG = (sumG / count).toInt().coerceIn(0, 255)
        val newB = (sumB / count).toInt().coerceIn(0, 255)

        return ColorUtils.packArgb(newR, newG, newB, newA)
    }
}
