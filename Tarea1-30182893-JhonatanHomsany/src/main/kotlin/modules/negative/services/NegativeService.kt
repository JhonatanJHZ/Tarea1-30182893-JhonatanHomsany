package modules.negative.services

import core.enums.OperationType
import core.services.OperationsManager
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
                val a = (pixel shr 24) and 0xFF
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                val newR = 255 - r
                val newG = 255 - g
                val newB = 255 - b

                val rgb = (a shl 24) or (newR shl 16) or (newG shl 8) or newB
                image.setRGB(x, y, rgb)
            }
        }
    }
}
