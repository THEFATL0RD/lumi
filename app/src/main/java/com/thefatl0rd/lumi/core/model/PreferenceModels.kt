package com.thefatl0rd.lumi.core.model

enum class ThemeSelection(val storageKey: String) {
    MIDNIGHT_MINT("midnight_mint"),
    LAVENDER_DREAM("lavender_dream"),
    WARM_CREAM("warm_cream"),
    SOFT_MONOCHROME("soft_monochrome");

    companion object {
        fun fromStorageKey(key: String?): ThemeSelection =
            entries.firstOrNull { it.storageKey == key } ?: MIDNIGHT_MINT
    }
}

enum class AnimationPreference(val storageKey: String) {
    FULL("full"),
    GENTLE("gentle"),
    MINIMAL("minimal");

    companion object {
        fun fromStorageKey(key: String?): AnimationPreference =
            entries.firstOrNull { it.storageKey == key } ?: GENTLE
    }
}

enum class AutoOffPreference(val minutes: Int) {
    OFF(0),
    ONE_MINUTE(1),
    FIVE_MINUTES(5),
    TEN_MINUTES(10),
    FIFTEEN_MINUTES(15),
    THIRTY_MINUTES(30);

    companion object {
        fun fromMinutes(minutes: Int?): AutoOffPreference =
            entries.firstOrNull { it.minutes == minutes } ?: OFF
    }
}

data class UserPreferences(
    val theme: ThemeSelection = ThemeSelection.MIDNIGHT_MINT,
    val animationPreference: AnimationPreference = AnimationPreference.GENTLE,
    val soundEffectsEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val autoOffPreference: AutoOffPreference = AutoOffPreference.OFF,
    val showCharacter: Boolean = true,
    val onboardingCompleted: Boolean = false
)
