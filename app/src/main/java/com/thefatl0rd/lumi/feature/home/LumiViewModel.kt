package com.thefatl0rd.lumi.feature.home

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.thefatl0rd.lumi.core.audio.SoundEffectPlayer
import com.thefatl0rd.lumi.core.model.AnimationPreference
import com.thefatl0rd.lumi.core.model.AutoOffPreference
import com.thefatl0rd.lumi.core.model.ThemeSelection
import com.thefatl0rd.lumi.core.model.TorchCapability
import com.thefatl0rd.lumi.core.model.TorchCommandResult
import com.thefatl0rd.lumi.core.model.TorchHardwareState
import com.thefatl0rd.lumi.core.model.TorchStatus
import com.thefatl0rd.lumi.core.model.UserPreferences
import com.thefatl0rd.lumi.core.preferences.PreferencesRepository
import com.thefatl0rd.lumi.domain.torch.TorchController
import com.thefatl0rd.lumi.domain.torch.TorchStateReducer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LumiUiState(
    val torchStatus: TorchStatus = TorchStatus.Unknown,
    val capability: TorchCapability = TorchCapability.Unknown,
    val currentStrengthLevel: Int? = null,
    val preferences: UserPreferences = UserPreferences(),
    val systemReducedMotion: Boolean = false,
    val hasVibratorHardware: Boolean = true,
    val showPermissionExplainer: Boolean = false,
    val celebrationEventId: Long = 0L,
    val offPopEventId: Long = 0L,
    val autoOffRemainingSeconds: Long? = null,
    val isAppForegrounded: Boolean = true,
    val previewBulbOn: Boolean = false
) {
    val effectiveAnimationMode: AnimationPreference
        get() = if (systemReducedMotion) AnimationPreference.MINIMAL else preferences.animationPreference
}

sealed interface LumiUiEvent {
    data object LaunchCameraPermissionRequest : LumiUiEvent
    data object OpenAppSettings : LumiUiEvent
    data object TriggerOnHaptic : LumiUiEvent
    data object TriggerOffHaptic : LumiUiEvent
}

