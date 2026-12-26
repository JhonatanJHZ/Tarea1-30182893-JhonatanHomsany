package modules.tonalCurve.services

import core.services.ImageDrawer
import shared.enums.ColorChannel
import shared.utils.ColorUtils

class TonalCurveService {
    fun getTonalCurve(colorChannel: ColorChannel): List<Pair<Int, Int>> {
        val originalImage = ImageDrawer.getOriginalImage() ?: return emptyList()
        val currentImage = ImageDrawer.getWorkingImage() ?: return emptyList()

        val width = originalImage.width
        val height = originalImage.height
        if (width != currentImage.width || height != currentImage.height) return emptyList()

        val sum = LongArray(256)
        val count = IntArray(256)

        for (x in 0..<width) {
            for (y in 0..<height) {
                val originalImagePixel = originalImage.getRGB(x, y)
                val currentImagePixel = currentImage.getRGB(x, y)

                val (input, output) =
                    when (colorChannel) {
                        ColorChannel.RED -> {
                            val originalImageRed = ColorUtils.red(originalImagePixel)
                            val currentImageRed = ColorUtils.red(currentImagePixel)
                            Pair(originalImageRed, currentImageRed)
                        }

                        ColorChannel.GREEN -> {
                            val originalImageGreen = ColorUtils.green(originalImagePixel)
                            val currentImageGreen = ColorUtils.green(currentImagePixel)
                            Pair(originalImageGreen, currentImageGreen)
                        }

                        ColorChannel.BLUE -> {
                            val originalImageBlue = ColorUtils.blue(originalImagePixel)
                            val currentImageBlue = ColorUtils.blue(currentImagePixel)
                            Pair(originalImageBlue, currentImageBlue)
                        }
                    }

                sum[input] += output.toLong()
                count[input]++
            }
        }

        return (0..255)
            .filter { count[it] > 0 }
            .map { input -> input to (sum[input] / count[input]).toInt() }
    }
}
