package shared.ui

import javafx.geometry.Insets
import javafx.scene.Node
import javafx.scene.layout.Background
import javafx.scene.layout.BackgroundFill
import javafx.scene.layout.CornerRadii
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import shared.components.ToolOption

object Toolbar : VBox(8.0) {
    init {
        padding = Insets(8.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 180.0
    }

    fun addModule(view: Node) {
        children.add(view)
    }

    fun addOption(
        text: String,
        onClick: () -> Unit,
    ) {
        children.add(ToolOption(text, onClick))
    }
}
