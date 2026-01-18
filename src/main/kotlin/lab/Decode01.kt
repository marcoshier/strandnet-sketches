package lab

import lib.decodeSnapshots
import org.openrndr.application
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.loadFont
import org.openrndr.extra.shapes.primitives.grid
import org.openrndr.extra.textwriter.writer
import org.openrndr.math.Vector2

fun main() {
    application {
        configure {
            width = 1280
            height = 720
        }

        program {

            val snapshots = decodeSnapshots("data/recordings/recording-02-01-26.cbor").toList()

            val grid = drawer.bounds
                .offsetEdges(-30.0)
                .grid(5, 2)
                .flatten()


            extend {

                drawer.strokeWeight = 0.01
                drawer.fontMap = loadFont("data/fonts/default.otf", 15.0)


                val t = (mouse.position.x / width).coerceIn(0.0, 1.0)
                val idx = (t * snapshots.lastIndex).toInt()

                snapshots[idx].assets.forEachIndexed { i, asset ->
                    val ibox = grid[i].offsetEdges(-15.0)

                    drawer.stroke = null
                    drawer.fill = ColorRGBa.WHITE
                    drawer.text("NAME: ${asset.name}", ibox.corner + Vector2(0.0, 20.0))
                    drawer.text("TYPE: ${asset.type}", ibox.corner + Vector2(0.0, 37.0))

                    val attrs = asset.attributes.entries


                    val attrBox = ibox.sub(0.0, 0.18, 1.0, 1.2)
                    val attrGrid = attrBox
                        .grid(1, 32)
                        .flatten()
                        .take(attrs.size)

                    for ((j, attr) in attrs.withIndex()) {
                        val jbox = attrGrid[j]
                        val (key, value) = attr

                        drawer.writer {
                            box = jbox
                            horizontalAlign = 0.0
                            text(value.name)
                        }

                        drawer.writer {
                            box = jbox
                            horizontalAlign = 1.0
                            text(value.value.toString())
                        }
                    }
                }



            }
        }
    }
}