package com.employeetracker.ui.screens.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.employeetracker.data.model.PunchRecord
import com.employeetracker.data.model.Result
import com.employeetracker.data.repository.AttendanceRepository
import com.employeetracker.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class StaffHistoryUiState(
    val selectedDate: Date = Date(),
    val punchRecords: List<PunchRecord> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class StaffHistoryViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffHistoryUiState())
    val uiState: StateFlow<StaffHistoryUiState> = _uiState.asStateFlow()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        loadHistory()
    }

    fun setDate(date: Date) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        loadHistory()
    }

    private fun loadHistory() {
        val userId = authRepository.getCurrentUserId() ?: return
        val dateString = dateFormat.format(_uiState.value.selectedDate)

        viewModelScope.launch {
            attendanceRepository.getPunchHistory(userId, dateString).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            punchRecords = result.data
                        )
                    }
                    is Result.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun refresh() {
        loadHistory()
    }

    fun logout() {
        authRepository.logout()
    }
}
