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
import org.openrndr.shape.LineSegment
import org.openrndr.shape.Rectangle
import ui.lib.DataModel
import ui.lib.State
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter


class Timeline(): KoinComponent, UIElementImpl() {
    val uiManager by inject<UIManager>()
    val program by inject<Program>()
    val drawer by inject<Drawer>()
    val data by inject<DataModel>()
    val state by inject<State>()

    val bounds = drawer.bounds.sub(0.0, 0.975, 0.825, 1.0)

    val start = data.snapshots.first().timestamp
    val end = data.snapshots.last().timestamp
    val duration = end - start

    var sliderPos = 0.0
        set(value) {
            field = value.coerceIn(0.0, 1.0)
            state.timestamp = (start + (field * duration).toLong()).coerceIn(start, end)
        }

    var dragging = false


    val plotBox = Rectangle(0.0, bounds.y - bounds.height, bounds.width * 1.0, bounds.height)
    val valuesX = data.snapshots.map { it.timestamp }

    val plot = Plot(plotBox, valuesX) { x ->
        data.getDeviation(state.asset, x as Long)
    }

    override fun draw() {

        if(!dragging) {
            sliderPos = (state.timestamp - start).toDouble() / duration
        }

        drawer.strokeWeight = 0.1
        drawer.stroke = ColorRGBa.WHITE
        drawer.fill = ColorRGBa.BLACK

        val rail = LineSegment(bounds.position(0.0, 0.5), bounds.position(1.0, 0.5))
        val railPos = rail.position(sliderPos)

        drawer.lineSegment(
            0.0, bounds.y,
            drawer.width * 1.0, bounds.y
        )
        drawer.rectangle(bounds)

        drawer.strokeWeight = 6.0
        drawer.lineSegment(
            railPos.x, bounds.y,
            railPos.x, bounds.y + bounds.dimensions.y
        )
        drawer.strokeWeight = 0.1

        drawer.fontMap = program.loadFont("data/fonts/default.otf", 16.0, contentScale = 2.0)
        drawer.fill = ColorRGBa.WHITE

        val dateTime = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(state.timestamp),
            ZoneId.systemDefault()
        ).format(
            DateTimeFormatter.ofPattern(
                "dd-MM-yyyy   HH:mm:ss"
            )
        )

        drawer.writer {
            box = drawer.bounds.sub(0.825, 0.975, 1.0, 1.0)
            horizontalAlign = 0.5
            verticalAlign = 0.5
            text(dateTime)
        }

        val pulseBox = Rectangle(
            bounds.width,
            plot.bounds.y,
            drawer.width - plot.bounds.width,
            plot.bounds.height
        )

        drawer.stroke = ColorRGBa.WHITE
        drawer.fill = null
        drawer.rectangle(pulseBox)

        drawer.fill = ColorRGBa.WHITE.opacify(
            plot.getYforX(sliderPos)
        )
        drawer.stroke = null
        drawer.rectangle(pulseBox)

    }

    init {
        actionBounds = bounds

        buttonDown.listen {
            it.cancelPropagation()
        }

        dragged.listen {
            if (!it.propagationCancelled) {
                dragging = true
                sliderPos = ((it.position.x - bounds.x) / bounds.width).coerceIn(0.0, 1.0)
            }
        }

        buttonUp.listen {
            if(!it.propagationCancelled) {
                dragging = false
            }
        }

        uiManager.register(this)
    }
}