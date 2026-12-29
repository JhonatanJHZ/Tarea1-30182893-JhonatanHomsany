package core.services

import core.enums.OperationType
import java.awt.image.BufferedImage

object ConvolutionManager {
    private val steps = mutableListOf<(BufferedImage) -> BufferedImage>()

    fun addStep(operation: (BufferedImage) -> BufferedImage) {
        steps.add(operation)
        reapply()
    }

    fun undoLast() {
        if (steps.removeLastOrNull() != null) {
            reapply()
        }
    }

    fun clear() {
        steps.clear()
        OperationsManager.removeOperation(OperationType.CONVOLUTION)
    }

    fun hasSteps(): Boolean = steps.isNotEmpty()

    private fun reapply() {
        if (steps.isEmpty()) {
            OperationsManager.removeOperation(OperationType.CONVOLUTION)
            return
        }

        val stepsSnapshot = steps.toList()
        OperationsManager.setTransformOperation(OperationType.CONVOLUTION) { image ->
            var current = image
            for (step in stepsSnapshot) {
                current = step(current)
            }
            current
        }
    }
}
