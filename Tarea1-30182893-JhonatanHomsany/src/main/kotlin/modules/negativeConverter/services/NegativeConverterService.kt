package modules.negativeConverter.services

import core.enums.OperationType
import core.services.OperationsManager
import java.awt.image.BufferedImage

class NegativeConverterService {
    fun convertImageToNegative() {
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
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                val newR = (255 - r).coerceIn(0, 255)
                val newG = (255 - g).coerceIn(0, 255)
                val newB = (255 - b).coerceIn(0, 255)

                val rgb = (0xFF shl 24) or (newR shl 16) or (newG shl 8) or newB

                image.setRGB(x, y, rgb)
            }
        }
    }
}
