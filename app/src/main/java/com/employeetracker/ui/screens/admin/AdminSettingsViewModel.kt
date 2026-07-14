package com.employeetracker.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.employeetracker.data.model.LocationState
import com.employeetracker.data.model.OfficeLocation
import com.employeetracker.data.model.Result
import com.employeetracker.data.repository.AuthRepository
import com.employeetracker.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminSettingsUiState(
    val officeLocation: OfficeLocation? = null,
    val currentLocation: LocationState = LocationState(),
    val latitude: String = "",
    val longitude: String = "",
    val radius: String = "100",
    val address: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val locationPermissionGranted: Boolean = false
)

@HiltViewModel
class AdminSettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminSettingsUiState())
    val uiState: StateFlow<AdminSettingsUiState> = _uiState.asStateFlow()

    init {
        loadOfficeLocation()
        observeLocation()
    }

    private fun loadOfficeLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            when (val result = locationRepository.getOfficeLocation()) {
                is Result.Success -> {
                    val location = result.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        officeLocation = location,
                        latitude = location.latitude.toString(),
                        longitude = location.longitude.toString(),
                        radius = location.radius.toInt().toString(),
                        address = location.address
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                else -> {}
            }
        }
    }

    private fun observeLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                locationPermissionGranted = locationRepository.hasLocationPermission()
            )
            
            if (_uiState.value.locationPermissionGranted) {
                locationRepository.getLocationUpdates().collect { location ->
                    _uiState.value = _uiState.value.copy(currentLocation = location)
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

    fun updateLatitude(lat: String) {
        _uiState.value = _uiState.value.copy(latitude = lat, error = null)
    }

    fun updateLongitude(lng: String) {
        _uiState.value = _uiState.value.copy(longitude = lng, error = null)
    }

    fun updateRadius(radius: String) {
        _uiState.value = _uiState.value.copy(radius = radius, error = null)
    }

    fun updateAddress(address: String) {
        _uiState.value = _uiState.value.copy(address = address, error = null)
    }

    fun useCurrentLocation() {
        viewModelScope.launch {
            when (val result = locationRepository.getCurrentLocation()) {
                is Result.Success -> {
                    val location = result.data
                    _uiState.value = _uiState.value.copy(
                        latitude = location.latitude.toString(),
                        longitude = location.longitude.toString()
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(error = result.message)
                }
                else -> {}
            }
        }
    }

    fun saveLocation() {
        val state = _uiState.value

        val lat = state.latitude.toDoubleOrNull()
        val lng = state.longitude.toDoubleOrNull()
        val rad = state.radius.toDoubleOrNull()

        when {
            lat == null || lat < -90 || lat > 90 -> {
                _uiState.value = state.copy(error = "Please enter a valid latitude (-90 to 90)")
                return
            }
            lng == null || lng < -180 || lng > 180 -> {
                _uiState.value = state.copy(error = "Please enter a valid longitude (-180 to 180)")
                return
            }
            rad == null || rad < 10 || rad > 1000 -> {
                _uiState.value = state.copy(error = "Please enter a valid radius (10-1000 meters)")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, error = null)

            val location = OfficeLocation(
                latitude = lat!!,
                longitude = lng!!,
                radius = rad!!,
                address = state.address,
                updatedAt = System.currentTimeMillis()
            )

            when (val result = locationRepository.updateOfficeLocation(location)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Office location updated successfully",
                        officeLocation = location
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = result.message
                    )
                }
                else -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }

    fun logout() {
        authRepository.logout()
    }
}
