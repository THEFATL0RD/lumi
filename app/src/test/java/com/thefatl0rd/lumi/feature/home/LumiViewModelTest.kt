package com.thefatl0rd.lumi.feature.home

import com.thefatl0rd.lumi.core.audio.NoOpSoundEffectPlayer
import com.thefatl0rd.lumi.core.model.AnimationPreference
import com.thefatl0rd.lumi.core.model.AutoOffPreference
import com.thefatl0rd.lumi.core.model.ThemeSelection
import com.thefatl0rd.lumi.core.model.TorchCapability
import com.thefatl0rd.lumi.core.model.TorchError
import com.thefatl0rd.lumi.core.model.TorchStatus
import com.thefatl0rd.lumi.core.preferences.InMemoryPreferencesRepository
import com.thefatl0rd.lumi.testing.fakes.FakeTorchController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LumiViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `rapid repeated taps while TurningOn only issue one hardware command`() = runTest {
        val fakeTorch = FakeTorchController(initialObservedOn = false).apply {
            autoConfirmCommands = false
        }
        val prefs = InMemoryPreferencesRepository()
        val vm = LumiViewModel(fakeTorch, prefs, NoOpSoundEffectPlayer)

        vm.onForegrounded(
            hasPermission = true,
            permanentlyDenied = false,
            systemReducedMotion = false
        )
        advanceUntilIdle()

        vm.onPrimaryTorchActionRequested()
        vm.onPrimaryTorchActionRequested()
        vm.onPrimaryTorchActionRequested()
        advanceUntilIdle()

        assertEquals(1, fakeTorch.commandCount)
        assertEquals(TorchStatus.TurningOn, vm.uiState.value.torchStatus)
    }

    @Test
    fun `permission denied updates status without crashing or celebrating`() = runTest {
        val fakeTorch = FakeTorchController(initialObservedOn = false)
        val prefs = InMemoryPreferencesRepository()
        val vm = LumiViewModel(fakeTorch, prefs, NoOpSoundEffectPlayer)

        vm.onForegrounded(
            hasPermission = false,
            permanentlyDenied = false,
            systemReducedMotion = false
        )
        advanceUntilIdle()

        vm.onPrimaryTorchActionRequested()
        assertEquals(true, vm.uiState.value.showPermissionExplainer)

        vm.onPermissionExplainerConfirmed()
        vm.onPermissionResult(granted = false, permanentlyDenied = true)
        advanceUntilIdle()

        assertEquals(
            TorchStatus.PermissionDenied(permanentlyDenied = true),
            vm.uiState.value.torchStatus
        )
        assertEquals(0L, vm.uiState.value.celebrationEventId)
    }

    @Test
    fun `failed command never enters ON state`() = runTest {
        val fakeTorch = FakeTorchController(initialObservedOn = false).apply {
            forcedFailure = TorchError.CAMERA_BUSY
        }
        val prefs = InMemoryPreferencesRepository()
        val vm = LumiViewModel(fakeTorch, prefs, NoOpSoundEffectPlayer)

        vm.onForegrounded(
            hasPermission = true,
            permanentlyDenied = false,
            systemReducedMotion = false
        )
        advanceUntilIdle()

        vm.onPrimaryTorchActionRequested()
        advanceUntilIdle()

        assertEquals(
            TorchStatus.Unavailable(TorchError.CAMERA_BUSY),
            vm.uiState.value.torchStatus
        )
        assertEquals(0L, vm.uiState.value.celebrationEventId)
    }

    @Test
    fun `auto off timer turns torch off when expired in foreground`() = runTest {
        val fakeTorch = FakeTorchController(initialObservedOn = false)
        val prefs = InMemoryPreferencesRepository()
        val vm = LumiViewModel(
            torchController = fakeTorch,
            preferencesRepository = prefs,
            soundEffectPlayer = NoOpSoundEffectPlayer,
            elapsedRealtimeMs = { 1_000L + testScheduler.currentTime }
        )

        vm.setAutoOffPreference(AutoOffPreference.ONE_MINUTE)
        runCurrent()

        vm.onForegrounded(
            hasPermission = true,
            permanentlyDenied = false,
            systemReducedMotion = false
        )
        runCurrent()

        vm.onPrimaryTorchActionRequested()
        runCurrent()

        // The fake controller must report hardware ON before the auto-off countdown begins.
        assertEquals(TorchStatus.On, vm.uiState.value.torchStatus)

        // The ViewModel's auto-off loop uses the same virtual clock as the test scheduler.
        advanceTimeBy(60_001L)
        runCurrent()

        assertEquals(TorchStatus.Off, vm.uiState.value.torchStatus)
        assertNull(vm.uiState.value.autoOffRemainingSeconds)
    }

    @Test
    fun `system reduced motion overrides effective animation mode to MINIMAL`() = runTest {
        val fakeTorch = FakeTorchController(
            initialCapability = TorchCapability(hasFlash = true)
        )
        val prefs = InMemoryPreferencesRepository()
        val vm = LumiViewModel(fakeTorch, prefs, NoOpSoundEffectPlayer)

        vm.setAnimationPreference(AnimationPreference.FULL)
        vm.onForegrounded(
            hasPermission = true,
            permanentlyDenied = false,
            systemReducedMotion = true
        )
        advanceUntilIdle()

        assertEquals(
            AnimationPreference.MINIMAL,
            vm.uiState.value.effectiveAnimationMode
        )
    }

    @Test
    fun `theme selection updates immediately and restoreDefaults resets preferences`() = runTest {
        val fakeTorch = FakeTorchController()
        val prefs = InMemoryPreferencesRepository()
        val vm = LumiViewModel(fakeTorch, prefs, NoOpSoundEffectPlayer)

        vm.setTheme(ThemeSelection.WARM_CREAM)
        vm.setSoundEffectsEnabled(true)
        advanceUntilIdle()

        assertEquals(ThemeSelection.WARM_CREAM, vm.uiState.value.preferences.theme)
        assertEquals(true, vm.uiState.value.preferences.soundEffectsEnabled)

        vm.restoreDefaults()
        advanceUntilIdle()

        assertEquals(ThemeSelection.MIDNIGHT_MINT, vm.uiState.value.preferences.theme)
        assertEquals(false, vm.uiState.value.preferences.soundEffectsEnabled)
    }
}
