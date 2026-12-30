package core.services

import javafx.stage.FileChooser
import javafx.stage.Window
import shared.utils.ColorUtils
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO

object ImageLoader {
    fun loadImage(window: Window) {
        val assetsDir = File(System.getProperty("user.dir"), "assets")

        val fileChooser =
            FileChooser().apply {
                title = "Open Resource File"
                if (assetsDir.exists() && assetsDir.isDirectory) {
                    initialDirectory = assetsDir
                }
                extensionFilters.add(
                    FileChooser.ExtensionFilter("Imágenes", "*.png", "*.bmp", "*.pbm", "*.pgm", "*.ppm"),
                )
            }

        val imageFile = fileChooser.showOpenDialog(window) ?: return

        val image =
            try {
                when (imageFile.extension.lowercase()) {
                    "pbm", "pgm", "ppm" -> readNetpbmAscii(imageFile)
                    else -> ImageIO.read(imageFile)
                }
            } catch (e: IOException) {
                e.printStackTrace()
                null
            }

        if (image != null) {
            ConvolutionManager.clear()
            OperationsManager.clear()
            ImageDrawer.setOriginalImage(image)
        }
    }

    private fun readNetpbmAscii(file: File): BufferedImage? {
        val tokens = ArrayList<String>()

        file.forEachLine { line ->
            val withoutComment = line.substringBefore('#').trim()
            if (withoutComment.isNotEmpty()) {
                tokens.addAll(withoutComment.split(Regex("\\s+")))
            }
        }

        if (tokens.size < 3) return null

        val magic = tokens[0]
        val width = tokens[1].toIntOrNull() ?: return null
        val height = tokens[2].toIntOrNull() ?: return null
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)

        var idx = 3

        when (magic) {
            "P1" -> {
                for (y in 0..<height) {
                    for (x in 0..<width) {
                        val bit = tokens.getOrNull(idx++)?.toIntOrNull() ?: 0
                        val value = if (bit == 1) 0 else 255
                        image.setRGB(x, y, ColorUtils.packGray(value))
                    }
                }
            }

            "P2" -> {
                val maxVal = tokens.getOrNull(idx++)?.toIntOrNull()?.coerceAtLeast(1) ?: 255
                for (y in 0..<height) {
                    for (x in 0..<width) {
                        val raw = tokens.getOrNull(idx++)?.toIntOrNull() ?: 0
                        val value = (raw * 255 / maxVal).coerceIn(0, 255)
                        image.setRGB(x, y, ColorUtils.packGray(value))
                    }
                }
            }

            "P3" -> {
                val maxVal = tokens.getOrNull(idx++)?.toIntOrNull()?.coerceAtLeast(1) ?: 255
                for (y in 0..<height) {
                    for (x in 0..<width) {
                        val r = ((tokens.getOrNull(idx++)?.toIntOrNull() ?: 0) * 255 / maxVal).coerceIn(0, 255)
                        val g = ((tokens.getOrNull(idx++)?.toIntOrNull() ?: 0) * 255 / maxVal).coerceIn(0, 255)
                        val b = ((tokens.getOrNull(idx++)?.toIntOrNull() ?: 0) * 255 / maxVal).coerceIn(0, 255)
                        image.setRGB(x, y, ColorUtils.packArgb(r, g, b))
                    }
                }
            }

            else -> {
                return null
            }
        }

        return image
    }
}
