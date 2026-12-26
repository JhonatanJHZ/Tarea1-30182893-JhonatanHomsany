package modules.negative.services

import core.enums.OperationType
import core.services.OperationsManager
import shared.utils.ColorUtils
import java.awt.image.BufferedImage

class NegativeService {
    fun setNegativeEnabled(enabled: Boolean) {
        if (!enabled) {
            OperationsManager.removeOperation(OperationType.NEGATIVE)
            return
        }

        OperationsManager.setOperation(OperationType.NEGATIVE) { image ->
            applyNegativeConversion(image)
        }
    }

    fun applyNegativeConversion(image: BufferedImage) {
        val width = image.width
        val height = image.height

        for (x in 0..<width) {
            for (y in 0..<height) {
                val pixel = image.getRGB(x, y)
                val a = ColorUtils.alpha(pixel)
                val r = ColorUtils.red(pixel)
                val g = ColorUtils.green(pixel)
                val b = ColorUtils.blue(pixel)

                val newR = 255 - r
                val newG = 255 - g
                val newB = 255 - b

                val rgb = ColorUtils.packArgb(newR, newG, newB, a)
                image.setRGB(x, y, rgb)
            }
        }
    }
}
