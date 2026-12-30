package core.services

import core.enums.ImageContentType
import javafx.stage.FileChooser
import javafx.stage.Window
import shared.utils.ColorUtils
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO

object ImageSaver {
    fun saveImage(window: Window) {
        val workingImage = ImageDrawer.getWorkingImage() ?: return
        val assetsDir = File(System.getProperty("user.dir"), "assets")

        val fileChooser =
            FileChooser().apply {
                title = "Save as"
                if (assetsDir.exists() && assetsDir.isDirectory) {
                    initialDirectory = assetsDir
                }
                extensionFilters.addAll(
                    FileChooser.ExtensionFilter("BMP (*.bmp)", "*.bmp"),
                    FileChooser.ExtensionFilter("PNG (*.png)", "*.png"),
                    FileChooser.ExtensionFilter("Netpbm ASCII (*.pbm, *.pgm, *.ppm)", "*.pbm", "*.pgm", "*.ppm"),
                )
            }

        val imageFile = fileChooser.showSaveDialog(window) ?: return
        val contentType = getImageType(workingImage)
        val selectedDescription = fileChooser.selectedExtensionFilter?.description ?: ""

        try {
            when {
                selectedDescription.startsWith("BMP") || imageFile.extension.equals("bmp", ignoreCase = true) -> {
                    val targetFile = replaceExtension(imageFile, "bmp")
                    val converted = convertToOptimalBufferedImage(workingImage, contentType, "bmp")
                    ImageIO.write(converted, "bmp", targetFile)
                }

                selectedDescription.startsWith("PNG") || imageFile.extension.equals("png", ignoreCase = true) -> {
                    val targetFile = replaceExtension(imageFile, "png")
                    val converted = convertToOptimalBufferedImage(workingImage, contentType, "png")
                    ImageIO.write(converted, "png", targetFile)
                }

                else -> {
                    saveNetpbm(workingImage, imageFile, contentType)
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun convertToOptimalBufferedImage(
        image: BufferedImage,
        contentType: ImageContentType,
        format: String,
    ): BufferedImage {
        val targetType =
            when (contentType) {
                ImageContentType.BINARY -> {
                    BufferedImage.TYPE_BYTE_BINARY
                }

                ImageContentType.GRAYSCALE -> {
                    BufferedImage.TYPE_BYTE_GRAY
                }

                ImageContentType.INDEXED -> {
                    BufferedImage.TYPE_BYTE_INDEXED
                }

                ImageContentType.COLOR -> {
                    BufferedImage.TYPE_3BYTE_BGR
                }

                ImageContentType.COLOR_ALPHA -> {
                    if (format == "png") BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_3BYTE_BGR
                }

                ImageContentType.NONE -> {
                    return image
                }
            }

        val converted = BufferedImage(image.width, image.height, targetType)
        val g = converted.createGraphics()
        g.drawImage(image, 0, 0, null)
        g.dispose()
        return converted
    }

    private fun saveNetpbm(
        image: BufferedImage,
        baseFile: File,
        contentType: ImageContentType,
    ) {
        val extension =
            when (contentType) {
                ImageContentType.BINARY -> "pbm"
                ImageContentType.GRAYSCALE -> "pgm"
                else -> "ppm"
            }

        val targetFile = replaceExtension(baseFile, extension)

        targetFile.bufferedWriter().use { writer ->
            when (contentType) {
                ImageContentType.BINARY -> {
                    writer.write("P1\n${image.width} ${image.height}\n")
                    for (y in 0..<image.height) {
                        for (x in 0..<image.width) {
                            val r = ColorUtils.red(image.getRGB(x, y))
                            val bit = if (r == 0) 1 else 0
                            writer.write("$bit ")
                        }
                        writer.newLine()
                    }
                }

                ImageContentType.GRAYSCALE -> {
                    writer.write("P2\n${image.width} ${image.height}\n255\n")
                    for (y in 0..<image.height) {
                        for (x in 0..<image.width) {
                            val gray = ColorUtils.red(image.getRGB(x, y))
                            writer.write("$gray ")
                        }
                        writer.newLine()
                    }
                }

                else -> {
                    writer.write("P3\n${image.width} ${image.height}\n255\n")
                    for (y in 0..<image.height) {
                        for (x in 0..<image.width) {
                            val pixel = image.getRGB(x, y)
                            val r = ColorUtils.red(pixel)
                            val g = ColorUtils.green(pixel)
                            val b = ColorUtils.blue(pixel)
                            writer.write("$r $g $b ")
                        }
                        writer.newLine()
                    }
                }
            }
        }
    }

    private fun replaceExtension(
        file: File,
        newExtension: String,
    ): File {
        val name = file.nameWithoutExtension
        return File(file.parentFile, "$name.$newExtension")
    }

    fun getImageType(image: BufferedImage?): ImageContentType {
        if (image == null) {
            return ImageContentType.NONE
        }

        var hasAlpha = false
        var isGrayScaled = true
        var isBinary = true
        val uniqueColors = HashSet<Int>()
        var exceededPalette = false

        for (y in 0..<image.height) {
            for (x in 0..<image.width) {
                val pixel = image.getRGB(x, y)
                val a = ColorUtils.alpha(pixel)
                val r = ColorUtils.red(pixel)
                val g = ColorUtils.green(pixel)
                val b = ColorUtils.blue(pixel)

                if (a < 255) {
                    hasAlpha = true
                }

                if (r != g || g != b) {
                    isGrayScaled = false
                    isBinary = false
                } else if (r != 0 && r != 255) {
                    isBinary = false
                }

                if (!exceededPalette) {
                    uniqueColors.add(pixel)
                    if (uniqueColors.size > 256) {
                        exceededPalette = true
                    }
                }
            }
        }

        return when {
            hasAlpha -> ImageContentType.COLOR_ALPHA
            isBinary -> ImageContentType.BINARY
            isGrayScaled -> ImageContentType.GRAYSCALE
            !exceededPalette -> ImageContentType.INDEXED
            else -> ImageContentType.COLOR
        }
    }
}
