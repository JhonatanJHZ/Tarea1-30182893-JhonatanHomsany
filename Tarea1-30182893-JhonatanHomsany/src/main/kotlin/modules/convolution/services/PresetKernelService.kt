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

            KernelPreset.SOBEL_X -> sobelXKernel(rows, columns)

            KernelPreset.SOBEL_Y -> sobelYKernel(rows, columns)

            KernelPreset.PREWITT_X -> prewittXKernel(rows, columns)

            KernelPreset.PREWITT_Y -> prewittYKernel(rows, columns)

            KernelPreset.ROBERTS_MAIN -> robertsMainKernel(rows, columns)

            KernelPreset.ROBERTS_INVERTED -> robertsInvertedKernel(rows, columns)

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

    private fun prewittXKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val pivotCol = columns / 2

        val raw = MutableList(rows) { MutableList(columns) { 0.0 } }

        for (i in 0..<rows) {
            for (j in 0..<columns) {
                raw[i][j] = (j - pivotCol).toDouble()
            }
        }

        return raw
    }

    private fun prewittYKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val pivotRows = rows / 2

        val raw = MutableList(rows) { MutableList(columns) { 0.0 } }

        for (i in 0..<rows) {
            for (j in 0..<columns) {
                raw[i][j] = (i - pivotRows).toDouble()
            }
        }

        return raw
    }

    private fun robertsMainKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val raw = MutableList(rows) { MutableList(columns) { 0.0 } }

        raw[0][0] = -1.0
        raw[rows - 1][columns - 1] = 1.0

        return raw
    }

    private fun robertsInvertedKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val raw = MutableList(rows) { MutableList(columns) { 0.0 } }

        raw[rows - 1][0] = 1.0
        raw[0][columns - 1] = -1.0

        return raw
    }

    private fun sobelXKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val pivotRow = rows / 2
        val pivotCol = columns / 2

        val raw = MutableList(rows) { MutableList(columns) { 0.0 } }

        for (i in 0..<rows) {
            for (j in 0..<columns) {
                if (j == pivotCol) {
                    raw[i][j] = 0.0
                    continue
                }
                val dist = abs(i - pivotRow) + abs(j - pivotCol)
                val exponent = (pivotRow + pivotCol - dist).coerceAtLeast(0)
                var weight = 2.0.pow(exponent)
                if (j < pivotCol) weight *= -1
                raw[i][j] = weight
            }
        }

        return raw
    }

    private fun sobelYKernel(
        rows: Int,
        columns: Int,
    ): MutableList<MutableList<Double>> {
        val pivotRow = rows / 2
        val pivotCol = columns / 2

        val raw = MutableList(rows) { MutableList(columns) { 0.0 } }

        for (i in 0..<rows) {
            for (j in 0..<columns) {
                if (i == pivotRow) {
                    raw[i][j] = 0.0
                    continue
                }
                val dist = abs(i - pivotRow) + abs(j - pivotCol)
                val exponent = (pivotRow + pivotCol - dist).coerceAtLeast(0)
                var weight = 2.0.pow(exponent)
                if (i < pivotRow) weight *= -1
                raw[i][j] = weight
            }
        }

        return raw
    }
}
