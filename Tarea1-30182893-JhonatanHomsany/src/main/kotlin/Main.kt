import javafx.application.Application
import javafx.scene.Scene
import javafx.scene.control.Alert
import javafx.scene.control.Button
import javafx.scene.layout.StackPane
import javafx.stage.Stage

class Tarea1 : Application() {
    override fun start(ventana: Stage) {
        println("Hola desde Kotlin")
        val boton = Button("Saludar")
        boton.setOnAction {
            Alert(Alert.AlertType.INFORMATION, "¡Hola!").showAndWait()
        }

        ventana.title = "Tarea1-30182893-JhonatanHomsany"
        ventana.scene = Scene(StackPane(boton), 300.0, 150.0)
        ventana.show()
    }
}

fun main() {
    Application.launch(Tarea1::class.java)
}
