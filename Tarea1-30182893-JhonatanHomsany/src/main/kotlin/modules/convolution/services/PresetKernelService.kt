package modules.convolution.services

import modules.convolution.enums.KernelPreset
import kotlin.math.abs
import kotlin.math.pow

class PresetKernelService {
    fun getKernel(
        preset: KernelPreset,
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> =
        when (preset) {
            KernelPreset.AVERAGE -> averageKernel(rows, columns)

            KernelPreset.GAUSSIAN -> gaussianKernel(rows, columns)

//            KernelPreset.SOBEL_X -> sobelX(rows, columns)
//            KernelPreset.SOBEL_Y -> sobelY(rows, columns)
//            KernelPreset.PREWITT_X -> prewittX(rows, columns)
//            KernelPreset.PREWITT_Y -> prewittY(rows, columns)
//            KernelPreset.ROBERTS_X -> robertsX(rows, columns)
//            KernelPreset.ROBERTS_Y -> robertsY(rows, columns)
//            KernelPreset.SHARPEN -> sharpenKernel(rows, columns)
            KernelPreset.CUSTOM -> MutableList(rows) { MutableList(columns) { 0.0 } }
        }

    fun averageKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val value = 1.0 / (rows * columns)
        return MutableList(rows) { MutableList(columns) { value } }
    }

    private fun gaussianKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val pivotRow = rows / 2
        val pivotCol = columns / 2

        val raw = MutableList(rows) { MutableList(columns) { 0.0 } }
        var sum = 0.0

        for (i in 0..<rows) {
            for (j in 0..<columns) {
                val dist = abs(i - pivotRow) + abs(j - pivotCol)
                val exponent = (pivotRow + pivotCol - dist).coerceAtLeast(0)
                val weight = 2.0.pow(exponent)
                raw[i][j] = weight
                sum += weight
            }
        }

        return MutableList(rows) { i ->
            MutableList(columns) { j ->
                raw[i][j] / sum
            }
        }
    }
}
