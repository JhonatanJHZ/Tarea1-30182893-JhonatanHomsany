package shared.utils

object ColorUtils {
    inline fun alpha(pixel: Int): Int = (pixel shr 24) and 0xFF

    inline fun red(pixel: Int): Int = (pixel shr 16) and 0xFF

    inline fun green(pixel: Int): Int = (pixel shr 8) and 0xFF

    inline fun blue(pixel: Int): Int = pixel and 0xFF

    inline fun packArgb(
        r: Int,
        g: Int,
        b: Int,
        a: Int = 0xFF,
    ): Int = (a shl 24) or (r shl 16) or (g shl 8) or b

    inline fun packGray(
        gray: Int,
        a: Int = 0xFF,
    ): Int = packArgb(gray, gray, gray, a)
}
