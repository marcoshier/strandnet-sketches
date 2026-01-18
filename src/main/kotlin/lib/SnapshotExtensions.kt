package lib

import kotlin.math.abs

fun List<Snapshot>.findClosest(timestamp: Long): Snapshot {
    val index = this.binarySearch { it.timestamp.compareTo(timestamp) }
    return if (index >= 0) {
        this[index]
    } else {
        val insertionPoint = -(index + 1)
        when {
            insertionPoint == 0 -> this[0]
            insertionPoint >= this.size -> this.last()
            else -> {
                val before = this[insertionPoint - 1]
                val after = this[insertionPoint]
                if (abs(timestamp - before.timestamp) <
                    abs(timestamp - after.timestamp)) {
                    before
                } else {
                    after
                }
            }
        }
    }
}
