package modules.convolution.services

import core.enums.OperationType
import core.services.OperationsManager
import shared.utils.ColorUtils
import java.awt.image.BufferedImage

class MedianFilterService {
    fun applyMedianFilter(
        kernelWidth: Int,
        kernelHeight: Int,
    ) {
        OperationsManager.setTransformOperation(OperationType.CONVOLUTION) { image ->
            applyMedianFilterModification(image, kernelWidth, kernelHeight)
        }
    }

    fun applyMedianFilterModification(
        image: BufferedImage,
        kernelWidth: Int,
        kernelHeight: Int,
    ): BufferedImage {
        val width = image.width
        val height = image.height
        val newImage = BufferedImage(width, height, image.type)

        val anchorRow = kernelHeight / 2
        val anchorCol = kernelWidth / 2

        val rValues = IntArray(kernelWidth * kernelHeight)
        val gValues = IntArray(kernelWidth * kernelHeight)
        val bValues = IntArray(kernelWidth * kernelHeight)

        for (y in 0..<height) {
            for (x in 0..<width) {
                var idx = 0
                for (i in 0..<kernelHeight) {
                    val neighbourPositionY = (y + i - anchorRow).coerceIn(0, height - 1)
                    for (j in 0..<kernelWidth) {
                        val neighbourPositionX = (x + j - anchorCol).coerceIn(0, width - 1)
                        val pixel = image.getRGB(neighbourPositionX, neighbourPositionY)

                        rValues[idx] = ColorUtils.red(pixel)
                        gValues[idx] = ColorUtils.green(pixel)
                        bValues[idx] = ColorUtils.blue(pixel)
                        idx++
                    }
                }

                val newR = median(rValues)
                val newG = median(gValues)
                val newB = median(bValues)
                val a = ColorUtils.alpha(image.getRGB(x, y))

                newImage.setRGB(x, y, ColorUtils.packArgb(newR, newG, newB, a))
            }
        }
        return newImage
    }

    private fun median(values: IntArray): Int {
        values.sort()
        val mid = values.size / 2
        return if (values.size % 2 == 1) {
            values[mid]
        } else {
            (values[mid - 1] + values[mid]) / 2
        }
    }

    fun disableMedian() {
        OperationsManager.removeOperation(OperationType.CONVOLUTION)
    }
}
