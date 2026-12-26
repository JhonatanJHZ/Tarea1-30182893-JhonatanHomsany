package modules.contrast.views

import javafx.animation.PauseTransition
import javafx.application.Platform
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.*
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.shape.SVGPath
import javafx.util.Duration
import modules.contrast.services.ContrastService
import java.util.*

class ContrastView : VBox(6.0) {
    private val contrastService = ContrastService()
    private val minVal = 0.0
    private val maxVal = 2.0
    private val defaultVal = 1.0

    private val slider =
        Slider(minVal, maxVal, defaultVal).apply {
            maxWidth = Double.MAX_VALUE
            HBox.setHgrow(this, Priority.ALWAYS)
            blockIncrement = 0.1
            isShowTickMarks = false
            isShowTickLabels = false
            cursor = Cursor.HAND
        }

    private val valueInput =
        TextField(formatValue(defaultVal)).apply {
            prefWidth = 54.0
            prefHeight = 28.0
            alignment = Pos.CENTER
            style = inputStyle(focused = false)

            val pattern = Regex("\\d*(\\.\\d*)?")
            textFormatter =
                TextFormatter<String> { change ->
                    if (change.controlNewText.matches(pattern)) change else null
                }
        }

    private val debounce =
        PauseTransition(Duration.millis(40.0)).apply {
            setOnFinished {
                contrastService.changeContrast(slider.value)
            }
        }

    init {
        maxWidth = Double.MAX_VALUE
        style = "-fx-background-color: transparent;"

        val title =
            Label("Contraste").apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px;"
            }

        valueInput.setOnAction { applyInputText() }
        valueInput.focusedProperty().addListener { _, _, isFocused ->
            valueInput.style = inputStyle(isFocused)
            if (!isFocused) applyInputText()
        }

        slider.valueProperty().addListener { _, _, newValue ->
            val level = newValue.toDouble()
            updateTrackFill(level)
            if (!valueInput.isFocused) {
                valueInput.text = formatValue(level)
            }
            debounce.playFromStart()
        }

        slider.skinProperty().addListener { _, _, _ ->
            Platform.runLater {
                applyThumbStyle()
                updateTrackFill(slider.value)
            }
        }

        val resetIcon =
            SVGPath().apply {
                content =
                    "M17.65 6.35A7.958 7.958 0 0 0 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z"
                fill = Color.web("#CCCCCC")
                scaleX = 0.65
                scaleY = 0.65
            }

        val resetButton =
            Button().apply {
                graphic = resetIcon
                prefWidth = 28.0
                prefHeight = 28.0
                minWidth = 28.0
                minHeight = 28.0
                cursor = Cursor.HAND
                isFocusTraversable = false
                tooltip = Tooltip("Restablecer")
                style = resetButtonStyle(hovered = false)
                setOnMouseEntered { style = resetButtonStyle(hovered = true) }
                setOnMouseExited { style = resetButtonStyle(hovered = false) }
                setOnAction { reset() }
            }

        val controlRow =
            HBox(8.0, slider, valueInput, resetButton).apply {
                alignment = Pos.CENTER_LEFT
            }

        children.addAll(title, controlRow)

        Platform.runLater {
            applyThumbStyle()
            updateTrackFill(slider.value)
        }
    }

    fun reset() {
        debounce.stop()
        slider.value = defaultVal
        valueInput.text = formatValue(defaultVal)
        updateTrackFill(defaultVal)
        contrastService.changeContrast(defaultVal)
    }

    private fun applyInputText() {
        val parsed = valueInput.text.toDoubleOrNull()
        if (parsed != null) {
            val clamped = parsed.coerceIn(minVal, maxVal)
            slider.value = clamped
            valueInput.text = formatValue(clamped)
            updateTrackFill(clamped)
            debounce.playFromStart()
        } else {
            valueInput.text = formatValue(slider.value)
        }
    }

    private fun formatValue(value: Double): String = String.format(Locale.US, "%.2f", value)

    private fun updateTrackFill(currentValue: Double) {
        val track = slider.lookup(".track") ?: return
        val percent = (((currentValue - minVal) / (maxVal - minVal)) * 100.0).coerceIn(0.0, 100.0)
        track.style =
            "-fx-background-color: linear-gradient(to right, #6EB1F5 $percent%, #555555 $percent%); " +
            "-fx-background-radius: 3; " +
            "-fx-pref-height: 4px; " +
            "-fx-padding: 2px;"
    }

    private fun applyThumbStyle() {
        val thumb = slider.lookup(".thumb") ?: return
        thumb.style =
            "-fx-background-color: #6EB1F5; " +
            "-fx-background-radius: 50%; " +
            "-fx-border-color: #302f2f; " +
            "-fx-border-width: 2px; " +
            "-fx-border-radius: 50%; " +
            "-fx-pref-width: 14px; " +
            "-fx-pref-height: 14px;"
    }

    private fun inputStyle(focused: Boolean): String {
        val borderColor = if (focused) "#6EB1F5" else "#4A4A4A"
        return "-fx-background-color: #2B2B2B; " +
            "-fx-text-fill: white; " +
            "-fx-border-color: $borderColor; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 2 6 2 6; " +
            "-fx-font-size: 12px;"
    }

    private fun resetButtonStyle(hovered: Boolean): String {
        val bg = if (hovered) "#3E3E3E" else "#2B2B2B"
        return "-fx-background-color: $bg; " +
            "-fx-border-color: #4A4A4A; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 0;"
    }
}
