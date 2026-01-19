package ui.views

import lib.VizConfiguration
import lib.VizHost
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.color.ColorRGBa
import org.openrndr.extra.shapes.primitives.grid
import ui.lib.UIElementImpl
import ui.lib.UIManager
import ui.lib.View
import ui.lib.ViewImpl
import ui.lib.ViewManager
import ui.widgets.Button
import ui.widgets.Dropdown
import ui.widgets.IntInput
import viz.vizLibrary
import kotlin.getValue

class ParticleView: KoinComponent, ViewImpl(View.PARTICLES) {
    val uiManager: UIManager by inject()
    val viewManager: ViewManager by inject()
    val vizHost: VizHost by inject()

    inner class ParticleViewConfiguration: UIElementImpl() {
        val bounds = this@ParticleView.bounds.sub(0.0175, 0.0125, 0.4, 0.95)

        inner class WindowConfig() {
            val boxes = bounds
                .sub(0.05, 0.15, 0.95, 0.2)
                .grid(2, 1, gutterX = 40.0)
                .flatten()

            var displayIdx = 0

            val inputs = listOf(
                IntInput(boxes[0], "width", 1080),
                IntInput(boxes[1], "height", 1080),
            )

            val width: Int
                get() = inputs[0].value

            val height: Int
                get() = inputs[1].value
        }

        val windowConfig = WindowConfig()

        val vizDropdown = Dropdown(
            bounds.sub(0.025, 0.025, 0.975, 0.1),
            { vizLibrary },
            { it.name },
            { state.viz },
            { state.viz = it },
            manualDraw = true
        )

        val displayDropdown = Dropdown(
            bounds.sub(0.025, 0.25, 0.975, 0.3),
            { displays },
            { it.name ?: "no name" },
            { 0 },
            { windowConfig.displayIdx = it },
            manualDraw = true
        )

        val config
            get() = VizConfiguration(
                windowConfig.width,
                windowConfig.height,
                windowConfig.displayIdx
            )

        val runButton = Button(
            "run",
            bounds.sub(0.025, 0.925, 0.975, 0.975),
            label = { "RUN" },
            onClick = { vizHost.getOrRun(it, config) },
            manualDraw = true
        )

        override fun draw() {
            drawer.stroke = ColorRGBa.WHITE
            drawer.fill = ColorRGBa.BLACK
            drawer.rectangle(bounds)

            for (input in windowConfig.inputs) {
                input.draw()
            }

            vizDropdown.draw()
            runButton.draw()
            displayDropdown.draw()
        }

        init {
            manualDrawing = true
            uiManager.register(this)

            vizDropdown.zIndex = -1

            state.vizChanged.listen {

            }
        }
    }


    inner class ParticleSystemSettings: UIElementImpl() {
        val bounds = this@ParticleView.bounds.sub(0.4175, 0.0125, 0.98, 0.95)

        override fun draw() {
            drawer.stroke = ColorRGBa.WHITE
            drawer.fill = ColorRGBa.BLACK
            drawer.rectangle(bounds)
        }

        init {
            manualDrawing = true
            actionBounds = bounds

            uiManager.register(this)
        }
    }

    val configuration = ParticleViewConfiguration()
    val settings = ParticleSystemSettings()

    init {
        viewManager.register(this)
    }

    override fun draw() {
        configuration.draw()
        settings.draw()
    }

}