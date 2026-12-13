package com.thefatl0rd.lumi.feature.help

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.thefatl0rd.lumi.R
import com.thefatl0rd.lumi.core.designsystem.LocalLumiColors
import com.thefatl0rd.lumi.core.designsystem.LumiDimens
import com.thefatl0rd.lumi.feature.home.LumiUiState
import com.thefatl0rd.lumi.feature.settings.LumiSubpageScaffold

private data class HelpTopic(
    val title: String,
    val body: String
)

@Composable
fun HelpScreen(
    state: LumiUiState,
    onOpenAppSettings: () -> Unit,
    onBack: () -> Unit,
    onTurnOffTorch: () -> Unit
) {
    val colors = LocalLumiColors.current
    val topics = listOf(
        HelpTopic(
            title = "How to turn the flashlight on and off",
            body = "Tap Nima's offered hand or the 'Turn flashlight on' button. Once Android confirms the rear LED is on, a glowing bulb drops from the top. Tap the bulb or the 'Turn flashlight off' button to switch it off."
        ),
        HelpTopic(
            title = "Why LUMI asks for camera permission",
            body = "Android places the rear LED flash inside the Camera hardware service. LUMI uses camera permission strictly to call setTorchMode. It never opens a camera preview, takes photos, or records video."
        ),
        HelpTopic(
            title = "Permission denied or permanently blocked",
            body = "If you denied camera permission, tap 'Try again' when ready. If Android no longer shows the prompt, open your device's App Settings below, enable Camera under Permissions, and return to LUMI."
        ),
        HelpTopic(
            title = "Camera busy or torch unavailable",
            body = "If another app (such as the camera, video call, or QR scanner) is using the camera, Android may temporarily block the flashlight. Close the other camera feature and tap 'Try again'."
        ),
        HelpTopic(
            title = "Device has no rear flash",
            body = "Some tablets and emulators do not include a rear LED flash unit. LUMI detects this automatically and shows a clear notice. Any visual bulb toggle on those devices is labeled as a visual preview only."
        ),
        HelpTopic(
            title = "External or OS torch changes",
            body = "If you turn the torch off from Android Quick Settings or another app, LUMI updates its screen immediately to match the real hardware state. Behavior when leaving the app can vary by device manufacturer."
        ),
        HelpTopic(
            title = "How auto-off works",
            body = "When an auto-off interval is chosen, LUMI schedules a timer while the app is active in the foreground. If Android stops the app process in the background, LUMI reconciles the hardware state on your next launch."
        ),
        HelpTopic(
            title = "Torch brightness & reduced motion",
            body = "Hardware brightness levels appear only on Android 13+ devices whose flash hardware reports multi-level support. For calmer visuals, choose Gentle or Minimal animations, or hide the character for a simple torch button."
        )
    )

    LumiSubpageScaffold(
        title = stringResource(R.string.nav_help),
        torchStatus = state.torchStatus,
        onBack = onBack,
        onTurnOffTorch = onTurnOffTorch
    ) {
        topics.forEach { topic ->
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
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = topic.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }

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
        ) {
            Text(stringResource(R.string.action_open_app_settings))
        }
    }
}
