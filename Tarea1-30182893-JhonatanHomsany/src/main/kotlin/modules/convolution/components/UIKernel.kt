package modules.convolution.components

import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.*
import modules.convolution.enums.KernelPreset
import modules.convolution.services.ConvolutionService
import modules.convolution.services.PresetKernelService
import shared.components.UIInput
import shared.components.UISelector
import shared.utils.IconUtils
import kotlin.math.round

class UIKernel : VBox(12.0) {
    val convolutionService = ConvolutionService()
    val presetKernelService = PresetKernelService()
    var rows = 3
    var columns = 3
    var gridpane = GridPane()
    var kernelValues: MutableList<MutableList<Double>> =
        MutableList(rows) { MutableList(columns) { 0.0 } }

    private var selectedPreset = KernelPreset.CUSTOM
    private var sharpenFactor = 1.0
    private val sharpenFactorInput =
        UIInput(
            title = "Factor de perfilado (a)",
            initialValue = "1",
            allowedPattern = Regex("\\d*(\\.\\d*)?"),
        ).apply {
            isVisible = false
            isManaged = false
        }
    private val rowsInput = UIInput("Filas", rows.toString(), allowedPattern = Regex("[1-7]?"))
    private val columnsInput = UIInput("Columnas", columns.toString(), allowedPattern = Regex("[1-7]?"))
    private val rowControls = mutableListOf<HBox>()
    private val colControls = mutableListOf<HBox>()
    private var isUpdatingInputs = false

    init {
        val kernelTitle =
            Label("Personalización del kernel").apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px; -fx-font-weight: bold;"
            }

        val presetSelector =
            UISelector(
                prompt = "Tipo de kernel",
                options = KernelPreset.entries,
                labelProvider = { preset ->
                    when (preset) {
                        KernelPreset.GAUSSIAN -> "Gaussiano"
                        KernelPreset.IDENTITY -> "Identidad"
                        KernelPreset.SHARPEN -> "Perfilado"
                        KernelPreset.CUSTOM -> "Personalizado"
                        KernelPreset.PREWITT_X -> "Prewitt en X"
                        KernelPreset.PREWITT_Y -> "Prewitt en Y"
                        KernelPreset.AVERAGE -> "Promedio"
                        KernelPreset.ROBERTS_MAIN -> "Roberts"
                        KernelPreset.ROBERTS_INVERTED -> "Roberts invertido"
                        KernelPreset.SOBEL_X -> "Sobel en X"
                        KernelPreset.SOBEL_Y -> "Sobel en Y"
                    }
                },
                onSelect = { preset ->
                    selectedPreset = preset
                    val isSharpen = preset == KernelPreset.SHARPEN
                    sharpenFactorInput.isVisible = isSharpen
                    sharpenFactorInput.isManaged = isSharpen
                    refreshKernel()
                },
            )

        sharpenFactorInput.textField.textProperty().addListener { _, _, newText ->
            val parsed = newText.toDoubleOrNull() ?: return@addListener
            sharpenFactor = parsed
            if (selectedPreset == KernelPreset.SHARPEN) {
                refreshKernel()
            }
        }

        val kernelSizeContainer = HBox(8.0)

        fun updateFromInputs() {
            if (isUpdatingInputs) return
            val newRows = rowsInput.text.toIntOrNull()?.coerceIn(1, 7) ?: return
            val newColumns = columnsInput.text.toIntOrNull()?.coerceIn(1, 7) ?: return
            if (newRows * newColumns < 2) return
            if (newRows == rows && newColumns == columns) return
            resizeKernel(newRows, newColumns)
        }

        rowsInput.textField.textProperty().addListener { _, _, _ -> updateFromInputs() }
        columnsInput.textField.textProperty().addListener { _, _, _ -> updateFromInputs() }

