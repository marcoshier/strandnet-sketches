package ui.views

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.Drawer
import ui.lib.UIElementImpl
import ui.lib.UIManager
import ui.lib.View
import ui.lib.ViewImpl
import ui.lib.ViewManager
import ui.widgets.Dropdown
import kotlin.getValue

class ParticleView: KoinComponent, ViewImpl(View.PARTICLES) {
    val uiManager: UIManager by inject()
    val viewManager: ViewManager by inject()

    inner class ParticleViewConfiguration: UIElementImpl() {
        val bounds = this@ParticleView.bounds.sub(0.0175, 0.0125, 0.4, 0.95)

        val sketches = listOf(

        )

        val dropdown = Dropdown(
            bounds.sub(0.025, 0.025, 0.95, 0.1),

        )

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