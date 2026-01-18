package lib

import kotlin.math.absoluteValue

fun List<Snapshot>.runningDeviation(assetIdx: Int, attributeId: String): List<Double> {
    return mapIndexedNotNull { i, it ->
        val i0 = i
        val i1 = (i - 1).coerceAtLeast(0)
        val dt = (this[i0].timestamp - this[i1].timestamp).coerceAtLeast(1L)
        val a0 = this[i0].assets[assetIdx].attributes[attributeId]!!
        val a1 = this[i1].assets[assetIdx].attributes[attributeId]!!

        require(dt != 0L) { "duplicate timestamp" }

        fun String?.isNumber(): Boolean {
            return this != null && (
                    this.toDoubleOrNull() != null ||
                            this.toIntOrNull() != null
                    )
        }

        if (!a0.valueStr.isNumber() || !a1.valueStr.isNumber())
            return@mapIndexedNotNull null

        val da = a0.value!!.toDouble() - a1.value!!.toDouble()
        val dev = da.absoluteValue / dt
        dev
    }
}