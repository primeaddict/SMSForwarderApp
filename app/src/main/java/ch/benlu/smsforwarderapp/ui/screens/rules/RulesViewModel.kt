package ch.benlu.smsforwarderapp.ui.screens.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.benlu.smsforwarderapp.data.model.Rule
import ch.benlu.smsforwarderapp.data.repository.RuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Rules screen.
 * Manages forwarding rules and dialog state.
 */
@HiltViewModel
class RulesViewModel @Inject constructor(
    private val ruleRepository: RuleRepository
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow(RulesUiState())
    val uiState: StateFlow<RulesUiState> = _uiState.asStateFlow()

    // Data from repositories
    val rules: StateFlow<List<Rule>> = ruleRepository.getAllRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Rule Management
    fun showAddRuleDialog() {
        _uiState.value = _uiState.value.copy(
            showAddEditRuleDialog = true,
            selectedRule = null
        )
    }

    fun showPermissionRationale() {
        _uiState.value = _uiState.value.copy(showPermissionRationale = true)
    }

    fun hidePermissionRationale() {
        _uiState.value = _uiState.value.copy(showPermissionRationale = false)
    }

    suspend fun hasExistingRules(): Boolean {
        return ruleRepository.getRuleCount() > 0
    }

    fun showEditRuleDialog(rule: Rule) {
        _uiState.value = _uiState.value.copy(
            showAddEditRuleDialog = true,
            selectedRule = rule
        )
    }

    fun hideAddEditRuleDialog() {
        _uiState.value = _uiState.value.copy(
            showAddEditRuleDialog = false,
            selectedRule = null
        )
    }

    fun showDeleteRuleDialog(rule: Rule) {
        _uiState.value = _uiState.value.copy(
            showDeleteRuleDialog = true,
            selectedRule = rule
        )
    }

    fun hideDeleteRuleDialog() {
        _uiState.value = _uiState.value.copy(
            showDeleteRuleDialog = false,
            selectedRule = null
        )
    }

    fun addRule(rule: Rule) {
        viewModelScope.launch {
            ruleRepository.insert(rule)
            hideAddEditRuleDialog()
        }
    }

    fun updateRule(rule: Rule) {
        viewModelScope.launch {
            ruleRepository.update(rule)
            hideAddEditRuleDialog()
        }
    }

    fun deleteRule(rule: Rule) {
        viewModelScope.launch {
            ruleRepository.delete(rule)
            hideDeleteRuleDialog()
        }
    }

    fun toggleRuleEnabled(rule: Rule) {
        viewModelScope.launch {
            ruleRepository.setEnabled(rule.id, !rule.enabled)
        }
    }
}

/**
 * UI State for Rules screen.
 */
data class RulesUiState(
    val showAddEditRuleDialog: Boolean = false,
    val showDeleteRuleDialog: Boolean = false,
    val selectedRule: Rule? = null,
    val showPermissionRationale: Boolean = false
)
