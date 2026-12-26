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
        val width = image.width
        val height = image.height
        val newWidth = (width * factor).toInt().coerceAtLeast(1)
        val newHeight = (height * factor).toInt().coerceAtLeast(1)
        val newImage = BufferedImage(newWidth, newHeight, image.type)

        for (y in 0 until newHeight) {
            for (x in 0 until newWidth) {
                if (mode == ZoomMode.NEAREST_NEIGHBOUR) {
                    val f1 = x / factor
                    val f2 = y / factor

                    val newPixelX = floor(f1 + 0.5).toInt().coerceIn(0, width - 1)
                    val newPixelY = floor(f2 + 0.5).toInt().coerceIn(0, height - 1)

                    val newPixel = image.getRGB(newPixelX, newPixelY)

                    newImage.setRGB(x, y, newPixel)
                } else if (mode == ZoomMode.BILINEAR_INTERPOLATION) {
                    val px = x / factor
                    val py = y / factor

                    val i = floor(px).toInt().coerceIn(0, width - 1)
                    val d = if ((i + 1) > width - 1) width - 1 else i + 1
                    val s = floor(py).toInt().coerceIn(0, height - 1)
                    val r = if ((s + 1) > height - 1) height - 1 else s + 1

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

                    val newA =
                        (
                            w00 * ColorUtils.alpha(p00) + w10 * ColorUtils.alpha(p10) + w01 * ColorUtils.alpha(p01) +
                                w11 * ColorUtils.alpha(p11)
                        ).toInt().coerceIn(0, 255)
                    val newR =
                        (
                            w00 *
                                ColorUtils.red(
                                    p00,
                                ) + w10 * ColorUtils.red(p10) + w01 * ColorUtils.red(p01) + w11 * ColorUtils.red(p11)
                        ).toInt().coerceIn(0, 255)
                    val newG =
                        (
                            w00 * ColorUtils.green(p00) + w10 * ColorUtils.green(p10) + w01 * ColorUtils.green(p01) +
                                w11 * ColorUtils.green(p11)
                        ).toInt().coerceIn(0, 255)
                    val newB =
                        (
                            w00 * ColorUtils.blue(p00) + w10 * ColorUtils.blue(p10) + w01 * ColorUtils.blue(p01) +
                                w11 * ColorUtils.blue(p11)
                        ).toInt().coerceIn(0, 255)

                    newImage.setRGB(x, y, ColorUtils.packArgb(newR, newG, newB, newA))
                }
            }
        }

        return newImage
    }

    fun disableZoom() {
        OperationsManager.removeOperation(OperationType.ZOOM)
    }
}
