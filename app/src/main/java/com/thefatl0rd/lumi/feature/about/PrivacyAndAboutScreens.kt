package com.thefatl0rd.lumi.feature.about

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.thefatl0rd.lumi.BuildConfig
import com.thefatl0rd.lumi.R
import com.thefatl0rd.lumi.core.designsystem.LocalLumiColors
import com.thefatl0rd.lumi.core.designsystem.LumiDimens
import com.thefatl0rd.lumi.feature.home.LumiUiState
import com.thefatl0rd.lumi.feature.settings.LumiSubpageScaffold

@Composable
fun PrivacyScreen(
    state: LumiUiState,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit
) {
    val colors = LocalLumiColors.current

    LumiSubpageScaffold(
        title = stringResource(R.string.nav_privacy),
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
                    text = stringResource(R.string.privacy_summary),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.privacy_permissions_heading),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(R.string.privacy_camera_perm),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accentSeafoam
                )
                Text(
                    text = stringResource(R.string.privacy_camera_perm_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun AboutAndCreditsScreen(
    state: LumiUiState,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit
) {
    val colors = LocalLumiColors.current

    LumiSubpageScaffold(
        title = stringResource(R.string.nav_about),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.accentSeafoam
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = stringResource(R.string.credits_creator_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 10.dp)
                )
                Text(
                    text = stringResource(R.string.credits_creator_value),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    modifier = Modifier.testTag("credits_creator_text")
                )
                Text(
                    text = stringResource(R.string.credits_signature),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.accentLavender,
                    modifier = Modifier.testTag("credits_signature_text")
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(LumiDimens.CardCornerRadius),
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.diagnostics_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                DiagnosticRow(
                    label = stringResource(R.string.diagnostics_version),
                    value = BuildConfig.VERSION_NAME
                )
                DiagnosticRow(
                    label = stringResource(R.string.diagnostics_build_type),
                    value = BuildConfig.BUILD_TYPE
                )
                DiagnosticRow(
                    label = stringResource(R.string.diagnostics_flash_unit),
                    value = if (state.capability.hasFlash) {
                        stringResource(R.string.diagnostics_supported)
                    } else {
                        stringResource(R.string.diagnostics_not_supported)
                    }
                )
                DiagnosticRow(
                    label = stringResource(R.string.diagnostics_strength_support),
                    value = if (state.capability.supportsStrengthControl) {
                        stringResource(R.string.diagnostics_supported)
                    } else {
                        stringResource(R.string.diagnostics_not_supported)
                    }
                )
                Text(
                    text = stringResource(R.string.diagnostics_privacy_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String
) {
    val colors = LocalLumiColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary
        )
    }
}
