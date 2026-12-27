package shared.ui

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.Separator
import javafx.scene.control.Tooltip
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.shape.SVGPath
import modules.convolution.views.ConvolutionView

object FiltersPannel : VBox(12.0) {
    val filtersView = ConvolutionView()

    init {
        padding = Insets(12.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 360.0

        val title =
            Label("Filtros y convoluciones").apply {
                style = "-fx-text-fill: #F0F0F0; -fx-font-size: 16px; -fx-font-weight: bold;"
            }

        val spacer = Region().apply { HBox.setHgrow(this, Priority.ALWAYS) }

        val closeIcon =
            SVGPath().apply {
                content = "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"
                fill = Color.web("#CCCCCC")
                scaleX = 0.65
                scaleY = 0.65
            }

        val closeButton =
            Button().apply {
                graphic = closeIcon
                prefWidth = 28.0
                prefHeight = 28.0
                minWidth = 28.0
                minHeight = 28.0
                cursor = Cursor.HAND
                isFocusTraversable = false
                tooltip = Tooltip("Cerrar")
                style = closeButtonStyle(hovered = false)
                setOnMouseEntered { style = closeButtonStyle(hovered = true) }
                setOnMouseExited { style = closeButtonStyle(hovered = false) }
                setOnAction { Menu.closePanel() }
            }

        val header =
            HBox(8.0, title, spacer, closeButton).apply {
                alignment = Pos.CENTER_LEFT
            }

        children.addAll(
            header,
            createDivider(),
            filtersView,
        )
    }

    private fun createDivider(): Separator =
        Separator().apply {
            style = "-fx-opacity: 0.25;"
        }

    private fun closeButtonStyle(hovered: Boolean): String {
        val bg = if (hovered) "#4A4848" else "transparent"
        return "-fx-background-color: $bg; -fx-background-radius: 6; -fx-padding: 0;"
    }
}
