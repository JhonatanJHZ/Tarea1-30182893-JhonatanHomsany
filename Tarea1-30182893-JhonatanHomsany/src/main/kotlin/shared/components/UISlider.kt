package shared.components

import javafx.application.Platform
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.*
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.shape.SVGPath
import kotlin.math.roundToInt
import kotlin.reflect.KMutableProperty0

class UISlider(
    title: String,
    private val target: KMutableProperty0<Int>? = null,
    private val min: Int = 0,
    private var max: Int = 255,
    initial: Int = target?.get() ?: min,
    private val step: Int = 1,
    private val defaultValue: Int = initial,
    showResetButton: Boolean = true,
    private val onChange: (Int) -> Unit = {},
) : VBox(6.0) {
    val slider = Slider(min.toDouble(), max.toDouble(), initial.toDouble())

    private val valueInput =
        TextField(initial.toString()).apply {
            prefWidth = 54.0
            prefHeight = 28.0
            alignment = Pos.CENTER
            style = inputStyle(focused = false)

            val pattern = if (min < 0) Regex("-?\\d*") else Regex("\\d*")
            textFormatter =
                TextFormatter<String> { change ->
                    if (change.controlNewText.matches(pattern)) change else null
                }
        }

    private var lastValue = initial

    val value: Int
        get() = slider.value.roundToInt()

    init {
        maxWidth = Double.MAX_VALUE
        style = "-fx-background-color: transparent;"

        val titleLabel =
            Label(title).apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px;"
            }

        valueInput.setOnAction { applyInputText() }
        valueInput.focusedProperty().addListener { _, _, isFocused ->
            valueInput.style = inputStyle(isFocused)
            if (!isFocused) applyInputText()
        }

        slider.apply {
            maxWidth = Double.MAX_VALUE
            HBox.setHgrow(this, Priority.ALWAYS)
            blockIncrement = step.toDouble()
            majorTickUnit = step.toDouble()
            minorTickCount = 0
            isSnapToTicks = true
            isShowTickMarks = false
            isShowTickLabels = false
            cursor = Cursor.HAND

            valueProperty().addListener { _, _, newValue ->
                val raw = newValue.toDouble()
                updateTrackFill(raw)

                val v = snap(raw.roundToInt())
                if (v == lastValue) return@addListener
                lastValue = v

                if (!valueInput.isFocused) {
                    valueInput.text = v.toString()
                }
                target?.set(v)
                onChange(v)
            }

            skinProperty().addListener { _, _, _ ->
                Platform.runLater {
                    applyThumbStyle()
                    updateTrackFill(value)
                }
            }
        }

        val controlRow =
            HBox(8.0, slider, valueInput).apply {
                alignment = Pos.CENTER_LEFT
            }

        if (showResetButton) {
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

            controlRow.children.add(resetButton)
        }

        children.addAll(titleLabel, controlRow)

        Platform.runLater {
            applyThumbStyle()
            updateTrackFill(slider.value)
        }
    }

    fun reset() {
        setValue(defaultValue)
    }

    fun setValue(newValue: Int) {
        val clamped = snap(newValue)
        val changed = clamped != lastValue
        lastValue = clamped
        slider.value = clamped.toDouble()
        valueInput.text = clamped.toString()
        updateTrackFill(clamped.toDouble())
        if (changed) {
            target?.set(clamped)
            onChange(clamped)
        }
    }

    fun setMaxValue(newMax: Int) {
        max = newMax.coerceAtLeast(min)
        slider.max = max.toDouble()
        if (lastValue > max) {
            setValue(max)
        } else {
            updateTrackFill(slider.value)
        }
    }

    private fun snap(raw: Int): Int =
        if (step > 1) {
            (min + ((raw - min + step / 2) / step) * step).coerceIn(min, max)
        } else {
            raw.coerceIn(min, max)
        }

    private fun applyInputText() {
        val parsed = valueInput.text.toIntOrNull()
        if (parsed != null) {
            setValue(parsed)
        } else {
            valueInput.text = lastValue.toString()
        }
    }

    private fun updateTrackFill(currentValue: Double) {
        val track = slider.lookup(".track") ?: return
        val range = (max - min).toDouble()
        val percent = if (range > 0.0) (((currentValue - min) / range) * 100.0).coerceIn(0.0, 100.0) else 0.0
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
