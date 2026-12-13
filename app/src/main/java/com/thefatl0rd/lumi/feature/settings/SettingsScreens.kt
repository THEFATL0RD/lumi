package com.thefatl0rd.lumi.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.thefatl0rd.lumi.R
import com.thefatl0rd.lumi.core.designsystem.LocalLumiColors
import com.thefatl0rd.lumi.core.designsystem.LumiDimens
import com.thefatl0rd.lumi.core.model.AnimationPreference
import com.thefatl0rd.lumi.core.model.AutoOffPreference
import com.thefatl0rd.lumi.core.model.ThemeSelection
import com.thefatl0rd.lumi.feature.home.LumiUiState

@Composable
fun SettingsHubScreen(
    state: LumiUiState,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit,
    onNavigateThemes: () -> Unit,
    onNavigateAnimation: () -> Unit,
    onNavigateSoundHaptics: () -> Unit,
    onNavigateAutoOff: () -> Unit,
    onNavigateHelp: () -> Unit,
    onNavigatePrivacy: () -> Unit,
    onNavigateAbout: () -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val colors = LocalLumiColors.current
    var showRestoreDialog by remember { mutableStateOf(false) }

    LumiSubpageScaffold(
        title = stringResource(R.string.nav_settings),
        torchStatus = state.torchStatus,
        onBack = onBack,
        onTurnOffTorch = onTurnOffTorch
    ) {
        SettingsNavRow(
            icon = Icons.Rounded.Palette,
            title = stringResource(R.string.nav_themes),
            subtitle = themeTitle(state.preferences.theme),
            onClick = onNavigateThemes,
            testTag = "nav_themes_row"
        )
        SettingsNavRow(
            icon = Icons.Rounded.Animation,
            title = stringResource(R.string.nav_animation),
            subtitle = animationTitle(state.preferences.animationPreference),
            onClick = onNavigateAnimation,
            testTag = "nav_animation_row"
        )
        SettingsNavRow(
            icon = Icons.Rounded.VolumeUp,
            title = stringResource(R.string.nav_sound_haptics),
            subtitle = if (state.preferences.soundEffectsEnabled) "Sounds on" else "Sounds off",
            onClick = onNavigateSoundHaptics,
            testTag = "nav_sound_haptics_row"
        )
        SettingsNavRow(
            icon = Icons.Rounded.Timer,
            title = stringResource(R.string.nav_auto_off),
            subtitle = if (state.preferences.autoOffPreference == AutoOffPreference.OFF) {
                stringResource(R.string.auto_off_off)
            } else {
                stringResource(R.string.auto_off_minutes, state.preferences.autoOffPreference.minutes)
            },
            onClick = onNavigateAutoOff,
            testTag = "nav_auto_off_row"
        )

        Spacer(modifier = Modifier.height(4.dp))

        SettingsNavRow(
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            title = stringResource(R.string.nav_help),
            subtitle = "Offline troubleshooting & device tips",
            onClick = onNavigateHelp,
            testTag = "nav_help_row"
        )
        SettingsNavRow(
            icon = Icons.Rounded.PrivacyTip,
            title = stringResource(R.string.nav_privacy),
            subtitle = "Offline-first, camera permission details",
            onClick = onNavigatePrivacy,
            testTag = "nav_privacy_row"
        )
        SettingsNavRow(
            icon = Icons.Rounded.Info,
            title = stringResource(R.string.nav_about),
            subtitle = "${stringResource(R.string.credits_creator_value)} • ${stringResource(R.string.credits_signature)}",
            onClick = onNavigateAbout,
            testTag = "nav_about_row"
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { showRestoreDialog = true },
            shape = RoundedCornerShape(LumiDimens.PillCornerRadius),
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = LumiDimens.MinTouchTarget)
        ) {
            Text(
                text = stringResource(R.string.action_restore_defaults),
                color = colors.textPrimary
            )
        }
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(stringResource(R.string.restore_defaults_confirm_title)) },
            text = { Text(stringResource(R.string.restore_defaults_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreDefaults()
                        showRestoreDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentSeafoam,
                        contentColor = colors.backgroundDeep
                    )
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
fun ThemesScreen(
    state: LumiUiState,
    onSelectTheme: (ThemeSelection) -> Unit,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit
) {
    LumiSubpageScaffold(
        title = stringResource(R.string.nav_themes),
        torchStatus = state.torchStatus,
        onBack = onBack,
        onTurnOffTorch = onTurnOffTorch
    ) {
        ThemeSelection.entries.forEach { theme ->
            val selected = state.preferences.theme == theme
            SelectableOptionCard(
                title = themeTitle(theme),
                description = themeDescription(theme),
                selected = selected,
                onClick = { onSelectTheme(theme) }
            )
        }
    }
}

@Composable
fun AnimationSettingsScreen(
    state: LumiUiState,
    onSelectAnimation: (AnimationPreference) -> Unit,
    onToggleShowCharacter: (Boolean) -> Unit,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit
) {
    val colors = LocalLumiColors.current
    LumiSubpageScaffold(
        title = stringResource(R.string.nav_animation),
        torchStatus = state.torchStatus,
        onBack = onBack,
        onTurnOffTorch = onTurnOffTorch
    ) {
        if (state.systemReducedMotion) {
            Surface(
                shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
                color = colors.statusWarningContainer,
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.system_reduced_motion_active),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.statusWarningContent,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        AnimationPreference.entries.forEach { pref ->
            SelectableOptionCard(
                title = animationTitle(pref),
                description = animationDescription(pref),
                selected = state.preferences.animationPreference == pref,
                onClick = { onSelectAnimation(pref) }
            )
        }

        ToggleOptionCard(
            title = stringResource(R.string.setting_show_character),
            description = stringResource(R.string.setting_show_character_desc),
            checked = state.preferences.showCharacter,
            onCheckedChange = onToggleShowCharacter
        )
    }
}

@Composable
fun SoundAndHapticsScreen(
    state: LumiUiState,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit
) {
    val colors = LocalLumiColors.current
    LumiSubpageScaffold(
        title = stringResource(R.string.nav_sound_haptics),
        torchStatus = state.torchStatus,
        onBack = onBack,
        onTurnOffTorch = onTurnOffTorch
    ) {
        ToggleOptionCard(
            title = stringResource(R.string.setting_sound_effects),
            description = stringResource(R.string.setting_sound_effects_desc),
            checked = state.preferences.soundEffectsEnabled,
            onCheckedChange = onToggleSound
        )

        if (state.hasVibratorHardware) {
            ToggleOptionCard(
                title = stringResource(R.string.setting_haptics),
                description = stringResource(R.string.setting_haptics_desc),
                checked = state.preferences.hapticsEnabled,
                onCheckedChange = onToggleHaptics
            )
        } else {
            Surface(
                shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
                color = colors.surfaceCard,
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.setting_haptics_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun AutoOffScreen(
    state: LumiUiState,
    onSelectAutoOff: (AutoOffPreference) -> Unit,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit
) {
    val colors = LocalLumiColors.current
    LumiSubpageScaffold(
        title = stringResource(R.string.nav_auto_off),
        torchStatus = state.torchStatus,
        onBack = onBack,
        onTurnOffTorch = onTurnOffTorch
    ) {
        Surface(
            shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.auto_off_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = stringResource(R.string.battery_thermal_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }

        AutoOffPreference.entries.forEach { option ->
            val label = if (option == AutoOffPreference.OFF) {
                stringResource(R.string.auto_off_off)
            } else {
                stringResource(R.string.auto_off_minutes, option.minutes)
            }
            SelectableOptionCard(
                title = label,
                description = null,
                selected = state.preferences.autoOffPreference == option,
                onClick = { onSelectAutoOff(option) }
            )
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalLumiColors.current
    Surface(
        shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accentSeafoam,
                modifier = Modifier.size(LumiDimens.IconSize)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
private fun SelectableOptionCard(
    title: String,
    description: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLumiColors.current
    Surface(
        shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
        color = if (selected) colors.surfaceElevated else colors.surfaceCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.accentSeafoam else colors.borderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.RadioButton, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = LumiDimens.MinTouchTarget)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.accentSeafoam,
                    unselectedColor = colors.textSecondary
                )
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                if (description != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleOptionCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLumiColors.current
    Surface(
        shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun themeTitle(theme: ThemeSelection): String = when (theme) {
    ThemeSelection.MIDNIGHT_MINT -> stringResource(R.string.theme_midnight_mint)
    ThemeSelection.LAVENDER_DREAM -> stringResource(R.string.theme_lavender_dream)
    ThemeSelection.WARM_CREAM -> stringResource(R.string.theme_warm_cream)
    ThemeSelection.SOFT_MONOCHROME -> stringResource(R.string.theme_soft_monochrome)
}

@Composable
private fun themeDescription(theme: ThemeSelection): String = when (theme) {
    ThemeSelection.MIDNIGHT_MINT -> stringResource(R.string.theme_midnight_mint_desc)
    ThemeSelection.LAVENDER_DREAM -> stringResource(R.string.theme_lavender_dream_desc)
    ThemeSelection.WARM_CREAM -> stringResource(R.string.theme_warm_cream_desc)
    ThemeSelection.SOFT_MONOCHROME -> stringResource(R.string.theme_soft_monochrome_desc)
}

@Composable
private fun animationTitle(pref: AnimationPreference): String = when (pref) {
    AnimationPreference.FULL -> stringResource(R.string.anim_full)
    AnimationPreference.GENTLE -> stringResource(R.string.anim_gentle)
    AnimationPreference.MINIMAL -> stringResource(R.string.anim_minimal)
}

@Composable
private fun animationDescription(pref: AnimationPreference): String = when (pref) {
    AnimationPreference.FULL -> stringResource(R.string.anim_full_desc)
    AnimationPreference.GENTLE -> stringResource(R.string.anim_gentle_desc)
    AnimationPreference.MINIMAL -> stringResource(R.string.anim_minimal_desc)
}
