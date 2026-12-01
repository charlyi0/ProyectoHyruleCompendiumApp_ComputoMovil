package com.unam.hyrulecompendium.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterCenterFocus
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unam.hyrulecompendium.R
import com.unam.hyrulecompendium.data.model.CompendiumCategory
import com.unam.hyrulecompendium.data.model.CompendiumEntry
import com.unam.hyrulecompendium.data.model.MonsterStatsProvider
import com.unam.hyrulecompendium.ui.components.CompendiumCategoryDropdownButton
import com.unam.hyrulecompendium.ui.components.CompendiumNetworkImage
import com.unam.hyrulecompendium.ui.components.ErrorStateView
import com.unam.hyrulecompendium.ui.components.HeroCircleActionContainer
import com.unam.hyrulecompendium.ui.components.HyruleDarkHeroHeader
import com.unam.hyrulecompendium.ui.components.HyruleWallpaperBackground
import com.unam.hyrulecompendium.ui.components.LoadingStateView
import com.unam.hyrulecompendium.ui.components.ZeldaGoldOrnamentDivider
import com.unam.hyrulecompendium.ui.components.toDisplayTitle
import com.unam.hyrulecompendium.ui.theme.GoldAccent
import com.unam.hyrulecompendium.ui.theme.InkBrownDark
import com.unam.hyrulecompendium.ui.theme.InkBrownMuted
import com.unam.hyrulecompendium.ui.theme.MintBorderGreen
import com.unam.hyrulecompendium.ui.theme.MonsterCardCream
import com.unam.hyrulecompendium.ui.theme.MonsterCardSurfaceTint
import com.unam.hyrulecompendium.ui.theme.ParchmentBorderGold
import com.unam.hyrulecompendium.ui.theme.ParchmentCard
import com.unam.hyrulecompendium.ui.theme.ParchmentSurfaceTint
import com.unam.hyrulecompendium.ui.theme.RealmMonstersAccent
import com.unam.hyrulecompendium.ui.theme.SpotlightBgDark
import com.unam.hyrulecompendium.ui.theme.SpotlightButtonGold
import com.unam.hyrulecompendium.ui.theme.ZonaiGreenDark
import com.unam.hyrulecompendium.viewmodel.CompendiumViewModel
import com.unam.hyrulecompendium.viewmodel.UiState

