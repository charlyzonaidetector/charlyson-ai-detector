package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.PaymentMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.policyDataStore: DataStore<Preferences> by preferencesDataStore(name = "charlyzon_policy_prefs")

data class AppConsentState(
    val policyAccepted: Boolean,
    val tutorialSeen: Boolean,
    val preferredLanguage: AppLanguage,
    val mediaAccessGranted: Boolean,
    val preferredPaymentMode: PaymentMode = PaymentMode.M_PESA,
    val proUnlocked: Boolean = false,
    val pendingPayoneerCheckout: Boolean = false,
    val scanSoundEnabled: Boolean = true,
    val saveHistoryEnabled: Boolean = true,
    val freeChecksUsedToday: Int = 0,
    val dailyCaseSolvedToday: Boolean = false,
    val dailyCaseStreak: Int = 0
)

object PolicyPreferences {
    private val KEY_POLICY_ACCEPTED = booleanPreferencesKey("policy_accepted_v2")
    private val KEY_TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen_v1")
    private val KEY_LANGUAGE_CODE = stringPreferencesKey("preferred_language_code")
    private val KEY_MEDIA_ACCESS_GRANTED = booleanPreferencesKey("media_access_granted_v1")
    private val KEY_PAYMENT_MODE = stringPreferencesKey("preferred_payment_mode_v1")
    private val KEY_PRO_UNLOCKED = booleanPreferencesKey("pro_unlocked_v1")
    private val KEY_PENDING_PAYONEER_CHECKOUT = booleanPreferencesKey("pending_payoneer_checkout_v1")
    private val KEY_SCAN_SOUND_ENABLED = booleanPreferencesKey("scan_sound_enabled_v1")
    private val KEY_SAVE_HISTORY_ENABLED = booleanPreferencesKey("save_history_enabled_v1")
    private val KEY_FREE_CHECKS_USED = intPreferencesKey("free_checks_used_v1")
    private val KEY_FREE_CHECKS_DAY = stringPreferencesKey("free_checks_day_v1")
    private val KEY_DAILY_CASE_SOLVED_DAY = stringPreferencesKey("daily_case_solved_day_v1")
    private val KEY_DAILY_CASE_STREAK = intPreferencesKey("daily_case_streak_v1")

    private fun todayUtc(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        return sdf.format(java.util.Date())
    }

    fun detectDeviceDefaultLanguage(): AppLanguage {
        return when (Locale.getDefault().language.lowercase(Locale.ROOT)) {
            "sw" -> AppLanguage.SW
            "fr" -> AppLanguage.FR
            "es" -> AppLanguage.ES
            "ar" -> AppLanguage.AR
            "hi" -> AppLanguage.HI
            "zh" -> AppLanguage.ZH
            "pt" -> AppLanguage.PT
            "ha" -> AppLanguage.HA
            "am" -> AppLanguage.AM
            "en" -> AppLanguage.EN
            else -> AppLanguage.OTHER
        }
    }

