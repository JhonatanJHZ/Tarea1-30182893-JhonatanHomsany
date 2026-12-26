package core.services

import core.enums.OperationType
import java.awt.image.BufferedImage

object OperationsManager {
    private val operations = linkedMapOf<OperationType, (BufferedImage) -> BufferedImage>()

    fun setOperation(
        type: OperationType,
        operation: (BufferedImage) -> Unit,
    ) {
        operations[type] = { image ->
            operation(image)
            image
        }
        reapply()
    }

    fun setTransformOperation(
        type: OperationType,
        operation: (BufferedImage) -> BufferedImage,
    ) {
        operations[type] = operation
        reapply()
    }

    fun reapply() {
        val original = ImageDrawer.getOriginalImage() ?: return
        var working = copyImage(original)

        for (operation in operations.values) {
            working = operation(working)
        }

        ImageDrawer.setWorkingImage(working)
    }

    fun removeOperation(type: OperationType) {
        if (operations.remove(type) != null) {
            reapply()
        }
    }

    private fun copyImage(source: BufferedImage): BufferedImage {
        val copy = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_ARGB)
        val g = copy.createGraphics()
        g.drawImage(source, 0, 0, null)
        g.dispose()
        return copy
    }

    fun clear() {
        operations.clear()
    }
}
