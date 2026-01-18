package ui.lib

class DoublePulse(
    val attackAlpha: Double = 0.5,
    val releaseAlpha: Double = 0.05
) {
    var smoothed = 0.0

    fun reset() {
        smoothed = 0.0
    }

    fun update(value: Double): Double {
        val alpha = if (value > smoothed) attackAlpha else releaseAlpha
        smoothed += (value - smoothed) * alpha
        return smoothed
    }
}