package modules.brightness.views

import javafx.animation.PauseTransition
import javafx.geometry.Pos
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.Slider
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.Region
import javafx.scene.layout.VBox
import javafx.util.Duration
import modules.brightness.services.BrightnessService

class BrightnessView : VBox(6.0) {
    private val brightnessService = BrightnessService()

    private val valueLabel =
        Label("0").apply {
            style = "-fx-text-fill: #AAAAAA; -fx-font-size: 11px;"
        }

    private val slider =
        Slider(-255.0, 255.0, 0.0).apply {
            blockIncrement = 1.0
            majorTickUnit = 127.5
            isShowTickMarks = true
        }

    private val resetButton =
        Button("Restablecer").apply {
            maxWidth = Double.MAX_VALUE
        }

    private val debounce =
        PauseTransition(Duration.millis(40.0)).apply {
            setOnFinished {
                brightnessService.changeBrightness(slider.value.toInt())
            }
        }

    init {
        val title =
            Label("Brillo").apply {
                style = "-fx-text-fill: #E0E0E0;"
            }
        val spacer = Region().apply { HBox.setHgrow(this, Priority.ALWAYS) }
        val header =
            HBox(title, spacer, valueLabel).apply {
                alignment = Pos.CENTER_LEFT
            }

        children.addAll(header, slider, resetButton)

        slider.valueProperty().addListener { _, _, newValue ->
            val level = newValue.toInt()
            valueLabel.text = if (level > 0) "+$level" else level.toString()
            debounce.playFromStart()
        }

        resetButton.setOnAction {
            reset()
        }
    }

    fun reset() {
        debounce.stop()
        slider.value = 0.0
        valueLabel.text = "0"
        brightnessService.changeBrightness(0)
    }
}
