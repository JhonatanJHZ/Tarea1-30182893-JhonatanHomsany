package modules.convolution.views

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.Background
import javafx.scene.layout.BackgroundFill
import javafx.scene.layout.CornerRadii
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import modules.convolution.components.UIKernel
import modules.convolution.services.GradientService
import modules.convolution.services.MedianFilterService
import shared.utils.IconUtils

class ConvolutionView : VBox(8.0) {
    val kernel = UIKernel()
    private val medianFilterService = MedianFilterService()
    private val gradientService = GradientService()
    private var isMedianActive = false
    private var isGradientActive = false

    init {
        padding = Insets(8.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 180.0

        val quickConvolutionTitle =
            Label("Convoluciones rápidas \n (con el tamaño del kernel definido abajo)").apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px; -fx-font-weight: bold;"
            }

        val medianButton =
            Button("Filtro de la mediana", IconUtils.loadIcon("median.png", size = 18.0)).apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 36.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = toggleButtonStyle(active = false, hovered = false)

                setOnAction {
                    isMedianActive = !isMedianActive
                    style = toggleButtonStyle(active = isMedianActive, hovered = false)

                    if (isMedianActive) {
                        medianFilterService.applyMedianFilter(kernel.rows, kernel.columns)
                    } else {
                        medianFilterService.disableMedian()
                    }
                }

                setOnMouseEntered {
                    style = toggleButtonStyle(active = isMedianActive, hovered = true)
                }

                setOnMouseExited {
                    style = toggleButtonStyle(active = isMedianActive, hovered = false)
                }
            }

        val gradientButton =
            Button("Calcular gradiente", IconUtils.loadIcon("gradient.png", size = 18.0)).apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 36.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = toggleButtonStyle(active = false, hovered = false)

                setOnAction {
                    isGradientActive = !isGradientActive
                    style = toggleButtonStyle(active = isGradientActive, hovered = false)

                    if (isGradientActive) {
                        gradientService.applyGradient(kernel.rows, kernel.columns)
                    } else {
                        gradientService.disableGradient()
                    }
                }

                setOnMouseEntered {
                    style = toggleButtonStyle(active = isGradientActive, hovered = true)
                }

                setOnMouseExited {
                    style = toggleButtonStyle(active = isGradientActive, hovered = false)
                }
            }

        children.addAll(quickConvolutionTitle, medianButton, gradientButton, kernel)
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
