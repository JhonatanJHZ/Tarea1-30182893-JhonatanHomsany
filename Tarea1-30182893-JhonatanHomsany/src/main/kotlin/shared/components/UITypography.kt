package shared.components

import javafx.scene.control.Label
import javafx.scene.paint.Color
import javafx.scene.text.Font
import javafx.scene.text.FontPosture
import javafx.scene.text.FontWeight

enum class TypographyVariant(
    val size: Double,
    val defaultWeight: FontWeight = FontWeight.NORMAL,
) {
    H1(32.0, FontWeight.BOLD),
    H2(24.0, FontWeight.BOLD),
    H3(20.0, FontWeight.SEMI_BOLD),
    H4(18.0, FontWeight.SEMI_BOLD),
    H5(16.0, FontWeight.MEDIUM),
    H6(14.0, FontWeight.MEDIUM),
    P(13.0, FontWeight.NORMAL),
    SMALL(11.0, FontWeight.NORMAL),
}

class UITypography(
    text: String,
    variant: TypographyVariant = TypographyVariant.P,
    weight: FontWeight = variant.defaultWeight,
    italic: Boolean = false,
    color: Color = Color.WHITE,
    wrapText: Boolean = true,
) : Label(text) {
    init {
        val posture = if (italic) FontPosture.ITALIC else FontPosture.REGULAR
        font = Font.font("Noto Sans", weight, posture, variant.size)
        textFill = color
        isWrapText = wrapText
    }
}
