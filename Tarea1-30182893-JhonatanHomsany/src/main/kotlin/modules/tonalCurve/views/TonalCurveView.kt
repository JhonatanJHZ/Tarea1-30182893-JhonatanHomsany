package modules.tonalCurve.views

import core.services.ImageDrawer
import javafx.application.Platform
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.Region
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.shape.SVGPath
import modules.tonalCurve.services.TonalCurveService
import shared.components.UICurve
import shared.enums.ColorChannel

class TonalCurveView : VBox(10.0) {
    private enum class CurveTab(
        val label: String,
    ) {
        RGB("RGB"),
        RED("Rojo"),
        GREEN("Verde"),
        BLUE("Azul"),
    }

    private val tonalCurveService = TonalCurveService()
    private var selectedTab = CurveTab.RED
    private var isCollapsed = false

    private val curve =
        UICurve(
            title = "",
            lineColor = channelColor(ColorChannel.RED),
            plotWidth = 266.0,
            plotHeight = 180.0,
        )

    private val tabButtons = LinkedHashMap<CurveTab, Button>()

    init {
        maxWidth = Double.MAX_VALUE
        minWidth = 0.0

        val title =
            Label("Color y Curvas").apply {
                style = "-fx-text-fill: #E0E0E0; -fx-font-size: 13px; -fx-font-weight: bold;"
            }

        val spacer = Region().apply { HBox.setHgrow(this, Priority.ALWAYS) }

        val chevron =
            SVGPath().apply {
                content = "M7.41 15.41L12 10.83l4.59 4.58L18 14l-6-6-6 6z"
                fill = Color.web("#CCCCCC")
                scaleX = 0.75
                scaleY = 0.75
            }

        val header =
            HBox(8.0, title, spacer, chevron).apply {
                alignment = Pos.CENTER_LEFT
                cursor = Cursor.HAND
            }

        val tabsBar =
            HBox(2.0).apply {
                padding = Insets(2.0)
                alignment = Pos.CENTER
                style = "-fx-background-color: #252525; -fx-background-radius: 7;"
            }

        CurveTab.entries.forEach { tab ->
            val btn =
                Button(tab.label).apply {
                    maxWidth = Double.MAX_VALUE
                    HBox.setHgrow(this, Priority.ALWAYS)
                    prefHeight = 28.0
                    cursor = Cursor.HAND
                    isFocusTraversable = false
                    setOnAction {
                        selectedTab = tab
                        updateTabStyles()
                        updateCurve()
                    }
                    setOnMouseEntered {
                        if (selectedTab != tab) {
                            style = inactiveTabStyle(hovered = true)
                        }
                    }
                    setOnMouseExited {
                        if (selectedTab != tab) {
                            style = inactiveTabStyle(hovered = false)
                        }
                    }
                }
            tabButtons[tab] = btn
            tabsBar.children.add(btn)
        }

        val curveContainer =
            HBox(curve).apply {
                alignment = Pos.CENTER
            }

        val contentBox = VBox(10.0, tabsBar, curveContainer)

        header.setOnMouseClicked {
            isCollapsed = !isCollapsed
            contentBox.isVisible = !isCollapsed
            contentBox.isManaged = !isCollapsed
            chevron.rotate = if (isCollapsed) 180.0 else 0.0
        }

        children.addAll(header, contentBox)

        updateTabStyles()
        updateCurve()

        ImageDrawer.addOnImageChangedListener {
            if (Platform.isFxApplicationThread()) {
                updateCurve()
            } else {
                Platform.runLater { updateCurve() }
            }
        }
    }

    private fun updateTabStyles() {
        tabButtons.forEach { (tab, button) ->
            button.style =
                if (tab == selectedTab) {
                    activeTabStyle(tab)
                } else {
                    inactiveTabStyle(hovered = false)
                }
        }
    }

    private fun updateCurve() {
        when (selectedTab) {
            CurveTab.RGB -> {
                val curves =
                    listOf(
                        channelColor(ColorChannel.RED) to tonalCurveService.getTonalCurve(ColorChannel.RED),
                        channelColor(ColorChannel.GREEN) to tonalCurveService.getTonalCurve(ColorChannel.GREEN),
                        channelColor(ColorChannel.BLUE) to tonalCurveService.getTonalCurve(ColorChannel.BLUE),
                    )
                curve.setCurves(curves)
            }

            CurveTab.RED -> {
                val points = tonalCurveService.getTonalCurve(ColorChannel.RED)
                curve.setCurves(listOf(channelColor(ColorChannel.RED) to points))
            }

            CurveTab.GREEN -> {
                val points = tonalCurveService.getTonalCurve(ColorChannel.GREEN)
                curve.setCurves(listOf(channelColor(ColorChannel.GREEN) to points))
            }

            CurveTab.BLUE -> {
                val points = tonalCurveService.getTonalCurve(ColorChannel.BLUE)
                curve.setCurves(listOf(channelColor(ColorChannel.BLUE) to points))
            }
        }
    }

    private fun activeTabStyle(tab: CurveTab): String {
        val (bg, border) =
            when (tab) {
                CurveTab.RGB -> "#3A3A3A" to "#9E9E9E"
                CurveTab.RED -> "#4D2C2B" to "#CC5C56"
                CurveTab.GREEN -> "#28402E" to "#5BB86D"
                CurveTab.BLUE -> "#25384C" to "#5599E6"
            }
        return "-fx-background-color: $bg; " +
            "-fx-text-fill: white; " +
            "-fx-border-color: $border; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-font-size: 12px; " +
            "-fx-padding: 3 8 3 8;"
    }

    private fun inactiveTabStyle(hovered: Boolean): String {
        val bg = if (hovered) "#333333" else "transparent"
        return "-fx-background-color: $bg; " +
            "-fx-text-fill: #CFCFCF; " +
            "-fx-border-color: transparent; " +
            "-fx-border-width: 1px; " +
            "-fx-background-radius: 6; " +
            "-fx-font-size: 12px; " +
            "-fx-padding: 3 8 3 8;"
    }

    private fun channelColor(channel: ColorChannel): Color =
        when (channel) {
            ColorChannel.RED -> Color.web("#E05A5A")
            ColorChannel.GREEN -> Color.web("#5EC971")
            ColorChannel.BLUE -> Color.web("#5599FF")
        }
}
