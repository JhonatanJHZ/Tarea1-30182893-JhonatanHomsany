package modules.threshold.services

import core.enums.OperationType
import core.services.OperationsManager
import modules.threshold.enums.ThresholdType
import shared.utils.ColorUtils
import java.awt.image.BufferedImage

class ThresholdService {
    fun applyThreshold(
        thresholdMode: ThresholdType,
        thresholdValues: Array<Pair<Int, Int>>,
    ) {
        OperationsManager.setOperation(OperationType.THRESHOLD) { image ->
            applyThresholdModification(image, thresholdMode, thresholdValues)
        }
    }

    fun applyThresholdModification(
        image: BufferedImage,
        mode: ThresholdType,
        thresholdValues: Array<Pair<Int, Int>>,
    ) {
        val width = image.width
        val height = image.height

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = image.getRGB(x, y)
                val a = ColorUtils.alpha(pixel)
                val r = ColorUtils.red(pixel)
                val g = ColorUtils.green(pixel)
                val b = ColorUtils.blue(pixel)
                val grayScaleValue = (r + g + b) / 3
                if (mode == ThresholdType.SIMPLE) {
                    val binaryValue = if (grayScaleValue < 127) 0 else 255
                    val newPixel = ColorUtils.packGray(binaryValue, a)
                    image.setRGB(x, y, newPixel)
                } else if (mode == ThresholdType.MULTIPLE) {
                    var mappedValue = 255

                    for ((threshold, outputValue) in thresholdValues) {
                        if (grayScaleValue <= threshold) {
                            mappedValue = outputValue.coerceIn(0, 255)
                            break
                        }
                    }

                    val newPixel = ColorUtils.packGray(mappedValue, a)
                    image.setRGB(x, y, newPixel)
                }
            }
        }
    }

    fun disableThreshold() {
        OperationsManager.removeOperation(OperationType.THRESHOLD)
    }
}
