package com.unam.hyrulecompendium.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.unam.hyrulecompendium.R
import com.unam.hyrulecompendium.data.model.CompendiumCategory
import com.unam.hyrulecompendium.data.model.CompendiumEntry
import com.unam.hyrulecompendium.data.model.MonsterStatsProvider
import com.unam.hyrulecompendium.ui.theme.CardWhite
import com.unam.hyrulecompendium.ui.theme.ErrorCrimson
import com.unam.hyrulecompendium.ui.theme.ForestGreen
import com.unam.hyrulecompendium.ui.theme.GoldAccent
import com.unam.hyrulecompendium.ui.theme.HeroEmeraldDeep
import com.unam.hyrulecompendium.ui.theme.InkBrownDark
import com.unam.hyrulecompendium.ui.theme.InkBrownMuted
import com.unam.hyrulecompendium.ui.theme.MintBorderGreen
import com.unam.hyrulecompendium.ui.theme.MonsterCardCream
import com.unam.hyrulecompendium.ui.theme.MonsterCardSurfaceTint
import com.unam.hyrulecompendium.ui.theme.MonsterHpBadgeGold
import com.unam.hyrulecompendium.ui.theme.ParchmentBackground
import com.unam.hyrulecompendium.ui.theme.ParchmentBorderGold
import com.unam.hyrulecompendium.ui.theme.ParchmentCard
import com.unam.hyrulecompendium.ui.theme.ParchmentSurfaceTint
import com.unam.hyrulecompendium.ui.theme.RealmCreaturesAccent
import com.unam.hyrulecompendium.ui.theme.RealmEquipmentAccent
import com.unam.hyrulecompendium.ui.theme.RealmMaterialsAccent
import com.unam.hyrulecompendium.ui.theme.RealmMonstersAccent
import com.unam.hyrulecompendium.ui.theme.RealmTreasureAccent
import com.unam.hyrulecompendium.ui.theme.SpotlightBgDark
import com.unam.hyrulecompendium.ui.theme.SpotlightButtonGold
import com.unam.hyrulecompendium.ui.theme.ZonaiGreenDark
import com.unam.hyrulecompendium.viewmodel.NetworkErrorType
import com.unam.hyrulecompendium.viewmodel.UiState
import java.util.Locale

// Fondo con el arte de Hyrule y un velo pergamino para mantener legible el contenido
@Composable
fun HyruleWallpaperBackground(
    modifier: Modifier = Modifier,
    scrimTopAlpha: Float = 0.86f,
    scrimBottomAlpha: Float = 0.95f,
    tintColor: Color = ParchmentBackground,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_hyrule_wallpaper),
            contentDescription = stringResource(R.string.cd_hyrule_wallpaper),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            tintColor.copy(alpha = scrimTopAlpha),
                            tintColor.copy(alpha = scrimBottomAlpha)
                        )
                    )
                )
        )
        content()
    }
}

// Boton circular oscuro con borde dorado usado en la cabecera
@Composable
fun HeroCircleActionContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.size(36.dp),
        shape = CircleShape,
        color = MonsterCardSurfaceTint.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, SpotlightButtonGold.copy(alpha = 0.45f))
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

// Cabecera curva en verde bosque oscuro con borde inferior dorado
@Composable
fun HyruleDarkHeroHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    bottomCornerRadius: Dp = 28.dp,
    onBackClick: (() -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val heroShape = RoundedCornerShape(
        bottomStart = bottomCornerRadius,
        bottomEnd = bottomCornerRadius
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = heroShape,
        color = Color.Transparent,
        shadowElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hyrule_zones_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.16f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SpotlightBgDark.copy(alpha = 0.96f),
                                HeroEmeraldDeep
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBackClick != null) {
                        HeroCircleActionContainer {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_navigate_back),
                                    tint = CardWhite,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    if (leadingContent != null) {
                        leadingContent()
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = eyebrow,
                            color = SpotlightButtonGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = title,
                            color = CardWhite,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (trailingActions != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            content = trailingActions
                        )
                    }
                }

                if (bottomContent != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    bottomContent()
                }
            }

            HorizontalDivider(
                thickness = 1.5.dp,
                color = SpotlightButtonGold.copy(alpha = 0.55f),
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

// Convierte los nombres en minusculas de la API a formato titulo
fun String.toDisplayTitle(): String {
    if (isBlank()) return this
    return split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
        }
    }
}

