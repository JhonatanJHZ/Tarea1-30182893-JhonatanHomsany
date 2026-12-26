package modules.threshold.views

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.*
import javafx.scene.paint.Color
import modules.threshold.enums.ThresholdType
import modules.threshold.services.ThresholdService
import shared.components.UISelector
import shared.components.UISlider
import shared.utils.IconUtils

class ThresholdView : VBox(8.0) {
    private data class ThresholdEntry(
        var threshold: Int,
        var mappedValue: Int,
    )

    val thresholdService = ThresholdService()

    private var isThresholdActive = false
    private var currentMode: ThresholdType? = null

    init {
        padding = Insets(8.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 180.0

        addThresholdOptions()
    }

    private fun addThresholdOptions() {
        val thresholds =
            mutableListOf(
                ThresholdEntry(threshold = 85, mappedValue = 0),
                ThresholdEntry(threshold = 170, mappedValue = 128),
            )

        val entriesContainer = VBox(8.0)

        fun applyMultipleThreshold() {
            if (!isThresholdActive) return
            val pairs =
                thresholds
                    .map { it.threshold to it.mappedValue }
                    .sortedBy { it.first }
                    .toTypedArray()

            thresholdService.applyThreshold(ThresholdType.MULTIPLE, pairs)
        }

        fun applyCurrentMode() {
            when (currentMode) {
                ThresholdType.MULTIPLE -> applyMultipleThreshold()
                ThresholdType.SIMPLE -> thresholdService.applyThreshold(ThresholdType.SIMPLE, emptyArray())
                null -> Unit
            }
        }

        fun renderEntries() {
            entriesContainer.children.clear()

            thresholds.forEachIndexed { index, entry ->
                val title =
                    Label("Umbral ${index + 1}").apply {
                        style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px; -fx-font-weight: bold;"
                    }

                val spacer = Region().apply { HBox.setHgrow(this, Priority.ALWAYS) }

                val removeButton =
                    Button("Quitar").apply {
                        cursor = Cursor.HAND
                        style =
                            "-fx-background-color: #3E2B2B; " +
                            "-fx-text-fill: #FF8A8A; " +
                            "-fx-border-color: #6B3A3A; " +
                            "-fx-border-radius: 6; " +
                            "-fx-background-radius: 6; " +
                            "-fx-font-size: 11px; " +
                            "-fx-padding: 2 8 2 8;"
                        setOnAction {
                            thresholds.removeAt(index)
                            renderEntries()
                            applyMultipleThreshold()
                        }
                    }

                val header =
                    HBox(8.0, title, spacer, removeButton).apply {
                        alignment = Pos.CENTER_LEFT
                    }

                val thresholdSlider =
                    UISlider(
                        title = "Valor del umbral",
                        target = entry::threshold,
                        min = 0,
                        max = 255,
                        onChange = { applyMultipleThreshold() },
                    )

                val mappedSlider =
                    UISlider(
                        title = "Valor de salida (≤ umbral)",
                        target = entry::mappedValue,
                        min = 0,
                        max = 255,
                        onChange = { applyMultipleThreshold() },
                    )

                val row =
                    VBox(6.0, header, thresholdSlider, mappedSlider).apply {
                        padding = Insets(8.0)
                        style =
                            "-fx-background-color: #262626; " +
                            "-fx-border-color: #444444; " +
                            "-fx-border-radius: 6; " +
                            "-fx-background-radius: 6;"
                    }

                entriesContainer.children.add(row)
            }
        }

        val addButton =
            Button("+ Agregar umbral").apply {
                maxWidth = Double.MAX_VALUE
                cursor = Cursor.HAND
                style =
                    "-fx-background-color: #2B2B2B; " +
                    "-fx-text-fill: #6EB1F5; " +
                    "-fx-border-color: #4A4A4A; " +
                    "-fx-border-radius: 6; " +
                    "-fx-background-radius: 6; " +
                    "-fx-font-size: 12px; " +
                    "-fx-padding: 6 10 6 10;"
                setOnAction {
                    thresholds.add(ThresholdEntry(threshold = 127, mappedValue = 127))
                    renderEntries()
                    applyMultipleThreshold()
                }
            }

        val multipleBox =
            VBox(8.0, entriesContainer, addButton).apply {
                isVisible = false
                isManaged = false
            }

        renderEntries()

        val selector =
            UISelector(
                prompt = "Tipo de umbralización",
                options = ThresholdType.entries,
                labelProvider = { mode ->
                    when (mode) {
                        ThresholdType.SIMPLE -> "Binarización"
                        ThresholdType.MULTIPLE -> "Múltiple"
                    }
                },
                onSelect = { selectedMode ->
                    currentMode = selectedMode
                    val isMultiple = selectedMode == ThresholdType.MULTIPLE
                    multipleBox.isVisible = isMultiple
                    multipleBox.isManaged = isMultiple

                    if (isThresholdActive) {
                        applyCurrentMode()
                    }
                },
            )

        val controlsContainer =
            VBox(8.0, selector, multipleBox).apply {
                isVisible = false
                isManaged = false
            }

        val toggleButton =
            Button("Umbralización", IconUtils.loadIcon("threshold.png", size = 18.0)).apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 36.0
                graphicTextGap = 8.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = toggleButtonStyle(active = false, hovered = false)

                setOnAction {
                    isThresholdActive = !isThresholdActive
                    controlsContainer.isVisible = isThresholdActive
                    controlsContainer.isManaged = isThresholdActive
                    style = toggleButtonStyle(active = isThresholdActive, hovered = false)

                    if (isThresholdActive) {
                        applyCurrentMode()
                    } else {
                        thresholdService.disableThreshold()
                    }
                }

                setOnMouseEntered {
                    style = toggleButtonStyle(active = isThresholdActive, hovered = true)
                }
                setOnMouseExited {
                    style = toggleButtonStyle(active = isThresholdActive, hovered = false)
                }
            }

        children.addAll(toggleButton, controlsContainer)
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
