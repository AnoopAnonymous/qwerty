package com.employeetracker.ui.screens.admin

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

data class AdminAttendanceUiState(
    val selectedDate: Date = Date(),
    val allPunches: List<PunchRecord> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)

@HiltViewModel
class AdminAttendanceViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminAttendanceUiState())
    val uiState: StateFlow<AdminAttendanceUiState> = _uiState.asStateFlow()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        loadAttendance()
    }

    fun setDate(date: Date) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        loadAttendance()
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    private fun loadAttendance() {
        viewModelScope.launch {
            attendanceRepository.getAllTodayPunches().collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            allPunches = result.data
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

    fun getFilteredPunches(): List<PunchRecord> {
        val query = _uiState.value.searchQuery.lowercase()
        return if (query.isEmpty()) {
            _uiState.value.allPunches
        } else {
            _uiState.value.allPunches.filter {
                it.userName.lowercase().contains(query) ||
                it.employeeId.lowercase().contains(query)
            }
        }
    }

    fun getGroupedPunches(): Map<String, List<PunchRecord>> {
        return getFilteredPunches().groupBy { it.employeeId }
    }

    fun refresh() {
        loadAttendance()
    }

    fun logout() {
        authRepository.logout()
    }
}