class LumiViewModel(
    private val torchController: TorchController,
    private val preferencesRepository: PreferencesRepository,
    private val soundEffectPlayer: SoundEffectPlayer,
    private val hasVibratorHardware: Boolean = true,
    private val elapsedRealtimeMs: () -> Long = { SystemClock.elapsedRealtime() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LumiUiState(hasVibratorHardware = hasVibratorHardware)
    )
    val uiState: StateFlow<LumiUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LumiUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<LumiUiEvent> = _events.asSharedFlow()

    private var hasCameraPermission: Boolean = false
    private var permissionPermanentlyDenied: Boolean = false
    private var pendingActivationAfterPermission: Boolean = false
    private var hasCompletedInitialReconciliation: Boolean = false
    private var autoOffJob: Job? = null
    private var autoOffDeadlineMs: Long? = null

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                val previousAutoOff = _uiState.value.preferences.autoOffPreference
                _uiState.update { it.copy(preferences = prefs) }
                if (previousAutoOff != prefs.autoOffPreference &&
                    _uiState.value.torchStatus is TorchStatus.On
                ) {
                    rescheduleAutoOff(prefs.autoOffPreference)
                }
            }
        }

        viewModelScope.launch {
            torchController.hardwareState.collect { hardware ->
                reconcileWithHardware(
                    hardware = hardware,
                    isInitial = !hasCompletedInitialReconciliation
                )
                hasCompletedInitialReconciliation = true
            }
        }
    }

    fun onForegrounded(
        hasPermission: Boolean,
        permanentlyDenied: Boolean,
        systemReducedMotion: Boolean
    ) {
        hasCameraPermission = hasPermission
        permissionPermanentlyDenied = permanentlyDenied
        hasCompletedInitialReconciliation = false

        _uiState.update {
            it.copy(
                systemReducedMotion = systemReducedMotion,
                isAppForegrounded = true
            )
        }

        torchController.refreshCapabilityAndState()
        torchController.startObserving()
        reconcileWithHardware(
            hardware = torchController.hardwareState.value,
            isInitial = true
        )
        hasCompletedInitialReconciliation = true
        checkExpiredAutoOffOnResume()
    }

    fun onBackgrounded() {
        _uiState.update { it.copy(isAppForegrounded = false) }
        torchController.stopObserving()
    }

    fun onPrimaryTorchActionRequested() {
        val status = _uiState.value.torchStatus
        if (status is TorchStatus.TurningOn || status is TorchStatus.TurningOff) {
            return
        }

        if (status is TorchStatus.NoFlash) {
            _uiState.update { it.copy(previewBulbOn = !it.previewBulbOn) }
            return
        }

        if (!hasCameraPermission) {
            if (permissionPermanentlyDenied || status is TorchStatus.PermissionDenied && status.permanentlyDenied) {
                _uiState.update {
                    it.copy(torchStatus = TorchStatus.PermissionDenied(permanentlyDenied = true))
                }
                _events.tryEmit(LumiUiEvent.OpenAppSettings)
            } else {
                _uiState.update { it.copy(showPermissionExplainer = true) }
            }
            return
        }

        when (status) {
            is TorchStatus.On -> requestTorchOff()
            else -> requestTorchOn()
        }
    }

    fun onTurnOffRequested() {
        val status = _uiState.value.torchStatus
        if (status is TorchStatus.TurningOff || status is TorchStatus.TurningOn) return
        if (status is TorchStatus.NoFlash) {
            _uiState.update { it.copy(previewBulbOn = false) }
            return
        }
        requestTorchOff()
    }

    fun onPermissionExplainerConfirmed() {
        _uiState.update { it.copy(showPermissionExplainer = false) }
        pendingActivationAfterPermission = true
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
        _events.tryEmit(LumiUiEvent.LaunchCameraPermissionRequest)
    }

    fun onPermissionExplainerDismissed() {
        pendingActivationAfterPermission = false
        _uiState.update { it.copy(showPermissionExplainer = false) }
    }

    fun onPermissionResult(granted: Boolean, permanentlyDenied: Boolean) {
        hasCameraPermission = granted
        permissionPermanentlyDenied = permanentlyDenied

        if (granted) {
            if (pendingActivationAfterPermission) {
                pendingActivationAfterPermission = false
                requestTorchOn()
            } else {
                reconcileWithHardware(torchController.hardwareState.value, isInitial = true)
            }
        } else {
            pendingActivationAfterPermission = false
            _uiState.update {
                it.copy(
                    torchStatus = TorchStatus.PermissionDenied(permanentlyDenied = permanentlyDenied)
                )
            }
        }
    }

    fun onOpenAppSettingsClicked() {
        _events.tryEmit(LumiUiEvent.OpenAppSettings)
    }

    fun onRefreshHardwareState() {
        torchController.refreshCapabilityAndState()
        reconcileWithHardware(torchController.hardwareState.value, isInitial = true)
    }

    fun onStrengthLevelChanged(level: Int) {
        if (!_uiState.value.capability.supportsStrengthControl) return
        viewModelScope.launch {
            torchController.setTorchStrength(level)
        }
    }

    fun setTheme(theme: ThemeSelection) {
        viewModelScope.launch { preferencesRepository.setTheme(theme) }
    }

    fun setAnimationPreference(preference: AnimationPreference) {
        viewModelScope.launch { preferencesRepository.setAnimationPreference(preference) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEffectsEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setAutoOffPreference(preference: AutoOffPreference) {
        viewModelScope.launch { preferencesRepository.setAutoOffPreference(preference) }
    }

    fun setShowCharacter(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowCharacter(show) }
    }

    fun restoreDefaults() {
        viewModelScope.launch { preferencesRepository.restoreDefaults() }
    }

    private fun requestTorchOn() {
        _uiState.update { it.copy(torchStatus = TorchStatus.TurningOn) }
        viewModelScope.launch {
            val result = torchController.setTorchEnabled(true)
            if (result is TorchCommandResult.Failure) {
                val failedStatus = TorchStateReducer.applyCommandResult(
                    currentStatus = _uiState.value.torchStatus,
                    requestedEnabled = true,
                    result = result
                )
                _uiState.update { it.copy(torchStatus = failedStatus) }
            }
        }
    }

    private fun requestTorchOff() {
        _uiState.update { it.copy(torchStatus = TorchStatus.TurningOff) }
        cancelAutoOff()
        viewModelScope.launch {
            val result = torchController.setTorchEnabled(false)
            if (result is TorchCommandResult.Failure) {
                val failedStatus = TorchStateReducer.applyCommandResult(
                    currentStatus = _uiState.value.torchStatus,
                    requestedEnabled = false,
                    result = result
                )
                _uiState.update { it.copy(torchStatus = failedStatus) }
            }
        }
    }

    private fun reconcileWithHardware(
        hardware: TorchHardwareState,
        isInitial: Boolean
    ) {
        val current = _uiState.value
        val outcome = TorchStateReducer.reconcile(
            currentStatus = current.torchStatus,
            hardware = hardware,
            hasCameraPermission = hasCameraPermission,
            permissionPermanentlyDenied = permissionPermanentlyDenied,
            isInitialReconciliation = isInitial
        )

        val nextCelebrationId = if (outcome.shouldTriggerOnCelebration) {
            current.celebrationEventId + 1L
        } else {
            current.celebrationEventId
        }
        val nextOffPopId = if (outcome.shouldTriggerOffPop) {
            current.offPopEventId + 1L
        } else {
            current.offPopEventId
        }

        _uiState.update {
            it.copy(
                torchStatus = outcome.status,
                capability = hardware.capability,
                currentStrengthLevel = hardware.currentStrengthLevel,
                celebrationEventId = nextCelebrationId,
                offPopEventId = nextOffPopId
            )
        }

        if (outcome.shouldTriggerOnCelebration) {
            if (current.preferences.soundEffectsEnabled) {
                soundEffectPlayer.playOnChime()
            }
            if (current.preferences.hapticsEnabled && hasVibratorHardware) {
                _events.tryEmit(LumiUiEvent.TriggerOnHaptic)
            }
            rescheduleAutoOff(current.preferences.autoOffPreference)
        } else if (outcome.status is TorchStatus.On && autoOffJob == null && current.preferences.autoOffPreference != AutoOffPreference.OFF) {
            rescheduleAutoOff(current.preferences.autoOffPreference)
        }

        if (outcome.shouldTriggerOffPop) {
            if (current.preferences.soundEffectsEnabled) {
                soundEffectPlayer.playOffPop()
            }
            if (current.preferences.hapticsEnabled && hasVibratorHardware) {
                _events.tryEmit(LumiUiEvent.TriggerOffHaptic)
            }
            cancelAutoOff()
        } else if (outcome.status !is TorchStatus.On && outcome.status !is TorchStatus.TurningOff) {
            cancelAutoOff()
        }
    }

    private fun rescheduleAutoOff(preference: AutoOffPreference) {
        cancelAutoOff()
        if (preference == AutoOffPreference.OFF) return
        val durationMs = preference.minutes * 60_000L
        val deadline = elapsedRealtimeMs() + durationMs
        autoOffDeadlineMs = deadline

        viewModelScope.launch {
            preferencesRepository.setAutoOffExpiryElapsedMs(deadline)
        }

        autoOffJob = viewModelScope.launch {
            while (isActive) {
                val remainingMs = deadline - elapsedRealtimeMs()
                if (remainingMs <= 0L) {
                    _uiState.update { it.copy(autoOffRemainingSeconds = 0L) }
                    if (_uiState.value.torchStatus is TorchStatus.On) {
                        requestTorchOff()
                    }
                    break
                }
                _uiState.update {
                    it.copy(autoOffRemainingSeconds = (remainingMs + 999L) / 1000L)
                }
                delay(1000L.coerceAtMost(remainingMs))
            }
        }
    }

    private fun checkExpiredAutoOffOnResume() {
        viewModelScope.launch {
            val savedDeadline = preferencesRepository.getAutoOffExpiryElapsedMs() ?: return@launch
            if (_uiState.value.torchStatus is TorchStatus.On &&
                _uiState.value.preferences.autoOffPreference != AutoOffPreference.OFF &&
                elapsedRealtimeMs() >= savedDeadline
            ) {
                requestTorchOff()
            }
        }
    }

    private fun cancelAutoOff() {
        autoOffJob?.cancel()
        autoOffJob = null
        autoOffDeadlineMs = null
        _uiState.update { it.copy(autoOffRemainingSeconds = null) }
        viewModelScope.launch {
            preferencesRepository.setAutoOffExpiryElapsedMs(null)
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoOffJob?.cancel()
        torchController.stopObserving()
        soundEffectPlayer.release()
    }

    class Factory(
        private val torchController: TorchController,
        private val preferencesRepository: PreferencesRepository,
        private val soundEffectPlayer: SoundEffectPlayer,
        private val hasVibratorHardware: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LumiViewModel(
                torchController = torchController,
                preferencesRepository = preferencesRepository,
                soundEffectPlayer = soundEffectPlayer,
                hasVibratorHardware = hasVibratorHardware
            ) as T
        }
    }
}
