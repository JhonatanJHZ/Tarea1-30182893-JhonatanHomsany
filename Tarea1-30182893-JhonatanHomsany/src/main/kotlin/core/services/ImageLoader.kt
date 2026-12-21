package core.services

import javafx.stage.FileChooser
import javafx.stage.Window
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
                    FileChooser.ExtensionFilter("Imágenes", "*.png", "*.bmp", "*.netpbm"),
                )
            }
        val imageFile = fileChooser.showOpenDialog(window)

        if (imageFile != null) {
            var image: BufferedImage? = null
            try {
                image = ImageIO.read(imageFile)
            } catch (e: IOException) {
                e.printStackTrace()
            }
            ImageDrawer.setOriginalImage(image)
        }
    }
}
