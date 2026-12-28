package com.ceilingcraft.app.data.contact

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ceilingcraft.app.domain.request.DesignRequestFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class ContactSettings(
    val whatsappNumber: String = "251900000000",
    val whatsappEnabled: Boolean = true,
    val telegramUsername: String = "ceilingcraft_demo",
    val telegramEnabled: Boolean = true,
    val phoneNumber: String = "+251900000000",
    val phoneEnabled: Boolean = true
) {
    val hasWhatsApp: Boolean
        get() = whatsappEnabled && DesignRequestFormatter.sanitizeWhatsAppDigits(whatsappNumber).isNotEmpty()

    val hasTelegram: Boolean
        get() = telegramEnabled && DesignRequestFormatter.sanitizeTelegramUsername(telegramUsername).isNotEmpty()

    val hasPhone: Boolean
        get() = phoneEnabled && phoneNumber.trim().isNotEmpty()

    val hasAnyChannel: Boolean
        get() = hasWhatsApp || hasTelegram || hasPhone
}

/**
 * Offline-cached contact settings backed by DataStore.
 * In production, Admin saves also sync to Supabase `public.contact_settings` (RLS admin-only write).
 */
@Singleton
class ContactSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val WHATSAPP_NUMBER = stringPreferencesKey("contact_whatsapp_number")
        val WHATSAPP_ENABLED = booleanPreferencesKey("contact_whatsapp_enabled")
        val TELEGRAM_USERNAME = stringPreferencesKey("contact_telegram_username")
        val TELEGRAM_ENABLED = booleanPreferencesKey("contact_telegram_enabled")
        val PHONE_NUMBER = stringPreferencesKey("contact_phone_number")
        val PHONE_ENABLED = booleanPreferencesKey("contact_phone_enabled")
    }

    val contactSettingsFlow: Flow<ContactSettings> = dataStore.data.map { prefs ->
        ContactSettings(
            whatsappNumber = prefs[Keys.WHATSAPP_NUMBER] ?: "251900000000",
            whatsappEnabled = prefs[Keys.WHATSAPP_ENABLED] ?: true,
            telegramUsername = prefs[Keys.TELEGRAM_USERNAME] ?: "ceilingcraft_demo",
            telegramEnabled = prefs[Keys.TELEGRAM_ENABLED] ?: true,
            phoneNumber = prefs[Keys.PHONE_NUMBER] ?: "+251900000000",
            phoneEnabled = prefs[Keys.PHONE_ENABLED] ?: true
        )
    }

    suspend fun save(settings: ContactSettings) {
        dataStore.edit { prefs ->
            prefs[Keys.WHATSAPP_NUMBER] = DesignRequestFormatter.sanitizeWhatsAppDigits(settings.whatsappNumber)
            prefs[Keys.WHATSAPP_ENABLED] = settings.whatsappEnabled
            prefs[Keys.TELEGRAM_USERNAME] = DesignRequestFormatter.sanitizeTelegramUsername(settings.telegramUsername)
            prefs[Keys.TELEGRAM_ENABLED] = settings.telegramEnabled
            prefs[Keys.PHONE_NUMBER] = settings.phoneNumber.trim()
            prefs[Keys.PHONE_ENABLED] = settings.phoneEnabled
        }
    }
}
