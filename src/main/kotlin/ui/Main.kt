package ui

import lib.Asset
import ui.lib.UIManager
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.openrndr.WindowMultisample
import org.openrndr.application
import org.openrndr.color.ColorRGBa
import org.openrndr.math.IntVector2
import org.openrndr.math.Vector2
import org.openrndr.shape.Rectangle
import ui.lib.DataModel
import ui.lib.State
import ui.lib.ViewManager
import ui.views.ParticleView
import ui.views.PlotView
import ui.views.TextView
import ui.widgets.Dropdown
import ui.widgets.Timeline
import ui.widgets.ViewSelector
import kotlin.math.sin

fun main() {
    application {
        configure {
            width = 1080
            height = 1080
            windowAlwaysOnTop = true
            multisample = WindowMultisample.SampleCount(32)
        }

        program {

            val koin = startKoin {
                modules(
                    module {
                        single { this@program }
                        single { drawer }
                    },
                    module(createdAtStart = true) {
                        single { DataModel(resolution = 0.01) }
                        single { State() }
                    },
                    module {
                        single { UIManager() }
                        single { ViewManager() }
                    },
                    module(createdAtStart = true) {
                        single { Timeline() }
                        single {
                            Dropdown(
                                Rectangle(60.0, 0.0, 300.0, 40.0),
                                { get<State>().snapshot.assets },
                                { it.name },
                                { get<State>().asset }
                            )
                        }
                        single { ViewSelector() }
                    },
                    module(createdAtStart = true) {
                        single { TextView() }
                        single { PlotView() }
                        single { ParticleView() }
                    }
                )
            }.koin


            val ui = koin.get<UIManager>()

            extend {
//                this.window.position = Vector2(sin(seconds) * width / 2.0 + width / 2.0, 0.0)
//                this.window.size = Vector2(10.0, 10.0) * sin(seconds) * 30.0 + 30.0


                drawer.clear(ColorRGBa.BLACK)
                drawer.strokeWeight = 0.01
                drawer.stroke = ColorRGBa.WHITE
                drawer.lineSegment(0.0, 40.0, width * 1.0, 40.0)

                for (el in ui.elements) {
                    if (!el.manualDrawing) {
                        el.draw()
                    }
                }

                koin.get<ViewManager>().draw()

            }
        }
    }
}