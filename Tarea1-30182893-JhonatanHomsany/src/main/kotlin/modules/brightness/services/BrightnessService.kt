package modules.brightness.services

import core.enums.OperationType
import core.services.OperationsManager
import shared.utils.ColorUtils
import java.awt.image.BufferedImage

class BrightnessService {
    fun changeBrightness(brightnessLevel: Int) {
        if (brightnessLevel == 0) {
            OperationsManager.removeOperation(OperationType.BRIGHTNESS)
            return
        }

        OperationsManager.setOperation(OperationType.BRIGHTNESS) { image ->
            applyBrightnessModification(image, brightnessLevel)
        }
    }

    fun applyBrightnessModification(
        image: BufferedImage,
        brightnessLevel: Int,
    ) {
        val width = image.width
        val height = image.height

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = image.getRGB(x, y)
                val a = ColorUtils.alpha(pixel)
                val r = (ColorUtils.red(pixel) + brightnessLevel).coerceIn(0, 255)
                val g = (ColorUtils.green(pixel) + brightnessLevel).coerceIn(0, 255)
                val b = (ColorUtils.blue(pixel) + brightnessLevel).coerceIn(0, 255)

                val newPixel = ColorUtils.packArgb(r, g, b, a)
                image.setRGB(x, y, newPixel)
            }
        }
    }
}
