package com.antsfamily.data.local

import android.content.SharedPreferences
import android.util.Log
import com.antsfamily.domain.model.SettingsPreferencesModel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class SettingsStore @Inject constructor(
    private val sharedPrefs: SharedPrefs,
    private val securePrefs: EncryptedSharedPrefers
) {

    val preferences =
        combine(
            sharedPrefs.getPrefs().observeChanges(),
            securePrefs.getPrefs().observeChanges(),
        ) { _, _ ->
            val isPinSet = securePrefs.isPinSet()
            val isBiometricsSet = getIsBiometricsEnabled()
            val darkMode = getDarkModeEnabled()
            Log.d("SettingsStore", "preferences: $isPinSet and $darkMode")
            SettingsPreferencesModel(
                isPinCodeSet = isPinSet,
                isBiometricsSet = isBiometricsSet,
                isDarkMode = darkMode,
            )
        }.distinctUntilChanged()


    fun clearAll() {
        securePrefs.clearAll()
        sharedPrefs.clearAll()
    }

    fun isPinCodeSet(): Boolean {
        return securePrefs.isPinSet()
    }

    fun verifyPinCode(code: String): Boolean {
        return securePrefs.verifyPin(code)
    }

    fun removePinCode() {
        securePrefs.clearPin()
    }

    fun setPinCode(code: String) = securePrefs.savePin(code)

    fun setDarkModeEnabled(isEnabled: Boolean) = sharedPrefs.editAndCommit {
        it.putBoolean(KEY_SETTINGS_IS_DARK_MODE, isEnabled)
    }

    fun getDarkModeEnabled(): Boolean =
        sharedPrefs.getPrefs().getBoolean(KEY_SETTINGS_IS_DARK_MODE, false)

    fun setLockTimestamp(timestamp: Long) = sharedPrefs.editAndCommit {
        it.putLong(KEY_SETTINGS_LOCK_TIMESTAMP, timestamp)
    }

    fun invalidateLockTimestamp() = sharedPrefs.editAndCommit {
        it.putLong(KEY_SETTINGS_LOCK_TIMESTAMP, 0L)
    }

    fun getLockTimestamp(): Long = sharedPrefs
        .getPrefs()
        .getLong(KEY_SETTINGS_LOCK_TIMESTAMP, 0L)

    fun setIsBiometricsEnabled(isEnabled: Boolean) = sharedPrefs.editAndCommit {
        it.putBoolean(KEY_SETTINGS_BIOMETRICS_ENABLED, isEnabled)
    }

    fun getIsBiometricsEnabled(): Boolean = sharedPrefs
        .getPrefs()
        .getBoolean(KEY_SETTINGS_BIOMETRICS_ENABLED, false)


    companion object {
        private const val KEY_SETTINGS_IS_DARK_MODE = "key_settings_is_dark_mode"
        private const val KEY_SETTINGS_LOCK_TIMESTAMP = "key_settings_lock_timestamp"
        private const val KEY_SETTINGS_BIOMETRICS_ENABLED = "key_settings_biometrics_enabled"
    }
}

fun SharedPreferences.observeChanges(): Flow<Map<String, *>> =
    callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            trySend(prefs.all)
        }

        registerOnSharedPreferenceChangeListener(listener)

        trySend(all)

        awaitClose {
            unregisterOnSharedPreferenceChangeListener(listener)
        }
    }.conflate()