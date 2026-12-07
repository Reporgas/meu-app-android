package com.meuapp.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Settings that stay on the phone only.
 *
 * The Gemini API key and the optional Neon database URL are stored in
 * encrypted local storage (EncryptedSharedPreferences). They are never
 * written into the code, never uploaded to any repository, and the key is
 * only ever sent from the phone to the Gemini API. If encrypted storage
 * cannot be created on a device, we fall back to plain private preferences
 * rather than crashing — the values still never leave the phone.
 */
class SettingsStore(context: Context) {

    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "synapse_settings",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (_: Exception) {
        context.getSharedPreferences("synapse_settings", Context.MODE_PRIVATE)
    }

    var geminiApiKey: String
        get() = prefs.getString(KEY_GEMINI, "") ?: ""
        set(value) = prefs.edit().putString(KEY_GEMINI, value.trim()).apply()

    /** Optional Neon database URL. Empty by default; only used if the user fills it in. */
    var neonDatabaseUrl: String
        get() = prefs.getString(KEY_NEON, "") ?: ""
        set(value) = prefs.edit().putString(KEY_NEON, value.trim()).apply()

    val hasGeminiKey: Boolean get() = geminiApiKey.isNotEmpty()

    fun clearKey() {
        prefs.edit().remove(KEY_GEMINI).apply()
    }

    companion object {
        private const val KEY_GEMINI = "gemini_api_key"
        private const val KEY_NEON = "neon_database_url"
    }
}
