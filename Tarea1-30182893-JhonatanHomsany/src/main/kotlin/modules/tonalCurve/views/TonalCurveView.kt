package modules.tonalCurve.views

import core.services.ImageDrawer
import javafx.application.Platform
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import modules.tonalCurve.services.TonalCurveService
import shared.components.UICurve
import shared.components.UISelector
import shared.enums.ColorChannel

class TonalCurveView : VBox(8.0) {
    private val tonalCurveService = TonalCurveService()
    private var selectedChannel = ColorChannel.RED

    private val curve =
        UICurve(
            title = "Curva tonal (Rojo)",
            lineColor = channelColor(selectedChannel),
            plotSize = 250.0,
        )

    init {
        val channelSelector =
            UISelector(
                prompt = "Canal de curva",
                options = ColorChannel.entries,
                labelProvider = { channel -> channelLabel(channel) },
                { channel ->
                    selectedChannel = channel
                    updateCurve()
                },
            )

        children.addAll(channelSelector, curve)

        updateCurve()
        ImageDrawer.addOnImageChangedListener {
            if (Platform.isFxApplicationThread()) {
                updateCurve()
            } else {
                Platform.runLater { updateCurve() }
            }
        }
    }

    private fun updateCurve() {
        val points = tonalCurveService.getTonalCurve(selectedChannel)
        curve.setTitle("Curva tonal (${channelLabel(selectedChannel)})")
        curve.setLineColor(channelColor(selectedChannel))
        curve.setPoints(points)
    }

    private fun channelLabel(channel: ColorChannel): String =
        when (channel) {
            ColorChannel.RED -> "Rojo"
            ColorChannel.GREEN -> "Verde"
            ColorChannel.BLUE -> "Azul"
        }

    private fun channelColor(channel: ColorChannel): Color =
        when (channel) {
            ColorChannel.RED -> Color.web("#ff5555")
            ColorChannel.GREEN -> Color.web("#55ff55")
            ColorChannel.BLUE -> Color.web("#5599ff")
        }
}
