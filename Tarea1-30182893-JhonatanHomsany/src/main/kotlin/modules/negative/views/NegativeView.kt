package modules.negative.views

import javafx.scene.control.CheckBox
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import modules.negative.services.NegativeService

class NegativeView : VBox(8.0) {
    val negativeConverterService = NegativeService()

    init {
        addNegativeOption()
        // Menu.addModule(this)
    }

    private fun addNegativeOption() {
        val checkBox =
            CheckBox("Convertir a negativo").apply {
                textFill = Color.WHITE
                setOnAction {
                    negativeConverterService.setNegativeEnabled(isSelected)
                }
            }

        children.add(checkBox)
    }
}
