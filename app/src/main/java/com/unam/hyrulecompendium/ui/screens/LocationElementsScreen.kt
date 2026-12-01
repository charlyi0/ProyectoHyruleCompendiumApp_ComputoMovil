package com.unam.hyrulecompendium.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unam.hyrulecompendium.R
import com.unam.hyrulecompendium.data.model.CompendiumCategory
import com.unam.hyrulecompendium.data.model.CompendiumEntry
import com.unam.hyrulecompendium.data.model.MonsterStatsProvider
import com.unam.hyrulecompendium.ui.components.CompendiumCategoryDropdownButton
import com.unam.hyrulecompendium.ui.components.ErrorStateView
import com.unam.hyrulecompendium.ui.components.HeroCircleActionContainer
import com.unam.hyrulecompendium.ui.components.HyruleDarkHeroHeader
import com.unam.hyrulecompendium.ui.components.HyruleWallpaperBackground
import com.unam.hyrulecompendium.ui.components.LoadingStateView
import com.unam.hyrulecompendium.ui.components.MonsterEntryGridCard
import com.unam.hyrulecompendium.ui.components.MonsterEntryListCard
import com.unam.hyrulecompendium.ui.components.ParchmentEntryGridCard
import com.unam.hyrulecompendium.ui.components.ParchmentEntryListCard
import com.unam.hyrulecompendium.ui.components.realmAccentFor
import com.unam.hyrulecompendium.ui.components.toDisplayTitle
import com.unam.hyrulecompendium.ui.theme.CardWhite
import com.unam.hyrulecompendium.ui.theme.InkBrownMuted
import com.unam.hyrulecompendium.ui.theme.MonsterCardCream
import com.unam.hyrulecompendium.ui.theme.MonsterHpBadgeGold
import com.unam.hyrulecompendium.ui.theme.ParchmentBorderGold
import com.unam.hyrulecompendium.ui.theme.ParchmentCard
import com.unam.hyrulecompendium.ui.theme.SpotlightBgDark
import com.unam.hyrulecompendium.ui.theme.SpotlightButtonGold
import com.unam.hyrulecompendium.viewmodel.CompendiumViewModel
import com.unam.hyrulecompendium.viewmodel.UiState

