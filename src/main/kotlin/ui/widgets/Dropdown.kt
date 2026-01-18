package ui.widgets

import ui.lib.UIElementImpl
import ui.lib.UIManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.Program
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.Drawer
import org.openrndr.draw.loadFont
import org.openrndr.extra.textwriter.writer
import org.openrndr.math.Vector2
import org.openrndr.shape.Rectangle
import ui.lib.DataModel
import ui.lib.State
import kotlin.getValue


class Dropdown<T>(
    val bounds: Rectangle,
    val entries: () -> List<T>,
    val label: (T) -> String,
    val current: () -> Int,
    manualDraw: Boolean = false
): KoinComponent, UIElementImpl() {
    val uiManager by inject<UIManager>()
    val program by inject<Program>()
    val drawer by inject<Drawer>()
    val data by inject<DataModel>()
    val state by inject<State>()

    var open = false

    init {
        manualDrawing = manualDraw
        actionBounds = bounds

        buttonDown.listen {
            it.cancelPropagation()
        }

        buttonUp.listen {
            if (open) {
                val idx = findTarget(it.position)
                state.asset = idx
            }
            open = !open
        }

        uiManager.register(this)
    }

    fun findTarget(pos: Vector2): Int {
        val y = pos.y - actionBounds.y
        val t = y / actionBounds.height
        return (t * state.snapshot.assets.size).toInt()
    }

    override fun draw() {


        drawer.fill = ColorRGBa.WHITE.opacify(0.5)
        drawer.fontMap = program.loadFont("data/fonts/default.otf", 12.0, contentScale = 2.0)
        drawer.writer {
            box = Rectangle(0.0, 0.0, 60.0, bounds.height)
            horizontalAlign = 0.5
            verticalAlign = 0.5
            text("ASSET")
        }

        val list = entries()
        val current = current()
        val currentLabel = label(list[current])

        drawer.fill = ColorRGBa.WHITE
        drawer.fontMap = program.loadFont("data/fonts/default.otf", 20.0, contentScale = 2.0)

        drawer.writer {
            box = Rectangle(actionBounds.x, actionBounds.y, actionBounds.width,  bounds.height)
            horizontalAlign = 0.0
            verticalAlign = 0.5
            text(currentLabel)
        }

        val containerHeight = if (open)  bounds.height * list.size else bounds.height
        val containerBox = Rectangle(
            bounds.x, bounds.y, bounds.width, containerHeight
        )

        actionBounds = containerBox
        drawer.stroke = ColorRGBa.WHITE
        drawer.fill  = ColorRGBa.BLACK
        drawer.rectangle(containerBox)

        drawer.fill = ColorRGBa.WHITE
        drawer.writer {
            box = Rectangle(actionBounds.x + 15.0, actionBounds.y, actionBounds.width, bounds.height)
            horizontalAlign = 0.0
            verticalAlign = 0.5
            text(currentLabel)
        }

        if(open) {
            val target = findTarget(program.mouse.position)

            for ((j, entry) in (list - list[current]).withIndex()) {
                val r = Rectangle(
                    actionBounds.x,
                    actionBounds.y +  bounds.height + j * bounds.height,
                    actionBounds.width,
                    bounds.height
                )

                drawer.fill = ColorRGBa.WHITE

                if (target == (j + 1)) {
                    drawer.stroke = null
                    drawer.fill = ColorRGBa.WHITE.opacify(0.65)
                    drawer.rectangle(r)
                    drawer.fill = ColorRGBa.BLACK
                }

                drawer.writer {
                    box = r.copy(corner = Vector2(r.x + 15.0, r.y))
                    horizontalAlign = 0.0
                    verticalAlign = 0.5
                    text(label(entry))
                }
            }
        }
    }
}