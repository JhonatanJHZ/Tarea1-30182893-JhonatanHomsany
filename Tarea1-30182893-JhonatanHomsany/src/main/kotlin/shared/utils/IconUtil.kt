package shared.utils

import javafx.scene.image.Image
import javafx.scene.image.ImageView
import java.io.File

object IconUtils {
    private const val ICONS_PATH = "assets/icons"

    fun loadImage(fileName: String): Image {
        val file = File("$ICONS_PATH/$fileName")
        return Image(file.toURI().toString())
    }

    fun loadIcon(
        fileName: String,
        size: Double = 18.0,
    ): ImageView =
        ImageView(loadImage(fileName)).apply {
            fitWidth = size
            fitHeight = size
            isPreserveRatio = true
        }
}
