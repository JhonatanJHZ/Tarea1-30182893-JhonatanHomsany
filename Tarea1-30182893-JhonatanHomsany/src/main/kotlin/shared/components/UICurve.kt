package shared.components

import javafx.geometry.VPos
import javafx.scene.canvas.Canvas
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.text.Font
import javafx.scene.text.TextAlignment

class UICurve(
    title: String,
    points: List<Pair<Int, Int>> = emptyList(),
    private var lineColor: Color = Color.web("#ff5555"),
    private val plotSize: Double = 180.0,
) : VBox(4.0) {
    private val leftPad = 26.0
    private val rightPad = 10.0
    private val topPad = 10.0
    private val bottomPad = 18.0

    private val titleLabel = UITypography(title, variant = TypographyVariant.H6)
    private val canvas = Canvas(plotSize + leftPad + rightPad, plotSize + topPad + bottomPad)

    init {
        children.addAll(titleLabel, canvas)
        setPoints(points)
    }

    fun setTitle(title: String) {
        titleLabel.text = title
    }

    fun setLineColor(color: Color) {
        lineColor = color
    }

    fun setPoints(points: List<Pair<Int, Int>>) {
        val gc = canvas.graphicsContext2D
        gc.clearRect(0.0, 0.0, canvas.width, canvas.height)

        // Fondo del área de gráfica
        gc.fill = Color.web("#222121")
        gc.fillRect(leftPad, topPad, plotSize, plotSize)

        // Cuadrícula y etiquetas de ambos ejes (0..255)
        gc.font = Font.font("Noto Sans", 9.0)
        gc.fill = Color.LIGHTGRAY
        gc.lineWidth = 1.0

        val ticks = listOf(0, 64, 128, 192, 255)
        for (tick in ticks) {
            val ratio = tick / 255.0
            val xPos = leftPad + ratio * plotSize
            val yPos = topPad + (1.0 - ratio) * plotSize

            if (tick in 1..254) {
                gc.stroke = Color.web("#444242")
                gc.setLineDashes(2.0, 3.0)
                gc.strokeLine(xPos, topPad, xPos, topPad + plotSize)
                gc.strokeLine(leftPad, yPos, leftPad + plotSize, yPos)
            }

            // Etiqueta eje Y (valor de salida)
            gc.textAlign = TextAlignment.RIGHT
            gc.textBaseline = VPos.CENTER
            gc.fillText(tick.toString(), leftPad - 4.0, yPos)

            // Etiqueta eje X (valor de entrada)
            gc.textAlign = TextAlignment.CENTER
            gc.textBaseline = VPos.TOP
            gc.fillText(tick.toString(), xPos, topPad + plotSize + 4.0)
        }

        // Borde sólido del área de gráfica
        gc.setLineDashes()
        gc.stroke = Color.web("#666666")
        gc.strokeRect(leftPad, topPad, plotSize, plotSize)

        if (points.isEmpty()) return

        val sortedPoints = points.sortedBy { it.first }

        fun toCanvasX(x: Int): Double = leftPad + (x.coerceIn(0, 255) / 255.0) * plotSize

        fun toCanvasY(y: Int): Double = topPad + ((255 - y.coerceIn(0, 255)) / 255.0) * plotSize

        if (sortedPoints.size == 1) {
            val (x, y) = sortedPoints.first()
            gc.fill = lineColor
            gc.fillOval(toCanvasX(x) - 2.0, toCanvasY(y) - 2.0, 4.0, 4.0)
            return
        }

        gc.stroke = lineColor
        gc.lineWidth = 2.0
        gc.beginPath()
        sortedPoints.forEachIndexed { index, (x, y) ->
            val cx = toCanvasX(x)
            val cy = toCanvasY(y)
            if (index == 0) gc.moveTo(cx, cy) else gc.lineTo(cx, cy)
        }
        gc.stroke()
    }
}