    fun observeConsentState(context: Context): Flow<AppConsentState> {
        val fallbackLang = detectDeviceDefaultLanguage()
        return context.applicationContext.policyDataStore.data.map { prefs ->
            val accepted = prefs[KEY_POLICY_ACCEPTED] ?: false
            val tutorialSeen = prefs[KEY_TUTORIAL_SEEN] ?: false
            val mediaGranted = prefs[KEY_MEDIA_ACCESS_GRANTED] ?: false
            val langCode = prefs[KEY_LANGUAGE_CODE]
            val lang = if (langCode != null) AppLanguage.fromCode(langCode) else fallbackLang
            val paymentMode = PaymentMode.fromWire(prefs[KEY_PAYMENT_MODE])
            val proUnlocked = prefs[KEY_PRO_UNLOCKED] ?: false
            val pendingCheckout = prefs[KEY_PENDING_PAYONEER_CHECKOUT] ?: false
            val scanSoundEnabled = prefs[KEY_SCAN_SOUND_ENABLED] ?: true
            val saveHistoryEnabled = prefs[KEY_SAVE_HISTORY_ENABLED] ?: true
            val today = todayUtc()
            val freeChecksUsedToday = if (prefs[KEY_FREE_CHECKS_DAY] == today) {
                prefs[KEY_FREE_CHECKS_USED] ?: 0
            } else {
                0
            }
            val dailyCaseSolvedToday = prefs[KEY_DAILY_CASE_SOLVED_DAY] == today
            val dailyCaseStreak = prefs[KEY_DAILY_CASE_STREAK] ?: 0
            AppConsentState(
                policyAccepted = accepted,
                tutorialSeen = tutorialSeen,
                preferredLanguage = lang,
                mediaAccessGranted = mediaGranted,
                preferredPaymentMode = paymentMode,
                proUnlocked = proUnlocked,
                pendingPayoneerCheckout = pendingCheckout,
                scanSoundEnabled = scanSoundEnabled,
                saveHistoryEnabled = saveHistoryEnabled,
                freeChecksUsedToday = freeChecksUsedToday,
                dailyCaseSolvedToday = dailyCaseSolvedToday,
                dailyCaseStreak = dailyCaseStreak
            )
        }
    }

    suspend fun acceptPolicy(context: Context, language: AppLanguage) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_POLICY_ACCEPTED] = true
            prefs[KEY_LANGUAGE_CODE] = language.code
        }
    }

    suspend fun markTutorialSeen(context: Context) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_TUTORIAL_SEEN] = true
        }
    }

    suspend fun resetTutorial(context: Context) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_TUTORIAL_SEEN] = false
        }
    }

    suspend fun grantMediaAccess(context: Context) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_MEDIA_ACCESS_GRANTED] = true
        }
    }

    suspend fun saveLanguage(context: Context, language: AppLanguage) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE_CODE] = language.code
        }
    }

    suspend fun savePaymentMode(context: Context, paymentMode: PaymentMode) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_PAYMENT_MODE] = paymentMode.wireValue
        }
    }

    suspend fun setPendingPayoneerCheckout(context: Context, pending: Boolean) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_PENDING_PAYONEER_CHECKOUT] = pending
        }
    }

    suspend fun unlockProAccess(context: Context) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_PRO_UNLOCKED] = true
            prefs[KEY_PENDING_PAYONEER_CHECKOUT] = false
        }
    }

    suspend fun setScanSoundEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_SCAN_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setSaveHistoryEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.policyDataStore.edit { prefs ->
            prefs[KEY_SAVE_HISTORY_ENABLED] = enabled
        }
    }

    suspend fun incrementFreeChecksUsedToday(context: Context): Int {
        val today = todayUtc()
        var updated = 0
        context.applicationContext.policyDataStore.edit { prefs ->
            val current = if (prefs[KEY_FREE_CHECKS_DAY] == today) {
                prefs[KEY_FREE_CHECKS_USED] ?: 0
            } else {
                0
            }
            updated = current + 1
            prefs[KEY_FREE_CHECKS_DAY] = today
            prefs[KEY_FREE_CHECKS_USED] = updated
        }
        return updated
    }

    suspend fun recordDailyCaseSolved(context: Context): Int {
        val today = todayUtc()
        var nextStreak = 1
        context.applicationContext.policyDataStore.edit { prefs ->
            val lastSolved = prefs[KEY_DAILY_CASE_SOLVED_DAY]
            val currentStreak = prefs[KEY_DAILY_CASE_STREAK] ?: 0
            if (lastSolved == today) {
                nextStreak = currentStreak.coerceAtLeast(1)
            } else {
                nextStreak = currentStreak + 1
                prefs[KEY_DAILY_CASE_SOLVED_DAY] = today
                prefs[KEY_DAILY_CASE_STREAK] = nextStreak
            }
        }
        return nextStreak
    }
}
