package modules.negativeConverter.services

import core.services.ImageDrawer
import java.awt.image.BufferedImage

class NegativeConverterService {
    fun convertImageToNegative() {
        val image = ImageDrawer.getWorkingImage() ?: return

        val width = image.width
        val height = image.height
        val resultImage = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)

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

                resultImage.setRGB(x, y, rgb)
            }
        }

        ImageDrawer.setWorkingImage(resultImage)
    }
}
