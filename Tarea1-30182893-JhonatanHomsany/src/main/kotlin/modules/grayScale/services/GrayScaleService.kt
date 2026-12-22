package modules.grayScale.services

import core.enums.OperationType
import core.services.OperationsManager
import modules.grayScale.enums.GrayScaleMode
import shared.types.RGBA
import java.awt.image.BufferedImage

class GrayScaleService {
    fun convertImageToGrayScale(
        typeOfGrayScale: GrayScaleMode = GrayScaleMode.NORMAL,
        selectedColor: RGBA? = null,
    ) {
        if (typeOfGrayScale == GrayScaleMode.NORMAL) {
            OperationsManager.removeOperation(OperationType.GRAY_SCALE)
            return
        }

        OperationsManager.setOperation(OperationType.GRAY_SCALE) { image ->
            applyGrayScaleConversion(image, typeOfGrayScale, selectedColor)
        }
    }

    fun applyGrayScaleConversion(
        image: BufferedImage,
        typeOfGrayScale: GrayScaleMode = GrayScaleMode.NORMAL,
        selectedColor: RGBA? = null,
    ) {
        val width = image.width
        val height = image.height

        for (x in 0..<width) {
            for (y in 0..<height) {
                val pixel = image.getRGB(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                val gray =
                    when (typeOfGrayScale) {
                        GrayScaleMode.SIMPLE -> (r + g + b) / 3.0
                        else -> r * 0.21 + g * 0.72 + b * 0.07
                    }

                val rgb =
                    when (typeOfGrayScale) {
                        GrayScaleMode.SIMPLE, GrayScaleMode.PRECISE -> {
                            val v = gray.toInt().coerceIn(0, 255)
                            (0xFF shl 24) or (v shl 16) or (v shl 8) or v
                        }

                        GrayScaleMode.CUTTLEFISH -> {
                            applyColorScale(gray, RGBA(red = 112, green = 66, blue = 20))
                        }

                        GrayScaleMode.SPECIFIC -> {
                            applyColorScale(gray, selectedColor ?: RGBA())
                        }

                        GrayScaleMode.NORMAL -> {
                            pixel
                        }
                    }

                image.setRGB(x, y, rgb)
            }
        }
    }

    private fun applyColorScale(
        gray: Double,
        color: RGBA,
    ): Int {
        val (newR, newG, newB) =
            if (gray <= 127.5) {
                val factor = gray / 127.5
                Triple(
                    color.red * factor,
                    color.green * factor,
                    color.blue * factor,
                )
            } else {
                val factor = (gray - 127.5) / 127.5
                Triple(
                    color.red + (255 - color.red) * factor,
                    color.green + (255 - color.green) * factor,
                    color.blue + (255 - color.blue) * factor,
                )
            }

        val r = newR.toInt().coerceIn(0, 255)
        val g = newG.toInt().coerceIn(0, 255)
        val b = newB.toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }
}
