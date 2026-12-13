package com.thefatl0rd.lumi.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.thefatl0rd.lumi.core.model.AnimationPreference
import com.thefatl0rd.lumi.core.model.AutoOffPreference
import com.thefatl0rd.lumi.core.model.ThemeSelection
import com.thefatl0rd.lumi.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setTheme(theme: ThemeSelection)
    suspend fun setAnimationPreference(animationPreference: AnimationPreference)
    suspend fun setSoundEffectsEnabled(enabled: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setAutoOffPreference(autoOff: AutoOffPreference)
    suspend fun setShowCharacter(show: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun restoreDefaults()

    suspend fun setAutoOffExpiryElapsedMs(expiryElapsedMs: Long?)
    suspend fun getAutoOffExpiryElapsedMs(): Long?
}

private val Context.lumiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lumi_user_preferences",
    corruptionHandler = ReplaceFileCorruptionHandler(
        produceNewData = { emptyPreferences() }
    )
)

class DataStorePreferencesRepository(
    context: Context
) : PreferencesRepository {

    private val dataStore: DataStore<Preferences> = context.applicationContext.lumiDataStore

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                theme = ThemeSelection.fromStorageKey(prefs[KEY_THEME]),
                animationPreference = AnimationPreference.fromStorageKey(prefs[KEY_ANIMATION]),
                soundEffectsEnabled = prefs[KEY_SOUND_EFFECTS] ?: false,
                hapticsEnabled = prefs[KEY_HAPTICS] ?: true,
                autoOffPreference = AutoOffPreference.fromMinutes(prefs[KEY_AUTO_OFF_MINUTES]),
                showCharacter = prefs[KEY_SHOW_CHARACTER] ?: true,
                onboardingCompleted = prefs[KEY_ONBOARDING_COMPLETED] ?: false
            )
        }

    override suspend fun setTheme(theme: ThemeSelection) {
        dataStore.edit { it[KEY_THEME] = theme.storageKey }
    }

    override suspend fun setAnimationPreference(animationPreference: AnimationPreference) {
        dataStore.edit { it[KEY_ANIMATION] = animationPreference.storageKey }
    }

    override suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_SOUND_EFFECTS] = enabled }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_HAPTICS] = enabled }
    }

    override suspend fun setAutoOffPreference(autoOff: AutoOffPreference) {
        dataStore.edit { it[KEY_AUTO_OFF_MINUTES] = autoOff.minutes }
    }

    override suspend fun setShowCharacter(show: Boolean) {
        dataStore.edit { it[KEY_SHOW_CHARACTER] = show }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun restoreDefaults() {
        dataStore.edit { prefs ->
            val onboarding = prefs[KEY_ONBOARDING_COMPLETED] ?: false
            prefs.clear()
            prefs[KEY_ONBOARDING_COMPLETED] = onboarding
        }
    }

    override suspend fun setAutoOffExpiryElapsedMs(expiryElapsedMs: Long?) {
        dataStore.edit { prefs ->
            if (expiryElapsedMs == null) {
                prefs.remove(KEY_AUTO_OFF_EXPIRY_ELAPSED)
            } else {
                prefs[KEY_AUTO_OFF_EXPIRY_ELAPSED] = expiryElapsedMs
            }
        }
    }

    override suspend fun getAutoOffExpiryElapsedMs(): Long? {
        var value: Long? = null
        dataStore.edit { prefs ->
            value = prefs[KEY_AUTO_OFF_EXPIRY_ELAPSED]
        }
        return value
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme")
        val KEY_ANIMATION = stringPreferencesKey("animation_intensity")
        val KEY_SOUND_EFFECTS = booleanPreferencesKey("sound_effects_enabled")
        val KEY_HAPTICS = booleanPreferencesKey("haptics_enabled")
        val KEY_AUTO_OFF_MINUTES = intPreferencesKey("auto_off_minutes")
        val KEY_SHOW_CHARACTER = booleanPreferencesKey("show_character")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_AUTO_OFF_EXPIRY_ELAPSED = longPreferencesKey("auto_off_expiry_elapsed_ms")
    }
}

class InMemoryPreferencesRepository(
    initial: UserPreferences = UserPreferences()
) : PreferencesRepository {
    private val state = MutableStateFlow(initial)
    private var expiryMs: Long? = null

    override val preferences: Flow<UserPreferences> = state

    override suspend fun setTheme(theme: ThemeSelection) {
        state.value = state.value.copy(theme = theme)
    }

    override suspend fun setAnimationPreference(animationPreference: AnimationPreference) {
        state.value = state.value.copy(animationPreference = animationPreference)
    }

    override suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        state.value = state.value.copy(soundEffectsEnabled = enabled)
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        state.value = state.value.copy(hapticsEnabled = enabled)
    }

    override suspend fun setAutoOffPreference(autoOff: AutoOffPreference) {
        state.value = state.value.copy(autoOffPreference = autoOff)
    }

    override suspend fun setShowCharacter(show: Boolean) {
        state.value = state.value.copy(showCharacter = show)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        state.value = state.value.copy(onboardingCompleted = completed)
    }

    override suspend fun restoreDefaults() {
        val onboarding = state.value.onboardingCompleted
        state.value = UserPreferences(onboardingCompleted = onboarding)
        expiryMs = null
    }

    override suspend fun setAutoOffExpiryElapsedMs(expiryElapsedMs: Long?) {
        expiryMs = expiryElapsedMs
    }

    override suspend fun getAutoOffExpiryElapsedMs(): Long? = expiryMs
}
