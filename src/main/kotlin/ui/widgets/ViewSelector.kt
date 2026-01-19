package ui.widgets

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.Program
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.Drawer
import org.openrndr.draw.loadFont
import org.openrndr.extra.shapes.primitives.grid
import org.openrndr.extra.svg.loadSVG
import org.openrndr.extra.textwriter.writer
import org.openrndr.shape.Rectangle
import ui.lib.DataModel
import ui.lib.State
import ui.lib.UIElementImpl
import ui.lib.UIManager
import ui.lib.View
import java.io.File
import kotlin.getValue

class ViewSelector: KoinComponent, UIElementImpl() {
    val uiManager by inject<UIManager>()
    val state by inject<State>()
    val program by inject<Program>()
    val drawer by inject<Drawer>()
    val data by inject<DataModel>()

    val bounds = Rectangle(drawer.width / 3.0 * 2.275, 6.0, 180.0, 28.0)

    val buttonRects = bounds.grid(3, 1, gutterX = 10.0).flatten()
    val icons = File("data/images/icons")
        .listFiles()
        .filter { it.extension == "svg" }
        .associate { it.nameWithoutExtension.substringAfter("ICON-") to loadSVG(it) }
        .mapValues { it.value.findShapes().map { it.shape } }

    init {
        uiManager.register(this)

        Button("text", buttonRects[0], icons["TEXT"]!!,
            onClick = { state.view = View.TEXT }
        )

        Button("plot", buttonRects[1], icons["PLOT"]!!,
            onClick = { state.view = View.PLOT }
        )

        Button("particles", buttonRects[2], icons["PARTICLES"]!!,
            onClick = { state.view = View.PARTICLES }
        )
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