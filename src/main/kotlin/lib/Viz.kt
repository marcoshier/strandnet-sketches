package lib

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.ApplicationWindow
import org.openrndr.Fullscreen
import org.openrndr.Program
import org.openrndr.WindowConfiguration
import org.openrndr.math.IntVector2
import org.openrndr.window
import viz.particles01

class Viz(val name: String)

class VizHost(): KoinComponent {
    val mainProgram by inject<Program>()
    var window: ApplicationWindow? = null

    fun getOrRun(id: String, config: VizConfiguration) {
        if (window == null) {
            val pos = if (config.displayIdx != 0) {
                IntVector2.ZERO
            } else {
                val mainWindowPos = mainProgram.window.position.toInt()
                val newWindowOffs = IntVector2(mainProgram.width, 0)

                mainWindowPos + newWindowOffs
            }

            println(config)

            window = mainProgram.window(
                WindowConfiguration(
                    id,
                    pos,
                    config.windowWidth,
                    config.windowHeight,
                    alwaysOnTop = true,
                    hideDecorations = true,
                    fullscreen = Fullscreen.DISABLED
                )
            ) { particles01() }
        }
    }

    init {

    }
}

data class VizConfiguration(
    val windowWidth: Int,
    val windowHeight: Int,
    val displayIdx: Int
)

fun viz(name: String): Viz {
    return Viz(name)
}