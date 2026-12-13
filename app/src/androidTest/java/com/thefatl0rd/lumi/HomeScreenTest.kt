package com.thefatl0rd.lumi

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.thefatl0rd.lumi.core.designsystem.LumiTheme
import com.thefatl0rd.lumi.core.model.ThemeSelection
import com.thefatl0rd.lumi.core.model.TorchStatus
import com.thefatl0rd.lumi.feature.about.AboutAndCreditsScreen
import com.thefatl0rd.lumi.feature.home.HomeScreen
import com.thefatl0rd.lumi.feature.home.LumiUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offState_displaysGreetingAndTurnOnControls() {
        composeRule.setContent {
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

        composeRule.onNodeWithText("Want me to light up your life?").assertIsDisplayed()
        composeRule.onNodeWithText("Torch is off").assertIsDisplayed()
        composeRule.onNodeWithText("Turn flashlight on").assertIsDisplayed()
        composeRule.onNodeWithTag("nima_hand_target").assertIsDisplayed()
    }

    @Test
    fun onState_displaysBulbAndTurnOffAction() {
        var turnOffClicked = false
        composeRule.setContent {
            LumiTheme(ThemeSelection.MIDNIGHT_MINT) {
                HomeScreen(
                    state = LumiUiState(
                        torchStatus = TorchStatus.On,
                        celebrationEventId = 1L
                    ),
                    onPrimaryAction = {},
                    onTurnOff = { turnOffClicked = true },
                    onOpenSettings = {},
                    onOpenAppSettings = {},
                    onRefreshState = {},
                    onStrengthChanged = {},
                    onConfirmPermissionExplainer = {},
                    onDismissPermissionExplainer = {}
                )
            }
        }

        composeRule.onNodeWithText("Torch is on").assertIsDisplayed()
        composeRule.onNodeWithText("Tap the little bulb to switch the light off.").assertIsDisplayed()
        composeRule.onNodeWithTag("falling_bulb_control").assertIsDisplayed()
        composeRule.onNodeWithTag("falling_bulb_control").performClick()
        assertTrue(turnOffClicked)
    }

    @Test
    fun noFlashState_showsPreviewBadge() {
        composeRule.setContent {
            LumiTheme(ThemeSelection.MIDNIGHT_MINT) {
                HomeScreen(
                    state = LumiUiState(torchStatus = TorchStatus.NoFlash),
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

        composeRule.onNodeWithText("Visual Preview Only — No Flash Hardware").assertIsDisplayed()
        composeRule.onNodeWithText("This phone does not appear to have a supported camera flash.").assertIsDisplayed()
    }

    @Test
    fun aboutScreen_displaysExactCreatorCredits() {
        composeRule.setContent {
            LumiTheme(ThemeSelection.MIDNIGHT_MINT) {
                AboutAndCreditsScreen(
                    state = LumiUiState(torchStatus = TorchStatus.Off),
                    onBack = {},
                    onTurnOffTorch = {}
                )
            }
        }

        composeRule.onNodeWithText("The Fat L0RD").assertIsDisplayed()
        composeRule.onNodeWithText("Crafted with code").assertIsDisplayed()
    }
}
