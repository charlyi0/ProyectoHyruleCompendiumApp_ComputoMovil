package com.unam.hyrulecompendium.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.unam.hyrulecompendium.data.model.HyruleMapMetadata
import com.unam.hyrulecompendium.data.model.HyruleRegion
import com.unam.hyrulecompendium.data.model.HyruleShrine
import com.unam.hyrulecompendium.ui.components.CompendiumCategoryDropdownButton
import com.unam.hyrulecompendium.ui.components.ErrorStateView
import com.unam.hyrulecompendium.ui.components.HeroCircleActionContainer
import com.unam.hyrulecompendium.ui.components.HyruleDarkHeroHeader
import com.unam.hyrulecompendium.ui.components.HyruleWallpaperBackground
import com.unam.hyrulecompendium.ui.components.LoadingStateView
import com.unam.hyrulecompendium.ui.components.toDisplayTitle
import com.unam.hyrulecompendium.ui.theme.CardWhite
import com.unam.hyrulecompendium.ui.theme.GoldAccent
import com.unam.hyrulecompendium.ui.theme.HeroEmeraldDeep
import com.unam.hyrulecompendium.ui.theme.InkBrownDark
import com.unam.hyrulecompendium.ui.theme.InkBrownMuted
import com.unam.hyrulecompendium.ui.theme.MintBorderGreen
import com.unam.hyrulecompendium.ui.theme.MonsterCardCream
import com.unam.hyrulecompendium.ui.theme.MonsterCardSurfaceTint
import com.unam.hyrulecompendium.ui.theme.MonsterHpBadgeGold
import com.unam.hyrulecompendium.ui.theme.ParchmentBorderGold
import com.unam.hyrulecompendium.ui.theme.ParchmentCard
import com.unam.hyrulecompendium.ui.theme.ParchmentSurfaceTint
import com.unam.hyrulecompendium.ui.theme.SpotlightBgDark
import com.unam.hyrulecompendium.ui.theme.SpotlightButtonGold
import com.unam.hyrulecompendium.ui.theme.ZonaiGreenDark
import com.unam.hyrulecompendium.viewmodel.CompendiumViewModel
import com.unam.hyrulecompendium.viewmodel.UiState

