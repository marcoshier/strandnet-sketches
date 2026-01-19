package ui.lib

import lib.Asset
import lib.AttributeType
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.Program
import org.openrndr.draw.Drawer
import org.openrndr.internal.gl3.DisplayGLFW
import org.openrndr.shape.Rectangle
import kotlin.getValue


enum class View {
    TEXT, PLOT, PARTICLES
}

open class ViewImpl(val type: View): KoinComponent {
    val program by inject<Program>()
    val drawer by inject<Drawer>()
    val data by inject<DataModel>()
    val state by inject<State>()
    val displays by inject<List<DisplayGLFW>>()


    val bounds = Rectangle(
        0.0, 50.0, drawer.width * 1.0, drawer.height - (50.0 + drawer.height * 0.025)
    )
    val asset: Asset
        get() = state.snapshot.assets[state.asset]

    val numberAttrs
        get() = asset.attributes.entries.filter {
            it.value.getType() == AttributeType.INT ||
                    it.value.getType() == AttributeType.DOUBLE
        }

    val boolAttrs
        get() = asset.attributes.entries.filter {
            it.value.getType() == AttributeType.BOOLEAN
        }

    val stringAttrs
        get() = asset.attributes.entries.filter {
            it.value.getType() == AttributeType.STRING
        }

    val otherAttrs
        get() = asset.attributes.entries.filter {
            it.value.getType() == AttributeType.OTHER_OR_NULL
        }

    open fun draw() {}
}

class ViewManager: KoinComponent {
    val state: State by inject()

    val views = mutableListOf<ViewImpl>()

    fun register(el: ViewImpl) {
        views.add(el)
    }

    fun deregister(el: ViewImpl) {
        views.remove(el)
    }

    fun draw() {
        for (view in views) {
            if (view.type == state.view) {
                view.draw()
            }
        }
    }
}