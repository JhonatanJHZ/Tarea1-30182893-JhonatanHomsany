package modules.convolution.services

import core.enums.OperationType
import core.services.OperationsManager
import shared.utils.ColorUtils
import java.awt.image.BufferedImage
import kotlin.math.abs

class ConvolutionService {
    fun applyConvolution(
        kernel: MutableList<MutableList<Double>>,
        useAbsoluteValue: Boolean = false,
    ) {
        val kernelSnapshot = kernel.map { it.toDoubleArray() }.toTypedArray()
        OperationsManager.setTransformOperation(OperationType.CONVOLUTION) { image ->
            applyConvolutionModification(image, kernelSnapshot, useAbsoluteValue)
        }
    }

    fun applyConvolutionModification(
        image: BufferedImage,
        kernel: Array<DoubleArray>,
        useAbsoluteValue: Boolean = false,
    ): BufferedImage {
        val kernelRows = kernel.size
        if (kernelRows == 0) return image
        val kernelColumns = kernel[0].size
        if (kernelColumns == 0) return image

        val width = image.width
        val height = image.height
        val anchorRow = kernelRows / 2
        val anchorCol = kernelColumns / 2
        val newImage = BufferedImage(width, height, image.type)

        for (y in 0..<height) {
            for (x in 0..<width) {
                var sumR = 0.0
                var sumG = 0.0
                var sumB = 0.0

                for (i in 0..<kernelRows) {
                    val neighbourPositionY = (y + i - anchorRow).coerceIn(0, height - 1)
                    for (j in 0..<kernelColumns) {
                        val neighbourPositionX = (x + j - anchorCol).coerceIn(0, width - 1)
                        val pixel = image.getRGB(neighbourPositionX, neighbourPositionY)
                        val weight = kernel[i][j]

                        sumR += ColorUtils.red(pixel) * weight
                        sumG += ColorUtils.green(pixel) * weight
                        sumB += ColorUtils.blue(pixel) * weight
                    }
                }

                val finalR = if (useAbsoluteValue) abs(sumR) else sumR
                val finalG = if (useAbsoluteValue) abs(sumG) else sumG
                val finalB = if (useAbsoluteValue) abs(sumB) else sumB

                val a = ColorUtils.alpha(image.getRGB(x, y))
                val newR = finalR.toInt().coerceIn(0, 255)
                val newG = finalG.toInt().coerceIn(0, 255)
                val newB = finalB.toInt().coerceIn(0, 255)

                newImage.setRGB(x, y, ColorUtils.packArgb(newR, newG, newB, a))
            }
        }

        return newImage
    }

    fun disableConvolution() {
        OperationsManager.removeOperation(OperationType.CONVOLUTION)
    }
}
