package com.unam.hyrulecompendium.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.google.gson.annotations.SerializedName
import com.unam.hyrulecompendium.R

// Respuesta de la API para una categoria completa
data class CategoryResponse(
    @SerializedName("data")
    val data: List<CompendiumEntry> = emptyList()
)

// Respuesta de la API para el detalle de una entrada
data class EntryResponse(
    @SerializedName("data")
    val data: CompendiumEntry
)

// Entrada individual del Compendio de Hyrule (API v3)
data class CompendiumEntry(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("image")
    val image: String,
    @SerializedName("common_locations")
    val commonLocations: List<String>? = null,
    @SerializedName("drops")
    val drops: List<String>? = null,
    @SerializedName("dlc")
    val dlc: Boolean = false,
    @SerializedName("properties")
    val properties: EntryProperties? = null,
    @SerializedName("cooking_effect")
    val cookingEffect: String? = null,
    @SerializedName("hearts_recovered")
    val heartsRecovered: Float? = null,
    @SerializedName("edible")
    val edible: Boolean? = null
)

// Propiedades de combate para armas, arcos y escudos
data class EntryProperties(
    @SerializedName("attack")
    val attack: Int? = null,
    @SerializedName("defense")
    val defense: Int? = null,
    @SerializedName("effect")
    val effect: String? = null,
    @SerializedName("type")
    val type: String? = null
)

// Categorias principales del Compendio
enum class CompendiumCategory(
    val apiPath: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
    @param:StringRes val defaultCountRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    CREATURES(
        apiPath = "creatures",
        titleRes = R.string.cat_creatures_title,
        subtitleRes = R.string.cat_creatures_subtitle,
        defaultCountRes = R.string.cat_creatures_count_default,
        iconRes = R.drawable.ic_cat_creatures
    ),
    EQUIPMENT(
        apiPath = "equipment",
        titleRes = R.string.cat_equipment_title,
        subtitleRes = R.string.cat_equipment_subtitle,
        defaultCountRes = R.string.cat_equipment_count_default,
        iconRes = R.drawable.ic_cat_equipment
    ),
    MATERIALS(
        apiPath = "materials",
        titleRes = R.string.cat_materials_title,
        subtitleRes = R.string.cat_materials_subtitle,
        defaultCountRes = R.string.cat_materials_count_default,
        iconRes = R.drawable.ic_cat_materials
    ),
    MONSTERS(
        apiPath = "monsters",
        titleRes = R.string.cat_monsters_title,
        subtitleRes = R.string.cat_monsters_subtitle,
        defaultCountRes = R.string.cat_monsters_count_default,
        iconRes = R.drawable.ic_cat_monsters
    ),
    TREASURE(
        apiPath = "treasure",
        titleRes = R.string.cat_treasures_title,
        subtitleRes = R.string.cat_treasures_subtitle,
        defaultCountRes = R.string.cat_treasures_count_default,
        iconRes = R.drawable.ic_cat_treasure
    );

    companion object {
        fun fromApiName(value: String): CompendiumCategory {
            return entries.firstOrNull {
                it.apiPath.equals(value.trim(), ignoreCase = true)
            } ?: CREATURES
        }
    }
}

// Agrupacion de entradas por zona de common_locations
data class HyruleZoneSummary(
    val name: String,
    val entries: List<CompendiumEntry>
)

// Elemento recomendado mostrado en el inicio
data class RecommendedEntryUi(
    val entry: CompendiumEntry,
    @param:StringRes val tagRes: Int,
    @param:StringRes val fallbackNameRes: Int,
    @param:StringRes val fallbackStatRes: Int,
    @param:StringRes val fallbackSubtitleRes: Int
)
