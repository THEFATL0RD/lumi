package com.thefatl0rd.lumi.core.model

/**
 * Discovered hardware capability for the rear camera flash unit.
 */
data class TorchCapability(
    val hasFlash: Boolean,
    val supportsStrengthControl: Boolean = false,
    val minStrengthLevel: Int = 1,
    val maxStrengthLevel: Int = 1,
    val defaultStrengthLevel: Int = 1
) {
    companion object {
        val Unknown = TorchCapability(hasFlash = false)
        val Unsupported = TorchCapability(hasFlash = false)
    }
}

/**
 * Domain error categories mapped from platform CameraManager failures.
 * Raw exception messages and internal camera IDs are never exposed to the UI.
 */
enum class TorchError {
    PERMISSION_MISSING,
    NO_FLASH,
    CAMERA_BUSY,
    TORCH_UNAVAILABLE,
    CAMERA_SERVICE_ERROR,
    INVALID_STRENGTH,
    UNKNOWN
}

/**
 * Explicit hardware-truthful state of the flashlight.
 */
sealed interface TorchStatus {
    data object Unknown : TorchStatus
    data object NoFlash : TorchStatus
    data object PermissionRequired : TorchStatus
    data class PermissionDenied(val permanentlyDenied: Boolean) : TorchStatus
    data object Off : TorchStatus
    data object TurningOn : TorchStatus
    data object On : TorchStatus
    data object TurningOff : TorchStatus
    data class Unavailable(val reason: TorchError = TorchError.TORCH_UNAVAILABLE) : TorchStatus
    data class Error(val error: TorchError) : TorchStatus
}

/**
 * Observed hardware snapshot emitted by [com.thefatl0rd.lumi.domain.torch.TorchController].
 */
data class TorchHardwareState(
    val capability: TorchCapability = TorchCapability.Unknown,
    val observedOn: Boolean? = null,
    val unavailable: Boolean = false,
    val currentStrengthLevel: Int? = null,
    val lastError: TorchError? = null
)

/**
 * Synchronous/suspending result of a torch command before or alongside callback reconciliation.
 */
sealed interface TorchCommandResult {
    data object SuccessPendingConfirmation : TorchCommandResult
    data class Failure(val error: TorchError) : TorchCommandResult
}
