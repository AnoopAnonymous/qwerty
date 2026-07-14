package com.employeetracker.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.employeetracker.data.model.*
import com.employeetracker.data.repository.AttendanceRepository
import com.employeetracker.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminDashboardUiState(
    val stats: Map<String, Int> = emptyMap(),
    val recentPunches: List<PunchRecord> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Load stats
            val statsResult = attendanceRepository.getAttendanceStats()
            when (statsResult) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(stats = statsResult.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(error = statsResult.message)
                }
                else -> {}
            }

            // Load recent punches
            attendanceRepository.getAllTodayPunches().collect { result ->
                when (result) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            recentPunches = result.data.take(10)
                        )
                    }
                    is Result.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    is Result.Loading -> {}
                }
            }
        }
    }

    fun refresh() {
        loadDashboardData()
    }

    fun logout() {
        authRepository.logout()
    }
}
