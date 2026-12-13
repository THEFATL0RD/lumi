package com.thefatl0rd.lumi.domain.torch

import com.thefatl0rd.lumi.core.model.TorchCapability
import com.thefatl0rd.lumi.core.model.TorchCommandResult
import com.thefatl0rd.lumi.core.model.TorchError
import com.thefatl0rd.lumi.core.model.TorchHardwareState
import com.thefatl0rd.lumi.core.model.TorchStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TorchStateReducerTest {

    private val flashCapable = TorchCapability(hasFlash = true)

    @Test
    fun `pending command never transitions to On before hardware callback`() {
        val afterCommand = TorchStateReducer.applyCommandResult(
            currentStatus = TorchStatus.Off,
            requestedEnabled = true,
            result = TorchCommandResult.SuccessPendingConfirmation
        )
        assertEquals(TorchStatus.TurningOn, afterCommand)

        val reconciled = TorchStateReducer.reconcile(
            currentStatus = afterCommand,
            hardware = TorchHardwareState(capability = flashCapable, observedOn = false),
            hasCameraPermission = true,
            permissionPermanentlyDenied = false,
            isInitialReconciliation = false
        )
        assertEquals(TorchStatus.Off, reconciled.status)
        assertFalse(reconciled.shouldTriggerOnCelebration)
    }

    @Test
    fun `hardware confirmation triggers single ON celebration`() {
        val reconciled = TorchStateReducer.reconcile(
            currentStatus = TorchStatus.TurningOn,
            hardware = TorchHardwareState(capability = flashCapable, observedOn = true),
            hasCameraPermission = true,
            permissionPermanentlyDenied = false,
            isInitialReconciliation = false
        )
        assertEquals(TorchStatus.On, reconciled.status)
        assertTrue(reconciled.shouldTriggerOnCelebration)
    }

    @Test
    fun `initial reconciliation when already ON does not replay celebration`() {
        val reconciled = TorchStateReducer.reconcile(
            currentStatus = TorchStatus.Unknown,
            hardware = TorchHardwareState(capability = flashCapable, observedOn = true),
            hasCameraPermission = true,
            permissionPermanentlyDenied = false,
            isInitialReconciliation = true
        )
        assertEquals(TorchStatus.On, reconciled.status)
        assertFalse(reconciled.shouldTriggerOnCelebration)
    }

    @Test
    fun `external shutoff cancels ON and triggers pop`() {
        val reconciled = TorchStateReducer.reconcile(
            currentStatus = TorchStatus.On,
            hardware = TorchHardwareState(capability = flashCapable, observedOn = false),
            hasCameraPermission = true,
            permissionPermanentlyDenied = false,
            isInitialReconciliation = false
        )
        assertEquals(TorchStatus.Off, reconciled.status)
        assertTrue(reconciled.shouldTriggerOffPop)
    }

    @Test
    fun `unavailable hardware is never rendered as ordinary Off`() {
        val reconciled = TorchStateReducer.reconcile(
            currentStatus = TorchStatus.On,
            hardware = TorchHardwareState(
                capability = flashCapable,
                observedOn = false,
                unavailable = true,
                lastError = TorchError.CAMERA_BUSY
            ),
            hasCameraPermission = true,
            permissionPermanentlyDenied = false,
            isInitialReconciliation = false
        )
        assertEquals(TorchStatus.Unavailable(TorchError.CAMERA_BUSY), reconciled.status)
        assertFalse(reconciled.shouldTriggerOffPop)
    }

    @Test
    fun `command failure maps to Unavailable without claiming On`() {
        val failed = TorchStateReducer.applyCommandResult(
            currentStatus = TorchStatus.TurningOn,
            requestedEnabled = true,
            result = TorchCommandResult.Failure(TorchError.CAMERA_BUSY)
        )
        assertEquals(TorchStatus.Unavailable(TorchError.CAMERA_BUSY), failed)
    }
}
