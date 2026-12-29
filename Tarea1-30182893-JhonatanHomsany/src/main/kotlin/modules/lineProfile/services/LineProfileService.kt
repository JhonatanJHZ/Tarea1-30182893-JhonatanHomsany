package modules.lineProfile.services

import shared.enums.ColorChannel
import shared.utils.ColorUtils
import java.awt.image.BufferedImage

class LineProfileService {
    fun getLineProfile(
        image: BufferedImage,
        row: Int,
        channel: ColorChannel? = null,
    ): List<Pair<Int, Int>> {
        val safeRow = row.coerceIn(0, image.height - 1)
        val points = mutableListOf<Pair<Int, Int>>()

        for (x in 0 until image.width) {
            val pixel = image.getRGB(x, safeRow)
            val r = ColorUtils.red(pixel)
            val g = ColorUtils.green(pixel)
            val b = ColorUtils.blue(pixel)
            val value =
                when (channel) {
                    ColorChannel.RED -> r
                    ColorChannel.GREEN -> g
                    ColorChannel.BLUE -> b
                    null -> (r + g + b) / 3
                }
            points.add(x to value)
        }

        return points
    }
}
