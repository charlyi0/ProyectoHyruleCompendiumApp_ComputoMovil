package com.unam.hyrulecompendium.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.unam.hyrulecompendium.data.model.HyruleZoneSummary
import com.unam.hyrulecompendium.data.model.MonsterStatsProvider
import com.unam.hyrulecompendium.data.model.RecommendedEntryUi
import com.unam.hyrulecompendium.ui.components.CompendiumCategoryDropdownButton
import com.unam.hyrulecompendium.ui.components.CompendiumNetworkImage
import com.unam.hyrulecompendium.ui.components.EmeraldHeroSearchField
import com.unam.hyrulecompendium.ui.components.ErrorStateView
import com.unam.hyrulecompendium.ui.components.HeroCircleActionContainer
import com.unam.hyrulecompendium.ui.components.HyruleDarkHeroHeader
import com.unam.hyrulecompendium.ui.components.HyruleWallpaperBackground
import com.unam.hyrulecompendium.ui.components.LoadingStateView
import com.unam.hyrulecompendium.ui.components.SearchHistoryBar
import com.unam.hyrulecompendium.ui.components.ZeldaGoldOrnamentDivider
import com.unam.hyrulecompendium.ui.components.realmAccentFor
import com.unam.hyrulecompendium.ui.components.toDisplayTitle
import com.unam.hyrulecompendium.ui.theme.CardWhite
import com.unam.hyrulecompendium.ui.theme.GoldAccent
import com.unam.hyrulecompendium.ui.theme.HeroEmeraldDeep
import com.unam.hyrulecompendium.ui.theme.InkBrownDark
import com.unam.hyrulecompendium.ui.theme.InkBrownMuted
import com.unam.hyrulecompendium.ui.theme.MintSoftBg
import com.unam.hyrulecompendium.ui.theme.MonsterCardCream
import com.unam.hyrulecompendium.ui.theme.MonsterCardSurfaceTint
import com.unam.hyrulecompendium.ui.theme.MonsterHpBadgeGold
import com.unam.hyrulecompendium.ui.theme.ParchmentBorderGold
import com.unam.hyrulecompendium.ui.theme.ParchmentCard
import com.unam.hyrulecompendium.ui.theme.ParchmentSurfaceTint
import com.unam.hyrulecompendium.ui.theme.SeaGreenText
import com.unam.hyrulecompendium.ui.theme.SpotlightBgDark
import com.unam.hyrulecompendium.ui.theme.SpotlightButtonGold
import com.unam.hyrulecompendium.ui.theme.ZonaiGlowGreen
import com.unam.hyrulecompendium.ui.theme.ZonaiGreenDark
import com.unam.hyrulecompendium.viewmodel.CompendiumViewModel
import com.unam.hyrulecompendium.viewmodel.UiState
import kotlinx.coroutines.delay

