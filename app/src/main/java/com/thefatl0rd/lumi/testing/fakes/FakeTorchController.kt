package com.thefatl0rd.lumi.testing.fakes

import com.thefatl0rd.lumi.core.model.TorchCapability
import com.thefatl0rd.lumi.core.model.TorchCommandResult
import com.thefatl0rd.lumi.core.model.TorchError
import com.thefatl0rd.lumi.core.model.TorchHardwareState
import com.thefatl0rd.lumi.domain.torch.TorchController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Deterministic fake [TorchController] for Compose previews and automated tests ONLY.
 * Never wired in production [com.thefatl0rd.lumi.LumiApplication].
 */
class FakeTorchController(
    initialCapability: TorchCapability = TorchCapability(hasFlash = true),
    initialObservedOn: Boolean? = false,
    initialUnavailable: Boolean = false
) : TorchController {

    private val _hardwareState = MutableStateFlow(
        TorchHardwareState(
            capability = initialCapability,
            observedOn = initialObservedOn,
            unavailable = initialUnavailable,
            currentStrengthLevel = if (initialObservedOn == true && initialCapability.supportsStrengthControl) {
                initialCapability.defaultStrengthLevel
            } else {
                null
            }
        )
    )
    override val hardwareState: StateFlow<TorchHardwareState> = _hardwareState.asStateFlow()

    var autoConfirmCommands: Boolean = true
    var forcedFailure: TorchError? = null
    var commandCount: Int = 0
        private set
    var observingCount: Int = 0
        private set

    override fun startObserving() {
        observingCount++
    }

    override fun stopObserving() {
        if (observingCount > 0) observingCount--
    }

    override fun refreshCapabilityAndState() {
        // No-op in fake unless test updates state directly.
    }

    override suspend fun setTorchEnabled(enabled: Boolean): TorchCommandResult {
        commandCount++
        val failure = forcedFailure
        if (failure != null) {
            _hardwareState.update {
                it.copy(
                    unavailable = failure == TorchError.CAMERA_BUSY || failure == TorchError.TORCH_UNAVAILABLE,
                    lastError = failure
                )
            }
            return TorchCommandResult.Failure(failure)
        }
        if (!_hardwareState.value.capability.hasFlash) {
            return TorchCommandResult.Failure(TorchError.NO_FLASH)
        }
        if (autoConfirmCommands) {
            _hardwareState.update {
                it.copy(
                    observedOn = enabled,
                    unavailable = false,
                    currentStrengthLevel = if (enabled && it.capability.supportsStrengthControl) {
                        it.currentStrengthLevel ?: it.capability.defaultStrengthLevel
                    } else {
                        null
                    },
                    lastError = null
                )
            }
        }
        return TorchCommandResult.SuccessPendingConfirmation
    }

    override suspend fun setTorchStrength(level: Int): TorchCommandResult {
        val cap = _hardwareState.value.capability
        if (!cap.supportsStrengthControl) {
            return TorchCommandResult.Failure(TorchError.INVALID_STRENGTH)
        }
        val failure = forcedFailure
        if (failure != null) {
            return TorchCommandResult.Failure(failure)
        }
        val clamped = level.coerceIn(cap.minStrengthLevel, cap.maxStrengthLevel)
        if (autoConfirmCommands) {
            _hardwareState.update {
                it.copy(
                    observedOn = true,
                    unavailable = false,
                    currentStrengthLevel = clamped,
                    lastError = null
                )
            }
        }
        return TorchCommandResult.SuccessPendingConfirmation
    }

    fun simulateExternalTorchChange(enabled: Boolean) {
        _hardwareState.update {
            it.copy(
                observedOn = enabled,
                unavailable = false,
                lastError = null
            )
        }
    }

    fun simulateTorchUnavailable(reason: TorchError = TorchError.CAMERA_BUSY) {
        _hardwareState.update {
            it.copy(
                unavailable = true,
                lastError = reason
            )
        }
    }
}