@Composable
fun DetailScreen(
    entryId: Int,
    categoryApiName: String,
    viewModel: CompendiumViewModel,
    onBackClick: () -> Unit,
    onCategorySelected: (CompendiumCategory) -> Unit,
    onOpenMap: () -> Unit,
    onLocationClick: (String) -> Unit
) {
    val detailState by viewModel.entryDetailState.collectAsStateWithLifecycle()
    val categoryEnum = CompendiumCategory.fromApiName(categoryApiName)

    LaunchedEffect(entryId) {
        viewModel.loadEntryDetail(entryId)
    }

    val isDlc = (detailState as? UiState.Success)?.data?.dlc == true

    HyruleWallpaperBackground(
        scrimTopAlpha = 0.86f,
        scrimBottomAlpha = 0.95f
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HyruleDarkHeroHeader(
                eyebrow = stringResource(R.string.hero_eyebrow_detail),
                title = stringResource(categoryEnum.titleRes),
                onBackClick = onBackClick,
                trailingActions = {
                    Surface(
                        color = if (isDlc) {
                            SpotlightButtonGold.copy(alpha = 0.22f)
                        } else {
                            MonsterCardSurfaceTint
                        },
                        shape = CircleShape,
                        border = BorderStroke(
                            1.dp,
                            if (isDlc) SpotlightButtonGold else MintBorderGreen.copy(alpha = 0.55f)
                        )
                    ) {
                        Text(
                            text = stringResource(
                                if (isDlc) R.string.detail_tag_dlc else R.string.detail_tag_base_game
                            ),
                            color = if (isDlc) SpotlightButtonGold else MonsterCardCream,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    HeroCircleActionContainer {
                        IconButton(
                            onClick = viewModel::retryEntryDetail,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh_data),
                                tint = SpotlightButtonGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HeroCircleActionContainer {
                        CompendiumCategoryDropdownButton(
                            currentCategory = categoryEnum,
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
                }
            )

            when (val state = detailState) {
                is UiState.Loading -> {
                    LoadingStateView(modifier = Modifier.weight(1f))
                }
                is UiState.Error -> {
                    ErrorStateView(
                        error = state,
                        onRetry = viewModel::retryEntryDetail,
                        modifier = Modifier.weight(1f)
                    )
                }
                is UiState.Success -> {
                    DetailSuccessContent(
                        entry = state.data,
                        onLocationClick = { location ->
                            viewModel.playSelectionSfx()
                            onLocationClick(location)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSuccessContent(
    entry: CompendiumEntry,
    onLocationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTitle = entry.name.toDisplayTitle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Imagen, numero de compendio y titulo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, ParchmentBorderGold),
            colors = CardDefaults.cardColors(containerColor = ParchmentCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ParchmentSurfaceTint)
                        .border(1.dp, ParchmentBorderGold, RoundedCornerShape(14.dp))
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

                    Surface(
                        color = SpotlightBgDark.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.7f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.detail_entry_number_format, entry.id),
                            color = SpotlightButtonGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = displayTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBrownDark,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                ZeldaGoldOrnamentDivider(
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }

        // Descripcion de la entrada
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, ParchmentBorderGold),
            colors = CardDefaults.cardColors(containerColor = ParchmentCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.FilterCenterFocus,
                        contentDescription = stringResource(R.string.cd_description_icon),
                        tint = ZonaiGreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.detail_description_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBrownDark
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = entry.description,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = InkBrownDark
                )
            }
        }

        // Ubicaciones comunes interactivas
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, ParchmentBorderGold),
            colors = CardDefaults.cardColors(containerColor = ParchmentCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(ZonaiGreenDark)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.detail_common_locations_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBrownDark
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val locations = entry.commonLocations.orEmpty().filter { it.isNotBlank() }
                if (locations.isEmpty()) {
                    Text(
                        text = stringResource(R.string.detail_unknown_location),
                        fontSize = 14.sp,
                        color = InkBrownMuted
                    )
                } else {
                    Text(
                        text = stringResource(R.string.detail_locations_tap_hint),
                        fontSize = 11.sp,
                        color = InkBrownMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        locations.forEach { location ->
                            Surface(
                                onClick = { onLocationClick(location) },
                                color = ParchmentSurfaceTint,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, ZonaiGreenDark.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Place,
                                        contentDescription = stringResource(R.string.cd_location_pin),
                                        tint = ZonaiGreenDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = location,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textDecoration = TextDecoration.Underline,
                                        color = ZonaiGreenDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = stringResource(
                                            R.string.cd_open_location_format,
                                            location
                                        ),
                                        tint = ZonaiGreenDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Propiedades de combate, cocina, HP y objetos obtenidos
        val isMonster = entry.category.equals(CompendiumCategory.MONSTERS.apiPath, ignoreCase = true)
        val isCreature = entry.category.equals(CompendiumCategory.CREATURES.apiPath, ignoreCase = true)
        val hasProperties = isMonster ||
            isCreature ||
            (entry.properties?.attack ?: 0) > 0 ||
            (entry.properties?.defense ?: 0) > 0 ||
            !entry.cookingEffect.isNullOrBlank() ||
            (entry.heartsRecovered ?: 0f) > 0f ||
            !entry.drops.isNullOrEmpty()

        if (hasProperties) {
            EntryPropertiesCard(
                entry = entry,
                isMonster = isMonster,
                isCreature = isCreature
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun EntryPropertiesCard(
    entry: CompendiumEntry,
    isMonster: Boolean,
    isCreature: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, ParchmentBorderGold),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.detail_properties_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InkBrownDark
            )

            ZeldaGoldOrnamentDivider()

            if (isMonster || isCreature) {
                val hp = MonsterStatsProvider.getHpForEntry(entry)
                val hpTint = if (isMonster) RealmMonstersAccent else ZonaiGreenDark
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = hpTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.detail_hp_format, hp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = hpTint
                    )
                }
            }

            entry.properties?.attack?.takeIf { it > 0 }?.let { attack ->
                Text(
                    text = stringResource(R.string.detail_attack_format, attack),
                    fontSize = 14.sp,
                    color = InkBrownDark
                )
            }

            entry.properties?.defense?.takeIf { it > 0 }?.let { defense ->
                Text(
                    text = stringResource(R.string.detail_defense_format, defense),
                    fontSize = 14.sp,
                    color = InkBrownDark
                )
            }

            entry.cookingEffect?.takeIf { it.isNotBlank() }?.let { effect ->
                Text(
                    text = stringResource(R.string.detail_cooking_effect_format, effect.toDisplayTitle()),
                    fontSize = 14.sp,
                    color = InkBrownDark
                )
            }

            entry.heartsRecovered?.takeIf { it > 0f }?.let { hearts ->
                Text(
                    text = stringResource(R.string.detail_hearts_recovered_format, hearts.toString()),
                    fontSize = 14.sp,
                    color = InkBrownDark
                )
            }

            val drops = entry.drops.orEmpty().filter { it.isNotBlank() }
            if (drops.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.detail_drops_title),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ZonaiGreenDark
                )
                drops.forEach { drop ->
                    Surface(
                        color = ParchmentSurfaceTint,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ParchmentBorderGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.cd_drop_item),
                                tint = GoldAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.detail_bullet_item_format,
                                    drop.toDisplayTitle()
                                ),
                                fontSize = 14.sp,
                                color = InkBrownDark
                            )
                        }
                    }
                }
            }
        }
    }
}