// Contenedor de Coil con animacion suave al cargar imagenes remotas
@Composable
fun CompendiumNetworkImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

// Separador horizontal dorado
@Composable
fun ZeldaGoldOrnamentDivider(
    modifier: Modifier = Modifier,
    color: Color = GoldAccent
) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = color.copy(alpha = 0.45f)
    )
}

@Composable
fun LoadingStateView(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Column(
        modifier = modifier
            .then(
                if (compact) {
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                } else {
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = ZonaiGreenDark,
            strokeWidth = 3.5.dp,
            modifier = Modifier.size(if (compact) 36.dp else 48.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.loading_compendium_data),
            style = MaterialTheme.typography.bodyMedium,
            color = InkBrownMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ErrorStateView(
    error: UiState.Error,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val message = when (error.errorType) {
        NetworkErrorType.NO_INTERNET -> stringResource(R.string.error_no_internet)
        NetworkErrorType.TIMEOUT -> stringResource(R.string.error_timeout)
        NetworkErrorType.HTTP_ERROR -> stringResource(
            R.string.error_http_format,
            error.httpCode ?: 500
        )
        NetworkErrorType.UNKNOWN -> stringResource(R.string.error_generic)
    }

    val content: @Composable () -> Unit = {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = ParchmentCard),
            border = BorderStroke(1.dp, ParchmentBorderGold),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = stringResource(R.string.error_title),
                    tint = ErrorCrimson,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.error_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkBrownDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkBrownMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpotlightBgDark,
                        contentColor = SpotlightButtonGold
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = SpotlightButtonGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.action_retry),
                        color = CardWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (compact) {
        Column(modifier = modifier.fillMaxWidth()) {
            content()
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}

// Color de acento asignado a cada categoria del compendio
fun realmAccentFor(category: CompendiumCategory): Color {
    return when (category) {
        CompendiumCategory.CREATURES -> RealmCreaturesAccent
        CompendiumCategory.EQUIPMENT -> RealmEquipmentAccent
        CompendiumCategory.MATERIALS -> RealmMaterialsAccent
        CompendiumCategory.MONSTERS -> RealmMonstersAccent
        CompendiumCategory.TREASURE -> RealmTreasureAccent
    }
}

private fun submenuTopicsFor(category: CompendiumCategory): List<Int> {
    return when (category) {
        CompendiumCategory.CREATURES -> listOf(
            R.string.menu_sub_creatures_1,
            R.string.menu_sub_creatures_2
        )
        CompendiumCategory.EQUIPMENT -> listOf(
            R.string.menu_sub_equipment_1,
            R.string.menu_sub_equipment_2
        )
        CompendiumCategory.MATERIALS -> listOf(
            R.string.menu_sub_materials_1,
            R.string.menu_sub_materials_2
        )
        CompendiumCategory.MONSTERS -> listOf(
            R.string.menu_sub_monsters_1,
            R.string.menu_sub_monsters_2
        )
        CompendiumCategory.TREASURE -> listOf(
            R.string.menu_sub_treasures_1,
            R.string.menu_sub_treasures_2
        )
    }
}

// Menu desplegable en la barra superior con las categorias y el mapa de Hyrule
@Composable
fun CompendiumCategoryDropdownButton(
    currentCategory: CompendiumCategory?,
    onCategorySelected: (CompendiumCategory) -> Unit,
    modifier: Modifier = Modifier,
    isMapSelected: Boolean = false,
    iconTint: Color = ZonaiGreenDark,
    onOpenMap: (() -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var expandedSubmenuKey by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier) {
        IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = stringResource(R.string.cd_open_categories_menu),
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = {
                menuExpanded = false
                expandedSubmenuKey = null
            },
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.widthIn(min = 282.dp, max = 314.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SpotlightBgDark,
                border = BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.78f)),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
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
                                        Color.Black.copy(alpha = 0.50f),
                                        Color.Black.copy(alpha = 0.64f),
                                        Color.Black.copy(alpha = 0.76f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.menu_categories_header),
                                color = SpotlightButtonGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.menu_categories_hint),
                                color = MonsterCardCream,
                                fontSize = 11.sp
                            )
                        }

                        HorizontalDivider(color = GoldAccent.copy(alpha = 0.45f))

                        CompendiumCategory.entries.forEach { category ->
                            val isCurrent = !isMapSelected && category == currentCategory
                            val submenuKey = category.apiPath
                            val isSubmenuOpen = expandedSubmenuKey == submenuKey
                            val accent = realmAccentFor(category)
                            val title = stringResource(category.titleRes)

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isCurrent) {
                                                Color.White.copy(alpha = 0.16f)
                                            } else {
                                                Color.Transparent
                                            }
                                        )
                                        .clickable {
                                            menuExpanded = false
                                            expandedSubmenuKey = null
                                            onCategorySelected(category)
                                        }
                                        .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(CardWhite.copy(alpha = 0.92f))
                                            .border(1.2.dp, accent, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = category.iconRes),
                                            contentDescription = stringResource(
                                                R.string.cd_category_icon_format,
                                                title
                                            ),
                                            contentScale = if (category == CompendiumCategory.CREATURES) {
                                                ContentScale.Fit
                                            } else {
                                                ContentScale.Crop
                                            },
                                            modifier = if (category == CompendiumCategory.CREATURES) {
                                                Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp)
                                            } else {
                                                Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = title,
                                            color = if (isCurrent) SpotlightButtonGold else CardWhite,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(category.subtitleRes),
                                            color = MonsterCardCream,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            expandedSubmenuKey = if (isSubmenuOpen) null else submenuKey
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSubmenuOpen) {
                                                Icons.Rounded.ExpandLess
                                            } else {
                                                Icons.Rounded.ExpandMore
                                            },
                                            contentDescription = stringResource(
                                                if (isSubmenuOpen) {
                                                    R.string.cd_collapse_submenu
                                                } else {
                                                    R.string.cd_expand_submenu
                                                }
                                            ),
                                            tint = SpotlightButtonGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isSubmenuOpen) {
                                    Surface(
                                        color = SpotlightBgDark.copy(alpha = 0.84f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.48f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 18.dp, end = 12.dp, bottom = 6.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        menuExpanded = false
                                                        expandedSubmenuKey = null
                                                        onCategorySelected(category)
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.menu_browse_all_format, title),
                                                    color = SpotlightButtonGold,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.ChevronRight,
                                                    contentDescription = null,
                                                    tint = SpotlightButtonGold,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }

                                            submenuTopicsFor(category).forEach { topicRes ->
                                                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            menuExpanded = false
                                                            expandedSubmenuKey = null
                                                            onCategorySelected(category)
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = stringResource(topicRes),
                                                        color = CardWhite,
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.ChevronRight,
                                                        contentDescription = null,
                                                        tint = MonsterCardCream,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (onOpenMap != null) {
                            val isMapSubmenuOpen = expandedSubmenuKey == "map"
                            val mapTitle = stringResource(R.string.cat_map_title)

                            HorizontalDivider(color = GoldAccent.copy(alpha = 0.45f))

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isMapSelected) {
                                                Color.White.copy(alpha = 0.16f)
                                            } else {
                                                Color.Transparent
                                            }
                                        )
                                        .clickable {
                                            menuExpanded = false
                                            expandedSubmenuKey = null
                                            onOpenMap()
                                        }
                                        .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(CardWhite.copy(alpha = 0.92f))
                                            .border(1.2.dp, ZonaiGreenDark, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Map,
                                            contentDescription = stringResource(
                                                R.string.cd_category_icon_format,
                                                mapTitle
                                            ),
                                            tint = ZonaiGreenDark,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mapTitle,
                                            color = if (isMapSelected) SpotlightButtonGold else CardWhite,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(R.string.cat_map_subtitle),
                                            color = MonsterCardCream,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            expandedSubmenuKey = if (isMapSubmenuOpen) null else "map"
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMapSubmenuOpen) {
                                                Icons.Rounded.ExpandLess
                                            } else {
                                                Icons.Rounded.ExpandMore
                                            },
                                            contentDescription = stringResource(
                                                if (isMapSubmenuOpen) {
                                                    R.string.cd_collapse_submenu
                                                } else {
                                                    R.string.cd_expand_submenu
                                                }
                                            ),
                                            tint = SpotlightButtonGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isMapSubmenuOpen) {
                                    Surface(
                                        color = SpotlightBgDark.copy(alpha = 0.84f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.48f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 18.dp, end = 12.dp, bottom = 6.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        menuExpanded = false
                                                        expandedSubmenuKey = null
                                                        onOpenMap()
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.menu_browse_all_format, mapTitle),
                                                    color = SpotlightButtonGold,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.ChevronRight,
                                                    contentDescription = null,
                                                    tint = SpotlightButtonGold,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }

                                            listOf(R.string.menu_sub_map_1, R.string.menu_sub_map_2).forEach { topicRes ->
                                                HorizontalDivider(color = GoldAccent.copy(alpha = 0.25f))
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            menuExpanded = false
                                                            expandedSubmenuKey = null
                                                            onOpenMap()
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = stringResource(topicRes),
                                                        color = CardWhite,
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.ChevronRight,
                                                        contentDescription = null,
                                                        tint = MonsterCardCream,
                                                        modifier = Modifier.size(14.dp)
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
            }
        }
    }
}

