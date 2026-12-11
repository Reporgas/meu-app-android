package com.meuapp.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Settings that stay on the phone only.
 *
 * The Gemini, OpenRouter and NVIDIA API keys and the optional Neon database
 * URL are stored in encrypted local storage (EncryptedSharedPreferences). They are never
 * written into the code, never uploaded to any repository, and the key is
 * only ever sent from the phone to the Gemini API. If encrypted storage
 * cannot be created on a device, we fall back to plain private preferences
 * rather than crashing — the values still never leave the phone.
 */
/** Foto dos ajustes para o backup criptografado. Nunca grave isto em claro. */
data class SettingsSnapshot(
    val geminiApiKey: String = "",
    val openRouterApiKey: String = "",
    val nvidiaApiKey: String = "",
    val neonDatabaseUrl: String = "",
    val realMode: Boolean = true,
    val autoSkills: Boolean = true,
    val darkTheme: Boolean = true
)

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

    /** OpenRouter API key. One key unlocks Claude, GPT, Muse Ember and more. */
    var openRouterApiKey: String
        get() = prefs.getString(KEY_OPENROUTER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_OPENROUTER, value.trim()).apply()

    /** NVIDIA NIM API key (free nvapi- key from build.nvidia.com, no card). */
    var nvidiaApiKey: String
        get() = prefs.getString(KEY_NVIDIA, "") ?: ""
        set(value) = prefs.edit().putString(KEY_NVIDIA, value.trim()).apply()

    /** Optional Neon database URL. Empty by default; only used if the user fills it in. */
    var neonDatabaseUrl: String
        get() = prefs.getString(KEY_NEON, "") ?: ""
        set(value) = prefs.edit().putString(KEY_NEON, value.trim()).apply()

    val hasGeminiKey: Boolean get() = geminiApiKey.isNotEmpty()

    val hasOpenRouterKey: Boolean get() = openRouterApiKey.isNotEmpty()

    val hasNvidiaKey: Boolean get() = nvidiaApiKey.isNotEmpty()

    /**
     * "Modo Real" (honest-feedback): the direct, no-flattery standing mode.
     * Default ON. One master toggle in Settings — no per-skill toggles.
     */
    var realMode: Boolean
        get() = prefs.getBoolean(KEY_REAL_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_REAL_MODE, value).apply()

    /**
     * Automatic skill activation: the router picks the right skills for
     * each request. Default ON. When off, no skill bodies are injected
     * (Modo Real still applies if its own toggle is on).
     */
    var autoSkills: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SKILLS, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_SKILLS, value).apply()

    /**
     * Tema escuro (v1.5.5). Default ON: o app abre no tema escuro de
     * sempre; desligado, usa o tema claro. Guardado criptografado
     * como os outros ajustes.
     */
    var darkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    fun snapshot(): SettingsSnapshot = SettingsSnapshot(
        geminiApiKey = geminiApiKey,
        openRouterApiKey = openRouterApiKey,
        nvidiaApiKey = nvidiaApiKey,
        neonDatabaseUrl = neonDatabaseUrl,
        realMode = realMode,
        autoSkills = autoSkills,
        darkTheme = darkTheme
    )

    /** Restaura do backup. Só chamado depois da confirmação na tela. */
    fun restore(snapshot: SettingsSnapshot) {
        geminiApiKey = snapshot.geminiApiKey
        openRouterApiKey = snapshot.openRouterApiKey
        nvidiaApiKey = snapshot.nvidiaApiKey
        neonDatabaseUrl = snapshot.neonDatabaseUrl
        realMode = snapshot.realMode
        autoSkills = snapshot.autoSkills
        darkTheme = snapshot.darkTheme
    }

    fun clearKey() {
        prefs.edit().remove(KEY_GEMINI).apply()
    }

    fun clearOpenRouterKey() {
        prefs.edit().remove(KEY_OPENROUTER).apply()
    }

    fun clearNvidiaKey() {
        prefs.edit().remove(KEY_NVIDIA).apply()
    }

    companion object {
        private const val KEY_GEMINI = "gemini_api_key"
        private const val KEY_OPENROUTER = "openrouter_api_key"
        private const val KEY_NVIDIA = "nvidia_api_key"
        private const val KEY_NEON = "neon_database_url"
        private const val KEY_REAL_MODE = "real_mode"
        private const val KEY_AUTO_SKILLS = "auto_skills"
        private const val KEY_DARK_THEME = "dark_theme"
    }
}
