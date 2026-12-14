package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.Locale

private val Context.awakeDataStore: DataStore<Preferences> by preferencesDataStore(name = "awakeiq_prefs")

data class EmergencyQuotaState(
    val usedThisMonth: Int,
    val maxPerMonth: Int = MAX_MONTHLY_EMERGENCY_USES,
    val monthKey: String
) {
    val remaining: Int get() = (maxPerMonth - usedThisMonth).coerceAtLeast(0)
    val isAvailable: Boolean get() = remaining > 0

    companion object {
        const val MAX_MONTHLY_EMERGENCY_USES = 2
    }
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.AR,
    val gradualVolumeDefault: Boolean = true,
    val emergencyQuota: EmergencyQuotaState = EmergencyQuotaState(
        usedThisMonth = 0,
        monthKey = currentYearMonthKey()
    )
)

fun currentYearMonthKey(): String {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    return String.format(Locale.US, "%04d-%02d", year, month)
}

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val GRADUAL_VOLUME = booleanPreferencesKey("gradual_volume_default")
        val EMERGENCY_MONTH = stringPreferencesKey("emergency_month_key")
        val EMERGENCY_USED = intPreferencesKey("emergency_used_count")
    }

    val preferencesFlow: Flow<UserPreferences> = context.awakeDataStore.data.map { prefs ->
        val lang = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        val gradual = prefs[Keys.GRADUAL_VOLUME] ?: true
        val nowMonth = currentYearMonthKey()
        val storedMonth = prefs[Keys.EMERGENCY_MONTH]
        val used = if (storedMonth == nowMonth) {
            (prefs[Keys.EMERGENCY_USED] ?: 0).coerceIn(0, EmergencyQuotaState.MAX_MONTHLY_EMERGENCY_USES)
        } else {
            0
        }
        UserPreferences(
            language = lang,
            gradualVolumeDefault = gradual,
            emergencyQuota = EmergencyQuotaState(
                usedThisMonth = used,
                monthKey = nowMonth
            )
        )
    }

    suspend fun getCurrentPreferences(): UserPreferences = preferencesFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.awakeDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setGradualVolumeDefault(enabled: Boolean) {
        context.awakeDataStore.edit { prefs ->
            prefs[Keys.GRADUAL_VOLUME] = enabled
        }
    }

    /**
     * Atomically consumes 1 emergency bypass from the current month's quota (max 2/month).
     * Returns true if allowed and deducted, false if monthly limit is already exhausted.
     */
    suspend fun consumeEmergencyBypass(): Boolean {
        var allowed = false
        val nowMonth = currentYearMonthKey()
        context.awakeDataStore.edit { prefs ->
            val storedMonth = prefs[Keys.EMERGENCY_MONTH]
            val currentUsed = if (storedMonth == nowMonth) prefs[Keys.EMERGENCY_USED] ?: 0 else 0
            if (currentUsed < EmergencyQuotaState.MAX_MONTHLY_EMERGENCY_USES) {
                prefs[Keys.EMERGENCY_MONTH] = nowMonth
                prefs[Keys.EMERGENCY_USED] = currentUsed + 1
                allowed = true
            }
        }
        return allowed
    }
}
