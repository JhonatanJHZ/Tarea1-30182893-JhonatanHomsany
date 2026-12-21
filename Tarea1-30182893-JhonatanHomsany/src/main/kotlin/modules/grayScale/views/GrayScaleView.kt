package modules.grayScale.views

import javafx.geometry.Insets
import javafx.scene.layout.Background
import javafx.scene.layout.BackgroundFill
import javafx.scene.layout.CornerRadii
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import modules.grayScale.enums.GrayScaleMode
import modules.grayScale.services.GrayScaleService
import shared.components.UISelector
import shared.components.UISlider
import shared.types.RGBA
import shared.ui.Toolbar

class GrayScaleView : VBox(8.0) {
    val grayScaleService = GrayScaleService()

    init {
        padding = Insets(8.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 180.0

        addGrayScaleOptions()
        Toolbar.addModule(this)
    }

    private fun addGrayScaleOptions() {
        val selectedColor = RGBA(red = 30, green = 255, blue = 0)

        val updateSpecificGrayScale: (Int) -> Unit = {
            grayScaleService.convertImageToGrayScale(GrayScaleMode.SPECIFIC, selectedColor)
        }

        val slidersBox =
            VBox(
                8.0,
                UISlider(title = "Rojo", target = selectedColor::red, min = 0, max = 255, onChange = updateSpecificGrayScale),
                UISlider(title = "Verde", target = selectedColor::green, min = 0, max = 255, onChange = updateSpecificGrayScale),
                UISlider(title = "Azul", target = selectedColor::blue, min = 0, max = 255, onChange = updateSpecificGrayScale),
            ).apply {
                isVisible = false
                isManaged = false
            }

        val selector =
            UISelector(
                prompt = "Escala de grises",
                options = GrayScaleMode.entries,
                labelProvider = { mode ->
                    when (mode) {
                        GrayScaleMode.NORMAL -> "Imagen original"
                        GrayScaleMode.SIMPLE -> "Escala de grises sencilla"
                        GrayScaleMode.PRECISE -> "Escala de grises precisa"
                        GrayScaleMode.CUTTLEFISH -> "Escala de sepia"
                        GrayScaleMode.SPECIFIC -> "Escala por color"
                    }
                },
                { selectedMode ->
                    val isSpecific = selectedMode == GrayScaleMode.SPECIFIC
                    slidersBox.isVisible = isSpecific
                    slidersBox.isManaged = isSpecific

                    if (isSpecific) {
                        grayScaleService.convertImageToGrayScale(selectedMode, selectedColor)
                    } else {
                        grayScaleService.convertImageToGrayScale(selectedMode)
                    }
                },
            )

        children.addAll(selector, slidersBox)
    }
}
