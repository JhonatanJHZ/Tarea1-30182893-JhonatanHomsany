
import core.services.ImageDrawer
import core.services.ImageLoader
import core.services.ImageSaver
import javafx.animation.Interpolator
import javafx.animation.KeyFrame
import javafx.animation.KeyValue
import javafx.animation.Timeline
import javafx.application.Application
import javafx.geometry.Insets
import javafx.scene.Node
import javafx.scene.Scene
import javafx.scene.control.ScrollPane
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.shape.Rectangle
import javafx.stage.Stage
import javafx.util.Duration
import shared.ui.FiltersPannel
import shared.ui.InformationBar
import shared.ui.InformationPanel
import shared.ui.Menu
import shared.utils.IconUtils

class Tarea1 : Application() {
    val borderpane = BorderPane()

    override fun start(window: Stage) {
        borderpane.background = Background(BackgroundFill(Color.web("#222121"), CornerRadii.EMPTY, Insets.EMPTY))

        val centerPane =
            StackPane(ImageDrawer.getCanvas()).apply {
                minWidth = 0.0
                minHeight = 0.0
                style = "-fx-background-color: #222121;"

                val clipRect = Rectangle()
                clipRect.widthProperty().bind(widthProperty())
                clipRect.heightProperty().bind(heightProperty())
                clip = clipRect
            }

        val rightScrollPane =
            ScrollPane().apply {
                isFitToWidth = true
                hbarPolicy = ScrollPane.ScrollBarPolicy.NEVER
                vbarPolicy = ScrollPane.ScrollBarPolicy.AS_NEEDED
                minHeight = 0.0
                style = "-fx-background: #302f2f; -fx-background-color: #302f2f; -fx-border-color: transparent;"
            }

        val rightPanelContainer =
            StackPane(rightScrollPane).apply {
                prefWidth = 0.0
                minWidth = 0.0
                maxWidth = Region.USE_PREF_SIZE
                minHeight = 0.0
                opacity = 0.0
                isManaged = false
                isVisible = false
                style = "-fx-background-color: #302f2f;"

                val clipRect = Rectangle()
                clipRect.widthProperty().bind(widthProperty())
                clipRect.heightProperty().bind(heightProperty())
                clip = clipRect
            }

        var panelAnimation: Timeline? = null

        Menu.onPanelChange = { panel: Node? ->
            panelAnimation?.stop()

            if (panel == null) {
                panelAnimation =
                    Timeline(
                        KeyFrame(
                            Duration.millis(200.0),
                            KeyValue(rightPanelContainer.prefWidthProperty(), 0.0, Interpolator.EASE_BOTH),
                            KeyValue(rightPanelContainer.opacityProperty(), 0.0, Interpolator.EASE_BOTH),
                        ),
                    ).apply {
                        setOnFinished {
                            rightScrollPane.content = null
                            rightPanelContainer.isVisible = false
                            rightPanelContainer.isManaged = false
                        }
                        play()
                    }
            } else {
                val targetWidth = (panel as? Region)?.prefWidth?.takeIf { it > 0 } ?: 360.0
                rightScrollPane.content = panel
                rightScrollPane.vvalue = 0.0
                rightPanelContainer.isVisible = true
                rightPanelContainer.isManaged = true

                panelAnimation =
                    Timeline(
                        KeyFrame(
                            Duration.millis(200.0),
                            KeyValue(rightPanelContainer.prefWidthProperty(), targetWidth, Interpolator.EASE_BOTH),
                            KeyValue(rightPanelContainer.opacityProperty(), 1.0, Interpolator.EASE_BOTH),
                        ),
                    ).apply { play() }
            }
        }

        Menu.addAction(
            image = IconUtils.loadImage("upload-image.png"),
            tooltipText = "Cargar imagen",
        ) {
            ImageLoader.loadImage(window)
        }

        Menu.addAction(
            image = IconUtils.loadImage("download-image.png"),
            tooltipText = "Guardar imagen",
        ) {
            ImageSaver.saveImage(window)
        }

        Menu.addPanelOption(
            image = IconUtils.loadImage("equalizer.png"),
            tooltipText = "Ajustes de imagen",
            panel = InformationPanel,
        )

        Menu.addPanelOption(
            image = IconUtils.loadImage("filter.png"),
            tooltipText = "Filtros y convoluciones",
            panel = FiltersPannel,
        )

        val contentContainer =
            BorderPane().apply {
                center = centerPane
                bottom = InformationBar
            }

        borderpane.left = Menu
        borderpane.center = contentContainer
        borderpane.right = rightPanelContainer

        InformationBar.viewOrder = -1.0
        Menu.viewOrder = -1.0
        rightPanelContainer.viewOrder = -1.0

        window.title = "Tarea1-30182893-JhonatanHomsany"
        window.scene = Scene(borderpane, 720.0, 480.0)
        window.isMaximized = true
        window.show()
    }
}

fun main() {
    Application.launch(Tarea1::class.java)
}
