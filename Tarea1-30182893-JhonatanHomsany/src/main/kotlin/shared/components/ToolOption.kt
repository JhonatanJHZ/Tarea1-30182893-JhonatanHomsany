package shared.components

import javafx.scene.control.Button

class ToolOption(
    text: String,
    onClick: () -> Unit,
) : Button(text) {
    init {
        maxWidth = Double.MAX_VALUE
        style = "-fx-background-color: #444242; -fx-text-fill: white;"
        setOnAction { onClick() }
    }
}
