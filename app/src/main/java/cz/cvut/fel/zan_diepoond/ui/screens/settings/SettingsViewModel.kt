package cz.cvut.fel.zan_diepoond.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.cvut.fel.zan_diepoond.data.preferences.UserPreferencesRepository
import cz.cvut.fel.zan_diepoond.notifications.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val darkThemeEnabled: Boolean = false,
    val weeklyReminderEnabled: Boolean = false
)

/**
 * ViewModel pro Settings obrazovku.
 */
class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.darkModeFlow,
        preferencesRepository.weeklyReminderFlow
    ) { darkMode, reminder ->
        SettingsUiState(
            darkThemeEnabled = darkMode,
            weeklyReminderEnabled = reminder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(enabled)
        }
    }

    fun setWeeklyReminder(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                reminderScheduler.scheduleWeeklyReminder()
            } else {
                reminderScheduler.cancelWeeklyReminder()
            }
            preferencesRepository.setWeeklyReminder(enabled)
        }
    }

    /**
     * Naplánuje jednorázovou testovací notifikaci (~10 s).
     * Slouží k předvedení notifikace na prezentaci.
     */
    fun sendTestNotification() {
        reminderScheduler.scheduleTestReminder()
    }

    companion object {
        fun provideFactory(
            preferencesRepository: UserPreferencesRepository,
            reminderScheduler: ReminderScheduler
        ) = viewModelFactory {
            initializer {
                SettingsViewModel(preferencesRepository, reminderScheduler)
            }
        }
    }
}