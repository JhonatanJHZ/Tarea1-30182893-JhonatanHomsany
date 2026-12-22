package core.services

import core.enums.OperationType
import java.awt.image.BufferedImage

object OperationsManager {
    private val operations = linkedMapOf<OperationType, (BufferedImage) -> Unit>()

    fun setOperation(
        type: OperationType,
        operation: (BufferedImage) -> Unit,
    ) {
        operations[type] = operation
        reapply()
    }

    fun removeOperation(type: OperationType) {
        if (operations.remove(type) != null) {
            reapply()
        }
    }

    fun clear() {
        operations.clear()
    }

    fun reapply() {
        val original = ImageDrawer.getOriginalImage() ?: return
        val working = copyImage(original)

        for (operation in operations.values) {
            operation(working)
        }

        ImageDrawer.setWorkingImage(working)
    }

    private fun copyImage(source: BufferedImage): BufferedImage {
        val copy = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_ARGB)
        val g = copy.createGraphics()
        g.drawImage(source, 0, 0, null)
        g.dispose()
        return copy
    }
}
