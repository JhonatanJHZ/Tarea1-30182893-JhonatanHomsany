package modules.contrast.services

import core.enums.OperationType
import core.services.OperationsManager
import shared.utils.ColorUtils
import java.awt.image.BufferedImage

class ContrastService {
    fun changeContrast(contrastLevel: Double) {
        if (contrastLevel == 1.0) {
            OperationsManager.removeOperation(OperationType.CONTRAST)
            return
        }

        OperationsManager.setOperation(OperationType.CONTRAST) { image ->
            applyContrastModification(image, contrastLevel)
        }
    }

    fun applyContrastModification(
        image: BufferedImage,
        contrastLevel: Double,
    ) {
        val width = image.width
        val height = image.height

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = image.getRGB(x, y)
                val a = ColorUtils.alpha(pixel)
                val r = ((ColorUtils.red(pixel) - 128) * contrastLevel + 128).toInt().coerceIn(0, 255)
                val g = ((ColorUtils.green(pixel) - 128) * contrastLevel + 128).toInt().coerceIn(0, 255)
                val b = ((ColorUtils.blue(pixel) - 128) * contrastLevel + 128).toInt().coerceIn(0, 255)

                val newPixel = ColorUtils.packArgb(r, g, b, a)
                image.setRGB(x, y, newPixel)
            }
        }
    }
}
