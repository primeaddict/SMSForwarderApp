package ch.benlu.smsforwarderapp.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.benlu.smsforwarderapp.data.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * Main ViewModel that coordinates the entire app state.
 * Manages dialog visibility and disclaimer interactions.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val appPreferences: AppPreferences
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Check if disclaimer has been accepted
    private val _hasAcceptedDisclaimer = MutableStateFlow(appPreferences.hasAcceptedDisclaimer())
    val hasAcceptedDisclaimer: StateFlow<Boolean> = _hasAcceptedDisclaimer.asStateFlow()

    fun showSnackbar(message: String) {
        _uiState.value = _uiState.value.copy(snackbarMessage = message)
    }

    fun snackbarShown() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }

    // Disclaimer Management
    fun acceptDisclaimer() {
        appPreferences.setDisclaimerAccepted(true)
        appPreferences.setDisclaimerAcceptedTimestamp(System.currentTimeMillis())
        _hasAcceptedDisclaimer.value = true
        _uiState.value = _uiState.value.copy(showDisclaimer = false)
    }

    fun showDisclaimerFromSettings() {
        _uiState.value = _uiState.value.copy(showDisclaimer = true)
    }

    fun hideDisclaimer() {
        _uiState.value = _uiState.value.copy(showDisclaimer = false)
    }
}

/**
 * UI State for MainScreen.
 * Contains all dialog visibility states.
 */
data class MainUiState(
    // Disclaimer
    val showDisclaimer: Boolean = false,

    // Snackbar
    val snackbarMessage: String? = null
)
