package com.unam.hyrulecompendium.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unam.hyrulecompendium.R
import com.unam.hyrulecompendium.ui.components.ZeldaGoldOrnamentDivider
import com.unam.hyrulecompendium.ui.theme.CardWhite
import com.unam.hyrulecompendium.ui.theme.ErrorCrimson
import com.unam.hyrulecompendium.ui.theme.ForestGreen
import com.unam.hyrulecompendium.ui.theme.GoldAccent
import com.unam.hyrulecompendium.ui.theme.MintBorderGreen
import com.unam.hyrulecompendium.ui.theme.MonsterCardCream
import com.unam.hyrulecompendium.ui.theme.MonsterCardSurfaceTint
import com.unam.hyrulecompendium.ui.theme.SpotlightBgDark
import com.unam.hyrulecompendium.ui.theme.SpotlightButtonGold
import com.unam.hyrulecompendium.ui.theme.TextDark
import com.unam.hyrulecompendium.ui.theme.ZonaiGlowGreen
import com.unam.hyrulecompendium.ui.theme.ZonaiGreenDark
import com.unam.hyrulecompendium.viewmodel.CompendiumViewModel

@Composable
fun LoginScreen(
    viewModel: CompendiumViewModel,
    onLoginSuccess: () -> Unit
) {
    val state by viewModel.loginState.collectAsStateWithLifecycle()
    val isMuted by viewModel.audioManager.isMuted.collectAsStateWithLifecycle()
    val darkPanelBottomColor = Color(0xFF0E221B)
    val darkErrorCoral = Color(0xFFFF8A80)

    DisposableEffect(Unit) {
        viewModel.startLoginMusic()
        onDispose {
            viewModel.stopLoginMusic()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Imagen panoramica de fondo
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
                            Color.Black.copy(alpha = 0.14f),
                            Color.Transparent,
                            SpotlightBgDark.copy(alpha = 0.72f)
                        )
                    )
                )
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = screenHeight),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Logo superior
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 56.dp, bottom = 20.dp, start = 24.dp, end = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.totk_logo),
                            contentDescription = stringResource(R.string.cd_zelda_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth(0.74f)
                                .height(136.dp)
                        )
                    }

                    // Panel inferior oscuro para el formulario de acceso
                    val sheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = sheetShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.72f)),
                        shadowElevation = 14.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            SpotlightBgDark.copy(alpha = 0.96f),
                                            darkPanelBottomColor
                                        )
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 24.dp, vertical = 20.dp)
                            ) {
                                // Barra decorativa superior
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .width(44.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent.copy(alpha = 0.65f))
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Surface(
                                    color = GoldAccent.copy(alpha = 0.16f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Explore,
                                            contentDescription = null,
                                            tint = SpotlightButtonGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = stringResource(R.string.login_archive_badge),
                                            color = SpotlightButtonGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                val welcomeText = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = CardWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append(stringResource(R.string.login_welcome_prefix))
                                        append(" ")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = SpotlightButtonGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append(stringResource(R.string.login_welcome_highlight))
                                    }
                                }

                                Text(
                                    text = welcomeText,
                                    fontSize = 24.sp,
                                    lineHeight = 30.sp,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                ZeldaGoldOrnamentDivider(color = SpotlightButtonGold)

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = stringResource(R.string.login_email_label),
                                    color = MonsterCardCream,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = state.email,
                                    onValueChange = viewModel::onEmailChanged,
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = CardWhite),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    enabled = !state.isLoading,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Email,
                                            contentDescription = stringResource(R.string.cd_email_icon),
                                            tint = SpotlightButtonGold
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.login_email_placeholder),
                                            color = MonsterCardCream.copy(alpha = 0.50f)
                                        )
                                    },
                                    isError = state.emailErrorRes != null,
                                    supportingText = state.emailErrorRes?.let { errorRes ->
                                        {
                                            Text(
                                                text = stringResource(errorRes),
                                                color = darkErrorCoral
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = CardWhite,
                                        unfocusedTextColor = CardWhite,
                                        errorTextColor = CardWhite,
                                        disabledTextColor = CardWhite.copy(alpha = 0.75f),
                                        cursorColor = SpotlightButtonGold,
                                        focusedContainerColor = MonsterCardSurfaceTint.copy(alpha = 0.92f),
                                        unfocusedContainerColor = MonsterCardSurfaceTint.copy(alpha = 0.85f),
                                        errorContainerColor = MonsterCardSurfaceTint.copy(alpha = 0.92f),
                                        focusedBorderColor = SpotlightButtonGold,
                                        unfocusedBorderColor = MintBorderGreen.copy(alpha = 0.55f),
                                        errorBorderColor = darkErrorCoral
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = stringResource(R.string.login_password_label),
                                    color = MonsterCardCream,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = state.password,
                                    onValueChange = viewModel::onPasswordChanged,
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = CardWhite),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    enabled = !state.isLoading,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = stringResource(R.string.cd_password_icon),
                                            tint = SpotlightButtonGold
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                                            Icon(
                                                imageVector = if (state.isPasswordVisible) {
                                                    Icons.Outlined.VisibilityOff
                                                } else {
                                                    Icons.Outlined.Visibility
                                                },
                                                contentDescription = stringResource(
                                                    if (state.isPasswordVisible) {
                                                        R.string.cd_hide_password
                                                    } else {
                                                        R.string.cd_show_password
                                                    }
                                                ),
                                                tint = MonsterCardCream
                                            )
                                        }
                                    },
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.login_password_placeholder),
                                            color = MonsterCardCream.copy(alpha = 0.50f)
                                        )
                                    },
                                    visualTransformation = if (state.isPasswordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    isError = state.passwordErrorRes != null,
                                    supportingText = state.passwordErrorRes?.let { errorRes ->
                                        {
                                            Text(
                                                text = stringResource(errorRes),
                                                color = darkErrorCoral
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { viewModel.attemptLogin(onLoginSuccess) }
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = CardWhite,
                                        unfocusedTextColor = CardWhite,
                                        errorTextColor = CardWhite,
                                        disabledTextColor = CardWhite.copy(alpha = 0.75f),
                                        cursorColor = SpotlightButtonGold,
                                        focusedContainerColor = MonsterCardSurfaceTint.copy(alpha = 0.92f),
                                        unfocusedContainerColor = MonsterCardSurfaceTint.copy(alpha = 0.85f),
                                        errorContainerColor = MonsterCardSurfaceTint.copy(alpha = 0.92f),
                                        focusedBorderColor = SpotlightButtonGold,
                                        unfocusedBorderColor = MintBorderGreen.copy(alpha = 0.55f),
                                        errorBorderColor = darkErrorCoral
                                    )
                                )

                                state.generalErrorRes?.let { errorRes ->
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        color = ErrorCrimson.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, darkErrorCoral),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = stringResource(errorRes),
                                            color = CardWhite,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { viewModel.attemptLogin(onLoginSuccess) },
                                    enabled = !state.isLoading,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, SpotlightButtonGold),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ForestGreen,
                                        contentColor = CardWhite
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = stringResource(R.string.cd_arrow_forward),
                                        tint = SpotlightButtonGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.login_button),
                                        color = CardWhite,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TextButton(
                                        onClick = { viewModel.setHintDialogVisible(true) },
                                        enabled = !state.isLoading
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                            contentDescription = null,
                                            tint = SpotlightButtonGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = stringResource(R.string.login_forgot_code),
                                            color = SpotlightButtonGold,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Boton flotante de audio en la esquina superior derecha
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp),
            shape = CircleShape,
            color = SpotlightBgDark.copy(alpha = 0.82f),
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f))
        ) {
            IconButton(
                onClick = viewModel::toggleAudioMute,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = if (isMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = stringResource(
                        if (isMuted) R.string.cd_toggle_sound_off else R.string.cd_toggle_sound_on
                    ),
                    tint = if (isMuted) MonsterCardCream else SpotlightButtonGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (state.isLoading) {
            ZonaiLoadingOverlay()
        }

        if (state.showHintDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setHintDialogVisible(false) },
                containerColor = CardWhite,
                title = {
                    Text(
                        text = stringResource(R.string.login_hint_title),
                        fontWeight = FontWeight.Bold,
                        color = ZonaiGreenDark
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.login_hint_message),
                        color = TextDark
                    )
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.setHintDialogVisible(false) }) {
                        Text(
                            text = stringResource(R.string.login_hint_confirm),
                            color = ZonaiGreenDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ZonaiLoadingOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "zonai_ring_transition")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zonai_ring_rotation"
    )
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zonai_ring_glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .scale(glowScale)
                        .clip(CircleShape)
                        .background(ZonaiGlowGreen.copy(alpha = 0.22f))
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_zonai_ring),
                    contentDescription = stringResource(R.string.cd_zonai_ring),
                    modifier = Modifier
                        .size(116.dp)
                        .rotate(rotation)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                color = ZonaiGreenDark.copy(alpha = 0.94f),
                shape = CircleShape,
                border = BorderStroke(1.dp, MintBorderGreen.copy(alpha = 0.6f))
            ) {
                Text(
                    text = stringResource(R.string.login_syncing_purah_pad),
                    color = CardWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}
