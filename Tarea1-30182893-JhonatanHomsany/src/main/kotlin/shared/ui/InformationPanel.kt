package shared.ui

import core.services.ImageDrawer
import javafx.application.Platform
import javafx.geometry.Insets
import javafx.scene.layout.Background
import javafx.scene.layout.BackgroundFill
import javafx.scene.layout.CornerRadii
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import modules.brightness.views.BrightnessView
import modules.contrast.views.ContrastView
import modules.histogram.views.HistogramView
import modules.tonalCurve.views.TonalCurveView
import shared.components.TypographyVariant
import shared.components.UITypography
import java.awt.image.BufferedImage

class InformationPanel : VBox(12.0) {
    private val statsBox = VBox(8.0)
    private val tonalCurveView = TonalCurveView()
    private val histogramView = HistogramView()
    private val brightnessView = BrightnessView()
    private val contrastView = ContrastView()

    init {
        padding = Insets(8.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 360.0

        children.addAll(statsBox, tonalCurveView, histogramView, brightnessView, contrastView)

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

        statsBox.children.add(UITypography("Información", variant = TypographyVariant.H3))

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
