package core.services

import javafx.embed.swing.SwingFXUtils
import javafx.scene.canvas.Canvas
import javafx.scene.paint.Color
import java.awt.image.BufferedImage

object ImageDrawer {
    private var originalImage: BufferedImage? = null
    private var workingImage: BufferedImage? = null
    private val canvas =
        Canvas(
            originalImage?.width?.toDouble() ?: 700.0,
            originalImage?.height?.toDouble() ?: 500.0,
        ).apply {
            graphicsContext2D.fill = Color.WHITE
            graphicsContext2D.fillRect(0.0, 0.0, width, height)
        }

    fun getCanvas(): Canvas = canvas

    fun getOriginalImage(): BufferedImage? = originalImage

    fun setOriginalImage(image: BufferedImage?) {
        originalImage = image
        setWorkingImage(image)
        OperationsManager.clear()
    }

    fun getWorkingImage(): BufferedImage? = workingImage

    fun setWorkingImage(image: BufferedImage?) {
        workingImage = image
        draw()
        listeners.forEach { it(image) }
    }

    fun draw() {
        val original = originalImage ?: return
        val working = workingImage ?: return

        val fitScale = minOf(1.0, 700.0 / original.width, 500.0 / original.height)
        val scaleX = working.width.toDouble() / original.width
        val scaleY = working.height.toDouble() / original.height
        canvas.width = original.width * fitScale * scaleX
        canvas.height = original.height * fitScale * scaleY

        val graphicsContext = canvas.graphicsContext2D
        graphicsContext.clearRect(0.0, 0.0, canvas.width, canvas.height)
        val image = SwingFXUtils.toFXImage(working, null)
        graphicsContext.drawImage(image, 0.0, 0.0, canvas.width, canvas.height)
    }

    private val listeners = mutableListOf<(BufferedImage?) -> Unit>()

    fun addOnImageChangedListener(listener: (BufferedImage?) -> Unit) {
        listeners.add(listener)
    }
}
