package com.thefatl0rd.lumi.domain.torch

import com.thefatl0rd.lumi.core.model.TorchCommandResult
import com.thefatl0rd.lumi.core.model.TorchHardwareState
import kotlinx.coroutines.flow.StateFlow

/**
 * Platform boundary for flashlight discovery, control, and hardware state observation.
 * Production builds use [com.thefatl0rd.lumi.data.torch.android.AndroidTorchController].
 * Tests and Compose previews use a fake implementation.
 */
interface TorchController {
    val hardwareState: StateFlow<TorchHardwareState>

    fun startObserving()
    fun stopObserving()
    fun refreshCapabilityAndState()

    suspend fun setTorchEnabled(enabled: Boolean): TorchCommandResult
    suspend fun setTorchStrength(level: Int): TorchCommandResult
}