@Composable
fun CategoriesScreen(
    viewModel: CompendiumViewModel,
    onCategorySelected: (CompendiumCategory) -> Unit,
    onLocationSelected: (String) -> Unit,
    onOpenMap: () -> Unit,
    onRecommendedSelected: (entryId: Int, categoryApiName: String) -> Unit
) {
    val recommendedState by viewModel.recommendedState.collectAsStateWithLifecycle()
    val zonesState by viewModel.zonesState.collectAsStateWithLifecycle()
    val hyruleRegionsState by viewModel.hyruleRegionsState.collectAsStateWithLifecycle()
    val selectedZoneIndex by viewModel.selectedZoneIndex.collectAsStateWithLifecycle()
    val categoryCounts by viewModel.categoryCounts.collectAsStateWithLifecycle()
    val allEntries by viewModel.allEntries.collectAsStateWithLifecycle()
    val loggedInEmail by viewModel.loggedInEmail.collectAsStateWithLifecycle()
    val homeSearchHistory by viewModel.homeSearchHistory.collectAsStateWithLifecycle()
    val isMuted by viewModel.audioManager.isMuted.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    var globalSearchQuery by rememberSaveable { mutableStateOf("") }
    var funFactIndex by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(globalSearchQuery) {
        if (globalSearchQuery.trim().isNotEmpty()) {
            delay(1300L)
            viewModel.recordHomeSearch(globalSearchQuery)
        }
    }

    val totalCount = remember(categoryCounts) {
        if (categoryCounts.isNotEmpty()) categoryCounts.values.sum() else 389
    }
    val regionsCount = remember(hyruleRegionsState) {
        (hyruleRegionsState as? UiState.Success)?.data?.size
    }
    val searchMatches = remember(allEntries, globalSearchQuery) {
        val trimmed = globalSearchQuery.trim()
        if (trimmed.isEmpty()) {
            emptyList()
        } else {
            allEntries.filter { entry ->
                entry.name.contains(trimmed, ignoreCase = true) ||
                    entry.category.contains(trimmed, ignoreCase = true) ||
                    entry.commonLocations.orEmpty().any { loc ->
                        loc.contains(trimmed, ignoreCase = true)
                    }
            }.sortedWith(
                compareByDescending<CompendiumEntry> {
                    it.name.startsWith(trimmed, ignoreCase = true)
                }.thenByDescending {
                    it.name.contains(trimmed, ignoreCase = true)
                }.thenBy { it.id }
            ).take(24)
        }
    }

    HyruleWallpaperBackground(
        scrimTopAlpha = 0.86f,
        scrimBottomAlpha = 0.95f
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cabecera principal oscura con saludo y buscador global
            item {
                HomeDarkHeroHeader(
                    loggedInEmail = loggedInEmail,
                    totalEntriesCount = totalCount,
                    isMuted = isMuted,
                    searchQuery = globalSearchQuery,
                    onSearchQueryChange = { globalSearchQuery = it },
                    onSearchSubmit = {
                        viewModel.recordHomeSearch(globalSearchQuery)
                        keyboardController?.hide()
                    },
                    onCategorySelected = { category ->
                        viewModel.playSelectionSfx()
                        onCategorySelected(category)
                    },
                    onOpenMap = {
                        viewModel.playSelectionSfx()
                        onOpenMap()
                    },
                    onRefresh = { viewModel.refreshHomeData(forceRefresh = true) },
                    onToggleMute = viewModel::toggleAudioMute
                )
            }

            if (homeSearchHistory.isNotEmpty()) {
                item {
                    SearchHistoryBar(
                        history = homeSearchHistory,
                        onSelectQuery = { query ->
                            globalSearchQuery = query
                            viewModel.recordHomeSearch(query)
                        },
                        onRemoveItem = viewModel::removeHomeSearchHistoryItem,
                        onClearAll = viewModel::clearHomeSearchHistory,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (globalSearchQuery.isNotBlank()) {
                item {
                    Text(
                        text = stringResource(
                            R.string.home_search_results_header_format,
                            searchMatches.size
                        ),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ZonaiGreenDark,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                if (searchMatches.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ParchmentBorderGold),
                            colors = CardDefaults.cardColors(containerColor = ParchmentCard)
                        ) {
                            Text(
                                text = stringResource(R.string.home_no_global_matches),
                                color = InkBrownMuted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(
                        items = searchMatches,
                        key = { "search_${it.id}" }
                    ) { entry ->
                        GlobalSearchResultCard(
                            entry = entry,
                            onClick = {
                                viewModel.recordHomeSearch(globalSearchQuery)
                                viewModel.playSelectionSfx()
                                onRecommendedSelected(entry.id, entry.category)
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
                // Tarjeta de datos curiosos debajo del buscador
                item {
                    HyruleFunFactsCard(
                        factIndex = funFactIndex,
                        onNextFact = {
                            funFactIndex = (funFactIndex + 1) % 8
                            viewModel.playSelectionSfx()
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Cuadricula 2x3 de categorias y mapa de Hyrule
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.categories_title),
                                style = MaterialTheme.typography.headlineMedium,
                                fontSize = 20.sp,
                                color = InkBrownDark
                            )

                            Surface(
                                onClick = {
                                    viewModel.playSelectionSfx()
                                    onOpenMap()
                                },
                                color = SpotlightBgDark,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.72f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_open_map_cta),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SpotlightButtonGold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = stringResource(R.string.cat_map_title),
                                        tint = SpotlightButtonGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        val fieldGuideRows = remember {
                            listOf(
                                listOf(CompendiumCategory.CREATURES, CompendiumCategory.EQUIPMENT),
                                listOf(CompendiumCategory.MATERIALS, CompendiumCategory.MONSTERS),
                                listOf(CompendiumCategory.TREASURE, null)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            fieldGuideRows.forEach { rowSlots ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowSlots.forEach { categorySlot ->
                                        if (categorySlot != null) {
                                            CategoryBentoCard(
                                                category = categorySlot,
                                                accentColor = realmAccentFor(categorySlot),
                                                liveCount = categoryCounts[categorySlot],
                                                isPhotoIcon = categorySlot != CompendiumCategory.CREATURES,
                                                onClick = {
                                                    viewModel.playSelectionSfx()
                                                    onCategorySelected(categorySlot)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(134.dp)
                                            )
                                        } else {
                                            HyruleMapSectionCard(
                                                regionCount = regionsCount,
                                                onClick = {
                                                    viewModel.playSelectionSfx()
                                                    onOpenMap()
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(134.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Seccion de zonas y territorios de Hyrule
                item {
                    ExploreRealmHeader(
                        onRefresh = { viewModel.refreshHomeData(forceRefresh = true) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }

                when (val zState = zonesState) {
                    is UiState.Loading -> {
                        item {
                            LoadingStateView(
                                compact = true,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                    is UiState.Error -> {
                        item {
                            ErrorStateView(
                                error = zState,
                                onRetry = { viewModel.refreshHomeData(forceRefresh = true) },
                                compact = true,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                    is UiState.Success -> {
                        val zones = zState.data
                        if (zones.isNotEmpty()) {
                            val activeZone = zones[selectedZoneIndex % zones.size]

                            item {
                                HyruleZonesChipRow(
                                    zones = zones,
                                    selectedIndex = selectedZoneIndex % zones.size,
                                    onZoneSelected = viewModel::selectZone
                                )
                            }

                            item {
                                ExploreHyruleZoneCard(
                                    zone = activeZone,
                                    onNextZone = viewModel::nextZone,
                                    onOpenZone = {
                                        viewModel.playSelectionSfx()
                                        onLocationSelected(activeZone.name)
                                    },
                                    onEntryClick = { entry ->
                                        viewModel.playSelectionSfx()
                                        onRecommendedSelected(entry.id, entry.category)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }

                // Carrusel de recomendados con fondo de BOTW
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.72f)),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.bg_recommended_botw),
                                contentDescription = stringResource(R.string.cd_recommended_bg),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                SpotlightBgDark.copy(alpha = 0.72f),
                                                HeroEmeraldDeep.copy(alpha = 0.62f)
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                RecommendedHeader()
                                Spacer(modifier = Modifier.height(10.dp))

                                when (val state = recommendedState) {
                                    is UiState.Loading -> {
                                        LoadingStateView(compact = true)
                                    }
                                    is UiState.Error -> {
                                        ErrorStateView(
                                            error = state,
                                            onRetry = {
                                                viewModel.refreshHomeData(forceRefresh = true)
                                            },
                                            compact = true
                                        )
                                    }
                                    is UiState.Success -> {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            contentPadding = PaddingValues(vertical = 4.dp)
                                        ) {
                                            items(
                                                items = state.data,
                                                key = { it.entry.id }
                                            ) { item ->
                                                RecommendedCarouselCard(
                                                    item = item,
                                                    onClick = {
                                                        viewModel.playSelectionSfx()
                                                        onRecommendedSelected(
                                                            item.entry.id,
                                                            item.entry.category
                                                        )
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
            }

            // Pie de pagina con creditos
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ZeldaGoldOrnamentDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.footer_student_credit),
                        color = ZonaiGreenDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.footer_course_credit),
                        color = InkBrownMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeDarkHeroHeader(
    loggedInEmail: String,
    totalEntriesCount: Int,
    isMuted: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onCategorySelected: (CompendiumCategory) -> Unit,
    onOpenMap: () -> Unit,
    onRefresh: () -> Unit,
    onToggleMute: () -> Unit
) {
    val handle = remember(loggedInEmail) {
        loggedInEmail.substringBefore("@").trim()
    }

    HyruleDarkHeroHeader(
        eyebrow = stringResource(R.string.hero_eyebrow_home),
        title = stringResource(R.string.banner_compendium_subtitle),
        bottomCornerRadius = 30.dp,
        leadingContent = {
            Image(
                painter = painterResource(id = R.drawable.totk_logo),
                contentDescription = stringResource(R.string.cd_zelda_logo),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(48.dp)
                    .height(34.dp)
            )
        },
        trailingActions = {
            HeroCircleActionContainer {
                IconButton(
                    onClick = onRefresh,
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
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = stringResource(
                            if (isMuted) {
                                R.string.cd_toggle_sound_off
                            } else {
                                R.string.cd_toggle_sound_on
                            }
                        ),
                        tint = if (isMuted) MonsterCardCream else SpotlightButtonGold,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            HeroCircleActionContainer {
                CompendiumCategoryDropdownButton(
                    currentCategory = null,
                    iconTint = SpotlightButtonGold,
                    onCategorySelected = onCategorySelected,
                    onOpenMap = onOpenMap
                )
            }
        },
        bottomContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (handle.isNotBlank()) {
                            stringResource(R.string.home_greeting_format, handle)
                        } else {
                            stringResource(R.string.home_greeting_default)
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = CardWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.home_status_subtitle),
                        fontSize = 12.sp,
                        color = MonsterCardCream,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = MonsterCardSurfaceTint,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = stringResource(R.string.home_total_entries_format, totalEntriesCount),
                        color = SpotlightButtonGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            EmeraldHeroSearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholderText = stringResource(R.string.home_global_search_placeholder),
                onSearchDone = onSearchSubmit
            )
        }
    )
}

@Composable
private fun HyruleFunFactsCard(
    factIndex: Int,
    onNextFact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val funFacts = remember {
        listOf(
            R.string.fun_fact_1_title to R.string.fun_fact_1_body,
            R.string.fun_fact_2_title to R.string.fun_fact_2_body,
            R.string.fun_fact_3_title to R.string.fun_fact_3_body,
            R.string.fun_fact_4_title to R.string.fun_fact_4_body,
            R.string.fun_fact_5_title to R.string.fun_fact_5_body,
            R.string.fun_fact_6_title to R.string.fun_fact_6_body,
            R.string.fun_fact_7_title to R.string.fun_fact_7_body,
            R.string.fun_fact_8_title to R.string.fun_fact_8_body
        )
    }
    val safeIndex = ((factIndex % funFacts.size) + funFacts.size) % funFacts.size

    Card(
        onClick = onNextFact,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        border = BorderStroke(1.2.dp, ParchmentBorderGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(SpotlightButtonGold)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_fun_fact_icon),
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.fun_facts_badge),
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = ParchmentSurfaceTint,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, ParchmentBorderGold)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.fun_fact_index_format,
                                    safeIndex + 1,
                                    funFacts.size
                                ),
                                color = InkBrownDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Surface(
                            color = ZonaiGreenDark.copy(alpha = 0.12f),
                            shape = CircleShape
                        ) {
                            IconButton(
                                onClick = onNextFact,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Autorenew,
                                    contentDescription = stringResource(R.string.cd_next_fun_fact),
                                    tint = ZonaiGreenDark,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedContent(
                    targetState = safeIndex,
                    label = "hyrule_fun_fact_content"
                ) { idx ->
                    val (animTitleRes, animBodyRes) = funFacts[idx]
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(animTitleRes),
                            color = ZonaiGreenDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(animBodyRes),
                            color = InkBrownDark,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.fun_facts_tap_next_hint),
                    color = GoldAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ExploreRealmHeader(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.explore_realm_title),
            style = MaterialTheme.typography.titleLarge,
            fontSize = 19.sp,
            color = InkBrownDark
        )

        Surface(
            onClick = onRefresh,
            shape = RoundedCornerShape(10.dp),
            color = ParchmentCard,
            border = BorderStroke(1.dp, ParchmentBorderGold)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh_data),
                    tint = ZonaiGreenDark,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.action_refresh),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ZonaiGreenDark
                )
            }
        }
    }
}

@Composable
private fun HyruleZonesChipRow(
    zones: List<HyruleZoneSummary>,
    selectedIndex: Int,
    onZoneSelected: (Int) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(zones) { index, zone ->
            val isSelected = index == selectedIndex
            Surface(
                onClick = { onZoneSelected(index) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) SpotlightBgDark else ParchmentCard,
                shadowElevation = if (isSelected) 3.dp else 1.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) SpotlightButtonGold else ParchmentBorderGold
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = stringResource(R.string.cd_location_pin),
                        tint = if (isSelected) SpotlightButtonGold else ZonaiGreenDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = zone.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) CardWhite else InkBrownDark
                    )
                    Text(
                        text = zone.entries.size.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) SpotlightButtonGold else ZonaiGreenDark
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreHyruleZoneCard(
    zone: HyruleZoneSummary,
    onNextZone: () -> Unit,
    onOpenZone: () -> Unit,
    onEntryClick: (CompendiumEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.72f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hyrule_zones_banner),
                contentDescription = stringResource(R.string.cd_zones_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SpotlightBgDark.copy(alpha = 0.88f),
                                HeroEmeraldDeep.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = SpotlightButtonGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.explore_zones_badge),
                            color = SpotlightButtonGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Surface(
                        color = CardWhite.copy(alpha = 0.16f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = onNextZone,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Autorenew,
                                contentDescription = stringResource(R.string.cd_next_zone),
                                tint = CardWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenZone)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = zone.name,
                            color = CardWhite,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.zone_entries_count_format, zone.entries.size),
                            color = MintSoftBg.copy(alpha = 0.92f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = SpotlightButtonGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.action_view_all),
                                color = SpotlightButtonGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(
                                    R.string.cd_open_location_format,
                                    zone.name
                                ),
                                tint = SpotlightButtonGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = zone.entries.take(10),
                        key = { "zone_${zone.name}_${it.id}" }
                    ) { entry ->
                        val catEnum = CompendiumCategory.fromApiName(entry.category)
                        val title = entry.name.toDisplayTitle()
                        Surface(
                            onClick = { onEntryClick(entry) },
                            shape = RoundedCornerShape(14.dp),
                            color = ParchmentCard,
                            border = BorderStroke(1.dp, ParchmentBorderGold),
                            modifier = Modifier.width(116.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ParchmentSurfaceTint)
                                ) {
                                    CompendiumNetworkImage(
                                        imageUrl = entry.image,
                                        contentDescription = stringResource(
                                            R.string.cd_entry_image_format,
                                            title
                                        ),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = title,
                                    color = InkBrownDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(catEnum.titleRes),
                                    color = ZonaiGreenDark,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun CategoryBentoCard(
    category: CompendiumCategory,
    accentColor: Color,
    liveCount: Int?,
    isPhotoIcon: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryTitle = stringResource(category.titleRes)
    val countText = liveCount?.toString() ?: stringResource(category.defaultCountRes)

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.escenario),
                contentDescription = stringResource(R.string.cd_category_scenery_bg),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.22f),
                                Color.Black.copy(alpha = 0.44f),
                                Color.Black.copy(alpha = 0.82f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.TopCenter)
                    .background(accentColor.copy(alpha = 0.92f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(ParchmentCard.copy(alpha = 0.95f))
                            .border(1.5.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = category.iconRes),
                            contentDescription = stringResource(
                                R.string.cd_category_icon_format,
                                categoryTitle
                            ),
                            contentScale = if (isPhotoIcon) ContentScale.Crop else ContentScale.Fit,
                            modifier = if (isPhotoIcon) {
                                Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            } else {
                                Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            }
                        )
                    }

                    Surface(
                        color = ParchmentCard.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ParchmentBorderGold)
                    ) {
                        Text(
                            text = countText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = categoryTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CardWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = stringResource(category.subtitleRes),
                        fontSize = 11.sp,
                        color = MonsterCardCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HyruleMapSectionCard(
    regionCount: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mapTitle = stringResource(R.string.cat_map_title)
    val countText = regionCount?.toString() ?: stringResource(R.string.cat_map_count_default)

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.80f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_botw_hyrule_map),
                contentDescription = stringResource(R.string.cd_botw_map_image),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.24f),
                                Color.Black.copy(alpha = 0.46f),
                                Color.Black.copy(alpha = 0.84f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.TopCenter)
                    .background(ZonaiGlowGreen.copy(alpha = 0.92f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(ParchmentCard.copy(alpha = 0.95f))
                            .border(1.5.dp, ZonaiGreenDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = stringResource(
                                R.string.cd_category_icon_format,
                                mapTitle
                            ),
                            tint = ZonaiGreenDark,
                            modifier = Modifier.size(27.dp)
                        )
                    }

                    Surface(
                        color = ParchmentCard.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ParchmentBorderGold)
                    ) {
                        Text(
                            text = countText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ZonaiGreenDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = mapTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CardWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = stringResource(R.string.cat_map_subtitle),
                        fontSize = 11.sp,
                        color = MonsterCardCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendedHeader() {
    Column {
        Text(
            text = stringResource(R.string.recommended_title),
            style = MaterialTheme.typography.titleLarge,
            fontSize = 19.sp,
            color = CardWhite
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.recommended_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 13.sp,
            color = SpotlightButtonGold
        )
    }
}

@Composable
private fun RecommendedCarouselCard(
    item: RecommendedEntryUi,
    onClick: () -> Unit
) {
    val entry = item.entry
    val entryTitle = entry.name.ifBlank { stringResource(item.fallbackNameRes) }.toDisplayTitle()

    val statLine = when {
        entry.properties?.attack != null && entry.properties.attack > 0 ->
            stringResource(R.string.rec_stat_attack_format, entry.properties.attack)
        entry.properties?.defense != null && entry.properties.defense > 0 ->
            stringResource(R.string.rec_stat_defense_format, entry.properties.defense)
        entry.heartsRecovered != null && entry.heartsRecovered > 0f ->
            stringResource(R.string.rec_stat_hearts_format, entry.heartsRecovered.toString())
        else -> stringResource(item.fallbackStatRes)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.width(268.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        border = BorderStroke(1.2.dp, ParchmentBorderGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ParchmentSurfaceTint)
                        .border(1.dp, ParchmentBorderGold, RoundedCornerShape(12.dp))
                ) {
                    CompendiumNetworkImage(
                        imageUrl = entry.image,
                        contentDescription = stringResource(
                            R.string.cd_entry_image_format,
                            entryTitle
                        ),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(item.tagRes),
                        color = SeaGreenText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = entryTitle,
                        color = InkBrownDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = statLine,
                        color = ZonaiGreenDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = entry.description.ifBlank { stringResource(item.fallbackSubtitleRes) },
                color = InkBrownMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    color = SpotlightBgDark,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.recommended_open_cta),
                            color = SpotlightButtonGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.cd_navigate_arrow),
                            tint = SpotlightButtonGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSearchResultCard(
    entry: CompendiumEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryEnum = CompendiumCategory.fromApiName(entry.category)
    val isMonster = categoryEnum == CompendiumCategory.MONSTERS
    val accent = realmAccentFor(categoryEnum)
    val displayTitle = entry.name.toDisplayTitle()
    val monsterHp = if (isMonster) MonsterStatsProvider.getHpForMonster(entry.name) else 0

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMonster) ZonaiGreenDark else ParchmentCard
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isMonster) GoldAccent.copy(alpha = 0.65f) else ParchmentBorderGold
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isMonster) MonsterCardSurfaceTint else ParchmentSurfaceTint)
                    .border(
                        1.dp,
                        if (isMonster) MonsterHpBadgeGold.copy(alpha = 0.65f) else ParchmentBorderGold,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                CompendiumNetworkImage(
                    imageUrl = entry.image,
                    contentDescription = stringResource(
                        R.string.cd_entry_image_format,
                        displayTitle
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    color = if (isMonster) CardWhite else InkBrownDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (isMonster) {
                            Color.White.copy(alpha = 0.16f)
                        } else {
                            accent.copy(alpha = 0.12f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(categoryEnum.titleRes),
                            color = if (isMonster) MonsterCardCream else accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (isMonster) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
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
                    Text(
                        text = stringResource(R.string.grid_entry_id_format, entry.id),
                        color = if (isMonster) MonsterCardCream else InkBrownMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.cd_navigate_arrow),
                tint = if (isMonster) MonsterCardCream else InkBrownMuted
            )
        }
    }
}
