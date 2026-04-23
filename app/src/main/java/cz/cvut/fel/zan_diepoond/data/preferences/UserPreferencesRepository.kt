package cz.cvut.fel.zan_diepoond.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Property delegate pro DataStore - vytvoří singleton per-Context.
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

/**
 * Repository pro uživatelské preferenece.
 *
 * Používá DataStore Preferences pro atomic, thread-safe, coroutines-native persistenci.
 *
 * Preferences:
 * - darkMode (Boolean) - zapnutý tmavý režim
 * - weeklyReminderEnabled (Boolean) - zapnutá týdenní připomínka
 */
class UserPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.dataStore

    /** Default false (light theme). */
    val darkModeFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[DARK_MODE_KEY] ?: false
    }

    val weeklyReminderFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[WEEKLY_REMINDER_KEY] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[DARK_MODE_KEY] = enabled
        }
    }

    suspend fun setWeeklyReminder(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[WEEKLY_REMINDER_KEY] = enabled
        }
    }

    companion object {
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        private val WEEKLY_REMINDER_KEY = booleanPreferencesKey("weekly_reminder")
    }
}