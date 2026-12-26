package modules.histogram.services

import core.services.ImageDrawer
import shared.enums.ColorChannel
import shared.utils.ColorUtils

class HistogramService {
    fun generate1DHistogram(selectedColor: ColorChannel): IntArray {
        val image = ImageDrawer.getWorkingImage() ?: return IntArray(256)
        val width = image.width
        val height = image.height
        val histogramValues = IntArray(256)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = image.getRGB(x, y)
                val r = ColorUtils.red(pixel)
                val g = ColorUtils.green(pixel)
                val b = ColorUtils.blue(pixel)

                when (selectedColor) {
                    ColorChannel.RED -> histogramValues[r]++
                    ColorChannel.GREEN -> histogramValues[g]++
                    ColorChannel.BLUE -> histogramValues[b]++
                }
            }
        }

        return histogramValues
    }

    fun generate2DHistogram(
        channelX: ColorChannel,
        channelY: ColorChannel,
    ): Array<IntArray> {
        val image = ImageDrawer.getWorkingImage() ?: return Array(256) { IntArray(256) }
        val width = image.width
        val height = image.height
        val histogramMatrix = Array(256) { IntArray(256) }

        val shiftX = channelShift(channelX)
        val shiftY = channelShift(channelY)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = image.getRGB(x, y)
                val vx = (pixel shr shiftX) and 0xFF
                val vy = (pixel shr shiftY) and 0xFF
                histogramMatrix[vx][vy]++
            }
        }

        return histogramMatrix
    }

    fun generate3DHistogram(
        channelX: ColorChannel,
        channelY: ColorChannel,
        channelZ: ColorChannel,
    ): Array<Array<IntArray>> {
        val image = ImageDrawer.getWorkingImage() ?: return Array(256) { Array(256) { IntArray(256) } }
        val width = image.width
        val height = image.height
        val histogramCube = Array(256) { Array(256) { IntArray(256) } }

        val shiftX = channelShift(channelX)
        val shiftY = channelShift(channelY)
        val shiftZ = channelShift(channelZ)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = image.getRGB(x, y)
                val vx = (pixel shr shiftX) and 0xFF
                val vy = (pixel shr shiftY) and 0xFF
                val vz = (pixel shr shiftZ) and 0xFF
                histogramCube[vx][vy][vz]++
            }
        }

        return histogramCube
    }

    private fun channelShift(channel: ColorChannel): Int =
        when (channel) {
            ColorChannel.RED -> 16
            ColorChannel.GREEN -> 8
            ColorChannel.BLUE -> 0
        }
}
