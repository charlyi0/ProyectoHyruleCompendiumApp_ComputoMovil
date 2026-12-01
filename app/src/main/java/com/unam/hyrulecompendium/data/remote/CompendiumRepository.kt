package com.unam.hyrulecompendium.data.remote

import com.unam.hyrulecompendium.R
import com.unam.hyrulecompendium.data.model.CompendiumCategory
import com.unam.hyrulecompendium.data.model.CompendiumEntry
import com.unam.hyrulecompendium.data.model.HyruleMapMetadata
import com.unam.hyrulecompendium.data.model.HyruleRegion
import com.unam.hyrulecompendium.data.model.HyruleZoneSummary
import com.unam.hyrulecompendium.data.model.RecommendedEntryUi

// Repositorio con cache en memoria para las consultas a la API REST
class CompendiumRepository(
    private val api: CompendiumApiService = RetrofitClient.apiService,
    private val regionsApi: HyruleRegionsApiService = RetrofitClient.regionsApiService
) {
    private val categoryCache = mutableMapOf<String, List<CompendiumEntry>>()
    private val entryCache = mutableMapOf<Int, CompendiumEntry>()
    private var regionsCache: List<HyruleRegion>? = null

    suspend fun getEntriesByCategory(
        category: CompendiumCategory,
        forceRefresh: Boolean = false
    ): List<CompendiumEntry> {
        if (!forceRefresh) {
            categoryCache[category.apiPath]?.let { return it }
        }
        val entries = api.getEntriesByCategory(category.apiPath).data.sortedBy { it.id }
        categoryCache[category.apiPath] = entries
        entries.forEach { entryCache[it.id] = it }
        return entries
    }

    suspend fun loadAllEntries(forceRefresh: Boolean = false): Map<CompendiumCategory, List<CompendiumEntry>> {
        if (forceRefresh) {
            categoryCache.clear()
            entryCache.clear()
        }
        val result = mutableMapOf<CompendiumCategory, List<CompendiumEntry>>()
        for (category in CompendiumCategory.entries) {
            result[category] = getEntriesByCategory(category, forceRefresh)
        }
        return result
    }

    fun buildHyruleZones(allEntries: List<CompendiumEntry>): List<HyruleZoneSummary> {
        val grouped = linkedMapOf<String, MutableList<CompendiumEntry>>()
        allEntries.forEach { entry ->
            entry.commonLocations.orEmpty()
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals("Greater Hyrule", ignoreCase = true) }
                .forEach { location ->
                    grouped.getOrPut(location) { mutableListOf() }.add(entry)
                }
        }

        val iconicPriority = listOf(
            "Hyrule Field",
            "Gerudo Desert",
            "Eldin Canyon",
            "Lanayru Wetlands",
            "Akkala Highlands",
            "Faron Grasslands",
            "Hebra Mountains",
            "West Necluda",
            "East Necluda",
            "Great Hyrule Forest",
            "Hyrule Castle",
            "Tabantha Frontier",
            "Gerudo Highlands",
            "Death Mountain"
        )

        val priorityMap = iconicPriority.withIndex().associate { it.value.lowercase() to it.index }

        return grouped.entries
            .filter { it.value.size >= 4 }
            .sortedWith(
                compareBy<Map.Entry<String, MutableList<CompendiumEntry>>> {
                    priorityMap[it.key.lowercase()] ?: Int.MAX_VALUE
                }.thenByDescending { it.value.size }
            )
            .take(12)
            .map { (zoneName, entries) ->
                HyruleZoneSummary(
                    name = zoneName,
                    entries = entries.distinctBy { it.id }
                )
            }
    }

    suspend fun getEntryById(
        entryId: Int,
        forceRefresh: Boolean = false
    ): CompendiumEntry {
        if (!forceRefresh) {
            entryCache[entryId]?.let { return it }
        }
        val entry = api.getEntryByIdOrName(entryId.toString()).data
        entryCache[entry.id] = entry
        return entry
    }

    suspend fun getRecommendedEntries(): List<RecommendedEntryUi> {
        val masterSword = api.getEntryByIdOrName("master_sword").data.also { entryCache[it.id] = it }
        val whiteHorse = api.getEntryByIdOrName("3").data.also { entryCache[it.id] = it }
        val hylianShield = api.getEntryByIdOrName("hylian_shield").data.also { entryCache[it.id] = it }

        return listOf(
            RecommendedEntryUi(
                entry = masterSword,
                tagRes = R.string.rec_tag_sacred_weapon,
                fallbackNameRes = R.string.rec_master_sword_name,
                fallbackStatRes = R.string.rec_master_sword_stat,
                fallbackSubtitleRes = R.string.rec_master_sword_desc
            ),
            RecommendedEntryUi(
                entry = whiteHorse,
                tagRes = R.string.rec_tag_royal_steed,
                fallbackNameRes = R.string.rec_white_horse_name,
                fallbackStatRes = R.string.rec_white_horse_stat,
                fallbackSubtitleRes = R.string.rec_white_horse_desc
            ),
            RecommendedEntryUi(
                entry = hylianShield,
                tagRes = R.string.rec_tag_royal_defense,
                fallbackNameRes = R.string.rec_hylian_shield_name,
                fallbackStatRes = R.string.rec_hylian_shield_stat,
                fallbackSubtitleRes = R.string.rec_hylian_shield_desc
            )
        )
    }

    suspend fun getHyruleRegions(forceRefresh: Boolean = false): List<HyruleRegion> {
        if (!forceRefresh) {
            regionsCache?.let { return it }
        }
        val orderMap = HyruleMapMetadata.regionOrder.withIndex().associate { it.value to it.index }
        val regions = regionsApi.getAllRegions().data.sortedWith(
            compareBy<HyruleRegion> {
                orderMap[it.name.trim().lowercase()] ?: Int.MAX_VALUE
            }.thenBy { it.name.lowercase() }
        )
        regionsCache = regions
        return regions
    }
}
