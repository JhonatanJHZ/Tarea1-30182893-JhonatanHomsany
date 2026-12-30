package modules.zoom.views

import javafx.animation.PauseTransition
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.layout.VBox
import javafx.util.Duration
import modules.zoom.enums.ZoomMode
import modules.zoom.services.ZoomService
import shared.components.UISelector
import shared.components.UISlider
import shared.utils.IconUtils

class ZoomView : VBox(8.0) {
    private val zoomService = ZoomService()
    private var selectedMode = ZoomMode.NEAREST_NEIGHBOUR
    private var pendingPercent = 100
    private var isZoomActive = false

    private val debounce =
        PauseTransition(Duration.millis(40.0)).apply {
            setOnFinished {
                if (isZoomActive) {
                    zoomService.applyZoom(pendingPercent / 100.0, selectedMode)
                }
            }
        }

    private val zoomSlider =
        UISlider(
            title = "Zoom (%)",
            min = 10,
            max = 500,
            initial = 100,
            defaultValue = 100,
            step = 10,
            onChange = { percent ->
                pendingPercent = percent
                debounce.playFromStart()
            },
        )

    private val modeSelector =
        UISelector(
            prompt = "Interpolación de zoom",
            options = ZoomMode.entries,
            labelProvider = { mode ->
                when (mode) {
                    ZoomMode.NEAREST_NEIGHBOUR -> "Vecino más próximo"
                    ZoomMode.BILINEAR_INTERPOLATION -> "Interpolación bilineal"
                    ZoomMode.BICUBIC_INTERPOLATION -> "Interpolación bicúbica"
                    ZoomMode.UNIFORM_SUPERSAMPLING -> "Supermuestreo uniforme en rejilla"
                }
            },
            onSelect = { mode ->
                selectedMode = mode
                if (isZoomActive) {
                    zoomService.applyZoom(pendingPercent / 100.0, selectedMode)
                }
            },
        )

    private val controlsContainer =
        VBox(8.0, zoomSlider, modeSelector).apply {
            isVisible = false
            isManaged = false
        }

    private val toggleButton =
        Button("Zoom", IconUtils.loadIcon("zoom.png", size = 18.0)).apply {
            maxWidth = Double.MAX_VALUE
            prefHeight = 36.0
            alignment = Pos.CENTER
            cursor = Cursor.HAND
            isFocusTraversable = false
            style = toggleButtonStyle(active = false, hovered = false)

            setOnAction {
                isZoomActive = !isZoomActive
                controlsContainer.isVisible = isZoomActive
                controlsContainer.isManaged = isZoomActive
                style = toggleButtonStyle(active = isZoomActive, hovered = false)

                if (isZoomActive) {
                    zoomService.applyZoom(pendingPercent / 100.0, selectedMode)
                } else {
                    debounce.stop()
                    zoomService.disableZoom()
                }
            }

            setOnMouseEntered {
                style = toggleButtonStyle(active = isZoomActive, hovered = true)
            }
            setOnMouseExited {
                style = toggleButtonStyle(active = isZoomActive, hovered = false)
            }
        }

    init {
        children.addAll(toggleButton, controlsContainer)
    }

    fun reset() {
        debounce.stop()
        pendingPercent = 100
        zoomSlider.reset()
        zoomService.disableZoom()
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
