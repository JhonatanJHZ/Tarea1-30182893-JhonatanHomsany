package modules.brightness.views

import javafx.animation.PauseTransition
import javafx.scene.layout.VBox
import javafx.util.Duration
import modules.brightness.services.BrightnessService
import shared.components.UISlider

class BrightnessView : VBox(6.0) {
    private val brightnessService = BrightnessService()
    private var pendingLevel = 0

    private val debounce =
        PauseTransition(Duration.millis(40.0)).apply {
            setOnFinished {
                brightnessService.changeBrightness(pendingLevel)
            }
        }

    private val uiSlider =
        UISlider(
            title = "Brillo",
            min = -255,
            max = 255,
            initial = 0,
            defaultValue = 0,
            step = 1,
            onChange = { level ->
                pendingLevel = level
                debounce.playFromStart()
            },
        )

    init {
        children.add(uiSlider)
    }

    fun reset() {
        debounce.stop()
        pendingLevel = 0
        uiSlider.reset()
        brightnessService.changeBrightness(0)
    }
}
