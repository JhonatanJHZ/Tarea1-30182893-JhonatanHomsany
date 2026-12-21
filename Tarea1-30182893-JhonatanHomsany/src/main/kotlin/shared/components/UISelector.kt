package shared.components

import javafx.scene.control.ComboBox
import javafx.scene.control.ListCell

class UISelector<T>(
    prompt: String,
    options: List<T>,
    private val labelProvider: (T) -> String = { it.toString() },
    onSelect: (T) -> Unit,
) : ComboBox<T>() {
    init {
        promptText = prompt
        maxWidth = Double.MAX_VALUE
        items.addAll(options)
        style = "-fx-background-color: #444242;"

        setCellFactory {
            object : ListCell<T>() {
                override fun updateItem(
                    item: T?,
                    empty: Boolean,
                ) {
                    super.updateItem(item, empty)
                    text = if (empty || item == null) null else labelProvider(item)
                }
            }
        }

        buttonCell =
            object : ListCell<T>() {
                override fun updateItem(
                    item: T?,
                    empty: Boolean,
                ) {
                    super.updateItem(item, empty)
                    text = if (empty || item == null) prompt else labelProvider(item)
                    style = "-fx-text-fill: white;"
                }
            }

        setOnAction {
            value?.let(onSelect)
        }
    }
}
