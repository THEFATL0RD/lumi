package com.thefatl0rd.lumi

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thefatl0rd.lumi.core.audio.HapticHelper
import com.thefatl0rd.lumi.core.designsystem.LumiPalettes
import com.thefatl0rd.lumi.core.designsystem.LumiTheme
import com.thefatl0rd.lumi.feature.home.LumiUiEvent
import com.thefatl0rd.lumi.feature.home.LumiViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LumiViewModel by viewModels {
        val app = application as LumiApplication
        LumiViewModel.Factory(
            torchController = app.torchController,
            preferencesRepository = app.preferencesRepository,
            soundEffectPlayer = app.soundEffectPlayer,
            hasVibratorHardware = app.hasVibratorHardware
        )
    }

    private var hasAskedPermissionInSession = false

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAskedPermissionInSession = true
        val permanentlyDenied = !granted &&
            !ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)
        viewModel.onPermissionResult(
            granted = granted,
            permanentlyDenied = permanentlyDenied
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val view = LocalView.current

            val tokens = LumiPalettes.forSelection(uiState.preferences.theme)
            LaunchedEffect(tokens.isDark) {
                if (tokens.isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                }
            }

            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        LumiUiEvent.LaunchCameraPermissionRequest -> {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                        LumiUiEvent.OpenAppSettings -> openAppDetailsSettings()
                        LumiUiEvent.TriggerOnHaptic -> {
                            HapticHelper.performActivationHaptic(
                                view = view,
                                enabled = uiState.preferences.hapticsEnabled
                            )
                        }
                        LumiUiEvent.TriggerOffHaptic -> {
                            HapticHelper.performDismissalHaptic(
                                view = view,
                                enabled = uiState.preferences.hapticsEnabled
                            )
                        }
                    }
                }
            }

            LumiTheme(themeSelection = uiState.preferences.theme) {
                LumiNavHost(
                    state = uiState,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        reconcileForegroundState()
    }

    override fun onResume() {
        super.onResume()
        reconcileForegroundState()
    }

    override fun onStop() {
        viewModel.onBackgrounded()
        super.onStop()
    }

    private fun reconcileForegroundState() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        val permanentlyDenied = !granted &&
            hasAskedPermissionInSession &&
            !ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)

        viewModel.onForegrounded(
            hasPermission = granted,
            permanentlyDenied = permanentlyDenied,
            systemReducedMotion = isSystemReducedMotionEnabled()
        )
    }

    private fun isSystemReducedMotionEnabled(): Boolean {
        return try {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }

    private fun openAppDetailsSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            // If no settings activity handles the intent, the Help screen provides manual steps.
        }
    }
}
