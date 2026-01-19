package ui.widgets

import lib.charOrNull
import lib.isDigitStrict
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.KEY_BACKSPACE
import org.openrndr.Program
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.Drawer
import org.openrndr.draw.loadFont
import org.openrndr.extra.textwriter.writer
import org.openrndr.shape.Rectangle
import ui.lib.UIElementImpl
import ui.lib.UIManager
import kotlin.getValue
import kotlin.math.sign
import kotlin.math.sin

class IntInput(
    val bounds: Rectangle,
    val label: String,
    val default: Int = 0,
    manualDraw: Boolean = true
): KoinComponent, UIElementImpl() {
    val uiManager by inject<UIManager>()
    val program by inject<Program>()
    val drawer by inject<Drawer>()

    var value = default

    override fun draw() {

        if (focused) {
            drawer.stroke = null
            drawer.fill = ColorRGBa.GRAY.opacify(0.2)
            drawer.rectangle(bounds)
        }

        drawer.strokeWeight = if (focused) 0.5 else 0.01
        drawer.stroke = ColorRGBa.WHITE
        drawer.lineSegment(
            bounds.position(0.0, 1.0),
            bounds.position(1.0, 1.0),
        )

        drawer.stroke = null

        drawer.fill = ColorRGBa.WHITE.shade(0.5)
        drawer.fontMap = program.loadFont("data/fonts/default.otf", bounds.height / 3.25)
        drawer.text(label, bounds.position(0.0, -0.1))

        drawer.fill = ColorRGBa.WHITE
        drawer.fontMap = program.loadFont("data/fonts/default.otf", bounds.height / 2.5)
        drawer.writer {
            box = bounds
            horizontalAlign = 0.5
            verticalAlign = 0.6
            text("$value")

            val x = glyphOutput.rectangles.last().second.x

            if (focused) {
                drawer.strokeWeight = 0.001
                drawer.stroke = ColorRGBa.WHITE.opacify(sign(sin(program.seconds * 4.0)).coerceAtLeast(0.0))
                drawer.lineSegment(x + 10.0, box.y + box.height * 0.1, x + 10.0, box.y + box.height * 0.9)
            }
        }
    }

    init {
        manualDrawing = manualDraw
        actionBounds = bounds

        buttonDown.listen {
            it.cancelPropagation()
            uiManager.setKeyboardElement(this)
        }

        program.keyboard.keyUp.listen {
            if (!focused) return@listen

            val char = it.key.charOrNull()

            when {
                char.isDigitStrict() -> {
                    value = "$value${char!!.digitToInt()}".toInt()
                }

                it.key == KEY_BACKSPACE -> {
                    value = "$value".dropLast(1).toIntOrNull() ?: 0
                }
            }

        }

        uiManager.register(this)
    }

}