package com.employeetracker.ui.screens.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.employeetracker.data.model.*
import com.employeetracker.data.repository.AttendanceRepository
import com.employeetracker.data.repository.AuthRepository
import com.employeetracker.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StaffHomeUiState(
    val user: User? = null,
    val locationState: LocationState = LocationState(),
    val todayPunches: List<PunchRecord> = emptyList(),
    val isLoading: Boolean = false,
    val isPunching: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val hasPunchedIn: Boolean = false,
    val hasPunchedOut: Boolean = false,
    val locationPermissionGranted: Boolean = false
)

@HiltViewModel
class StaffHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val attendanceRepository: AttendanceRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffHomeUiState())
    val uiState: StateFlow<StaffHomeUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
        observeLocation()
        loadTodayPunches()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            val userId = authRepository.getCurrentUserId()
            if (userId != null) {
                val user = authRepository.getUserById(userId)
                _uiState.value = _uiState.value.copy(user = user)
            }
        }
    }

    private fun observeLocation() {
        viewModelScope.launch {
            locationRepository.getOfficeLocation()
            locationRepository.getLocationUpdates().collect { location ->
                _uiState.value = _uiState.value.copy(
                    locationState = location,
                    locationPermissionGranted = locationRepository.hasLocationPermission()
                )
            }
        }
    }

    private fun loadTodayPunches() {
        val userId = authRepository.getCurrentUserId() ?: return
        
        viewModelScope.launch {
            attendanceRepository.getTodayPunches(userId).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }
                    is Result.Success -> {
                        val punches = result.data
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            todayPunches = punches,
                            hasPunchedIn = punches.any { it.punchType == PunchType.PUNCH_IN },
                            hasPunchedOut = punches.any { it.punchType == PunchType.PUNCH_OUT }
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

    fun updateLocationPermission(granted: Boolean) {
        _uiState.value = _uiState.value.copy(locationPermissionGranted = granted)
        if (granted) {
            observeLocation()
        }
    }

    fun punchIn() {
        val user = _uiState.value.user ?: return
        val location = _uiState.value.locationState

        if (!location.isLocationAvailable) {
            _uiState.value = _uiState.value.copy(error = "Location not available")
            return
        }

        if (!location.isWithinRange) {
            _uiState.value = _uiState.value.copy(error = "You must be within office range to punch in")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isPunching = true, error = null)

            val result = attendanceRepository.punchIn(
                userId = user.uid,
                userName = user.name,
                employeeId = user.employeeId,
                latitude = location.latitude,
                longitude = location.longitude,
                distanceFromOffice = location.distanceFromOffice
            )

            when (result) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isPunching = false,
                        successMessage = "Punched in successfully!",
                        hasPunchedIn = true
                    )
                    loadTodayPunches()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isPunching = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun punchOut() {
        val user = _uiState.value.user ?: return
        val location = _uiState.value.locationState

        if (!location.isLocationAvailable) {
            _uiState.value = _uiState.value.copy(error = "Location not available")
            return
        }

        if (!location.isWithinRange) {
            _uiState.value = _uiState.value.copy(error = "You must be within office range to punch out")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isPunching = true, error = null)

            val result = attendanceRepository.punchOut(
                userId = user.uid,
                userName = user.name,
                employeeId = user.employeeId,
                latitude = location.latitude,
                longitude = location.longitude,
                distanceFromOffice = location.distanceFromOffice
            )

            when (result) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isPunching = false,
                        successMessage = "Punched out successfully!",
                        hasPunchedOut = true
                    )
                    loadTodayPunches()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isPunching = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }

    fun logout() {
        authRepository.logout()
    }

    fun refreshLocation() {
        viewModelScope.launch {
            val result = locationRepository.getCurrentLocation()
            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(locationState = result.data)
            }
        }
    }
}