// Pantalla que filtra todas las entradas del Compendio pertenecientes a una zona
@Composable
fun LocationElementsScreen(
    locationName: String,
    viewModel: CompendiumViewModel,
    onBackClick: () -> Unit,
    onCategorySelected: (CompendiumCategory) -> Unit,
    onOpenMap: () -> Unit,
    onEntrySelected: (entryId: Int, categoryApiName: String) -> Unit
) {
    val allEntries by viewModel.allEntries.collectAsStateWithLifecycle()
    val zonesState by viewModel.zonesState.collectAsStateWithLifecycle()

    LaunchedEffect(locationName) {
        if (allEntries.isEmpty() && zonesState !is UiState.Loading) {
            viewModel.loadAllCompendiumOverview(forceRefresh = false)
        }
    }

    val matchingEntries = remember(allEntries, locationName) {
        val target = locationName.trim()
        allEntries.filter { entry ->
            entry.commonLocations.orEmpty().any { loc ->
                loc.trim().equals(target, ignoreCase = true)
            }
        }.sortedBy { it.id }
    }

    var selectedCategoryApi by rememberSaveable(locationName) { mutableStateOf<String?>(null) }
    var isGridView by rememberSaveable(locationName) { mutableStateOf(false) }

    val categoryCountsInZone = remember(matchingEntries) {
        CompendiumCategory.entries.mapNotNull { category ->
            val count = matchingEntries.count {
                it.category.equals(category.apiPath, ignoreCase = true)
            }
            if (count > 0) category to count else null
        }
    }

    val displayedEntries = remember(matchingEntries, selectedCategoryApi) {
        val filterApi = selectedCategoryApi
        if (filterApi == null) {
            matchingEntries
        } else {
            matchingEntries.filter {
                it.category.equals(filterApi, ignoreCase = true)
            }
        }
    }

    val heroEyebrow = stringResource(
        R.string.hero_eyebrow_with_count_format,
        stringResource(R.string.location_screen_badge),
        matchingEntries.size
    )

    HyruleWallpaperBackground(
        scrimTopAlpha = 0.86f,
        scrimBottomAlpha = 0.95f
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HyruleDarkHeroHeader(
                eyebrow = heroEyebrow,
                title = locationName,
                onBackClick = onBackClick,
                trailingActions = {
                    HeroCircleActionContainer {
                        IconButton(
                            onClick = {
                                isGridView = !isGridView
                                viewModel.playSelectionSfx()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (isGridView) {
                                    Icons.AutoMirrored.Rounded.ViewList
                                } else {
                                    Icons.Rounded.GridView
                                },
                                contentDescription = stringResource(
                                    if (isGridView) {
                                        R.string.cd_switch_to_list_view
                                    } else {
                                        R.string.cd_switch_to_grid_view
                                    }
                                ),
                                tint = SpotlightButtonGold,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    HeroCircleActionContainer {
                        IconButton(
                            onClick = { viewModel.loadAllCompendiumOverview(forceRefresh = true) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh_data),
                                tint = SpotlightButtonGold,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    HeroCircleActionContainer {
                        CompendiumCategoryDropdownButton(
                            currentCategory = null,
                            iconTint = SpotlightButtonGold,
                            onCategorySelected = { category ->
                                viewModel.playSelectionSfx()
                                onCategorySelected(category)
                            },
                            onOpenMap = {
                                viewModel.playSelectionSfx()
                                onOpenMap()
                            }
                        )
                    }
                }
            )

            if (matchingEntries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LocationCategoryFilterRow(
                    totalCount = matchingEntries.size,
                    categoryCounts = categoryCountsInZone,
                    selectedCategoryApi = selectedCategoryApi,
                    onSelectCategory = { apiPath ->
                        selectedCategoryApi = apiPath
                        viewModel.playSelectionSfx()
                    }
                )
            }

            when {
                allEntries.isEmpty() && zonesState is UiState.Loading -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    LoadingStateView(modifier = Modifier.weight(1f))
                }
                allEntries.isEmpty() && zonesState is UiState.Error -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    ErrorStateView(
                        error = zonesState as UiState.Error,
                        onRetry = { viewModel.loadAllCompendiumOverview(forceRefresh = true) },
                        modifier = Modifier.weight(1f)
                    )
                }
                displayedEntries.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.location_empty_state),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBrownMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                !isGridView -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = displayedEntries,
                            key = { "loc_list_${it.id}" }
                        ) { entry ->
                            val categoryEnum = CompendiumCategory.fromApiName(entry.category)
                            val categoryLabel = stringResource(categoryEnum.titleRes)
                            val onEntryClick = {
                                viewModel.playSelectionSfx()
                                onEntrySelected(entry.id, entry.category)
                            }

                            if (categoryEnum == CompendiumCategory.MONSTERS) {
                                MonsterEntryListCard(
                                    entry = entry,
                                    categoryLabel = categoryLabel,
                                    onClick = onEntryClick
                                )
                            } else {
                                ParchmentEntryListCard(
                                    entry = entry,
                                    categoryLabel = categoryLabel,
                                    categoryAccent = realmAccentFor(categoryEnum),
                                    onClick = onEntryClick
                                )
                            }
                        }
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = displayedEntries,
                            key = { "loc_entry_${it.id}" }
                        ) { entry ->
                            LocationEntryGridItem(
                                entry = entry,
                                onClick = {
                                    viewModel.playSelectionSfx()
                                    onEntrySelected(entry.id, entry.category)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationCategoryFilterRow(
    totalCount: Int,
    categoryCounts: List<Pair<CompendiumCategory, Int>>,
    selectedCategoryApi: String?,
    onSelectCategory: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "filter_all") {
            val isAllSelected = selectedCategoryApi == null
            Surface(
                onClick = { onSelectCategory(null) },
                shape = RoundedCornerShape(10.dp),
                color = if (isAllSelected) SpotlightBgDark else ParchmentCard,
                border = BorderStroke(
                    1.dp,
                    if (isAllSelected) SpotlightButtonGold else ParchmentBorderGold
                )
            ) {
                Text(
                    text = stringResource(R.string.location_filter_all_format, totalCount),
                    color = if (isAllSelected) SpotlightButtonGold else InkBrownMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        items(
            items = categoryCounts,
            key = { "filter_${it.first.apiPath}" }
        ) { (category, count) ->
            val isSelected = selectedCategoryApi.equals(category.apiPath, ignoreCase = true)
            val accent = realmAccentFor(category)
            val categoryTitle = stringResource(category.titleRes)

            Surface(
                onClick = { onSelectCategory(category.apiPath) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) accent else ParchmentCard,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) accent else ParchmentBorderGold
                )
            ) {
                Text(
                    text = stringResource(
                        R.string.location_filter_category_format,
                        categoryTitle,
                        count
                    ),
                    color = if (isSelected) CardWhite else accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun LocationEntryGridItem(
    entry: CompendiumEntry,
    onClick: () -> Unit
) {
    val categoryEnum = CompendiumCategory.fromApiName(entry.category)
    val isMonster = categoryEnum == CompendiumCategory.MONSTERS
    val accent = realmAccentFor(categoryEnum)
    val displayTitle = entry.name.toDisplayTitle()

    if (isMonster) {
        val monsterHp = MonsterStatsProvider.getHpForMonster(entry.name)
        MonsterEntryGridCard(
            entryId = entry.id,
            displayTitle = displayTitle,
            imageUrl = entry.image,
            onClick = onClick
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Text(
                        text = stringResource(categoryEnum.titleRes),
                        color = MonsterCardCream,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = MonsterHpBadgeGold,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.monster_hp_format, monsterHp),
                            color = CardWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    } else {
        ParchmentEntryGridCard(
            entryId = entry.id,
            displayTitle = displayTitle,
            imageUrl = entry.image,
            onClick = onClick
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stringResource(categoryEnum.titleRes),
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