// Pantalla del mapa interactivo de BOTW conectado a /v3/regions/all
@Composable
fun HyruleMapScreen(
    viewModel: CompendiumViewModel,
    onBackClick: () -> Unit,
    onCategorySelected: (CompendiumCategory) -> Unit,
    onExploreZoneEntries: (String) -> Unit
) {
    val regionsState by viewModel.hyruleRegionsState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (regionsState !is UiState.Success && regionsState !is UiState.Loading) {
            viewModel.loadHyruleRegions(forceRefresh = false)
        }
    }

    val successRegions = (regionsState as? UiState.Success)?.data
    val mapTitle = stringResource(R.string.map_screen_title)

    HyruleWallpaperBackground(
        scrimTopAlpha = 0.86f,
        scrimBottomAlpha = 0.95f
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HyruleDarkHeroHeader(
                eyebrow = stringResource(R.string.hero_eyebrow_map),
                title = mapTitle,
                onBackClick = onBackClick,
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ParchmentCard)
                            .border(1.5.dp, SpotlightButtonGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = stringResource(
                                R.string.cd_category_icon_format,
                                mapTitle
                            ),
                            tint = ZonaiGreenDark,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                },
                trailingActions = {
                    HeroCircleActionContainer {
                        IconButton(
                            onClick = { viewModel.loadHyruleRegions(forceRefresh = true) },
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
                            isMapSelected = true,
                            iconTint = SpotlightButtonGold,
                            onCategorySelected = { category ->
                                viewModel.playSelectionSfx()
                                onCategorySelected(category)
                            },
                            onOpenMap = {}
                        )
                    }
                },
                bottomContent = if (successRegions != null && successRegions.isNotEmpty()) {
                    {
                        val totalShrines = successRegions.sumOf { it.shrines.size }
                        val totalDlcShrines = successRegions.sumOf { it.dlcShrines.size }

                        Surface(
                            color = MonsterCardSurfaceTint,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.map_summary_stats_format,
                                    successRegions.size,
                                    totalShrines,
                                    totalDlcShrines
                                ),
                                color = SpotlightButtonGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                } else {
                    null
                }
            )

            when (val state = regionsState) {
                is UiState.Loading -> {
                    LoadingStateView(modifier = Modifier.weight(1f))
                }
                is UiState.Error -> {
                    ErrorStateView(
                        error = state,
                        onRetry = { viewModel.loadHyruleRegions(forceRefresh = true) },
                        modifier = Modifier.weight(1f)
                    )
                }
                is UiState.Success -> {
                    val regions = state.data
                    if (regions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.map_empty_state),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkBrownMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        HyruleMapContent(
                            regions = regions,
                            onRegionChanged = { viewModel.playSelectionSfx() },
                            onExploreZoneEntries = { zoneName ->
                                viewModel.playSelectionSfx()
                                onExploreZoneEntries(zoneName)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HyruleMapContent(
    regions: List<HyruleRegion>,
    onRegionChanged: () -> Unit,
    onExploreZoneEntries: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRegionName by rememberSaveable { mutableStateOf(regions.first().name) }
    val activeRegion = regions.firstOrNull {
        it.name.equals(selectedRegionName, ignoreCase = true)
    } ?: regions.first()
    val activePin = HyruleMapMetadata.pinForRegion(activeRegion.name)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HyruleInteractiveMapCard(
                regions = regions,
                activeRegion = activeRegion,
                onSelectRegion = { region ->
                    selectedRegionName = region.name
                    onRegionChanged()
                }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    items = regions,
                    key = { "region_chip_${it.name}" }
                ) { region ->
                    val isSelected = region.name.equals(activeRegion.name, ignoreCase = true)
                    Surface(
                        onClick = {
                            selectedRegionName = region.name
                            onRegionChanged()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) SpotlightBgDark else ParchmentCard,
                        shadowElevation = if (isSelected) 3.dp else 1.dp,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SpotlightButtonGold else ParchmentBorderGold
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CellTower,
                                contentDescription = null,
                                tint = if (isSelected) SpotlightButtonGold else ZonaiGreenDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = region.name.toDisplayTitle(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) CardWhite else InkBrownDark
                            )
                            Text(
                                text = region.shrines.size.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SpotlightButtonGold else ZonaiGreenDark
                            )
                        }
                    }
                }
            }
        }

        item {
            RegionOverviewCard(
                region = activeRegion,
                compendiumZoneName = activePin.compendiumZoneName,
                onExploreZoneEntries = { onExploreZoneEntries(activePin.compendiumZoneName) }
            )
        }

        item {
            Text(
                text = stringResource(R.string.map_shrines_title_format, activeRegion.shrines.size),
                color = InkBrownDark,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }

        items(
            items = activeRegion.shrines,
            key = { "shrine_${activeRegion.name}_${it.name}" }
        ) { shrine ->
            ShrineItemCard(shrine = shrine, isDlc = false)
        }

        if (activeRegion.dlcShrines.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        R.string.map_dlc_shrines_title_format,
                        activeRegion.dlcShrines.size
                    ),
                    color = GoldAccent,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            items(
                items = activeRegion.dlcShrines,
                key = { "dlc_shrine_${activeRegion.name}_${it.name}" }
            ) { shrine ->
                ShrineItemCard(shrine = shrine, isDlc = true)
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun HyruleInteractiveMapCard(
    regions: List<HyruleRegion>,
    activeRegion: HyruleRegion,
    onSelectRegion: (HyruleRegion) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.72f)),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1280f / 1067f)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_botw_hyrule_map),
                    contentDescription = stringResource(R.string.cd_botw_map_image),
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                regions.forEach { region ->
                    val pin = HyruleMapMetadata.pinForRegion(region.name)
                    val isSelected = region.name.equals(activeRegion.name, ignoreCase = true)
                    val pinSize = if (isSelected) 30.dp else 22.dp
                    val halfPin = pinSize / 2
                    val xOffset = (maxWidth * pin.xFraction - halfPin)
                        .coerceIn(4.dp, maxWidth - pinSize - 4.dp)
                    val yOffset = (maxHeight * pin.yFraction - halfPin)
                        .coerceIn(4.dp, maxHeight - pinSize - 4.dp)

                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) {
                            SpotlightButtonGold
                        } else {
                            ZonaiGreenDark.copy(alpha = 0.92f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.2.dp,
                            color = CardWhite
                        ),
                        shadowElevation = if (isSelected) 6.dp else 2.dp,
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .size(pinSize)
                            .clip(CircleShape)
                            .clickable { onSelectRegion(region) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CellTower,
                                contentDescription = stringResource(
                                    R.string.cd_map_region_pin_format,
                                    region.name.toDisplayTitle()
                                ),
                                tint = if (isSelected) SpotlightBgDark else CardWhite,
                                modifier = Modifier.size(if (isSelected) 17.dp else 12.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = SpotlightBgDark.copy(alpha = 0.88f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = SpotlightButtonGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeRegion.name.toDisplayTitle(),
                            color = CardWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.map_tap_pin_hint),
                color = InkBrownMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegionOverviewCard(
    region: HyruleRegion,
    compendiumZoneName: String,
    onExploreZoneEntries: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.4.dp, GoldAccent.copy(alpha = 0.72f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SpotlightBgDark,
                            HeroEmeraldDeep
                        )
                    )
                )
        ) {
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
                    Text(
                        text = region.name.toDisplayTitle(),
                        color = CardWhite,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.map_region_shrine_count_format,
                                    region.shrines.size
                                ),
                                color = MonsterHpBadgeGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }

                        if (region.dlcShrines.isNotEmpty()) {
                            Surface(
                                color = SpotlightButtonGold.copy(alpha = 0.22f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.map_region_dlc_count_format,
                                        region.dlcShrines.size
                                    ),
                                    color = SpotlightButtonGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.map_settlements_title),
                    color = MonsterCardCream,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (region.settlements.isEmpty()) {
                    Text(
                        text = stringResource(R.string.map_no_settlements),
                        color = MonsterCardCream.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        region.settlements.forEach { settlement ->
                            Surface(
                                color = MonsterCardSurfaceTint,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MintBorderGreen.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationCity,
                                        contentDescription = null,
                                        tint = MonsterHpBadgeGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = settlement.toDisplayTitle(),
                                        color = CardWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onExploreZoneEntries,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpotlightButtonGold,
                        contentColor = SpotlightBgDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.map_explore_entries_cta, compendiumZoneName),
                        color = SpotlightBgDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(
                            R.string.cd_open_location_format,
                            compendiumZoneName
                        ),
                        tint = SpotlightBgDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShrineItemCard(
    shrine: HyruleShrine,
    isDlc: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.1.dp,
            if (isDlc) GoldAccent.copy(alpha = 0.7f) else ParchmentBorderGold
        ),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDlc) GoldAccent.copy(alpha = 0.14f) else ParchmentSurfaceTint
                    )
                    .border(
                        1.dp,
                        if (isDlc) GoldAccent.copy(alpha = 0.6f) else ParchmentBorderGold,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDlc) Icons.Rounded.AutoAwesome else Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = if (isDlc) GoldAccent else ZonaiGreenDark,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = shrine.name.toDisplayTitle(),
                        color = InkBrownDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isDlc) {
                        Surface(
                            color = GoldAccent.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = stringResource(R.string.detail_tag_dlc),
                                color = GoldAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(
                        R.string.map_shrine_puzzle_format,
                        shrine.puzzle.toDisplayTitle()
                    ),
                    color = InkBrownMuted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
