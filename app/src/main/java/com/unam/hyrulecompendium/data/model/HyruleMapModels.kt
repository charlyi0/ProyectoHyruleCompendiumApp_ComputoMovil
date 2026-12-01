package com.unam.hyrulecompendium.data.model

import com.google.gson.annotations.SerializedName

// Respuesta de /v3/regions/all
data class RegionsResponse(
    @SerializedName("data")
    val data: List<HyruleRegion> = emptyList()
)

// Region del mapa de Breath of the Wild
data class HyruleRegion(
    @SerializedName("name")
    val name: String,
    @SerializedName("settlements")
    val settlements: List<String> = emptyList(),
    @SerializedName("shrines")
    val shrines: List<HyruleShrine> = emptyList(),
    @SerializedName("dlc_shrines")
    val dlcShrines: List<HyruleShrine> = emptyList()
)

// Santuario dentro de una region del mapa
data class HyruleShrine(
    @SerializedName("name")
    val name: String,
    @SerializedName("puzzle")
    val puzzle: String
)

// Coordenadas del pin sobre el mapa y su zona equivalente en el compendio
data class RegionMapPin(
    val xFraction: Float,
    val yFraction: Float,
    val compendiumZoneName: String
)

// Coordenadas y orden de las 15 regiones del mapa de BOTW
object HyruleMapMetadata {

    val regionOrder: List<String> = listOf(
        "great plateau",
        "central",
        "dueling peaks",
        "lanayru",
        "hateno",
        "lake",
        "faron",
        "gerudo",
        "wasteland",
        "ridgeland",
        "tabantha",
        "hebra",
        "woodland",
        "eldin",
        "akkala"
    )

    private val regionPins: Map<String, RegionMapPin> = mapOf(
        "great plateau" to RegionMapPin(0.42f, 0.67f, "Hyrule Field"),
        "central" to RegionMapPin(0.50f, 0.50f, "Hyrule Field"),
        "dueling peaks" to RegionMapPin(0.61f, 0.68f, "West Necluda"),
        "lanayru" to RegionMapPin(0.74f, 0.49f, "Lanayru Great Spring"),
        "hateno" to RegionMapPin(0.78f, 0.68f, "East Necluda"),
        "lake" to RegionMapPin(0.50f, 0.81f, "Lake Hylia"),
        "faron" to RegionMapPin(0.68f, 0.82f, "Faron Grasslands"),
        "gerudo" to RegionMapPin(0.28f, 0.63f, "Gerudo Highlands"),
        "wasteland" to RegionMapPin(0.20f, 0.82f, "Gerudo Desert"),
        "ridgeland" to RegionMapPin(0.33f, 0.45f, "Hyrule Ridge"),
        "tabantha" to RegionMapPin(0.18f, 0.44f, "Tabantha Frontier"),
        "hebra" to RegionMapPin(0.23f, 0.24f, "Hebra Mountains"),
        "woodland" to RegionMapPin(0.54f, 0.25f, "Great Hyrule Forest"),
        "eldin" to RegionMapPin(0.71f, 0.23f, "Eldin Canyon"),
        "akkala" to RegionMapPin(0.85f, 0.28f, "Akkala Highlands")
    )

    fun pinForRegion(regionName: String): RegionMapPin {
        return regionPins[regionName.trim().lowercase()]
            ?: RegionMapPin(0.50f, 0.50f, regionName)
    }
}