// Barra con el historial reciente de busquedas guardado localmente
@Composable
fun SearchHistoryBar(
    history: List<String>,
    onSelectQuery: (String) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.search_history_label),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = InkBrownDark
            )
            TextButton(
                onClick = onClearAll,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_clear_history),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ErrorCrimson
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = history,
                key = { "history_$it" }
            ) { queryItem ->
                Surface(
                    onClick = { onSelectQuery(queryItem) },
                    shape = RoundedCornerShape(10.dp),
                    color = ParchmentCard,
                    border = BorderStroke(1.dp, ParchmentBorderGold)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = 10.dp,
                            end = 6.dp,
                            top = 5.dp,
                            bottom = 5.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = stringResource(R.string.cd_history_icon),
                            tint = ZonaiGreenDark,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = queryItem,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkBrownDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { onRemoveItem(queryItem) },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_remove_history_item),
                                tint = InkBrownMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Tarjeta de cuadricula estilo pergamino para entradas generales
@Composable
fun ParchmentEntryGridCard(
    entryId: Int,
    displayTitle: String,
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    footerContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, ParchmentBorderGold),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ParchmentSurfaceTint)
                    .border(1.dp, ParchmentBorderGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            ) {
                CompendiumNetworkImage(
                    imageUrl = imageUrl,
                    contentDescription = stringResource(
                        R.string.cd_entry_image_format,
                        displayTitle
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    color = SpotlightBgDark.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.8.dp, SpotlightButtonGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.grid_entry_id_format, entryId),
                        color = SpotlightButtonGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = displayTitle,
                color = InkBrownDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            if (footerContent != null) {
                Spacer(modifier = Modifier.height(5.dp))
                footerContent()
            }
        }
    }
}

