package shared.components

import javafx.geometry.VPos
import javafx.scene.canvas.Canvas
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.text.Font
import javafx.scene.text.TextAlignment

class UICurve(
    title: String = "",
    points: List<Pair<Int, Int>> = emptyList(),
    private var lineColor: Color = Color.web("#E05A5A"),
    private val plotWidth: Double = 290.0,
    private val plotHeight: Double = 190.0,
) : VBox(4.0) {
    private val leftPad = 28.0
    private val rightPad = 8.0
    private val topPad = 8.0
    private val bottomPad = 20.0

    private val titleLabel =
        UITypography(title, variant = TypographyVariant.H6).apply {
            val hasTitle = title.isNotBlank()
            isVisible = hasTitle
            isManaged = hasTitle
        }

    private val canvas = Canvas(plotWidth + leftPad + rightPad, plotHeight + topPad + bottomPad)

    init {
        children.addAll(titleLabel, canvas)
        setPoints(points)
    }

    fun setTitle(title: String) {
        titleLabel.text = title
        val hasTitle = title.isNotBlank()
        titleLabel.isVisible = hasTitle
        titleLabel.isManaged = hasTitle
    }

    fun setLineColor(color: Color) {
        lineColor = color
    }

    fun setPoints(points: List<Pair<Int, Int>>) {
        setCurves(if (points.isEmpty()) emptyList() else listOf(lineColor to points))
    }

    fun setCurves(curves: List<Pair<Color, List<Pair<Int, Int>>>>) {
        val gc = canvas.graphicsContext2D
        gc.clearRect(0.0, 0.0, canvas.width, canvas.height)

        gc.fill = Color.web("#1F1F1F")
        gc.fillRect(leftPad, topPad, plotWidth, plotHeight)

        gc.font = Font.font("Noto Sans", 10.0)
        gc.fill = Color.web("#9E9E9E")
        gc.lineWidth = 1.0

        val yTicks = listOf(0, 64, 128, 192, 255)
        for (tick in yTicks) {
            val ratio = tick / 255.0
            val yPos = topPad + (1.0 - ratio) * plotHeight

            if (tick in 1..254) {
                gc.stroke = Color.web("#3D3D3D")
                gc.setLineDashes(2.0, 3.0)
                gc.strokeLine(leftPad, yPos, leftPad + plotWidth, yPos)
            }

            gc.textAlign = TextAlignment.RIGHT
            gc.textBaseline = VPos.CENTER
            gc.fillText(tick.toString(), leftPad - 6.0, yPos)
        }

        val xTicks = listOf(0, 128, 255)
        val xGridTicks = listOf(64, 128, 192)
        for (tick in xGridTicks) {
            val ratio = tick / 255.0
            val xPos = leftPad + ratio * plotWidth
            gc.stroke = Color.web("#3D3D3D")
            gc.setLineDashes(2.0, 3.0)
            gc.strokeLine(xPos, topPad, xPos, topPad + plotHeight)
        }
        for (tick in xTicks) {
            val ratio = tick / 255.0
            val xPos = leftPad + ratio * plotWidth
            gc.textAlign =
                when (tick) {
                    0 -> TextAlignment.LEFT
                    255 -> TextAlignment.RIGHT
                    else -> TextAlignment.CENTER
                }
            gc.textBaseline = VPos.TOP
            gc.fillText(tick.toString(), xPos, topPad + plotHeight + 6.0)
        }

        gc.setLineDashes()
        gc.stroke = Color.web("#555555")
        gc.strokeRect(leftPad, topPad, plotWidth, plotHeight)

        fun toCanvasX(x: Int): Double = leftPad + (x.coerceIn(0, 255) / 255.0) * plotWidth

        fun toCanvasY(y: Int): Double = topPad + ((255 - y.coerceIn(0, 255)) / 255.0) * plotHeight

        curves.forEach { (color, rawPoints) ->
            if (rawPoints.isEmpty()) return@forEach
            val sortedPoints = rawPoints.sortedBy { it.first }

            if (sortedPoints.size == 1) {
                val (x, y) = sortedPoints.first()
                drawEndpoint(gc, toCanvasX(x), toCanvasY(y), color)
                return@forEach
            }

            gc.stroke = color
            gc.lineWidth = 1.8
            gc.beginPath()
            sortedPoints.forEachIndexed { index, (x, y) ->
                val cx = toCanvasX(x)
                val cy = toCanvasY(y)
                if (index == 0) gc.moveTo(cx, cy) else gc.lineTo(cx, cy)
            }
            gc.stroke()

            val first = sortedPoints.first()
            val last = sortedPoints.last()
            drawEndpoint(gc, toCanvasX(first.first), toCanvasY(first.second), color)
            drawEndpoint(gc, toCanvasX(last.first), toCanvasY(last.second), color)
        }
    }

    private fun drawEndpoint(
        gc: javafx.scene.canvas.GraphicsContext,
        x: Double,
        y: Double,
        color: Color,
    ) {
        val radius = 3.2
        gc.fill = Color.web("#1F1F1F")
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2)
        gc.stroke = color
        gc.lineWidth = 1.6
        gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2)
    }
}
