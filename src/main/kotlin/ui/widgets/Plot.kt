package ui.widgets

import ui.lib.UIElementImpl
import ui.lib.UIManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.Drawer
import org.openrndr.extra.shapes.primitives.grid
import org.openrndr.math.Vector2
import org.openrndr.math.transforms.buildTransform
import org.openrndr.shape.Rectangle
import org.openrndr.shape.ShapeContour
import ui.lib.DataModel
import kotlin.getValue


class Plot(
    val bounds: Rectangle,
    val valuesX: List<Number>,
    val function: (Number) -> Double
): KoinComponent, UIElementImpl() {
    val uiManager by inject<UIManager>()
    val drawer by inject<Drawer>()
    val data by inject<DataModel>()

    val doubles = valuesX.map { it.toDouble() }
    val min = doubles.min()
    val max = doubles.max()

    val valuesY = valuesX.map { function(it) }
    val minY = valuesY.min()
    val maxY = valuesY.max()

    val positions = List(valuesX.size) {
        Vector2(
            (doubles[it] - min) / (max - min),
            (valuesY[it] - minY) / (maxY - minY)
        )
    }

    val contour = ShapeContour.fromPoints(
        ShapeContour
            .fromPoints(positions, false)
            .adaptivePositions(1.0),
        false
    )

    val grid = bounds.grid(40, 5).flatten()

    fun getYforX(x: Double): Double {
        return contour.position(x).y.coerceIn(0.0, 1.0)
    }

    override fun draw() {

        drawer.stroke = ColorRGBa.WHITE
        drawer.fill = ColorRGBa.BLACK
        drawer.rectangle(bounds)

        drawer.stroke = ColorRGBa.WHITE.opacify(0.025)
        drawer.strokeWeight = 0.001
        drawer.fill = null
        drawer.rectangles(grid)

        drawer.strokeWeight = 0.25
        drawer.stroke = ColorRGBa.WHITE
        drawer.contour(contour.transform(buildTransform {
            translate(bounds.x, bounds.y + bounds.height)
            scale(bounds.width, -bounds.height)
        }))

    }

    init {
        actionBounds = bounds
        uiManager.register(this)
    }
}
