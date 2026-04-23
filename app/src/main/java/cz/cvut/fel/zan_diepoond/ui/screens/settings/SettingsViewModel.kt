package cz.cvut.fel.zan_diepoond.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.cvut.fel.zan_diepoond.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state pro Settings obrazovku.
 */
data class SettingsUiState(
    val darkThemeEnabled: Boolean = false,
    val weeklyReminderEnabled: Boolean = false
)

/**
 * ViewModel pro Settings obrazovku.
 *
 * Kombinuje preferenece z UserPreferencesRepository do UiState.
 * Toggle funkce zapisují změny do DataStore - Flow emituje nové hodnoty
 * a UI se automaticky recomposuje.
 */
class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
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
            preferencesRepository.setWeeklyReminder(enabled)
        }
    }

    companion object {
        fun provideFactory(preferencesRepository: UserPreferencesRepository) = viewModelFactory {
            initializer {
                SettingsViewModel(preferencesRepository)
            }
        }
    }
}