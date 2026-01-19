package lib

fun Int.charOrNull(): Char? {
    return if (this in Char.MIN_VALUE.code..Char.MAX_VALUE.code) {
        Char(this)
    } else {
        null
    }
}

fun Char?.isDigitStrict(): Boolean {
    return this != null && this.isDigit()
}