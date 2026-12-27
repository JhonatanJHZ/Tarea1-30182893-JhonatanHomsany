package shared.components

import javafx.geometry.Pos
import javafx.scene.control.Label
import javafx.scene.control.TextField
import javafx.scene.control.TextFormatter
import javafx.scene.layout.VBox

class UIInput(
    title: String? = null,
    initialValue: String = "",
    prompt: String = "",
    alignment: Pos = Pos.CENTER,
    width: Double = 54.0,
    height: Double = 28.0,
    allowedPattern: Regex? = null,
    private val onChange: ((String) -> Unit)? = null,
    private val onSubmit: ((String) -> Unit)? = null,
) : VBox(4.0) {
    val textField = TextField(initialValue)

    var text: String
        get() = textField.text
        set(value) {
            textField.text = value
        }

    init {
        style = "-fx-background-color: transparent;"

        if (!title.isNullOrBlank()) {
            val titleLabel =
                Label(title).apply {
                    style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px;"
                }
            children.add(titleLabel)
        }

        textField.apply {
            promptText = prompt
            this.alignment = alignment
            prefWidth = width
            prefHeight = height
            minHeight = height
            style = inputStyle(focused = false)

            if (allowedPattern != null) {
                textFormatter =
                    TextFormatter<String> { change ->
                        if (change.controlNewText.matches(allowedPattern)) change else null
                    }
            }

            textProperty().addListener { _, _, newValue ->
                onChange?.invoke(newValue)
            }

            setOnAction {
                onSubmit?.invoke(text)
            }

            focusedProperty().addListener { _, _, isFocused ->
                style = inputStyle(focused = isFocused)
                if (!isFocused) {
                    onSubmit?.invoke(text)
                }
            }
        }

        children.add(textField)
    }

    private fun inputStyle(focused: Boolean): String {
        val borderColor = if (focused) "#FF6B00" else "#39FF14"
        return "-fx-background-color: #2B2B2B; " +
            "-fx-text-fill: white; " +
            "-fx-prompt-text-fill: #888888; " +
            "-fx-border-color: $borderColor; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 2 6 2 6; " +
            "-fx-font-size: 12px;"
    }
}
