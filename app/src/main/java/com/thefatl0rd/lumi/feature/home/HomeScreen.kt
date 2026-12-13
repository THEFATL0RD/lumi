package com.thefatl0rd.lumi.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thefatl0rd.lumi.R
import com.thefatl0rd.lumi.core.designsystem.LocalLumiColors
import com.thefatl0rd.lumi.core.designsystem.LumiDimens
import com.thefatl0rd.lumi.core.designsystem.LumiTheme
import com.thefatl0rd.lumi.core.model.ThemeSelection
import com.thefatl0rd.lumi.core.model.TorchCapability
import com.thefatl0rd.lumi.core.model.TorchError
import com.thefatl0rd.lumi.core.model.TorchStatus
import com.thefatl0rd.lumi.feature.home.components.AmbientParticles
import com.thefatl0rd.lumi.feature.home.components.FallingBulbControl
import com.thefatl0rd.lumi.feature.home.components.NimaCharacter
import com.thefatl0rd.lumi.feature.home.components.NimaExpression
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: LumiUiState,
    onPrimaryAction: () -> Unit,
    onTurnOff: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRefreshState: () -> Unit,
    onStrengthChanged: (Int) -> Unit,
    onConfirmPermissionExplainer: () -> Unit,
    onDismissPermissionExplainer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLumiColors.current
    val status = state.torchStatus
    val isLit = status is TorchStatus.On || (status is TorchStatus.NoFlash && state.previewBulbOn)
    val isPending = status is TorchStatus.TurningOn || status is TorchStatus.TurningOff
    val isUnavailable = status is TorchStatus.Unavailable || status is TorchStatus.Error

    val expression = when (status) {
        is TorchStatus.On -> NimaExpression.CELEBRATING
        is TorchStatus.TurningOn -> NimaExpression.ANTICIPATING
        is TorchStatus.TurningOff -> NimaExpression.GOODNIGHT
        is TorchStatus.PermissionDenied, is TorchStatus.PermissionRequired -> NimaExpression.PERMISSION_DENIED
        is TorchStatus.Unavailable, is TorchStatus.Error -> NimaExpression.UNAVAILABLE
        is TorchStatus.NoFlash -> if (state.previewBulbOn) NimaExpression.CELEBRATING else NimaExpression.PERMISSION_DENIED
        is TorchStatus.Off, is TorchStatus.Unknown -> NimaExpression.WELCOMING
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundDeep)
            .systemBarsPadding()
            .displayCutoutPadding()
    ) {
        // Non-interactive bounded particle layer
        AmbientParticles(
            isTorchOn = isLit,
            animationMode = state.effectiveAnimationMode,
            isForegrounded = state.isAppForegrounded
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = LumiDimens.MaxContentWidth)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = LumiDimens.ScreenPaddingHorizontal,
                    vertical = LumiDimens.ScreenPaddingVertical
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Brand mark + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(LumiDimens.MinTouchTarget)
                        .testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings_button),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(LumiDimens.IconSize)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Authoritative Status Pill
            TorchStatusPill(
                status = status,
                previewBulbOn = state.previewBulbOn,
                autoOffRemainingSeconds = state.autoOffRemainingSeconds
            )

            if (status is TorchStatus.NoFlash) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.statusWarningContainer,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Text(
                        text = stringResource(R.string.preview_mode_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.statusWarningContent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Speech bubble (wraps cleanly on large fonts)
            CompanionSpeechBubble(
                status = status,
                showCharacter = state.preferences.showCharacter,
                previewBulbOn = state.previewBulbOn
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Central Character Stage + Falling Bulb
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 250.dp, max = 320.dp),
                contentAlignment = Alignment.Center
            ) {
                if (state.preferences.showCharacter) {
                    NimaCharacter(
                        expression = expression,
                        animationMode = state.effectiveAnimationMode,
                        isForegrounded = state.isAppForegrounded,
                        celebrationEventId = state.celebrationEventId,
                        modifier = Modifier
                            .size(270.dp)
                            .semantics {
                                contentDescription = ""
                            }
                    )

                    // Dedicated semantic tap target over Nima's offered hand
                    if (!isLit && !isPending && !isUnavailable) {
                        val handA11yLabel = stringResource(R.string.cd_turn_on_a11y)
                        Box(
                            modifier = Modifier
                                .offset(x = 74.dp, y = 26.dp)
                                .size(84.dp)
                                .clip(CircleShape)
                                .testTag("nima_hand_target")
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = stringResource(R.string.action_turn_torch_on),
                                    onClick = onPrimaryAction
                                )
                                .semantics {
                                    contentDescription = handA11yLabel
                                }
                        )
                    }
                } else {
                    // Accessible simple mode fallback visual
                    Surface(
                        shape = CircleShape,
                        color = if (isLit) colors.statusOnContainer else colors.surfaceCard,
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isLit) colors.bulbGold else colors.borderSubtle
                        ),
                        modifier = Modifier
                            .size(140.dp)
                            .clickable(
                                enabled = !isPending,
                                role = Role.Button,
                                onClick = { if (isLit) onTurnOff() else onPrimaryAction() }
                            )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isLit) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                contentDescription = if (isLit) {
                                    stringResource(R.string.cd_turn_off_a11y)
                                } else {
                                    stringResource(R.string.cd_turn_on_a11y)
                                },
                                tint = if (isLit) colors.bulbGold else colors.accentSeafoam,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                }

                // Falling light bulb (persistent OFF control when lit)
                FallingBulbControl(
                    isLit = isLit,
                    isUnavailable = isUnavailable,
                    celebrationEventId = state.celebrationEventId,
                    offPopEventId = state.offPopEventId,
                    animationMode = state.effectiveAnimationMode,
                    contentDescriptionOff = stringResource(R.string.cd_turn_off_a11y),
                    onTapTurnOff = onTurnOff,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .testTag("falling_bulb_control")
                )
            }

            // Optional Hardware Torch Strength Control (only when supported & ON)
            if (state.capability.supportsStrengthControl && status is TorchStatus.On) {
                Spacer(modifier = Modifier.height(8.dp))
                TorchStrengthCard(
                    capability = state.capability,
                    currentLevel = state.currentStrengthLevel ?: state.capability.defaultStrengthLevel,
                    onStrengthChanged = onStrengthChanged
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Conventional Accessible Action Area (always available, >= 48dp)
            PrimaryActionSection(
                status = status,
                previewBulbOn = state.previewBulbOn,
                onPrimaryAction = onPrimaryAction,
                onTurnOff = onTurnOff,
                onOpenAppSettings = onOpenAppSettings,
                onRefreshState = onRefreshState
            )
        }

        if (state.showPermissionExplainer) {
            AlertDialog(
                onDismissRequest = onDismissPermissionExplainer,
                containerColor = colors.surfaceElevated,
                titleContentColor = colors.textPrimary,
                textContentColor = colors.textSecondary,
                title = {
                    Text(
                        text = stringResource(R.string.permission_dialog_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.permission_explainer),
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onConfirmPermissionExplainer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentSeafoam,
                            contentColor = colors.backgroundDeep
                        )
                    ) {
                        Text(stringResource(R.string.permission_continue))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissPermissionExplainer) {
                        Text(
                            text = stringResource(R.string.permission_not_now),
                            color = colors.textSecondary
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun TorchStatusPill(
    status: TorchStatus,
    previewBulbOn: Boolean,
    autoOffRemainingSeconds: Long?
) {
    val colors = LocalLumiColors.current
    val (container, content, icon, label) = when {
        status is TorchStatus.On -> Quad(
            colors.statusOnContainer,
            colors.statusOnContent,
            Icons.Rounded.FlashlightOn,
            stringResource(R.string.status_torch_on)
        )
        status is TorchStatus.NoFlash && previewBulbOn -> Quad(
            colors.statusOnContainer,
            colors.statusOnContent,
            Icons.Rounded.FlashlightOn,
            stringResource(R.string.status_torch_on)
        )
        status is TorchStatus.TurningOn -> Quad(
            colors.statusOnContainer,
            colors.statusOnContent,
            Icons.Rounded.FlashlightOn,
            stringResource(R.string.status_torch_pending)
        )
        status is TorchStatus.TurningOff -> Quad(
            colors.statusOffContainer,
            colors.statusOffContent,
            Icons.Rounded.FlashlightOff,
            stringResource(R.string.status_torch_turning_off)
        )
        status is TorchStatus.Unavailable -> Quad(
            colors.statusWarningContainer,
            colors.statusWarningContent,
            Icons.Rounded.WarningAmber,
            stringResource(R.string.error_camera_busy)
        )
        status is TorchStatus.Error -> Quad(
            colors.statusErrorContainer,
            colors.statusErrorContent,
            Icons.Rounded.ErrorOutline,
            errorTextFor(status.error)
        )
        status is TorchStatus.PermissionDenied -> Quad(
            colors.statusWarningContainer,
            colors.statusWarningContent,
            Icons.Rounded.Lock,
            stringResource(R.string.status_torch_off)
        )
        status is TorchStatus.Unknown -> Quad(
            colors.statusOffContainer,
            colors.statusOffContent,
            Icons.Rounded.Refresh,
            stringResource(R.string.status_torch_unknown)
        )
        else -> Quad(
            colors.statusOffContainer,
            colors.statusOffContent,
            Icons.Rounded.FlashlightOff,
            stringResource(R.string.status_torch_off)
        )
    }

    Surface(
        shape = RoundedCornerShape(LumiDimens.PillCornerRadius),
        color = container,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.testTag("torch_status_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = content
            )
            if (status is TorchStatus.On && autoOffRemainingSeconds != null && autoOffRemainingSeconds > 0L) {
                val mins = autoOffRemainingSeconds / 60L
                val secs = autoOffRemainingSeconds % 60L
                val formatted = "%02d:%02d".format(mins, secs)
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.labelSmall,
                    color = content
                )
            }
        }
    }
}

@Composable
private fun CompanionSpeechBubble(
    status: TorchStatus,
    showCharacter: Boolean,
    previewBulbOn: Boolean
) {
    val colors = LocalLumiColors.current
    val message = when {
        !showCharacter -> stringResource(R.string.dialogue_simple_mode)
        status is TorchStatus.On -> stringResource(R.string.prompt_tap_bulb_off)
        status is TorchStatus.TurningOn -> stringResource(R.string.dialogue_turning_on)
        status is TorchStatus.TurningOff -> stringResource(R.string.dialogue_goodnight)
        status is TorchStatus.Unavailable -> stringResource(R.string.dialogue_busy)
        status is TorchStatus.Error -> errorTextFor(status.error)
        status is TorchStatus.PermissionDenied -> {
            if (status.permanentlyDenied) {
                stringResource(R.string.permission_permanently_denied)
            } else {
                stringResource(R.string.dialogue_permission_denied)
            }
        }
        status is TorchStatus.NoFlash -> {
            if (previewBulbOn) stringResource(R.string.prompt_tap_bulb_off)
            else stringResource(R.string.error_no_flash)
        }
        else -> stringResource(R.string.home_greeting)
    }

    Surface(
        shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
        )
    }
}

@Composable
private fun TorchStrengthCard(
    capability: TorchCapability,
    currentLevel: Int,
    onStrengthChanged: (Int) -> Unit
) {
    val colors = LocalLumiColors.current
    Surface(
        shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.torch_strength_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(
                        R.string.torch_strength_level,
                        currentLevel,
                        capability.maxStrengthLevel
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
            Slider(
                value = currentLevel.toFloat(),
                onValueChange = { onStrengthChanged(it.roundToInt()) },
                valueRange = capability.minStrengthLevel.toFloat()..capability.maxStrengthLevel.toFloat(),
                steps = (capability.maxStrengthLevel - capability.minStrengthLevel - 1).coerceAtLeast(0),
                colors = SliderDefaults.colors(
                    thumbColor = colors.bulbGold,
                    activeTrackColor = colors.bulbGold,
                    inactiveTrackColor = colors.borderSubtle
                )
            )
        }
    }
}

@Composable
private fun PrimaryActionSection(
    status: TorchStatus,
    previewBulbOn: Boolean,
    onPrimaryAction: () -> Unit,
    onTurnOff: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRefreshState: () -> Unit
) {
    val colors = LocalLumiColors.current
    val isLit = status is TorchStatus.On || (status is TorchStatus.NoFlash && previewBulbOn)
    val isPending = status is TorchStatus.TurningOn || status is TorchStatus.TurningOff

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when {
            isLit -> {
                Button(
                    onClick = onTurnOff,
                    enabled = !isPending,
                    shape = RoundedCornerShape(LumiDimens.PillCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.bulbGold,
                        contentColor = colors.backgroundDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = LumiDimens.MinTouchTarget)
                        .testTag("primary_torch_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FlashlightOff,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.action_turn_torch_off),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            status is TorchStatus.PermissionDenied && status.permanentlyDenied -> {
                Button(
                    onClick = onOpenAppSettings,
                    shape = RoundedCornerShape(LumiDimens.PillCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentSeafoam,
                        contentColor = colors.backgroundDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = LumiDimens.MinTouchTarget)
                        .testTag("open_settings_permission_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_open_app_settings),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onRefreshState,
                    shape = RoundedCornerShape(LumiDimens.PillCornerRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = LumiDimens.MinTouchTarget)
                ) {
                    Text(
                        text = stringResource(R.string.action_refresh_state),
                        color = colors.textPrimary
                    )
                }
            }
            status is TorchStatus.Unavailable || status is TorchStatus.Error -> {
                Button(
                    onClick = onPrimaryAction,
                    shape = RoundedCornerShape(LumiDimens.PillCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentSeafoam,
                        contentColor = colors.backgroundDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = LumiDimens.MinTouchTarget)
                        .testTag("retry_torch_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_try_again),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            else -> {
                Button(
                    onClick = onPrimaryAction,
                    enabled = !isPending,
                    shape = RoundedCornerShape(LumiDimens.PillCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentSeafoam,
                        contentColor = colors.backgroundDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = LumiDimens.MinTouchTarget)
                        .testTag("primary_torch_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FlashlightOn,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (isPending) {
                            stringResource(R.string.status_torch_pending)
                        } else {
                            stringResource(R.string.action_turn_torch_on)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun errorTextFor(error: TorchError): String = when (error) {
    TorchError.NO_FLASH -> stringResource(R.string.error_no_flash)
    TorchError.CAMERA_BUSY, TorchError.TORCH_UNAVAILABLE -> stringResource(R.string.error_camera_busy)
    TorchError.PERMISSION_MISSING -> stringResource(R.string.permission_explainer)
    else -> stringResource(R.string.error_camera_busy)
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

@Preview(showBackground = true)
@Composable
private fun PreviewHomeOff() {
    LumiTheme(ThemeSelection.MIDNIGHT_MINT) {
        HomeScreen(
            state = LumiUiState(torchStatus = TorchStatus.Off),
            onPrimaryAction = {},
            onTurnOff = {},
            onOpenSettings = {},
            onOpenAppSettings = {},
            onRefreshState = {},
            onStrengthChanged = {},
            onConfirmPermissionExplainer = {},
            onDismissPermissionExplainer = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewHomeOn() {
    LumiTheme(ThemeSelection.MIDNIGHT_MINT) {
        HomeScreen(
            state = LumiUiState(
                torchStatus = TorchStatus.On,
                celebrationEventId = 1L
            ),
            onPrimaryAction = {},
            onTurnOff = {},
            onOpenSettings = {},
            onOpenAppSettings = {},
            onRefreshState = {},
            onStrengthChanged = {},
            onConfirmPermissionExplainer = {},
            onDismissPermissionExplainer = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewHomeUnavailable() {
    LumiTheme(ThemeSelection.WARM_CREAM) {
        HomeScreen(
            state = LumiUiState(torchStatus = TorchStatus.Unavailable(TorchError.CAMERA_BUSY)),
            onPrimaryAction = {},
            onTurnOff = {},
            onOpenSettings = {},
            onOpenAppSettings = {},
            onRefreshState = {},
            onStrengthChanged = {},
            onConfirmPermissionExplainer = {},
            onDismissPermissionExplainer = {}
        )
    }
}
