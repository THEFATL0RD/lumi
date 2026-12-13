package com.thefatl0rd.lumi

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.thefatl0rd.lumi.feature.about.AboutAndCreditsScreen
import com.thefatl0rd.lumi.feature.about.PrivacyScreen
import com.thefatl0rd.lumi.feature.help.HelpScreen
import com.thefatl0rd.lumi.feature.home.HomeScreen
import com.thefatl0rd.lumi.feature.home.LumiUiState
import com.thefatl0rd.lumi.feature.home.LumiViewModel
import com.thefatl0rd.lumi.feature.settings.AnimationSettingsScreen
import com.thefatl0rd.lumi.feature.settings.AutoOffScreen
import com.thefatl0rd.lumi.feature.settings.SettingsHubScreen
import com.thefatl0rd.lumi.feature.settings.SoundAndHapticsScreen
import com.thefatl0rd.lumi.feature.settings.ThemesScreen

object LumiRoutes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val THEMES = "settings/themes"
    const val ANIMATION = "settings/animation"
    const val SOUND_HAPTICS = "settings/sound_haptics"
    const val AUTO_OFF = "settings/auto_off"
    const val HELP = "help"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"
}

@Composable
fun LumiNavHost(
    state: LumiUiState,
    viewModel: LumiViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = LumiRoutes.HOME
    ) {
        composable(LumiRoutes.HOME) {
            HomeScreen(
                state = state,
                onPrimaryAction = viewModel::onPrimaryTorchActionRequested,
                onTurnOff = viewModel::onTurnOffRequested,
                onOpenSettings = { navController.navigate(LumiRoutes.SETTINGS) },
                onOpenAppSettings = viewModel::onOpenAppSettingsClicked,
                onRefreshState = viewModel::onRefreshHardwareState,
                onStrengthChanged = viewModel::onStrengthLevelChanged,
                onConfirmPermissionExplainer = viewModel::onPermissionExplainerConfirmed,
                onDismissPermissionExplainer = viewModel::onPermissionExplainerDismissed
            )
        }
        composable(LumiRoutes.SETTINGS) {
            SettingsHubScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested,
                onNavigateThemes = { navController.navigate(LumiRoutes.THEMES) },
                onNavigateAnimation = { navController.navigate(LumiRoutes.ANIMATION) },
                onNavigateSoundHaptics = { navController.navigate(LumiRoutes.SOUND_HAPTICS) },
                onNavigateAutoOff = { navController.navigate(LumiRoutes.AUTO_OFF) },
                onNavigateHelp = { navController.navigate(LumiRoutes.HELP) },
                onNavigatePrivacy = { navController.navigate(LumiRoutes.PRIVACY) },
                onNavigateAbout = { navController.navigate(LumiRoutes.ABOUT) },
                onRestoreDefaults = viewModel::restoreDefaults
            )
        }
        composable(LumiRoutes.THEMES) {
            ThemesScreen(
                state = state,
                onSelectTheme = viewModel::setTheme,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested
            )
        }
        composable(LumiRoutes.ANIMATION) {
            AnimationSettingsScreen(
                state = state,
                onSelectAnimation = viewModel::setAnimationPreference,
                onToggleShowCharacter = viewModel::setShowCharacter,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested
            )
        }
        composable(LumiRoutes.SOUND_HAPTICS) {
            SoundAndHapticsScreen(
                state = state,
                onToggleSound = viewModel::setSoundEffectsEnabled,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested
            )
        }
        composable(LumiRoutes.AUTO_OFF) {
            AutoOffScreen(
                state = state,
                onSelectAutoOff = viewModel::setAutoOffPreference,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested
            )
        }
        composable(LumiRoutes.HELP) {
            HelpScreen(
                state = state,
                onOpenAppSettings = viewModel::onOpenAppSettingsClicked,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested
            )
        }
        composable(LumiRoutes.PRIVACY) {
            PrivacyScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested
            )
        }
        composable(LumiRoutes.ABOUT) {
            AboutAndCreditsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onTurnOffTorch = viewModel::onTurnOffRequested
            )
        }
    }
}
