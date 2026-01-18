package lib

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class AssetDescriptor(
    val id: String,
    val name: String,
    val attributes: List<String>
)

@Serializable
data class Asset(
    val id: String,
    val name: String,
    val realm: String,
    val type: String,
    val attributes: Map<String, AssetAttribute>
)

@Serializable
data class AssetAttribute(
    val name: String,
    private val type: String,
    @SerialName("value")
    val valueStr: String? = null,
    val range: ClosedFloatingPointRange<Double> = 0.0..1.0,
    val timestamp: Long
) {

    val value: Double
        get() = getValueDouble()

    val normalized: Double
        get() = (value - range.start) / range.endInclusive

    fun getValueDouble(): Double {
        return when(getType()) {
            AttributeType.INT, AttributeType.DOUBLE -> valueStr?.toDouble() ?: 0.0
            AttributeType.BOOLEAN -> {
                val bool = valueStr?.toBooleanStrict() ?: false
                if (bool) 1.0 else 0.0
            }
            else -> 0.0
        }
    }

    fun getType(): AttributeType {
        return if (valueStr?.toIntOrNull() != null) {
            AttributeType.INT
        } else if (valueStr?.toDoubleOrNull() != null) {
            AttributeType.DOUBLE
        } else if (valueStr?.toBooleanStrictOrNull() != null) {
            AttributeType.BOOLEAN
        } else if (valueStr != "null"){
            AttributeType.STRING
        } else {
            AttributeType.OTHER_OR_NULL
        }
    }

}

enum class AttributeType {
    DOUBLE, INT, BOOLEAN, STRING, OTHER_OR_NULL
}

@Serializable
data class Snapshot(
    val timestamp: Long,
    val assets: List<Asset>
)

val assetDescriptors = listOf(
    AssetDescriptor(
        id = "4NlXMG1t2s8IyaKw8SPlF5",
        name = "Batterij GEMS",
        attributes = listOf(
            "energyExportTotal",
            "energyImportTotal",
            "energyLevel",
            "energyLevelPercentage",
            "power",
            "powerSetpoint",
            "batteryStatus"
        )
    ),
    AssetDescriptor(
        id = "2OsVh5S6CNsEqFrgfbkAw0",
        name = "Energie meter GEMS",
        attributes = listOf(
            "energyExportTotal",
            "energyImportTotal",
            "oilTemperature",
            "power",
            "tariffImportEnergy",
            "voltage1N",
            "voltage2N",
            "voltage3N",
            "powerImportMaxGopacs",
            "powerExportMaxGopacs"
        )
    ),
    AssetDescriptor(
        id = "6wmlwgDEYqLOAJDer1S2qM",
        name = "Zonnepanelen GEMS",
        attributes = listOf(
            "energyExportTotal",
            "power"
        )
    ),
    AssetDescriptor(
        id = "38AzyOEzlhXKUVD6GytW6U",
        name = "Verbruikers",
        attributes = listOf(
            "energyExportTotal",
            "energyImportTotal",
            "power"
        )
    ),
    AssetDescriptor(
        id = "VoeDWXVsmmruoUJNGjvksA",
        name = "Laadpunt 1",
        attributes = listOf(
            "energyImportTotal",
            "power",
            "powerSetpoint"
        )
    ),
    AssetDescriptor(
        id = "TcmZU5KducD4BQFJgXxXUM",
        name = "Laadpunt 2",
        attributes = listOf(
            "energyImportTotal",
            "power",
            "powerSetpoint"
        )
    ),
    AssetDescriptor(
        id = "XVCCmw4JDh4KihOWO6BveB",
        name = "Laadpunt 3",
        attributes = listOf(
            "energyImportTotal",
            "power",
            "powerSetpoint"
        )
    ),
    AssetDescriptor(
        id = "XIbvwnSXi33JmTdXMel9sl",
        name = "Laadpunt 4",
        attributes = listOf(
            "energyImportTotal",
            "power",
            "powerSetpoint"
        )
    ),
    AssetDescriptor(
        id = "2CT5ufqCqPBnlMYe37mVeX",
        name = "Meter Evenementen",
        attributes = listOf(
            "energyImportTotal",
            "power"
        )
    ),
    AssetDescriptor(
        id = "3Zqh4EIwHMZdfbjHJJqGyt",
        name = "Zonnepanelen Sun en Snacks",
        attributes = listOf(
            "energyExportTotal",
            "power",
            "powerForecast"
        )
    )
)