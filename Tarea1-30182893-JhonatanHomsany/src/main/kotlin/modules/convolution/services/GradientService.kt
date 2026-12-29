package modules.convolution.services

import core.enums.OperationType
import core.services.OperationsManager
import shared.utils.ColorUtils
import java.awt.image.BufferedImage
import kotlin.math.sqrt

class GradientService {
    fun applyGradient(
        kernelRows: Int,
        kernelColumns: Int,
    ) {
        OperationsManager.setTransformOperation(OperationType.GRADIENT) { image ->
            applyGradientModification(image, kernelRows, kernelColumns)
        }
    }

    private fun applyGradientModification(
        image: BufferedImage,
        kernelRows: Int = 3,
        kernelColumns: Int = 3,
    ): BufferedImage {
        val convolutionService = ConvolutionService()
        val presetKernelService = PresetKernelService()

        val kernelX = presetKernelService.sobelXKernel(kernelRows, kernelColumns).map { it.toDoubleArray() }.toTypedArray()
        val kernelY = presetKernelService.sobelYKernel(kernelRows, kernelColumns).map { it.toDoubleArray() }.toTypedArray()

        val dxImage = convolutionService.applyConvolutionModification(image, kernelX, useAbsoluteValue = true)
        val dyImage = convolutionService.applyConvolutionModification(image, kernelY, useAbsoluteValue = true)

        val width = image.width
        val height = image.height
        val newImage = BufferedImage(width, height, image.type)

        for (y in 0..<height) {
            for (x in 0..<width) {
                val dxPixel = dxImage.getRGB(x, y)
                val dyPixel = dyImage.getRGB(x, y)

                val dxR = ColorUtils.red(dxPixel).toDouble()
                val dyR = ColorUtils.red(dyPixel).toDouble()
                val dxG = ColorUtils.green(dxPixel).toDouble()
                val dyG = ColorUtils.green(dyPixel).toDouble()
                val dxB = ColorUtils.blue(dxPixel).toDouble()
                val dyB = ColorUtils.blue(dyPixel).toDouble()

                val a = ColorUtils.alpha(image.getRGB(x, y))
                val newR = sqrt(dxR * dxR + dyR * dyR).toInt().coerceIn(0, 255)
                val newG = sqrt(dxG * dxG + dyG * dyG).toInt().coerceIn(0, 255)
                val newB = sqrt(dxB * dxB + dyB * dyB).toInt().coerceIn(0, 255)

                newImage.setRGB(x, y, ColorUtils.packArgb(newR, newG, newB, a))
            }
        }

        return newImage
    }

    fun disableGradient() {
        OperationsManager.removeOperation(OperationType.GRADIENT)
    }
}
