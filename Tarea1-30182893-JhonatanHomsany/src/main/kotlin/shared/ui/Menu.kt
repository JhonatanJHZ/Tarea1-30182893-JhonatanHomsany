package shared.ui

import javafx.animation.Interpolator
import javafx.animation.KeyFrame
import javafx.animation.KeyValue
import javafx.animation.Timeline
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Node
import javafx.scene.image.Image
import javafx.scene.layout.Background
import javafx.scene.layout.BackgroundFill
import javafx.scene.layout.CornerRadii
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.util.Duration
import shared.components.MenuIcon
import java.io.File

object Menu : VBox(8.0) {
    private const val COLLAPSED_WIDTH = 40.0
    private const val EXPANDED_WIDTH = 180.0

    private var activeIcon: MenuIcon? = null
    private var isExpanded = false
    private var resizeAnimation: Timeline? = null
    private val menuIcons = mutableListOf<MenuIcon>()

    var onPanelChange: ((Node?) -> Unit)? = null

    private val expandIcon: MenuIcon

    init {
        padding = Insets(12.0, 0.0, 12.0, 0.0)
        alignment = Pos.TOP_CENTER
        isFillWidth = true
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = COLLAPSED_WIDTH
        minWidth = USE_PREF_SIZE
        maxWidth = USE_PREF_SIZE

        val expandOrCompressImage = Image(File("assets/icons/fast-forward.png").toURI().toString())
        expandIcon =
            MenuIcon(expandOrCompressImage, "Expandir", iconSize = 18.0) {
                toggleExpanded()
            }
        menuIcons.add(expandIcon)
        children.add(expandIcon)
    }

    fun addAction(
        image: Image,
        tooltipText: String,
        onClick: () -> Unit,
    ) {
        val icon = MenuIcon(image, tooltipText, onClick = onClick)
        icon.isExpanded = isExpanded
        menuIcons.add(icon)
        children.add(icon)
    }

    fun addPanelOption(
        image: Image,
        tooltipText: String,
        panel: Node,
    ) {
        lateinit var menuIcon: MenuIcon
        menuIcon =
            MenuIcon(image, tooltipText) {
                togglePanel(menuIcon, panel)
            }
        menuIcon.isExpanded = isExpanded
        menuIcons.add(menuIcon)
        children.add(menuIcon)
    }

    fun closePanel() {
        activeIcon?.isActive = false
        activeIcon = null
        onPanelChange?.invoke(null)
    }

    private fun toggleExpanded() {
        isExpanded = !isExpanded
        expandIcon.labelText = if (isExpanded) "Comprimir" else "Expandir"
        resizeAnimation?.stop()

        val targetWidth = if (isExpanded) EXPANDED_WIDTH else COLLAPSED_WIDTH
        val targetRotation = if (isExpanded) 180.0 else 0.0

        if (!isExpanded) {
            menuIcons.forEach { it.isExpanded = false }
        }

        resizeAnimation =
            Timeline(
                KeyFrame(
                    Duration.millis(200.0),
                    KeyValue(prefWidthProperty(), targetWidth, Interpolator.EASE_BOTH),
                    KeyValue(expandIcon.iconNode.rotateProperty(), targetRotation, Interpolator.EASE_BOTH),
                ),
            ).apply {
                setOnFinished {
                    if (isExpanded) {
                        menuIcons.forEach { it.isExpanded = true }
                    }
                }
                play()
            }
    }

    private fun togglePanel(
        icon: MenuIcon,
        panel: Node,
    ) {
        if (activeIcon == icon) {
            closePanel()
        } else {
            activeIcon?.isActive = false
            icon.isActive = true
            activeIcon = icon
            onPanelChange?.invoke(panel)
        }
    }
}
