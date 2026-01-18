package ui.lib

import lib.decodeSnapshots
import lib.runningDeviation
import org.koin.core.component.KoinComponent

class DataModel(val resolution: Double = 1.0): KoinComponent {

    val snapshots = decodeSnapshots("data/recordings/recording-02-01-26.cbor", resolution).toList()

    fun getDeviation(assetIdx: Int, timestamp: Long): Double {
        return deviationMap[assetIdx]!![timestamp]!!
    }

    val deviationMap = buildMap {
        for ((assetIdx, asset) in snapshots[0].assets.withIndex()) {
            val attrValues = mutableListOf<List<Double>>()

            for (attr in asset.attributes) {
                val dev = snapshots.runningDeviation(assetIdx, attr.key)
                if (dev.isNotEmpty()) {
                    attrValues.add(dev)
                }
            }

            if (attrValues.isNotEmpty()) {
                put(assetIdx, buildMap {
                    snapshots.forEachIndexed { timestampIdx, snapshot ->
                        val summedDev = attrValues.sumOf { it[timestampIdx] } / attrValues.size
                        put(snapshot.timestamp, summedDev)
                    }
                })
            }
        }
    }

}