// Tarjeta de cuadricula verde bosque para monstruos
@Composable
fun MonsterEntryGridCard(
    entryId: Int,
    displayTitle: String,
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    footerContent: @Composable ColumnScope.() -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.72f)),
        colors = CardDefaults.cardColors(containerColor = ZonaiGreenDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MonsterCardSurfaceTint)
            ) {
                CompendiumNetworkImage(
                    imageUrl = imageUrl,
                    contentDescription = stringResource(
                        R.string.cd_entry_image_format,
                        displayTitle
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    color = SpotlightBgDark.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.grid_entry_id_format, entryId),
                        color = CardWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = displayTitle,
                color = CardWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(5.dp))
            footerContent()
        }
    }
}

// Tarjeta horizontal de lista estilo pergamino para entradas generales
@Composable
fun ParchmentEntryListCard(
    entry: CompendiumEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    categoryLabel: String? = null,
    categoryAccent: Color = ZonaiGreenDark
) {
    val displayTitle = entry.name.toDisplayTitle()
    val locationText = entry.commonLocations.orEmpty()
        .filter { it.isNotBlank() }
        .joinToString(", ")
        .ifBlank { stringResource(R.string.detail_unknown_location) }
    val categoryEnum = CompendiumCategory.fromApiName(entry.category)
    val isCreature = categoryEnum == CompendiumCategory.CREATURES

    val statText: String? = when {
        isCreature -> stringResource(
            R.string.monster_hp_format,
            MonsterStatsProvider.getHpForCreature(entry.name)
        )
        (entry.properties?.attack ?: 0) > 0 -> stringResource(
            R.string.rec_stat_attack_format,
            entry.properties?.attack ?: 0
        )
        (entry.properties?.defense ?: 0) > 0 -> stringResource(
            R.string.rec_stat_defense_format,
            entry.properties?.defense ?: 0
        )
        (entry.heartsRecovered ?: 0f) > 0f -> {
            val hearts = entry.heartsRecovered ?: 0f
            val heartsText = if (hearts % 1f == 0f) hearts.toInt().toString() else hearts.toString()
            stringResource(R.string.list_stat_hearts_format, heartsText)
        }
        !entry.cookingEffect.isNullOrBlank() -> entry.cookingEffect.toDisplayTitle()
        else -> null
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, ParchmentBorderGold),
        colors = CardDefaults.cardColors(containerColor = ParchmentCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ParchmentSurfaceTint)
                    .border(1.dp, ParchmentBorderGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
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
                    color = SpotlightBgDark.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.8.dp, SpotlightButtonGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.grid_entry_id_format, entry.id),
                        color = SpotlightButtonGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    color = InkBrownDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (categoryLabel != null || statText != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (categoryLabel != null) {
                            Surface(
                                color = categoryAccent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = categoryLabel,
                                    color = categoryAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (statText != null) {
                            Surface(
                                color = ParchmentSurfaceTint,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ParchmentBorderGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isCreature) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = ZonaiGreenDark,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                    }
                                    Text(
                                        text = statText,
                                        color = ZonaiGreenDark,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = stringResource(R.string.cd_location_pin),
                        tint = ZonaiGreenDark,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = locationText,
                        color = InkBrownMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.cd_navigate_arrow),
                tint = InkBrownMuted
            )
        }
    }
}

