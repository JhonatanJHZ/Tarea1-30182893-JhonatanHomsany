package shared.components

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.Node
import javafx.scene.control.Button
import javafx.scene.control.ContentDisplay
import javafx.scene.control.Tooltip
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.util.Duration

class MenuIcon(
    val iconNode: Node,
    labelText: String,
    private val onClick: () -> Unit,
) : Button() {
    var labelText: String = labelText
        set(value) {
            field = value
            hoverTooltip.text = value
            if (isExpanded) {
                text = value
            }
        }
    constructor(
        image: Image,
        labelText: String,
        iconSize: Double = 22.0,
        onClick: () -> Unit,
    ) : this(
        iconNode =
            ImageView(image).apply {
                fitWidth = iconSize
                fitHeight = iconSize
                isPreserveRatio = true
            },
        labelText = labelText,
        onClick = onClick,
    )

    private val hoverTooltip =
        Tooltip(labelText).apply {
            showDelay = Duration.millis(250.0)
        }

    var isActive: Boolean = false
        set(value) {
            field = value
            updateStyle()
        }

    var isExpanded: Boolean = false
        set(value) {
            field = value
            updateLayout()
        }

    init {
        graphic = iconNode
        prefHeight = 40.0
        maxWidth = Double.MAX_VALUE
        graphicTextGap = 10.0
        cursor = Cursor.HAND
        isFocusTraversable = false

        updateLayout()
        updateStyle()

        setOnMouseEntered { if (!isActive) applyHoverStyle() }
        setOnMouseExited { updateStyle() }
        setOnAction { onClick() }
    }

    private fun updateLayout() {
        if (isExpanded) {
            text = labelText
            contentDisplay = ContentDisplay.LEFT
            alignment = Pos.CENTER_LEFT
            padding = Insets(0.0, 12.0, 0.0, 10.0)
            tooltip = null
        } else {
            text = ""
            contentDisplay = ContentDisplay.GRAPHIC_ONLY
            alignment = Pos.CENTER
            padding = Insets.EMPTY
            tooltip = hoverTooltip
        }
    }

    private fun updateStyle() {
        val base = "-fx-text-fill: white; -fx-background-radius: 6;"
        style =
            if (isActive) {
                "$base -fx-background-color: #4A4848; -fx-border-color: #64B5F6; -fx-border-width: 0 0 0 2;"
            } else {
                "$base -fx-background-color: transparent;"
            }
    }

    private fun applyHoverStyle() {
        style = "-fx-text-fill: white; -fx-background-color: #3C3B3B; -fx-background-radius: 6;"
    }
}
