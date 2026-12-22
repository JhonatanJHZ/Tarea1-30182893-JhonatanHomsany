package modules.brightness.services

import core.enums.OperationType
import core.services.OperationsManager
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
                val a = (pixel shr 24) and 0xFF
                val r = (((pixel shr 16) and 0xFF) + brightnessLevel).coerceIn(0, 255)
                val g = (((pixel shr 8) and 0xFF) + brightnessLevel).coerceIn(0, 255)
                val b = ((pixel and 0xFF) + brightnessLevel).coerceIn(0, 255)

                val newPixel = (a shl 24) or (r shl 16) or (g shl 8) or b
                image.setRGB(x, y, newPixel)
            }
        }
    }
}
