package shared.ui

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.Separator
import javafx.scene.control.Tooltip
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.shape.SVGPath
import modules.brightness.views.BrightnessView
import modules.contrast.views.ContrastView
import modules.grayScale.enums.GrayScaleMode
import modules.grayScale.views.GrayScaleView
import modules.histogram.views.HistogramView
import modules.lineProfile.views.LineProfileView
import modules.negative.services.NegativeService
import modules.rotation.views.RotationView
import modules.threshold.views.ThresholdView
import modules.tonalCurve.views.TonalCurveView
import modules.zoom.views.ZoomView
import java.io.File

object InformationPanel : VBox(12.0) {
    private val grayScaleView =
        GrayScaleView().apply {
            padding = Insets(4.0, 0.0, 0.0, 0.0)
            prefWidth = USE_COMPUTED_SIZE
            isVisible = false
            isManaged = false
        }
    private val negativeService = NegativeService()
    private val tonalCurveView = TonalCurveView()
    private val histogramView = HistogramView()
    private val brightnessView = BrightnessView()
    private val contrastView = ContrastView()
    private val thresholdView = ThresholdView()
    private val zoomView = ZoomView()
    private val rotationView = RotationView()
    private val lineProfileView = LineProfileView()

    private var isGrayScaleOpen = false
    private var isNegativeActive = false

    init {
        padding = Insets(12.0)
        background = Background(BackgroundFill(Color.web("#302f2f"), CornerRadii.EMPTY, Insets.EMPTY))
        prefWidth = 360.0

        val title =
            Label("Ajustes de imagen").apply {
                style = "-fx-text-fill: #F0F0F0; -fx-font-size: 16px; -fx-font-weight: bold;"
            }

        val spacer = Region().apply { HBox.setHgrow(this, Priority.ALWAYS) }

        val closeIcon =
            SVGPath().apply {
                content = "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"
                fill = Color.web("#CCCCCC")
                scaleX = 0.65
                scaleY = 0.65
            }

        val closeButton =
            Button().apply {
                graphic = closeIcon
                prefWidth = 28.0
                prefHeight = 28.0
                minWidth = 28.0
                minHeight = 28.0
                cursor = Cursor.HAND
                isFocusTraversable = false
                tooltip = Tooltip("Cerrar")
                style = closeButtonStyle(hovered = false)
                setOnMouseEntered { style = closeButtonStyle(hovered = true) }
                setOnMouseExited { style = closeButtonStyle(hovered = false) }
                setOnAction { Menu.closePanel() }
            }

        val header =
            HBox(8.0, title, spacer, closeButton).apply {
                alignment = Pos.CENTER_LEFT
            }

        val quickFiltersSection = buildQuickFiltersSection()

        val basicAdjustmentsTitle =
            Label("Ajustes Básicos").apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px; -fx-font-weight: bold;"
            }

        val basicAdjustmentsSection =
            VBox(10.0, basicAdjustmentsTitle, brightnessView, contrastView, zoomView, thresholdView, rotationView, lineProfileView)

        children.addAll(
            header,
            createDivider(),
            quickFiltersSection,
            createDivider(),
            basicAdjustmentsSection,
            createDivider(),
            tonalCurveView,
            histogramView,
        )
    }

    private fun buildQuickFiltersSection(): VBox {
        val sectionTitle =
            Label("Ajustes Rápidos").apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px; -fx-font-weight: bold;"
            }

        val grayScaleIcon = loadIcon("grayscale.png", size = 18.0)
        val invertIcon = loadIcon("invert.png", size = 18.0)

        val grayScaleButton = createFilterButton("Escala de grises", grayScaleIcon)
        val invertButton = createFilterButton("Invertir (Negativo)", invertIcon)

        grayScaleButton.setOnAction {
            isGrayScaleOpen = !isGrayScaleOpen
            grayScaleView.isVisible = isGrayScaleOpen
            grayScaleView.isManaged = isGrayScaleOpen
            grayScaleButton.style = filterButtonStyle(active = isGrayScaleOpen, hovered = false)

            if (!isGrayScaleOpen) {
                grayScaleView.grayScaleService.convertImageToGrayScale(GrayScaleMode.NORMAL)
            }
        }
        grayScaleButton.setOnMouseEntered {
            grayScaleButton.style = filterButtonStyle(active = isGrayScaleOpen, hovered = true)
        }
        grayScaleButton.setOnMouseExited {
            grayScaleButton.style = filterButtonStyle(active = isGrayScaleOpen, hovered = false)
        }

        invertButton.setOnAction {
            isNegativeActive = !isNegativeActive
            negativeService.setNegativeEnabled(isNegativeActive)
            invertButton.style = filterButtonStyle(active = isNegativeActive, hovered = false)
        }
        invertButton.setOnMouseEntered {
            invertButton.style = filterButtonStyle(active = isNegativeActive, hovered = true)
        }
        invertButton.setOnMouseExited {
            invertButton.style = filterButtonStyle(active = isNegativeActive, hovered = false)
        }

        val buttonsRow =
            HBox(8.0, grayScaleButton, invertButton).apply {
                alignment = Pos.CENTER_LEFT
            }

        return VBox(8.0, sectionTitle, buttonsRow, grayScaleView)
    }

    private fun loadIcon(
        fileName: String,
        size: Double = 18.0,
    ): ImageView {
        val image = Image(File("assets/icons/$fileName").toURI().toString())
        return ImageView(image).apply {
            fitWidth = size
            fitHeight = size
            isPreserveRatio = true
        }
    }

    private fun createFilterButton(
        text: String,
        icon: ImageView,
    ): Button =
        Button(text, icon).apply {
            maxWidth = Double.MAX_VALUE
            HBox.setHgrow(this, Priority.ALWAYS)
            prefHeight = 36.0
            graphicTextGap = 8.0
            alignment = Pos.CENTER
            cursor = Cursor.HAND
            isFocusTraversable = false
            style = filterButtonStyle(active = false, hovered = false)
        }

    private fun createDivider(): Separator =
        Separator().apply {
            style = "-fx-opacity: 0.25;"
        }

    private fun filterButtonStyle(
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

    private fun closeButtonStyle(hovered: Boolean): String {
        val bg = if (hovered) "#4A4848" else "transparent"
        return "-fx-background-color: $bg; -fx-background-radius: 6; -fx-padding: 0;"
    }
}