// Tarjeta horizontal de lista verde bosque para monstruos
@Composable
fun MonsterEntryListCard(
    entry: CompendiumEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    categoryLabel: String? = null
) {
    val displayTitle = entry.name.toDisplayTitle()
    val hp = MonsterStatsProvider.getHpForMonster(entry.name)
    val locationText = entry.commonLocations.orEmpty()
        .filter { it.isNotBlank() }
        .joinToString(", ")
        .ifBlank { stringResource(R.string.detail_unknown_location) }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.72f)),
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MonsterCardSurfaceTint)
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
                    color = SpotlightBgDark.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.grid_entry_id_format, entry.id),
                        color = CardWhite,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    color = CardWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (categoryLabel != null) {
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = categoryLabel,
                                color = MonsterCardCream,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = MonsterHpBadgeGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.monster_hp_format, hp),
                                color = CardWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Surface(
                    color = MonsterCardSurfaceTint,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MintBorderGreen.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Place,
                            contentDescription = stringResource(R.string.cd_location_pin),
                            tint = MonsterHpBadgeGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = locationText,
                            color = MonsterCardCream,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.cd_navigate_arrow),
                tint = MonsterCardCream
            )
        }
    }
}

// Buscador oscuro integrado en la cabecera con texto blanco
@Composable
fun EmeraldHeroSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholderText: String,
    onSearchDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = CardWhite),
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search_icon),
                tint = SpotlightButtonGold
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = MonsterCardCream
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = placeholderText,
                color = MonsterCardCream.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchDone() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = CardWhite,
            unfocusedTextColor = CardWhite,
            errorTextColor = CardWhite,
            disabledTextColor = CardWhite.copy(alpha = 0.75f),
            cursorColor = SpotlightButtonGold,
            focusedContainerColor = MonsterCardSurfaceTint,
            unfocusedContainerColor = MonsterCardSurfaceTint.copy(alpha = 0.90f),
            focusedBorderColor = SpotlightButtonGold,
            unfocusedBorderColor = MintBorderGreen.copy(alpha = 0.55f)
        )
    )
}
