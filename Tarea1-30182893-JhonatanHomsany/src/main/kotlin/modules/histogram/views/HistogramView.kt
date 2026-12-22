package modules.histogram.views

import core.services.ImageDrawer
import javafx.scene.canvas.Canvas
import javafx.scene.control.CheckBox
import javafx.scene.control.Tooltip
import javafx.scene.image.WritableImage
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.paint.CycleMethod
import javafx.scene.paint.LinearGradient
import javafx.scene.paint.Stop
import javafx.scene.text.Font
import modules.histogram.services.HistogramService
import shared.enums.ColorChannel
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin

class HistogramView(
    width: Double = 256.0,
    height: Double = 256.0,
) : VBox(6.0) {
    private val histogramService = HistogramService()
    private val canvas = Canvas(width, height)

    private var lastHistograms1D: Map<ColorChannel, IntArray> = emptyMap()
    private var lastHistogram2D: Array<IntArray>? = null
    private var last2DChannels: Pair<ColorChannel, ColorChannel>? = null

    private data class Voxel3D(
        val x: Double,
        val y: Double,
        val z: Double,
        val color: Color,
        val count: Int,
    )

    private data class ProjectedVoxel(
        val sx: Double,
        val sy: Double,
        val r: Int,
        val g: Int,
        val b: Int,
        val count: Int,
    )

    private var voxels3D: List<Voxel3D> = emptyList()
    private var lastProjected3D: List<ProjectedVoxel> = emptyList()
    private var maxVoxelCount = 0
    private var is3DMode = false
    private var yaw = 0.65
    private var pitch = 0.45
    private var lastDragX = 0.0
    private var lastDragY = 0.0

    private val gradGap = 4.0
    private val gradH = 12.0
    private val labelH = 16.0
    private val plot1DH = height - gradGap - gradH - labelH

    private val bar2DSize = 10.0
    private val gap2D = 4.0
    private val offset2D = bar2DSize + gap2D
    private val plot2DSize = minOf(width - offset2D - 2.0, height - offset2D - 2.0)

    private val hoverTooltip =
        Tooltip().apply {
            style = "-fx-font-size: 11px;"
        }

    private val redCheck =
        CheckBox("Rojo").apply {
            isSelected = true
            style = "-fx-text-fill: #EF5350;"
        }
    private val greenCheck =
        CheckBox("Verde").apply {
            style = "-fx-text-fill: #66BB6A;"
        }
    private val blueCheck =
        CheckBox("Azul").apply {
            style = "-fx-text-fill: #42A5F5;"
        }

    private val channelChecks =
        linkedMapOf(
            ColorChannel.RED to redCheck,
            ColorChannel.GREEN to greenCheck,
            ColorChannel.BLUE to blueCheck,
        )

    init {
        val controls = HBox(10.0, redCheck, greenCheck, blueCheck)
        children.addAll(controls, canvas)
        drawEmpty()

        channelChecks.values.forEach { checkBox ->
            checkBox.selectedProperty().addListener { _, _, _ -> update() }
        }

        ImageDrawer.addOnImageChangedListener {
            update()
        }

        canvas.setOnMouseMoved { event ->
            handleHover(event.x, event.y, event.screenX, event.screenY)
        }

        canvas.setOnMousePressed { event ->
            lastDragX = event.x
            lastDragY = event.y
        }

        canvas.setOnMouseDragged { event ->
            if (!is3DMode) return@setOnMouseDragged
            hoverTooltip.hide()
            val dx = event.x - lastDragX
            val dy = event.y - lastDragY
            lastDragX = event.x
            lastDragY = event.y

            yaw += dx * 0.015
            pitch = (pitch + dy * 0.015).coerceIn(-1.45, 1.45)
            render3DCube()
        }

        canvas.setOnMouseExited {
            hoverTooltip.hide()
        }
    }

    fun update() {
        val selectedChannels =
            channelChecks
                .filterValues { it.isSelected }
                .keys
                .toList()

        when (selectedChannels.size) {
            0 -> drawEmpty()
            1 -> draw1DHistogram(selectedChannels.first())
            2 -> draw2DHistogram(selectedChannels[0], selectedChannels[1])
            3 -> load3DHistogram(selectedChannels[0], selectedChannels[1], selectedChannels[2])
        }
    }

    private fun draw1DHistogram(channel: ColorChannel) {
        is3DMode = false
        voxels3D = emptyList()
        lastProjected3D = emptyList()
        lastHistogram2D = null
        last2DChannels = null

        val histogram = histogramService.generate1DHistogram(channel)
        val maxFreq = histogram.maxOrNull() ?: 0
        if (maxFreq == 0) {
            drawEmpty()
            return
        }

        lastHistograms1D = mapOf(channel to histogram)

        val g = canvas.graphicsContext2D
        val w = canvas.width
        val h = canvas.height

        g.fill = Color.web("#1E1E1E")
        g.fillRect(0.0, 0.0, w, h)

        g.fill = channelColor(channel)
        val barWidth = w / 256.0
        for (level in 0..255) {
            val barHeight = (histogram[level].toDouble() / maxFreq) * (plot1DH - 6.0)
            g.fillRect(level * barWidth, plot1DH - barHeight, barWidth.coerceAtLeast(1.0), barHeight)
        }

        g.stroke = Color.web("#444444")
        g.strokeRect(0.0, 0.0, w, plot1DH)

        drawToneBar(channelColor(channel))
    }

    private fun draw2DHistogram(
        channelX: ColorChannel,
        channelY: ColorChannel,
    ) {
        is3DMode = false
        voxels3D = emptyList()
        lastProjected3D = emptyList()
        lastHistograms1D = emptyMap()

        val matrix = histogramService.generate2DHistogram(channelX, channelY)
        var maxCount = 0
        for (x in 0..255) {
            for (y in 0..255) {
                if (matrix[x][y] > maxCount) maxCount = matrix[x][y]
            }
        }

        if (maxCount == 0) {
            drawEmpty()
            return
        }

        lastHistogram2D = matrix
        last2DChannels = channelX to channelY

        val g = canvas.graphicsContext2D
        g.fill = Color.web("#1E1E1E")
        g.fillRect(0.0, 0.0, canvas.width, canvas.height)

        g.fill =
            LinearGradient(
                0.0,
                0.0,
                1.0,
                0.0,
                true,
                CycleMethod.NO_CYCLE,
                Stop(0.0, Color.BLACK),
                Stop(1.0, channelColor(channelX)),
            )
        g.fillRect(offset2D, 0.0, plot2DSize, bar2DSize)
        g.stroke = Color.web("#444444")
        g.strokeRect(offset2D, 0.0, plot2DSize, bar2DSize)

        g.fill =
            LinearGradient(
                0.0,
                0.0,
                0.0,
                1.0,
                true,
                CycleMethod.NO_CYCLE,
                Stop(0.0, Color.BLACK),
                Stop(1.0, channelColor(channelY)),
            )
        g.fillRect(0.0, offset2D, bar2DSize, plot2DSize)
        g.strokeRect(0.0, offset2D, bar2DSize, plot2DSize)

        val img = WritableImage(256, 256)
        val writer = img.pixelWriter
        val logMax = ln(1.0 + maxCount)
        val bg = Color.web("#1E1E1E")

        for (x in 0..255) {
            for (y in 0..255) {
                val count = matrix[x][y]
                if (count == 0) {
                    writer.setColor(x, y, bg)
                } else {
                    val t = (ln(1.0 + count) / logMax).coerceIn(0.0, 1.0)
                    val shade = 0.28 + 0.72 * t
                    writer.setColor(x, y, Color.gray(shade))
                }
            }
        }

        g.drawImage(img, offset2D, offset2D, plot2DSize, plot2DSize)
        g.stroke = Color.web("#444444")
        g.strokeRect(offset2D, offset2D, plot2DSize, plot2DSize)
    }

    private fun load3DHistogram(
        channelX: ColorChannel,
        channelY: ColorChannel,
        channelZ: ColorChannel,
    ) {
        lastHistograms1D = emptyMap()
        lastHistogram2D = null
        last2DChannels = null
        hoverTooltip.hide()

        val cube = histogramService.generate3DHistogram(channelX, channelY, channelZ)

        // Agrupa 256^3 -> 32^3 (binSize = 8) para renderizar y rotar con fluidez
        val bins = 32
        val binSize = 256 / bins
        val binned = Array(bins) { Array(bins) { IntArray(bins) } }
        var maxCount = 0

        for (x in 0..255) {
            val bx = x / binSize
            for (y in 0..255) {
                val by = y / binSize
                val row = cube[x][y]
                for (z in 0..255) {
                    val count = row[z]
                    if (count > 0) {
                        val bz = z / binSize
                        val sum = binned[bx][by][bz] + count
                        binned[bx][by][bz] = sum
                        if (sum > maxCount) maxCount = sum
                    }
                }
            }
        }

        if (maxCount == 0) {
            drawEmpty()
            return
        }

        val list = ArrayList<Voxel3D>()
        for (bx in 0 until bins) {
            for (by in 0 until bins) {
                for (bz in 0 until bins) {
                    val count = binned[bx][by][bz]
                    if (count > 0) {
                        val r = ((bx + 0.5) / bins * 255).toInt().coerceIn(0, 255)
                        val g = ((by + 0.5) / bins * 255).toInt().coerceIn(0, 255)
                        val b = ((bz + 0.5) / bins * 255).toInt().coerceIn(0, 255)

                        val nx = (bx + 0.5) / bins * 2.0 - 1.0
                        val ny = (by + 0.5) / bins * 2.0 - 1.0
                        val nz = (bz + 0.5) / bins * 2.0 - 1.0

                        list.add(Voxel3D(nx, ny, nz, Color.rgb(r, g, b), count))
                    }
                }
            }
        }

        voxels3D = list
        maxVoxelCount = maxCount
        is3DMode = true
        render3DCube()
    }

    private fun render3DCube() {
        val g = canvas.graphicsContext2D
        val w = canvas.width
        val h = canvas.height
        val cx = w / 2.0
        val cy = h / 2.0
        val scale = minOf(w, h) * 0.30

        val cosY = cos(yaw)
        val sinY = sin(yaw)
        val cosP = cos(pitch)
        val sinP = sin(pitch)

        fun project(
            x: Double,
            y: Double,
            z: Double,
        ): Triple<Double, Double, Double> {
            val rx = x * cosY + z * sinY
            val rz1 = -x * sinY + z * cosY
            val ry = y * cosP - rz1 * sinP
            val rz = y * sinP + rz1 * cosP
            val persp = 3.2 / (3.2 + rz * 0.65)
            return Triple(cx + rx * scale * persp, cy - ry * scale * persp, rz)
        }

        g.fill = Color.web("#1E1E1E")
        g.fillRect(0.0, 0.0, w, h)
        g.stroke = Color.web("#444444")
        g.strokeRect(0.0, 0.0, w, h)

        val corners =
            arrayOf(
                Triple(-1.0, -1.0, -1.0),
                Triple(1.0, -1.0, -1.0),
                Triple(1.0, 1.0, -1.0),
                Triple(-1.0, 1.0, -1.0),
                Triple(-1.0, -1.0, 1.0),
                Triple(1.0, -1.0, 1.0),
                Triple(1.0, 1.0, 1.0),
                Triple(-1.0, 1.0, 1.0),
            ).map { project(it.first, it.second, it.third) }

        val edges =
            arrayOf(
                0 to 1,
                1 to 2,
                2 to 3,
                3 to 0,
                4 to 5,
                5 to 6,
                6 to 7,
                7 to 4,
                0 to 4,
                1 to 5,
                2 to 6,
                3 to 7,
            )

        g.stroke = Color.web("#555555")
        g.lineWidth = 1.0
        for ((a, b) in edges) {
            g.strokeLine(corners[a].first, corners[a].second, corners[b].first, corners[b].second)
        }

        val logMax = ln(1.0 + maxVoxelCount)
        val projected =
            voxels3D
                .map { v ->
                    val (sx, sy, sz) = project(v.x, v.y, v.z)
                    Triple(v, Triple(sx, sy, sz), (ln(1.0 + v.count) / logMax).coerceIn(0.0, 1.0))
                }.sortedByDescending { it.second.third }

        val projectedList = ArrayList<ProjectedVoxel>(projected.size)
        for ((voxel, pos, intensity) in projected) {
            val size = 2.0 + intensity * 4.5
            val alpha = 0.25 + intensity * 0.75
            val c = voxel.color
            g.fill = Color(c.red, c.green, c.blue, alpha)
            g.fillOval(pos.first - size / 2.0, pos.second - size / 2.0, size, size)

            projectedList.add(
                ProjectedVoxel(
                    sx = pos.first,
                    sy = pos.second,
                    r = (c.red * 255).toInt(),
                    g = (c.green * 255).toInt(),
                    b = (c.blue * 255).toInt(),
                    count = voxel.count,
                ),
            )
        }
        lastProjected3D = projectedList

        // Ejes coloreados R, G, B desde el origen (-1, -1, -1)
        val origin = corners[0]
        g.font = Font.font(10.0)
        g.lineWidth = 1.5

        g.stroke = Color.web("#EF5350")
        g.strokeLine(origin.first, origin.second, corners[1].first, corners[1].second)
        g.fill = Color.web("#EF5350")
        g.fillText("R", corners[1].first + 3, corners[1].second + 3)

        g.stroke = Color.web("#66BB6A")
        g.strokeLine(origin.first, origin.second, corners[3].first, corners[3].second)
        g.fill = Color.web("#66BB6A")
        g.fillText("G", corners[3].first + 3, corners[3].second - 3)

        g.stroke = Color.web("#42A5F5")
        g.strokeLine(origin.first, origin.second, corners[4].first, corners[4].second)
        g.fill = Color.web("#42A5F5")
        g.fillText("B", corners[4].first - 10, corners[4].second + 3)

        g.fill = Color.web("#888888")
        g.fillText("Arrastra para rotar el cubo RGB", 8.0, h - 8.0)
    }

    private fun handleHover(
        x: Double,
        y: Double,
        screenX: Double,
        screenY: Double,
    ) {
        if (is3DMode) {
            val maxDistSq = 8.0 * 8.0
            val hit =
                lastProjected3D.asReversed().firstOrNull { p ->
                    val dx = x - p.sx
                    val dy = y - p.sy
                    dx * dx + dy * dy <= maxDistSq
                }

            if (hit == null) {
                hoverTooltip.hide()
                return
            }

            hoverTooltip.text =
                "Rojo: ${hit.r}\n" +
                "Verde: ${hit.g}\n" +
                "Azul: ${hit.b}\n" +
                "Frecuencia: ${hit.count} px"
            hoverTooltip.show(canvas, screenX + 12, screenY + 12)
            return
        }

        val matrix = lastHistogram2D
        val pair = last2DChannels

        if (matrix != null && pair != null) {
            val insideX = x in offset2D..(offset2D + plot2DSize)
            val insideY = y in offset2D..(offset2D + plot2DSize)
            if (!insideX || !insideY) {
                hoverTooltip.hide()
                return
            }

            val vx = (((x - offset2D) / plot2DSize) * 256).toInt().coerceIn(0, 255)
            val vy = (((y - offset2D) / plot2DSize) * 256).toInt().coerceIn(0, 255)

            hoverTooltip.text =
                "${channelLabel(pair.first)}: $vx\n" +
                "${channelLabel(pair.second)}: $vy\n" +
                "Frecuencia: ${matrix[vx][vy]} px"
            hoverTooltip.show(canvas, screenX + 12, screenY + 12)
            return
        }

        if (lastHistograms1D.isEmpty() || y > plot1DH) {
            hoverTooltip.hide()
            return
        }

        val level = ((x / canvas.width) * 256).toInt().coerceIn(0, 255)
        hoverTooltip.text =
            buildString {
                append("Entrada (nivel): $level")
                lastHistograms1D.forEach { (channel, histogram) ->
                    append("\n${channelLabel(channel)}: ${histogram[level]} px")
                }
            }
        hoverTooltip.show(canvas, screenX + 12, screenY + 12)
    }

    private fun drawToneBar(endColor: Color) {
        val g = canvas.graphicsContext2D
        val w = canvas.width
        val h = canvas.height
        val gradY = plot1DH + gradGap

        val gradient =
            LinearGradient(
                0.0,
                0.0,
                1.0,
                0.0,
                true,
                CycleMethod.NO_CYCLE,
                Stop(0.0, Color.BLACK),
                Stop(1.0, endColor),
            )
        g.fill = gradient
        g.fillRect(0.0, gradY, w, gradH)
        g.stroke = Color.web("#444444")
        g.strokeRect(0.0, gradY, w, gradH)

        g.fill = Color.web("#AAAAAA")
        g.font = Font.font(10.0)
        g.fillText("0", 2.0, h - 3.0)
        g.fillText("127", w / 2 - 10.0, h - 3.0)
        g.fillText("255", w - 22.0, h - 3.0)
    }

    private fun drawEmpty() {
        is3DMode = false
        voxels3D = emptyList()
        lastProjected3D = emptyList()
        lastHistograms1D = emptyMap()
        lastHistogram2D = null
        last2DChannels = null
        hoverTooltip.hide()

        val g = canvas.graphicsContext2D
        g.fill = Color.web("#1E1E1E")
        g.fillRect(0.0, 0.0, canvas.width, canvas.height)
        g.stroke = Color.web("#444444")
        g.strokeRect(0.0, 0.0, canvas.width, plot1DH)
        drawToneBar(Color.WHITE)
    }

    private fun channelColor(channel: ColorChannel): Color =
        when (channel) {
            ColorChannel.RED -> Color.web("#EF5350")
            ColorChannel.GREEN -> Color.web("#66BB6A")
            ColorChannel.BLUE -> Color.web("#42A5F5")
        }

    private fun channelLabel(channel: ColorChannel): String =
        when (channel) {
            ColorChannel.RED -> "Rojo"
            ColorChannel.GREEN -> "Verde"
            ColorChannel.BLUE -> "Azul"
        }
}
