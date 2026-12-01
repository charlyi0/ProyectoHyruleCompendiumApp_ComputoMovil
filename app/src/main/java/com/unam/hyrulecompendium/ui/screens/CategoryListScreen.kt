package com.unam.hyrulecompendium.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unam.hyrulecompendium.R
import com.unam.hyrulecompendium.data.model.CompendiumCategory
import com.unam.hyrulecompendium.data.model.CompendiumEntry
import com.unam.hyrulecompendium.data.model.HpFilterTier
import com.unam.hyrulecompendium.data.model.MonsterStatsProvider
import com.unam.hyrulecompendium.ui.components.CompendiumCategoryDropdownButton
import com.unam.hyrulecompendium.ui.components.EmeraldHeroSearchField
import com.unam.hyrulecompendium.ui.components.ErrorStateView
import com.unam.hyrulecompendium.ui.components.HeroCircleActionContainer
import com.unam.hyrulecompendium.ui.components.HyruleDarkHeroHeader
import com.unam.hyrulecompendium.ui.components.HyruleWallpaperBackground
import com.unam.hyrulecompendium.ui.components.LoadingStateView
import com.unam.hyrulecompendium.ui.components.MonsterEntryGridCard
import com.unam.hyrulecompendium.ui.components.MonsterEntryListCard
import com.unam.hyrulecompendium.ui.components.ParchmentEntryGridCard
import com.unam.hyrulecompendium.ui.components.ParchmentEntryListCard
import com.unam.hyrulecompendium.ui.components.SearchHistoryBar
import com.unam.hyrulecompendium.ui.components.toDisplayTitle
import com.unam.hyrulecompendium.ui.theme.CardWhite
import com.unam.hyrulecompendium.ui.theme.ErrorCrimson
import com.unam.hyrulecompendium.ui.theme.InkBrownDark
import com.unam.hyrulecompendium.ui.theme.InkBrownMuted
import com.unam.hyrulecompendium.ui.theme.MonsterCardCream
import com.unam.hyrulecompendium.ui.theme.MonsterHpBadgeGold
import com.unam.hyrulecompendium.ui.theme.ParchmentBorderGold
import com.unam.hyrulecompendium.ui.theme.ParchmentCard
import com.unam.hyrulecompendium.ui.theme.ParchmentSurfaceTint
import com.unam.hyrulecompendium.ui.theme.SpotlightBgDark
import com.unam.hyrulecompendium.ui.theme.SpotlightButtonGold
import com.unam.hyrulecompendium.ui.theme.ZonaiGreenDark
import com.unam.hyrulecompendium.viewmodel.CompendiumViewModel
import com.unam.hyrulecompendium.viewmodel.UiState
import kotlinx.coroutines.delay

