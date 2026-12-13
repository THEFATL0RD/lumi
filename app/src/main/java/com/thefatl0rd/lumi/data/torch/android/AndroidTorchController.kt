package com.thefatl0rd.lumi.data.torch.android

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.thefatl0rd.lumi.BuildConfig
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
 * Production Android implementation of [TorchController] backed by [CameraManager].
 * Never opens a camera preview or captures frames.
 */
class AndroidTorchController(
    context: Context
) : TorchController {

    private val appContext: Context = context.applicationContext
    private val cameraManager: CameraManager? =
        appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val _hardwareState = MutableStateFlow(TorchHardwareState())
    override val hardwareState: StateFlow<TorchHardwareState> = _hardwareState.asStateFlow()

    @Volatile
    private var selectedCameraId: String? = null

    @Volatile
    private var isObserving: Boolean = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId != selectedCameraId) return
            _hardwareState.update {
                it.copy(
                    unavailable = true,
                    lastError = TorchError.TORCH_UNAVAILABLE
                )
            }
        }

        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId != selectedCameraId) return
            val capability = _hardwareState.value.capability
            val refreshedStrength = if (enabled && capability.supportsStrengthControl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                readStrengthLevelSafely(cameraId)
            } else if (!enabled) {
                null
            } else {
                _hardwareState.value.currentStrengthLevel
            }
            _hardwareState.update {
                it.copy(
                    observedOn = enabled,
                    unavailable = false,
                    currentStrengthLevel = refreshedStrength,
                    lastError = null
                )
            }
        }

        override fun onTorchStrengthLevelChanged(cameraId: String, newStrengthLevel: Int) {
            if (cameraId != selectedCameraId) return
            _hardwareState.update {
                it.copy(currentStrengthLevel = newStrengthLevel)
            }
        }
    }

    init {
        refreshCapabilityAndState()
    }

    override fun startObserving() {
        val manager = cameraManager ?: return
        if (isObserving) return
        if (selectedCameraId == null) {
            refreshCapabilityAndState()
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                manager.registerTorchCallback(ContextCompat.getMainExecutor(appContext), torchCallback)
            } else {
                @Suppress("DEPRECATION")
                manager.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
            }
            isObserving = true
        } catch (e: Exception) {
            logDebug("Failed to register torch callback: ${e.javaClass.simpleName}")
            _hardwareState.update { it.copy(lastError = mapException(e)) }
        }
    }

    override fun stopObserving() {
        val manager = cameraManager ?: return
        if (!isObserving) return
        try {
            manager.unregisterTorchCallback(torchCallback)
        } catch (e: Exception) {
            logDebug("Failed to unregister torch callback: ${e.javaClass.simpleName}")
        } finally {
            isObserving = false
        }
    }

    override fun refreshCapabilityAndState() {
        val manager = cameraManager
        if (manager == null) {
            selectedCameraId = null
            _hardwareState.value = TorchHardwareState(
                capability = TorchCapability.Unsupported,
                observedOn = false,
                lastError = TorchError.NO_FLASH
            )
            return
        }

        try {
            val discovered = discoverFlashCamera(manager)
            if (discovered == null) {
                selectedCameraId = null
                _hardwareState.value = TorchHardwareState(
                    capability = TorchCapability.Unsupported,
                    observedOn = false,
                    lastError = TorchError.NO_FLASH
                )
            } else {
                selectedCameraId = discovered.first
                val capability = discovered.second
                val currentStrength = if (_hardwareState.value.observedOn == true &&
                    capability.supportsStrengthControl &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ) {
                    readStrengthLevelSafely(discovered.first)
                } else {
                    _hardwareState.value.currentStrengthLevel
                }
                _hardwareState.update {
                    it.copy(
                        capability = capability,
                        currentStrengthLevel = currentStrength,
                        lastError = if (it.unavailable) it.lastError else null
                    )
                }
            }
        } catch (e: Exception) {
            logDebug("Flash discovery failed: ${e.javaClass.simpleName}")
            _hardwareState.update {
                it.copy(lastError = mapException(e))
            }
        }
    }

    override suspend fun setTorchEnabled(enabled: Boolean): TorchCommandResult {
        val manager = cameraManager
            ?: return TorchCommandResult.Failure(TorchError.NO_FLASH)

        if (selectedCameraId == null) {
            refreshCapabilityAndState()
        }
        val cameraId = selectedCameraId
            ?: return TorchCommandResult.Failure(TorchError.NO_FLASH)

        return try {
            manager.setTorchMode(cameraId, enabled)
            TorchCommandResult.SuccessPendingConfirmation
        } catch (e: Exception) {
            logDebug("setTorchMode($enabled) failed: ${e.javaClass.simpleName}")
            val mapped = mapException(e)
            if (mapped == TorchError.CAMERA_SERVICE_ERROR) {
                // Re-discover on next call in case camera service invalidated the ID.
                selectedCameraId = null
            }
            _hardwareState.update {
                it.copy(
                    unavailable = mapped == TorchError.CAMERA_BUSY || mapped == TorchError.TORCH_UNAVAILABLE,
                    lastError = mapped
                )
            }
            TorchCommandResult.Failure(mapped)
        }
    }

    override suspend fun setTorchStrength(level: Int): TorchCommandResult {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return TorchCommandResult.Failure(TorchError.INVALID_STRENGTH)
        }
        val manager = cameraManager
            ?: return TorchCommandResult.Failure(TorchError.NO_FLASH)
        val cameraId = selectedCameraId
            ?: return TorchCommandResult.Failure(TorchError.NO_FLASH)
        val capability = _hardwareState.value.capability
        if (!capability.supportsStrengthControl) {
            return TorchCommandResult.Failure(TorchError.INVALID_STRENGTH)
        }
        val clamped = level.coerceIn(capability.minStrengthLevel, capability.maxStrengthLevel)
        return try {
            manager.turnOnTorchWithStrengthLevel(cameraId, clamped)
            TorchCommandResult.SuccessPendingConfirmation
        } catch (e: Exception) {
            logDebug("turnOnTorchWithStrengthLevel failed: ${e.javaClass.simpleName}")
            val mapped = mapException(e)
            _hardwareState.update { it.copy(lastError = mapped) }
            TorchCommandResult.Failure(mapped)
        }
    }

    private fun discoverFlashCamera(manager: CameraManager): Pair<String, TorchCapability>? {
        var fallbackFlashId: Pair<String, TorchCapability>? = null
        for (id in manager.cameraIdList) {
            val characteristics = manager.getCameraCharacteristics(id)
            val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            if (!hasFlash) continue

            val capability = buildCapability(characteristics)
            val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
            if (facing == CameraCharacteristics.LENS_FACING_BACK) {
                return id to capability
            }
            if (fallbackFlashId == null) {
                fallbackFlashId = id to capability
            }
        }
        return fallbackFlashId
    }

    private fun buildCapability(characteristics: CameraCharacteristics): TorchCapability {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val maxLevel = characteristics.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
            val defaultLevel = characteristics.get(CameraCharacteristics.FLASH_INFO_STRENGTH_DEFAULT_LEVEL) ?: 1
            if (maxLevel > 1) {
                return TorchCapability(
                    hasFlash = true,
                    supportsStrengthControl = true,
                    minStrengthLevel = 1,
                    maxStrengthLevel = maxLevel,
                    defaultStrengthLevel = defaultLevel.coerceIn(1, maxLevel)
                )
            }
        }
        return TorchCapability(hasFlash = true)
    }

    private fun readStrengthLevelSafely(cameraId: String): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        return try {
            cameraManager?.getTorchStrengthLevel(cameraId)
        } catch (_: Exception) {
            null
        }
    }

    private fun mapException(exception: Exception): TorchError {
        return when (exception) {
            is SecurityException -> TorchError.PERMISSION_MISSING
            is IllegalArgumentException -> TorchError.NO_FLASH
            is CameraAccessException -> when (exception.reason) {
                CameraAccessException.CAMERA_IN_USE,
                CameraAccessException.MAX_CAMERAS_IN_USE,
                CameraAccessException.CAMERA_DISABLED -> TorchError.CAMERA_BUSY
                CameraAccessException.CAMERA_DISCONNECTED,
                CameraAccessException.CAMERA_ERROR -> TorchError.CAMERA_SERVICE_ERROR
                else -> TorchError.TORCH_UNAVAILABLE
            }
            else -> TorchError.UNKNOWN
        }
    }

    private fun logDebug(message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, message)
        }
    }

    companion object {
        private const val TAG = "AndroidTorchController"
    }
}
