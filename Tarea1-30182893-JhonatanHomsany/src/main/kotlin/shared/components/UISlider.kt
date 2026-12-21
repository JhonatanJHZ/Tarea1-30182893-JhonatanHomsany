package shared.components

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.control.Label
import javafx.scene.control.Slider
import javafx.scene.control.TextField
import javafx.scene.control.TextFormatter
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.Region
import javafx.scene.layout.VBox
import kotlin.math.roundToInt
import kotlin.reflect.KMutableProperty0

class UISlider(
    title: String,
    private val target: KMutableProperty0<Int>? = null,
    private val min: Int = 0,
    private val max: Int = 255,
    initial: Int = target?.get() ?: min,
    step: Int = 1,
    onChange: (Int) -> Unit = {},
) : VBox(4.0) {
    val slider = Slider(min.toDouble(), max.toDouble(), initial.toDouble())

    val value: Int
        get() = slider.value.roundToInt()

    init {
        maxWidth = Double.MAX_VALUE
        padding = Insets(6.0)
        style = "-fx-background-color: #444242; -fx-background-radius: 4;"

        val titleLabel =
            Label(title).apply {
                style = "-fx-text-fill: white;"
            }

        val spacer = Region().apply { HBox.setHgrow(this, Priority.ALWAYS) }

        val valueInput =
            TextField(initial.toString()).apply {
                prefWidth = 52.0
                alignment = Pos.CENTER_RIGHT
                style =
                    "-fx-background-color: #302f2f; -fx-text-fill: white; " +
                    "-fx-background-radius: 3; -fx-padding: 2 6 2 6;"

                val pattern = if (min < 0) Regex("-?\\d*") else Regex("\\d*")
                textFormatter =
                    TextFormatter<String> { change ->
                        if (change.controlNewText.matches(pattern)) change else null
                    }
            }

        val header =
            HBox(6.0, titleLabel, spacer, valueInput).apply {
                alignment = Pos.CENTER_LEFT
            }

        var lastValue = initial

        fun snap(raw: Int): Int =
            if (step > 1) {
                (min + ((raw - min + step / 2) / step) * step).coerceIn(min, max)
            } else {
                raw.coerceIn(min, max)
            }

        fun applyInputText() {
            val parsed = valueInput.text.toIntOrNull()
            if (parsed != null) {
                val clamped = snap(parsed)
                slider.value = clamped.toDouble()
                valueInput.text = clamped.toString()
            } else {
                valueInput.text = lastValue.toString()
            }
        }

        valueInput.setOnAction { applyInputText() }
        valueInput.focusedProperty().addListener { _, _, isFocused ->
            if (!isFocused) applyInputText()
        }

        slider.apply {
            maxWidth = Double.MAX_VALUE
            blockIncrement = step.toDouble()
            majorTickUnit = step.toDouble()
            minorTickCount = 0
            isSnapToTicks = true

            valueProperty().addListener { _, _, newValue ->
                val v = snap(newValue.toDouble().roundToInt())

                if (v == lastValue) return@addListener
                lastValue = v

                if (!valueInput.isFocused) {
                    valueInput.text = v.toString()
                }
                target?.set(v)
                onChange(v)
            }
        }

        children.addAll(header, slider)
    }
}
