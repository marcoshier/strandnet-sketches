package ui.widgets

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.Program
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.Drawer
import org.openrndr.draw.isolated
import org.openrndr.draw.loadFont
import org.openrndr.extra.shapes.bounds.bounds
import org.openrndr.extra.shapes.primitives.roundedRectangle
import org.openrndr.extra.shapes.primitives.toRounded
import org.openrndr.extra.textwriter.writer
import org.openrndr.shape.Rectangle
import org.openrndr.shape.Shape
import ui.lib.UIElementImpl
import ui.lib.UIManager

class Button(
    val id: String,
    val bounds: Rectangle,
    val icon: List<Shape> = listOf(),
    val label: () -> String = { id },
    val onClick: (String) -> Unit,
    manualDraw: Boolean = false
): KoinComponent, UIElementImpl() {
    val uiManager: UIManager by inject()
    val program: Program by inject()
    val drawer: Drawer by inject()

    var hovered = false

    override fun draw() {
        hovered = program.mouse.position in bounds

        drawer.stroke = ColorRGBa.WHITE
        drawer.fill = if (hovered) ColorRGBa.WHITE else null
        drawer.roundedRectangle(bounds.toRounded(1.0))

        if (icon.isNotEmpty()) {
            drawer.isolated {
                drawer.translate(this@Button.bounds.center)
                drawer.scale(0.3) // should be fit properly
                drawer.translate(-icon.bounds.center)

                val color = if (hovered) ColorRGBa.BLACK else ColorRGBa.WHITE
                drawer.stroke = color
                drawer.fill = color

                drawer.shapes(icon)
            }
        } else {
            drawer.fill = ColorRGBa.WHITE
            drawer.fontMap = program.loadFont("data/fonts/default.otf", bounds.height / 3.5, contentScale = 2.0)
            drawer.writer {
                box = bounds
                horizontalAlign = 0.5
                verticalAlign = 0.5
                text(label())
            }
        }
    }

    init {
        manualDrawing = manualDraw
        actionBounds = bounds

        buttonDown.listen {
            it.cancelPropagation()
        }

        buttonUp.listen {
            onClick(id)
        }

        uiManager.register(this)
    }
}