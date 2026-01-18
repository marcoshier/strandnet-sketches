package ui.widgets

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.Program
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.Drawer
import org.openrndr.draw.isolated
import org.openrndr.draw.loadFont
import org.openrndr.extra.composition.Composition
import org.openrndr.extra.composition.composition
import org.openrndr.extra.shapes.bounds.bounds
import org.openrndr.extra.shapes.primitives.grid
import org.openrndr.extra.shapes.primitives.roundedRectangle
import org.openrndr.extra.shapes.primitives.toRounded
import org.openrndr.extra.svg.loadSVG
import org.openrndr.extra.textwriter.writer
import org.openrndr.shape.Rectangle
import ui.lib.DataModel
import ui.lib.State
import ui.lib.UIElementImpl
import ui.lib.UIManager
import ui.lib.View
import ui.lib.ViewManager
import kotlin.getValue

class ViewSelector: KoinComponent, UIElementImpl() {
    val uiManager by inject<UIManager>()
    val state by inject<State>()
    val program by inject<Program>()
    val drawer by inject<Drawer>()
    val data by inject<DataModel>()

    val bounds = Rectangle(drawer.width / 3.0 * 2.275, 6.0, 180.0, 28.0)

    inner class ViewButton(view: View, val box: Rectangle): UIElementImpl() {

        val icon = loadSVG("data/images/icons/ICON-${view.name}.svg")
        val shapes = icon.findShapes().map { it.shape }

        var hovered = true

        override fun draw() {
            hovered = program.mouse.position in box

            drawer.stroke = ColorRGBa.WHITE
            drawer.fill = if (hovered) ColorRGBa.WHITE else null
            drawer.roundedRectangle(box.toRounded(1.0))

            drawer.isolated {
                drawer.translate(box.center)
                drawer.scale(0.3)
                drawer.translate(-shapes.bounds.center)

                val color = if (hovered) ColorRGBa.BLACK else ColorRGBa.WHITE
                drawer.stroke = color
                drawer.fill = color

                drawer.shapes(shapes)
            }
        }

        init {
            actionBounds = box

            buttonDown.listen {
                it.cancelPropagation()
            }

            buttonUp.listen {
                state.view = view
            }

            uiManager.register(this)
        }
    }

    val buttonRects = bounds.grid(3, 1, gutterX = 10.0).flatten()

    val buttons = listOf(
        ViewButton(View.TEXT, buttonRects[0]),
        ViewButton(View.PLOT, buttonRects[1]),
        ViewButton(View.PARTICLES, buttonRects[2]),
    )

    init {
        uiManager.register(this)
    }

    override fun draw() {

        drawer.stroke = null
        drawer.fill = null
        drawer.rectangle(bounds)

        drawer.fill = ColorRGBa.WHITE.opacify(0.5)
        drawer.fontMap = program.loadFont("data/fonts/default.otf", 12.0, contentScale = 2.0)
        drawer.writer {
            box = bounds
            horizontalAlign = 1.35
            verticalAlign = 0.5
            text("VIEW")
        }

    }
}