        val kernelCellsTitle =
            Label("Celdas del kernel").apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px; -fx-font-weight: bold;"
            }

        kernelSizeContainer.children.addAll(rowsInput, columnsInput)

        drawKernel()

        val applyConvolutionButton =
            Button("Aplicar convolución").apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 36.0
                graphicTextGap = 8.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = actionButtonStyle(hovered = false)

                setOnAction {
                    convolutionService.applyConvolution(kernelValues)
                }

                setOnMouseEntered {
                    style = actionButtonStyle(hovered = true)
                }

                setOnMouseExited {
                    style = actionButtonStyle(hovered = false)
                }
            }

        val removeConvolutionButton =
            Button("Remover convolución").apply {
                maxWidth = Double.MAX_VALUE
                prefHeight = 36.0
                graphicTextGap = 8.0
                alignment = Pos.CENTER
                cursor = Cursor.HAND
                isFocusTraversable = false
                style = actionButtonStyle(hovered = false)

                setOnAction {
                    convolutionService.disableConvolution()
                }

                setOnMouseEntered {
                    style = actionButtonStyle(hovered = true)
                }

                setOnMouseExited {
                    style = actionButtonStyle(hovered = false)
                }
            }

        children.addAll(
            kernelTitle,
            presetSelector,
            sharpenFactorInput,
            kernelSizeContainer,
            kernelCellsTitle,
            gridpane,
            applyConvolutionButton,
            removeConvolutionButton,
        )
    }

    private fun drawKernel() {
        gridpane.children.clear()
        gridpane.columnConstraints.clear()
        gridpane.rowConstraints.clear()

        gridpane.maxWidth = Double.MAX_VALUE
        gridpane.hgap = 6.0
        gridpane.vgap = 6.0

        for (j in 0..<columns) {
            gridpane.columnConstraints.add(
                ColumnConstraints().apply {
                    minWidth = 0.0
                    hgrow = Priority.ALWAYS
                    isFillWidth = true
                },
            )
        }

        gridpane.columnConstraints.add(
            ColumnConstraints().apply {
                minWidth = 48.0
                prefWidth = 48.0
                maxWidth = 48.0
                hgrow = Priority.NEVER
            },
        )

        val pivotRow = rows / 2
        val pivotCol = columns / 2

        for (i in 0..<rows) {
            for (j in 0..<columns) {
                val isPivot = i == pivotRow && j == pivotCol
                val initial = (round(kernelValues[i][j] * 100.0) / 100.0).toString().removeSuffix(".0")
                val cell =
                    UIInput(
                        initialValue = initial,
                        width = 0.0,
                        height = 28.0,
                        allowedPattern = Regex("-?\\d*(\\.\\d*)?"),
                        onChange = { value ->
                            kernelValues[i][j] = value.toDoubleOrNull() ?: 0.0
                        },
                    ).apply {
                        maxWidth = Double.MAX_VALUE
                        textField.maxWidth = Double.MAX_VALUE
                    }

                if (isPivot) {
                    val applyPivotStyle = { focused: Boolean ->
                        val borderColor = if (focused) "#FF6B00" else "#FFD700"
                        cell.textField.style =
                            "-fx-background-color: #5C5200; " +
                            "-fx-text-fill: white; " +
                            "-fx-prompt-text-fill: #888888; " +
                            "-fx-border-color: $borderColor; " +
                            "-fx-border-width: 1.5px; " +
                            "-fx-border-radius: 6; " +
                            "-fx-background-radius: 6; " +
                            "-fx-padding: 2 6 2 6; " +
                            "-fx-font-size: 12px;"
                    }
                    applyPivotStyle(false)
                    cell.textField.focusedProperty().addListener { _, _, isFocused ->
                        applyPivotStyle(isFocused)
                    }
                }

                attachHoverListeners(cell, i, j)
                GridPane.setHgrow(cell, Priority.ALWAYS)
                gridpane.add(cell, j, i)
            }
        }

        addRowControls()
        addColumnControls()
    }

    private fun attachHoverListeners(
        cell: UIInput,
        rowIndex: Int,
        colIndex: Int,
    ) {
        cell.setOnMouseEntered {
            showRowControl(rowIndex)
            showColControl(colIndex)
        }
        cell.textField.setOnMouseEntered {
            showRowControl(rowIndex)
            showColControl(colIndex)
        }
    }

    private fun addRowControls() {
        rowControls.clear()

        for (i in 0..<rows) {
            val addBtn =
                createMiniIconButton("add.png") {
                    insertRow(i + 1)
                }.apply {
                    isDisable = rows >= 7
                }

            val removeBtn =
                createMiniIconButton("minus.png") {
                    removeRow(i)
                }.apply {
                    isDisable = (rows - 1) * columns < 2 || rows <= 1
                }

            val box =
                HBox(2.0, addBtn, removeBtn).apply {
                    alignment = Pos.CENTER_LEFT
                    opacity = 0.0
                    setOnMouseEntered { showRowControl(i) }
                }

            rowControls.add(box)
            gridpane.add(box, columns, i)
        }
    }

    private fun addColumnControls() {
        colControls.clear()

        for (j in 0..<columns) {
            val addBtn =
                createMiniIconButton("add.png") {
                    insertColumn(j + 1)
                }.apply {
                    isDisable = columns >= 7
                }

            val removeBtn =
                createMiniIconButton("minus.png") {
                    removeColumn(j)
                }.apply {
                    isDisable = rows * (columns - 1) < 2 || columns <= 1
                }

            val box =
                HBox(2.0, addBtn, removeBtn).apply {
                    alignment = Pos.CENTER
                    opacity = 0.0
                    setOnMouseEntered { showColControl(j) }
                }

            colControls.add(box)
            gridpane.add(box, j, rows)
        }

        gridpane.setOnMouseExited { hideAllControls() }
    }

    private fun showRowControl(index: Int) {
        rowControls.forEachIndexed { i, box ->
            box.opacity = if (i == index) 1.0 else 0.0
        }
    }

    private fun showColControl(index: Int) {
        colControls.forEachIndexed { j, box ->
            box.opacity = if (j == index) 1.0 else 0.0
        }
    }

    private fun hideAllControls() {
        rowControls.forEach { it.opacity = 0.0 }
        colControls.forEach { it.opacity = 0.0 }
    }

    private fun insertRow(index: Int) {
        if (rows >= 7) return
        val safeIndex = index.coerceIn(0, rows)
        kernelValues.add(safeIndex, MutableList(columns) { 0.0 })
        rows++
        syncSizeInputs()
        refreshKernel()
    }

    private fun removeRow(index: Int) {
        if (rows <= 1 || (rows - 1) * columns < 2) return
        kernelValues.removeAt(index)
        rows--
        syncSizeInputs()
        refreshKernel()
    }

    private fun insertColumn(index: Int) {
        if (columns >= 7) return
        val safeIndex = index.coerceIn(0, columns)
        for (row in kernelValues) {
            row.add(safeIndex, 0.0)
        }
        columns++
        syncSizeInputs()
        refreshKernel()
    }

    private fun removeColumn(index: Int) {
        if (columns <= 1 || rows * (columns - 1) < 2) return
        for (row in kernelValues) {
            row.removeAt(index)
        }
        columns--
        syncSizeInputs()
        refreshKernel()
    }

    private fun syncSizeInputs() {
        isUpdatingInputs = true
        rowsInput.text = rows.toString()
        columnsInput.text = columns.toString()
        isUpdatingInputs = false
    }

    private fun resizeKernel(
        newRows: Int,
        newColumns: Int,
    ) {
        kernelValues =
            MutableList(newRows) { r ->
                MutableList(newColumns) { c ->
                    kernelValues.getOrNull(r)?.getOrNull(c) ?: 0.0
                }
            }
        rows = newRows
        columns = newColumns
        refreshKernel()
    }

    private fun refreshKernel() {
        kernelValues =
            when (selectedPreset) {
                KernelPreset.CUSTOM -> kernelValues
                KernelPreset.SHARPEN -> presetKernelService.sharpenKernel(rows, columns, sharpenFactor)
                else -> presetKernelService.getKernel(selectedPreset, rows, columns)
            }
        drawKernel()
    }

    private fun createMiniIconButton(
        iconName: String,
        onAction: () -> Unit,
    ): Button =
        Button().apply {
            graphic = IconUtils.loadIcon(iconName, size = 12.0)
            prefWidth = 22.0
            prefHeight = 22.0
            minWidth = 22.0
            minHeight = 22.0
            cursor = Cursor.HAND
            isFocusTraversable = false
            style =
                "-fx-background-color: #2B2B2B; " +
                "-fx-border-color: #4A4A4A; " +
                "-fx-border-width: 1px; " +
                "-fx-border-radius: 4; " +
                "-fx-background-radius: 4; " +
                "-fx-padding: 0;"
            setOnAction { onAction() }
        }

    private fun actionButtonStyle(hovered: Boolean): String {
        val bg = if (hovered) "#3E5A78" else "#334A63"
        return "-fx-background-color: $bg; " +
            "-fx-text-fill: #FFFFFF; " +
            "-fx-border-color: #6EB1F5; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 6 10 6 10; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold;"
    }
}
