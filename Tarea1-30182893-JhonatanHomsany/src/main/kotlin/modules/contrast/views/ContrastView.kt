package modules.contrast.views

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
import modules.contrast.services.ContrastService

class ContrastView : VBox(6.0) {
    private val contrastService = ContrastService()

    private val valueLabel =
        Label("1.0").apply {
            style = "-fx-text-fill: #AAAAAA; -fx-font-size: 11px;"
        }

    private val slider =
        Slider(0.0, 2.0, 1.0).apply {
            blockIncrement = 0.1
            majorTickUnit = 0.5
            minorTickCount = 4
            isShowTickMarks = true
        }

    private val resetButton =
        Button("Restablecer").apply {
            maxWidth = Double.MAX_VALUE
        }

    private val debounce =
        PauseTransition(Duration.millis(40.0)).apply {
            setOnFinished {
                contrastService.changeContrast(slider.value)
            }
        }

    init {
        val title =
            Label("Contraste").apply {
                style = "-fx-text-fill: #E0E0E0;"
            }
        val spacer = Region().apply { HBox.setHgrow(this, Priority.ALWAYS) }
        val header =
            HBox(title, spacer, valueLabel).apply {
                alignment = Pos.CENTER_LEFT
            }

        children.addAll(header, slider, resetButton)

        slider.valueProperty().addListener { _, _, newValue ->
            val level = newValue.toDouble()
            valueLabel.text = "%.2f".format(level)
            debounce.playFromStart()
        }

        resetButton.setOnAction {
            reset()
        }
    }

    fun reset() {
        debounce.stop()
        slider.value = 1.0
        valueLabel.text = "1.0"
        contrastService.changeContrast(1.0)
    }
}
