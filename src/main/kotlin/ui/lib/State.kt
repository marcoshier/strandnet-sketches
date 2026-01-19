package ui.lib

import lib.Snapshot
import lib.Viz
import lib.findClosest
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.openrndr.events.Event

class State: KoinComponent {
    val data by inject<DataModel>()

    var timestamp = data.snapshots.first().timestamp
    val snapshot: Snapshot
        get() = data.snapshots.findClosest(timestamp)

    var asset = 0
        set(value) {
            if (field != value) {
                field = value
                assetChanged.trigger(value)
            }
        }

    val assetChanged = Event<Int>("asset-changed")


    var view = View.PARTICLES
        set(value) {
            if (field != value) {
                field = value
                viewChanged.trigger(value)
            }
        }

    val viewChanged = Event<View>("view-changed")


    var viz: Int = 0
        set(value) {
            if (field != value) {
                field = value
                vizChanged.trigger(value)
            }
        }

    val vizChanged = Event<Int>("viz-changed")

}