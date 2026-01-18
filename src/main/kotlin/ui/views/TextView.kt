package ui.views

import lib.AssetAttribute
import org.koin.core.component.inject
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.loadFont
import org.openrndr.extra.textwriter.writer
import org.openrndr.shape.Rectangle
import ui.lib.DoublePulse
import ui.lib.View
import ui.lib.ViewImpl
import ui.lib.ViewManager

class TextView(): ViewImpl(View.TEXT) {
    val viewManager: ViewManager by inject()

    val pulses = List(60) { DoublePulse() }

    init {
        viewManager.register(this)

        state.assetChanged.listen {
            pulses.onEach { it.reset() }
        }
    }

    override fun draw() {

        var y = bounds.y + 20.0
        var i = 0

        fun drawAttribute(rect: Rectangle, key: String, value: AssetAttribute) {
            pulses[i].update(value.normalized)

            if (key.isNotEmpty() && key.isNotBlank()) {
                val bbox = rect.offsetEdges(-10.0, 0.0).scaledBy(0.98, 1.0, 1.0, 0.5)

                drawer.writer {
                    box = bbox
                    horizontalAlign = 0.0
                    verticalAlign = 0.5
                    text(key)
                }

                drawer.lineSegment(bbox.position(0.0, 1.0), bbox.position(1.0, 1.0))

                drawer.stroke = null
                drawer.fill = ColorRGBa.WHITE.opacify(pulses[i].smoothed)
                drawer.circle(bbox.position(-0.015, 0.5), bbox.height / 20.0)
            }

            drawer.fill = ColorRGBa.WHITE
            drawer.writer {
                box = rect.offsetEdges(-10.0, 0.0)
                horizontalAlign = 1.0
                verticalAlign = 0.5
                text(value.value.toString())
            }
        }

        for (attr in numberAttrs) {
            val (key, value) = attr

            val box = Rectangle(0.0, y, drawer.width * 1.0, 32.0)

            drawer.fill = ColorRGBa.WHITE
            drawer.fontMap = program.loadFont("data/fonts/default.otf", box.height / 1.75, contentScale = 2.0)

            drawer.stroke = ColorRGBa.WHITE.opacify(0.1)
            drawer.strokeWeight = 0.01

            drawAttribute(box, key, value)
            y += box.height
            i++
        }

        y += 20.0

        for (attr in boolAttrs) {
            val (key, value) = attr

            val box = Rectangle(0.0, y, drawer.width * 1.0, 18.0)

            drawer.fill = ColorRGBa.WHITE.opacify(0.4)
            drawer.fontMap = program.loadFont("data/fonts/default.otf", box.height / 1.5, contentScale = 2.0)

            drawer.stroke = ColorRGBa.WHITE.opacify(0.1)
            drawer.strokeWeight = 0.01

            drawAttribute(box, key, value)
            y += box.height
            i++
        }

        y += 15.0

        for (attr in stringAttrs) {
            val (key, value) = attr

            val box = Rectangle(0.0, y, drawer.width * 1.0, 18.0)

            drawer.fill = ColorRGBa.WHITE.opacify(0.4)
            drawer.fontMap = program.loadFont("data/fonts/default.otf", box.height / 1.5, contentScale = 2.0)

            drawer.stroke = ColorRGBa.WHITE.opacify(0.1)
            drawer.strokeWeight = 0.01

            drawAttribute(box, key, value)
            y += box.height
            i++

        }

        y += 15.0

        for (attr in otherAttrs) {
            val (key, value) = attr

            val box = Rectangle(0.0, y, drawer.width * 1.0, 14.0)

            drawer.fill = ColorRGBa.WHITE.opacify(0.2)
            drawer.fontMap = program.loadFont("data/fonts/default.otf", box.height / 1.0, contentScale = 2.0)

            drawer.stroke = ColorRGBa.WHITE.opacify(0.1)
            drawer.strokeWeight = 0.01

            drawAttribute(box, key, value)
            y += box.height
            i++

        }

    }
}