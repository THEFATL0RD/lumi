package com.thefatl0rd.lumi

import android.app.Application
import com.thefatl0rd.lumi.core.audio.AndroidSoundEffectPlayer
import com.thefatl0rd.lumi.core.audio.HapticHelper
import com.thefatl0rd.lumi.core.audio.SoundEffectPlayer
import com.thefatl0rd.lumi.core.preferences.DataStorePreferencesRepository
import com.thefatl0rd.lumi.core.preferences.PreferencesRepository
import com.thefatl0rd.lumi.data.torch.android.AndroidTorchController
import com.thefatl0rd.lumi.domain.torch.TorchController

class LumiApplication : Application() {

    lateinit var torchController: TorchController
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var soundEffectPlayer: SoundEffectPlayer
        private set

    var hasVibratorHardware: Boolean = false
        private set

    override fun onCreate() {
        super.onCreate()
        torchController = AndroidTorchController(this)
        preferencesRepository = DataStorePreferencesRepository(this)
        soundEffectPlayer = AndroidSoundEffectPlayer(this)
        hasVibratorHardware = HapticHelper.hasVibratorHardware(this)
    }
}
