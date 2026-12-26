package shared.ui

import core.services.ImageDrawer
import javafx.application.Platform
import javafx.geometry.Insets
import javafx.scene.layout.Background
import javafx.scene.layout.BackgroundFill
import javafx.scene.layout.CornerRadii
import javafx.scene.layout.HBox
import javafx.scene.paint.Color
import shared.components.TypographyVariant
import shared.components.UITypography
import java.awt.image.BufferedImage

object InformationBar : HBox(12.0) {
    private val statsBox = HBox(8.0)

    init {
        padding = Insets(12.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        maxWidth = Double.MAX_VALUE

        children.addAll(
            statsBox,
        )

        updateInformation(ImageDrawer.getWorkingImage())
        ImageDrawer.addOnImageChangedListener { image ->
            if (Platform.isFxApplicationThread()) {
                updateInformation(image)
            } else {
                Platform.runLater { updateInformation(image) }
            }
        }
    }

    fun updateInformation(image: BufferedImage?) {
        statsBox.children.clear()

        if (image == null) {
            statsBox.children.add(
                UITypography(
                    "No hay imagen cargada",
                    variant = TypographyVariant.SMALL,
                    color = Color.LIGHTGRAY,
                ),
            )
            return
        }

        statsBox.children.add(UITypography("Tamaño: ${image.width}x${image.height}", variant = TypographyVariant.P))
        statsBox.children.add(UITypography("Bits por píxel: ${image.colorModel.pixelSize} bits", variant = TypographyVariant.P))
        statsBox.children.add(UITypography("Número de colores únicos: ${countUniqueColors(image)} colores", variant = TypographyVariant.P))
    }

    private fun countUniqueColors(image: BufferedImage): Int {
        val pixels = image.getRGB(0, 0, image.width, image.height, null, 0, image.width)
        val unique = HashSet<Int>()
        for (pixel in pixels) {
            unique.add(pixel)
        }
        return unique.size
    }
}
