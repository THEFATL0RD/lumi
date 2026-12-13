package com.thefatl0rd.lumi.domain.torch

import com.thefatl0rd.lumi.core.model.TorchCommandResult
import com.thefatl0rd.lumi.core.model.TorchError
import com.thefatl0rd.lumi.core.model.TorchHardwareState
import com.thefatl0rd.lumi.core.model.TorchStatus

/**
 * Pure, deterministic state reducer for reconciling user commands, runtime permissions,
 * and authoritative hardware callbacks.
 *
 * Truthfulness invariant:
 * - Never transitions to [TorchStatus.On] without hardware confirmation ([TorchHardwareState.observedOn] == true).
 * - Never treats [TorchHardwareState.unavailable] as ordinary [TorchStatus.Off].
 * - Emits celebratory ON event only on a genuine transition into [TorchStatus.On] from a non-ON state
 *   when [isInitialReconciliation] is false.
 */
object TorchStateReducer {

    data class ReconciliationOutcome(
        val status: TorchStatus,
        val shouldTriggerOnCelebration: Boolean = false,
        val shouldTriggerOffPop: Boolean = false
    )

    fun reconcile(
        currentStatus: TorchStatus,
        hardware: TorchHardwareState,
        hasCameraPermission: Boolean,
        permissionPermanentlyDenied: Boolean,
        isInitialReconciliation: Boolean = false
    ): ReconciliationOutcome {
        if (!hardware.capability.hasFlash && hardware.observedOn == null && hardware.lastError == TorchError.NO_FLASH) {
            return ReconciliationOutcome(TorchStatus.NoFlash)
        }

        if (hardware.unavailable) {
            return ReconciliationOutcome(
                status = TorchStatus.Unavailable(hardware.lastError ?: TorchError.TORCH_UNAVAILABLE)
            )
        }

        if (!hasCameraPermission) {
            val status = if (currentStatus is TorchStatus.PermissionDenied || permissionPermanentlyDenied) {
                TorchStatus.PermissionDenied(permanentlyDenied = permissionPermanentlyDenied)
            } else {
                TorchStatus.PermissionRequired
            }
            return ReconciliationOutcome(status)
        }

        val observed = hardware.observedOn
        if (observed == true) {
            val shouldCelebrate = !isInitialReconciliation &&
                currentStatus !is TorchStatus.On &&
                currentStatus !is TorchStatus.TurningOff
            return ReconciliationOutcome(
                status = TorchStatus.On,
                shouldTriggerOnCelebration = shouldCelebrate
            )
        }

        if (observed == false) {
            val shouldPop = !isInitialReconciliation &&
                (currentStatus is TorchStatus.TurningOff || currentStatus is TorchStatus.On)
            return ReconciliationOutcome(
                status = TorchStatus.Off,
                shouldTriggerOffPop = shouldPop
            )
        }

        // Hardware has flash and permission is granted, but callback hasn't reported ON/OFF yet.
        return when {
            hardware.lastError != null -> ReconciliationOutcome(TorchStatus.Error(hardware.lastError))
            !hardware.capability.hasFlash -> ReconciliationOutcome(TorchStatus.NoFlash)
            currentStatus is TorchStatus.TurningOn -> ReconciliationOutcome(TorchStatus.TurningOn)
            currentStatus is TorchStatus.TurningOff -> ReconciliationOutcome(TorchStatus.TurningOff)
            else -> ReconciliationOutcome(TorchStatus.Unknown)
        }
    }

    fun applyCommandResult(
        currentStatus: TorchStatus,
        requestedEnabled: Boolean,
        result: TorchCommandResult
    ): TorchStatus {
        return when (result) {
            is TorchCommandResult.SuccessPendingConfirmation -> {
                if (requestedEnabled) TorchStatus.TurningOn else TorchStatus.TurningOff
            }
            is TorchCommandResult.Failure -> {
                when (result.error) {
                    TorchError.NO_FLASH -> TorchStatus.NoFlash
                    TorchError.PERMISSION_MISSING -> TorchStatus.PermissionRequired
                    TorchError.CAMERA_BUSY,
                    TorchError.TORCH_UNAVAILABLE -> TorchStatus.Unavailable(result.error)
                    else -> TorchStatus.Error(result.error)
                }
            }
        }
    }
}
