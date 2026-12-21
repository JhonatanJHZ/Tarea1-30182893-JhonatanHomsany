
import core.services.ImageDrawer
import core.services.ImageLoader
import javafx.application.Application
import javafx.geometry.Insets
import javafx.scene.Scene
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.stage.Stage
import modules.grayScale.views.GrayScaleView
import modules.negativeConverter.views.NegativeConverterView
import shared.ui.InformationPanel
import shared.ui.Toolbar

class Tarea1 : Application() {
    val borderpane = BorderPane()

    override fun start(window: Stage) {
        borderpane.background = Background(BackgroundFill(Color.web("#222121"), CornerRadii.EMPTY, Insets.EMPTY))

        val centerPane =
            StackPane(ImageDrawer.getCanvas()).apply {
                style = "-fx-background-color: #222121;"
            }

        Toolbar.addOption("Cargar imagen") {
            ImageLoader.loadImage(window)
        }

        GrayScaleView()
        NegativeConverterView()

        borderpane.left = Toolbar
        borderpane.center = centerPane
        borderpane.right = InformationPanel()

        window.title = "Tarea1-30182893-JhonatanHomsany"
        window.scene = Scene(StackPane(borderpane), 720.0, 480.0)
        window.isMaximized = true
        window.show()
    }
}

fun main() {
    Application.launch(Tarea1::class.java)
}
