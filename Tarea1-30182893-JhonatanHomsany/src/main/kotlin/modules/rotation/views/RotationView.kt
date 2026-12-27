package modules.rotation.views

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.layout.*
import javafx.scene.paint.Color
import modules.rotation.enums.RotationType
import modules.rotation.services.RotationService
import shared.components.UISelector
import shared.utils.IconUtils

class RotationView : VBox(8.0) {
    val rotationService = RotationService()

    private var isRotationActive = false
    private var selectedMode: RotationType? = null

    init {
        padding = Insets(8.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 180.0

        addRotationOptions()
    }

    private fun addRotationOptions() {
        val degreesRow = HBox(8.0)

        listOf(90, 180, 270).forEach { degree ->
            val button =
                Button("$degree°").apply {
                    maxWidth = Double.MAX_VALUE
                    HBox.setHgrow(this, Priority.ALWAYS)
                    prefHeight = 32.0
                    alignment = Pos.CENTER
                    cursor = Cursor.HAND
                    isFocusTraversable = false
                    style = buttonStyle(hovered = false)

                    setOnAction {
                        val mode = selectedMode ?: return@setOnAction
                        rotationService.applyRotation(degree, mode)
                    }

                    setOnMouseEntered { style = buttonStyle(hovered = true) }
                    setOnMouseExited { style = buttonStyle(hovered = false) }
                }

            degreesRow.children.add(button)
        }

        val degreesBox =
            VBox(8.0, degreesRow).apply {
                isVisible = false
                isManaged = false
            }

        val applyMirrorButton =
            Button("Aplicar espejo").apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 32.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = buttonStyle(hovered = false)

                setOnAction {
                    val mode = selectedMode ?: return@setOnAction
                    rotationService.applyRotation(0, mode)
                }

                setOnMouseEntered { style = buttonStyle(hovered = true) }
                setOnMouseExited { style = buttonStyle(hovered = false) }
            }

        val mirrorBox =
            VBox(8.0, applyMirrorButton).apply {
                isVisible = false
                isManaged = false
            }

        val resetButton =
            Button("Restablecer rotación").apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 32.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = buttonStyle(hovered = false)

                setOnAction {
                    rotationService.reset()
                }

                setOnMouseEntered { style = buttonStyle(hovered = true) }
                setOnMouseExited { style = buttonStyle(hovered = false) }
            }

        val selector =
            UISelector(
                prompt = "Rotación de la imagen",
                options = RotationType.entries,
                labelProvider = { mode ->
                    when (mode) {
                        RotationType.CLOCKWISE -> "Sentido horario"
                        RotationType.COUNTERCLOCKWISE -> "Sentido antihorario"
                        RotationType.HORIZONTAL_MIRROR -> "Espejo horizontal"
                        RotationType.VERTICAL_MIRROR -> "Espejo vertical"
                    }
                },
                onSelect = { mode ->
                    selectedMode = mode
                    val isRotation = mode == RotationType.CLOCKWISE || mode == RotationType.COUNTERCLOCKWISE
                    val isMirror = mode == RotationType.HORIZONTAL_MIRROR || mode == RotationType.VERTICAL_MIRROR

                    degreesBox.isVisible = isRotation
                    degreesBox.isManaged = isRotation

                    mirrorBox.isVisible = isMirror
                    mirrorBox.isManaged = isMirror
                },
            )

        val controlsContainer =
            VBox(8.0, selector, degreesBox, mirrorBox, resetButton).apply {
                isVisible = false
                isManaged = false
            }

        val toggleButton =
            Button("Rotaciones y espejo", IconUtils.loadIcon("mirrorAndRotate.png", size = 18.0)).apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 36.0
                graphicTextGap = 8.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = toggleButtonStyle(active = false, hovered = false)

                setOnAction {
                    isRotationActive = !isRotationActive
                    controlsContainer.isVisible = isRotationActive
                    controlsContainer.isManaged = isRotationActive
                    style = toggleButtonStyle(active = isRotationActive, hovered = false)

                    if (!isRotationActive) {
                        rotationService.reset()
                    }
                }

                setOnMouseEntered {
                    style = toggleButtonStyle(active = isRotationActive, hovered = true)
                }
                setOnMouseExited {
                    style = toggleButtonStyle(active = isRotationActive, hovered = false)
                }
            }

        children.addAll(toggleButton, controlsContainer)
    }

    private fun buttonStyle(hovered: Boolean): String {
        val bg = if (hovered) "#3A3939" else "#2B2B2B"
        return "-fx-background-color: $bg; " +
            "-fx-text-fill: #E8E8E8; " +
            "-fx-border-color: #4A4A4A; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 6 10 6 10; " +
            "-fx-font-size: 12px;"
    }

    private fun toggleButtonStyle(
        active: Boolean,
        hovered: Boolean,
    ): String {
        val bg =
            when {
                active -> "#334A63"
                hovered -> "#3A3939"
                else -> "#2B2B2B"
            }
        val border = if (active) "#6EB1F5" else "#4A4A4A"
        return "-fx-background-color: $bg; " +
            "-fx-text-fill: #E8E8E8; " +
            "-fx-border-color: $border; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 6 10 6 10; " +
            "-fx-font-size: 12px;"
    }
}
