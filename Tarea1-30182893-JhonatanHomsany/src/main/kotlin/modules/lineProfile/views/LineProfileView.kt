package modules.lineProfile.views

import core.services.ImageDrawer
import javafx.application.Platform
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Cursor
import javafx.scene.canvas.Canvas
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.Region
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.shape.SVGPath
import modules.lineProfile.services.LineProfileService
import shared.components.UISlider
import shared.enums.ColorChannel

class LineProfileView : VBox(10.0) {
    private enum class ProfileChannel(
        val label: String,
        val channel: ColorChannel?,
        val color: Color,
    ) {
        GRAY("Gris", null, Color.web("#E0E0E0")),
        RED("Rojo", ColorChannel.RED, Color.web("#FF6B6B")),
        GREEN("Verde", ColorChannel.GREEN, Color.web("#69DB7C")),
        BLUE("Azul", ColorChannel.BLUE, Color.web("#6EB1F5")),
    }

    private val lineProfileService = LineProfileService()
    private val selectedChannels = mutableSetOf(ProfileChannel.GRAY)
    private val channelButtons = LinkedHashMap<ProfileChannel, Button>()
    private var selectedRow = 0
    private var isCollapsed = false

    private val plotWidth = 266.0
    private val plotHeight = 180.0
    private val canvas = Canvas(plotWidth, plotHeight)

    private val rowSlider =
        UISlider(
            title = "Fila (Y)",
            min = 0,
            max = 0,
            initial = 0,
            defaultValue = 0,
            step = 1,
            onChange = { row ->
                selectedRow = row
                drawProfile()
            },
        )

    init {
        maxWidth = Double.MAX_VALUE
        minWidth = 0.0

        val title =
            Label("Perfil de línea").apply {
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

        val buttonsBar =
            HBox(4.0).apply {
                padding = Insets(2.0)
                alignment = Pos.CENTER
                style = "-fx-background-color: #252525; -fx-background-radius: 7;"
            }

        ProfileChannel.entries.forEach { profileChannel ->
            val btn =
                Button(profileChannel.label).apply {
                    maxWidth = Double.MAX_VALUE
                    HBox.setHgrow(this, Priority.ALWAYS)
                    prefHeight = 28.0
                    cursor = Cursor.HAND
                    isFocusTraversable = false

                    setOnAction {
                        if (selectedChannels.contains(profileChannel)) {
                            selectedChannels.remove(profileChannel)
                        } else {
                            selectedChannels.add(profileChannel)
                        }
                        updateButtonStyles()
                        drawProfile()
                    }

                    setOnMouseEntered {
                        if (!selectedChannels.contains(profileChannel)) {
                            style = channelButtonStyle(profileChannel, active = false, hovered = true)
                        }
                    }

                    setOnMouseExited {
                        if (!selectedChannels.contains(profileChannel)) {
                            style = channelButtonStyle(profileChannel, active = false, hovered = false)
                        }
                    }
                }
            channelButtons[profileChannel] = btn
            buttonsBar.children.add(btn)
        }

        val canvasContainer =
            HBox(canvas).apply {
                alignment = Pos.CENTER
            }

        val contentBox = VBox(10.0, buttonsBar, rowSlider, canvasContainer)

        header.setOnMouseClicked {
            isCollapsed = !isCollapsed
            contentBox.isVisible = !isCollapsed
            contentBox.isManaged = !isCollapsed
            chevron.rotate = if (isCollapsed) 180.0 else 0.0
        }

        children.addAll(header, contentBox)

        updateButtonStyles()

        ImageDrawer.addOnImageChangedListener { image ->
            Platform.runLater {
                if (image != null) {
                    val maxRow = (image.height - 1).coerceAtLeast(0)
                    rowSlider.setMaxValue(maxRow)
                    if (selectedRow > maxRow) {
                        selectedRow = maxRow
                        rowSlider.setValue(maxRow)
                    }
                }
                drawProfile()
            }
        }

        drawProfile()
    }

    private fun drawProfile() {
        val g = canvas.graphicsContext2D
        g.fill = Color.web("#252525")
        g.fillRect(0.0, 0.0, plotWidth, plotHeight)

        g.stroke = Color.web("#3A3939")
        g.lineWidth = 1.0
        for (step in 1..3) {
            val y = plotHeight * step / 4.0
            g.strokeLine(0.0, y, plotWidth, y)
            val x = plotWidth * step / 4.0
            g.strokeLine(x, 0.0, x, plotHeight)
        }

        val image = ImageDrawer.getWorkingImage() ?: return
        val maxX = (image.width - 1).coerceAtLeast(1).toDouble()

        selectedChannels.forEach { profileChannel ->
            val points = lineProfileService.getLineProfile(image, selectedRow, profileChannel.channel)
            if (points.size < 2) return@forEach

            g.stroke = profileChannel.color
            g.lineWidth = 1.5
            g.beginPath()

            points.forEachIndexed { index, (x, value) ->
                val px = (x / maxX) * plotWidth
                val py = plotHeight - (value.coerceIn(0, 255) / 255.0) * plotHeight
                if (index == 0) {
                    g.moveTo(px, py)
                } else {
                    g.lineTo(px, py)
                }
            }

            g.stroke()
        }
    }

    private fun updateButtonStyles() {
        channelButtons.forEach { (profileChannel, button) ->
            val active = selectedChannels.contains(profileChannel)
            button.style = channelButtonStyle(profileChannel, active = active, hovered = false)
        }
    }

    private fun channelButtonStyle(
        profileChannel: ProfileChannel,
        active: Boolean,
        hovered: Boolean,
    ): String {
        val bg =
            when {
                active -> "#334A63"
                hovered -> "#3A3939"
                else -> "transparent"
            }
        val border = if (active) toHex(profileChannel.color) else "transparent"
        val text = if (active) "#FFFFFF" else "#B0B0B0"
        return "-fx-background-color: $bg; " +
            "-fx-text-fill: $text; " +
            "-fx-border-color: $border; " +
            "-fx-border-width: 1px; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-font-size: 11px; " +
            "-fx-padding: 4 6 4 6;"
    }

    private fun toHex(color: Color): String {
        val r = (color.red * 255).toInt()
        val g = (color.green * 255).toInt()
        val b = (color.blue * 255).toInt()
        return String.format("#%02X%02X%02X", r, g, b)
    }
}
