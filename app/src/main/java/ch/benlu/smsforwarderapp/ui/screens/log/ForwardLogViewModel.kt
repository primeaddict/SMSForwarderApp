package ch.benlu.smsforwarderapp.ui.screens.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.benlu.smsforwarderapp.data.model.ForwardLogEntry
import ch.benlu.smsforwarderapp.data.repository.ForwardLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForwardLogViewModel @Inject constructor(
    private val forwardLogRepository: ForwardLogRepository
) : ViewModel() {

    val entries: StateFlow<List<ForwardLogEntry>> = forwardLogRepository.getRecentEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearLogs() {
        viewModelScope.launch {
            forwardLogRepository.clear()
        }
    }
}
