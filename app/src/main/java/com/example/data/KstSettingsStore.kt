package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import java.io.File

class KstSettingsStore(private val context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var whatsappNumber: String
        get() = prefs.getString(KEY_WHATSAPP, KstMenuDefaults.DEFAULT_WHATSAPP_NUMBER)
            ?: KstMenuDefaults.DEFAULT_WHATSAPP_NUMBER
        set(value) {
            val digitsOnly = value.filter { it.isDigit() }
            prefs.edit().putString(
                KEY_WHATSAPP,
                if (digitsOnly.isBlank()) KstMenuDefaults.DEFAULT_WHATSAPP_NUMBER else digitsOnly
            ).apply()
        }

    var qrBaseUrl: String
        get() = prefs.getString(KEY_QR_BASE_URL, KstMenuDefaults.DEFAULT_QR_BASE_URL)
            ?: KstMenuDefaults.DEFAULT_QR_BASE_URL
        set(value) {
            val cleaned = value.trim().trimEnd('/')
            prefs.edit().putString(
                KEY_QR_BASE_URL,
                if (cleaned.isBlank()) KstMenuDefaults.DEFAULT_QR_BASE_URL else cleaned
            ).apply()
        }

    var lastSelectedTable: Int?
        get() = if (prefs.contains(KEY_LAST_TABLE)) prefs.getInt(KEY_LAST_TABLE, 1) else null
        set(value) {
            if (value == null) prefs.edit().remove(KEY_LAST_TABLE).apply()
            else prefs.edit().putInt(KEY_LAST_TABLE, value).apply()
        }

    val customLogoFile: File
        get() = File(appContext.filesDir, LOGO_FILENAME)

    val customLogoPath: String?
        get() = customLogoFile.takeIf { it.exists() && it.length() > 0L }?.absolutePath

    fun saveCustomLogoFromUri(uri: Uri): String? {
        return try {
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                customLogoFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            customLogoPath
        } catch (_: Exception) {
            null
        }
    }

    fun clearCustomLogo() {
        if (customLogoFile.exists()) {
            customLogoFile.delete()
        }
    }

    companion object {
        private const val PREFS_NAME = "kst_foods_settings"
        private const val KEY_WHATSAPP = "whatsapp_number"
        private const val KEY_QR_BASE_URL = "qr_base_url"
        private const val KEY_LAST_TABLE = "last_selected_table"
        private const val LOGO_FILENAME = "logo.png"
    }
}
