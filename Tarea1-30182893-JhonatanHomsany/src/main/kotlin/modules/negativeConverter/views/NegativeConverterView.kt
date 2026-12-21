package modules.negativeConverter.views

import javafx.scene.control.CheckBox
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import modules.negativeConverter.services.NegativeConverterService
import shared.ui.Toolbar

class NegativeConverterView : VBox(8.0) {
    val negativeConverterService = NegativeConverterService()

    init {
        addNegativeOption()
        Toolbar.addModule(this)
    }

    private fun addNegativeOption() {
        val checkBox =
            CheckBox("Convertir a negativo").apply {
                textFill = Color.WHITE
                setOnAction {
                    negativeConverterService.convertImageToNegative()
                }
            }

        children.add(checkBox)
    }
}