@Composable
fun CategoryListScreen(
    category: CompendiumCategory,
    viewModel: CompendiumViewModel,
    onBackClick: () -> Unit,
    onCategorySelected: (CompendiumCategory) -> Unit,
    onOpenMap: () -> Unit,
    onEntrySelected: (entryId: Int) -> Unit
) {
    val entriesState by viewModel.categoryEntriesState.collectAsStateWithLifecycle()
    val categoryHistoryMap by viewModel.categorySearchHistory.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    val isMonstersCategory = category == CompendiumCategory.MONSTERS
    val isCreaturesCategory = category == CompendiumCategory.CREATURES
    val isTreasureCategory = category == CompendiumCategory.TREASURE
    val supportsAdvancedFilters = isCreaturesCategory || isMonstersCategory

    var searchQuery by rememberSaveable(category) { mutableStateOf("") }
    var isGridView by rememberSaveable(category) { mutableStateOf(false) }
    var isAdvancedFiltersExpanded by rememberSaveable(category) { mutableStateOf(false) }
    var selectedZone by rememberSaveable(category) { mutableStateOf<String?>(null) }
    var selectedHpTierName by rememberSaveable(category) { mutableStateOf(HpFilterTier.ALL.name) }
    val selectedHpTier = HpFilterTier.entries.firstOrNull { it.name == selectedHpTierName } ?: HpFilterTier.ALL

    val currentHistory = remember(categoryHistoryMap, category) {
        categoryHistoryMap[category.apiPath].orEmpty()
    }
    val categoryTitle = stringResource(category.titleRes)

    LaunchedEffect(category) {
        viewModel.loadCategory(category)
    }

    LaunchedEffect(category, searchQuery, isTreasureCategory) {
        if (!isTreasureCategory && searchQuery.trim().isNotEmpty()) {
            delay(1300L)
            viewModel.recordCategorySearch(category, searchQuery)
        }
    }

    val successEntries = (entriesState as? UiState.Success)?.data
    val availableZones = remember(successEntries, supportsAdvancedFilters) {
        if (!supportsAdvancedFilters || successEntries == null) {
            emptyList()
        } else {
            successEntries.flatMap { it.commonLocations.orEmpty() }
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinctBy { it.lowercase() }
                .sorted()
        }
    }

    val filteredEntries = remember(
        successEntries,
        searchQuery,
        isTreasureCategory,
        supportsAdvancedFilters,
        selectedZone,
        selectedHpTier
    ) {
        val data = successEntries.orEmpty()
        if (isTreasureCategory) {
            data
        } else {
            val trimmed = searchQuery.trim()
            data.filter { entry ->
                val matchesText = trimmed.isEmpty() ||
                    entry.name.contains(trimmed, ignoreCase = true)
                val matchesZone = !supportsAdvancedFilters ||
                    selectedZone == null ||
                    entry.commonLocations.orEmpty().any { loc ->
                        loc.trim().equals(selectedZone, ignoreCase = true)
                    }
                val matchesHp = !supportsAdvancedFilters ||
                    selectedHpTier == HpFilterTier.ALL ||
                    MonsterStatsProvider.getHpTier(entry) == selectedHpTier
                matchesText && matchesZone && matchesHp
            }.let { list ->
                if (trimmed.isEmpty()) {
                    list
                } else {
                    list.sortedWith(
                        compareByDescending<CompendiumEntry> {
                            it.name.startsWith(trimmed, ignoreCase = true)
                        }.thenBy { it.id }
                    )
                }
            }
        }
    }

    val hasActiveFilters = supportsAdvancedFilters &&
        (selectedZone != null || selectedHpTier != HpFilterTier.ALL)

    val eyebrowBase = stringResource(R.string.hero_eyebrow_category)
    val heroEyebrow = if (entriesState is UiState.Success) {
        stringResource(R.string.hero_eyebrow_with_count_format, eyebrowBase, filteredEntries.size)
    } else {
        eyebrowBase
    }

    HyruleWallpaperBackground(
        scrimTopAlpha = 0.86f,
        scrimBottomAlpha = 0.95f
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HyruleDarkHeroHeader(
                eyebrow = heroEyebrow,
                title = categoryTitle,
                onBackClick = onBackClick,
                leadingContent = {
                    val isCreaturesIcon = category == CompendiumCategory.CREATURES
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ParchmentCard)
                            .border(1.5.dp, SpotlightButtonGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = category.iconRes),
                            contentDescription = stringResource(
                                R.string.cd_category_icon_format,
                                categoryTitle
                            ),
                            contentScale = if (isCreaturesIcon) ContentScale.Fit else ContentScale.Crop,
                            modifier = if (isCreaturesIcon) {
                                Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            } else {
                                Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            }
                        )
                    }
                },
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
                            onClick = viewModel::retryCategory,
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
                            currentCategory = category,
                            iconTint = SpotlightButtonGold,
                            onCategorySelected = { target ->
                                viewModel.playSelectionSfx()
                                onCategorySelected(target)
                            },
                            onOpenMap = {
                                viewModel.playSelectionSfx()
                                onOpenMap()
                            }
                        )
                    }
                },
                bottomContent = if (entriesState is UiState.Success && !isTreasureCategory) {
                    {
                        EmeraldHeroSearchField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholderText = stringResource(
                                R.string.search_entries_placeholder,
                                categoryTitle
                            ),
                            onSearchDone = {
                                viewModel.recordCategorySearch(category, searchQuery)
                                keyboardController?.hide()
                            }
                        )
                    }
                } else {
                    null
                }
            )

            when (val state = entriesState) {
                is UiState.Loading -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    LoadingStateView(modifier = Modifier.weight(1f))
                }
                is UiState.Error -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    ErrorStateView(
                        error = state,
                        onRetry = viewModel::retryCategory,
                        modifier = Modifier.weight(1f)
                    )
                }
                is UiState.Success -> {
                    if (!isTreasureCategory) {
                        if (currentHistory.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SearchHistoryBar(
                                history = currentHistory,
                                onSelectQuery = { query ->
                                    searchQuery = query
                                    viewModel.recordCategorySearch(category, query)
                                },
                                onRemoveItem = { query ->
                                    viewModel.removeCategorySearchHistoryItem(category, query)
                                },
                                onClearAll = {
                                    viewModel.clearCategorySearchHistory(category)
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        if (supportsAdvancedFilters) {
                            Spacer(modifier = Modifier.height(10.dp))
                            AdvancedFiltersSection(
                                isMonstersCategory = isMonstersCategory,
                                isExpanded = isAdvancedFiltersExpanded,
                                onToggleExpand = {
                                    isAdvancedFiltersExpanded = !isAdvancedFiltersExpanded
                                },
                                availableZones = availableZones,
                                selectedZone = selectedZone,
                                onZoneSelected = { selectedZone = it },
                                selectedHpTier = selectedHpTier,
                                onHpTierSelected = { selectedHpTierName = it.name },
                                onResetFilters = {
                                    selectedZone = null
                                    selectedHpTierName = HpFilterTier.ALL.name
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (filteredEntries.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(
                                    when {
                                        state.data.isEmpty() -> R.string.category_empty_state
                                        hasActiveFilters -> R.string.category_no_filter_results
                                        else -> R.string.category_no_search_results
                                    }
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkBrownMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (!isGridView) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredEntries,
                                key = { "list_${it.id}" }
                            ) { entry ->
                                val onEntryClick = {
                                    if (!isTreasureCategory && searchQuery.isNotBlank()) {
                                        viewModel.recordCategorySearch(category, searchQuery)
                                    }
                                    viewModel.playSelectionSfx()
                                    onEntrySelected(entry.id)
                                }

                                if (isMonstersCategory) {
                                    MonsterEntryListCard(
                                        entry = entry,
                                        onClick = onEntryClick
                                    )
                                } else {
                                    ParchmentEntryListCard(
                                        entry = entry,
                                        onClick = onEntryClick
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(
                                items = filteredEntries,
                                key = { it.id }
                            ) { entry ->
                                CompendiumGridItem(
                                    entry = entry,
                                    isMonstersCategory = isMonstersCategory,
                                    isCreaturesCategory = isCreaturesCategory,
                                    onClick = {
                                        if (!isTreasureCategory && searchQuery.isNotBlank()) {
                                            viewModel.recordCategorySearch(category, searchQuery)
                                        }
                                        viewModel.playSelectionSfx()
                                        onEntrySelected(entry.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvancedFiltersSection(
    isMonstersCategory: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    availableZones: List<String>,
    selectedZone: String?,
    onZoneSelected: (String?) -> Unit,
    selectedHpTier: HpFilterTier,
    onHpTierSelected: (HpFilterTier) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFilterCount = (if (selectedZone != null) 1 else 0) +
        (if (selectedHpTier != HpFilterTier.ALL) 1 else 0)
    var zoneMenuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (activeFilterCount > 0) ZonaiGreenDark else ParchmentBorderGold
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_filter_icon),
                    tint = ZonaiGreenDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.advanced_filters_title),
                    color = InkBrownDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                if (activeFilterCount > 0) {
                    Surface(
                        color = SpotlightBgDark,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.advanced_filters_active_format,
                                activeFilterCount
                            ),
                            color = SpotlightButtonGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(
                        onClick = onResetFilters,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_reset_filters),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ErrorCrimson
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Rounded.ExpandLess
                    } else {
                        Icons.Rounded.ExpandMore
                    },
                    contentDescription = stringResource(
                        if (isExpanded) R.string.cd_collapse_filters else R.string.cd_expand_filters
                    ),
                    tint = ZonaiGreenDark,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                ) {
                    HorizontalDivider(color = ParchmentBorderGold.copy(alpha = 0.65f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.filter_zone_label),
                        color = InkBrownDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { zoneMenuExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            color = ParchmentSurfaceTint,
                            border = BorderStroke(1.dp, ParchmentBorderGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Place,
                                    contentDescription = stringResource(R.string.cd_select_zone),
                                    tint = ZonaiGreenDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedZone ?: stringResource(R.string.filter_zone_all),
                                    color = InkBrownDark,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = stringResource(R.string.cd_select_zone),
                                    tint = ZonaiGreenDark
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = zoneMenuExpanded,
                            onDismissRequest = { zoneMenuExpanded = false },
                            containerColor = ParchmentCard,
                            modifier = Modifier.heightIn(max = 260.dp)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.filter_zone_all),
                                        fontWeight = if (selectedZone == null) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        },
                                        color = if (selectedZone == null) ZonaiGreenDark else InkBrownDark
                                    )
                                },
                                onClick = {
                                    onZoneSelected(null)
                                    zoneMenuExpanded = false
                                }
                            )
                            HorizontalDivider(color = ParchmentBorderGold.copy(alpha = 0.6f))
                            availableZones.forEach { zone ->
                                val isSelected = zone.equals(selectedZone, ignoreCase = true)
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = zone,
                                            fontWeight = if (isSelected) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                            color = if (isSelected) ZonaiGreenDark else InkBrownDark
                                        )
                                    },
                                    onClick = {
                                        onZoneSelected(zone)
                                        zoneMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.filter_hp_label),
                        color = InkBrownDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            if (isMonstersCategory) {
                                R.string.filter_hp_range_monsters
                            } else {
                                R.string.filter_hp_range_creatures
                            }
                        ),
                        color = InkBrownMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            items = HpFilterTier.entries,
                            key = { it.name }
                        ) { tier ->
                            val isSelected = tier == selectedHpTier
                            Surface(
                                onClick = { onHpTierSelected(tier) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) SpotlightBgDark else ParchmentSurfaceTint,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) SpotlightButtonGold else ParchmentBorderGold
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (tier != HpFilterTier.ALL) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = if (isSelected) MonsterHpBadgeGold else ZonaiGreenDark,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = stringResource(tier.labelRes),
                                        color = if (isSelected) SpotlightButtonGold else InkBrownDark,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompendiumGridItem(
    entry: CompendiumEntry,
    isMonstersCategory: Boolean,
    isCreaturesCategory: Boolean,
    onClick: () -> Unit
) {
    val displayTitle = entry.name.toDisplayTitle()
    val vitalityHp = when {
        isMonstersCategory -> MonsterStatsProvider.getHpForMonster(entry.name)
        isCreaturesCategory -> MonsterStatsProvider.getHpForCreature(entry.name)
        else -> 0
    }

    if (isMonstersCategory) {
        val primaryLocation = entry.commonLocations?.firstOrNull { it.isNotBlank() }
            ?: stringResource(R.string.detail_unknown_location)

        MonsterEntryGridCard(
            entryId = entry.id,
            displayTitle = displayTitle,
            imageUrl = entry.image,
            onClick = onClick
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MonsterHpBadgeGold,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = stringResource(R.string.monster_hp_format, vitalityHp),
                        color = CardWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Place,
                    contentDescription = stringResource(R.string.cd_location_pin),
                    tint = MonsterCardCream,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = primaryLocation,
                    color = MonsterCardCream,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        ParchmentEntryGridCard(
            entryId = entry.id,
            displayTitle = displayTitle,
            imageUrl = entry.image,
            onClick = onClick,
            footerContent = if (isCreaturesCategory) {
                {
                    Surface(
                        color = ParchmentSurfaceTint,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ParchmentBorderGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = ZonaiGreenDark,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.monster_hp_format, vitalityHp),
                                color = ZonaiGreenDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                null
            }
        )
    }
}
