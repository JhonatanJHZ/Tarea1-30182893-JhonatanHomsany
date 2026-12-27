package modules.rotation.services

import core.enums.OperationType
import core.services.OperationsManager
import modules.rotation.enums.RotationType
import java.awt.image.BufferedImage

class RotationService {
    private data class RotationStep(
        val degree: Int,
        val type: RotationType,
    )

    private val steps = mutableListOf<RotationStep>()

    fun applyRotation(
        rotationDegree: Int,
        rotationType: RotationType,
    ) {
        val isMirror =
            rotationType == RotationType.HORIZONTAL_MIRROR || rotationType == RotationType.VERTICAL_MIRROR

        if (!isMirror && rotationDegree != 90 && rotationDegree != 180 && rotationDegree != 270) {
            return
        }

        steps.add(RotationStep(rotationDegree, rotationType))

        val stepsSnapshot = steps.toList()
        OperationsManager.setTransformOperation(OperationType.ROTATION) { image ->
            var current = image
            for (step in stepsSnapshot) {
                current = rotateImage(current, step.degree, step.type)
            }
            current
        }
    }

    fun reset() {
        steps.clear()
        OperationsManager.removeOperation(OperationType.ROTATION)
    }

    private fun rotateImage(
        image: BufferedImage,
        rotationDegree: Int,
        rotationType: RotationType,
    ): BufferedImage {
        val width = image.width
        val height = image.height
        val isMirror =
            rotationType == RotationType.HORIZONTAL_MIRROR || rotationType == RotationType.VERTICAL_MIRROR
        val swapDimensions =
            !isMirror && (rotationDegree == 90 || rotationDegree == 270)
        val newWidth = if (swapDimensions) height else width
        val newHeight = if (swapDimensions) width else height

        val newImage = BufferedImage(newWidth, newHeight, image.type)
        val mx = width - 1
        val my = height - 1

        var newPixel: Int = 0

        for (y in 0 until newHeight) {
            for (x in 0 until newWidth) {
                when (rotationType) {
                    RotationType.HORIZONTAL_MIRROR -> {
                        newPixel = image.getRGB(mx - x, y)
                    }

                    RotationType.VERTICAL_MIRROR -> {
                        newPixel = image.getRGB(x, my - y)
                    }

                    RotationType.CLOCKWISE -> {
                        when (rotationDegree) {
                            90 -> {
                                newPixel = image.getRGB(y, my - x)
                            }

                            180 -> {
                                newPixel = image.getRGB(mx - x, my - y)
                            }

                            270 -> {
                                newPixel = image.getRGB(mx - y, x)
                            }
                        }
                    }

                    RotationType.COUNTERCLOCKWISE -> {
                        when (rotationDegree) {
                            90 -> {
                                newPixel = image.getRGB(mx - y, x)
                            }

                            180 -> {
                                newPixel = image.getRGB(mx - x, my - y)
                            }

                            270 -> {
                                newPixel = image.getRGB(y, my - x)
                            }
                        }
                    }
                }

                newImage.setRGB(x, y, newPixel)
            }
        }

        return newImage
    }
}
