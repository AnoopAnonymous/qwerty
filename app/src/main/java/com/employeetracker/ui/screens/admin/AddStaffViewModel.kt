package com.employeetracker.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.employeetracker.data.model.Result
import com.employeetracker.data.model.UserRole
import com.employeetracker.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddStaffUiState(
    val name: String = "",
    val email: String = "",
    val employeeId: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class AddStaffViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddStaffUiState())
    val uiState: StateFlow<AddStaffUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name, error = null)
    }

    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email, error = null)
    }

    fun updateEmployeeId(employeeId: String) {
        _uiState.value = _uiState.value.copy(employeeId = employeeId, error = null)
    }

    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun updateConfirmPassword(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = confirmPassword, error = null)
    }

    fun addStaff(onSuccess: () -> Unit) {
        val state = _uiState.value

        // Validation
        when {
            state.name.isBlank() -> {
                _uiState.value = state.copy(error = "Please enter employee name")
                return
            }
            state.email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches() -> {
                _uiState.value = state.copy(error = "Please enter a valid email")
                return
            }
            state.employeeId.isBlank() -> {
                _uiState.value = state.copy(error = "Please enter employee ID")
                return
            }
            state.password.length < 6 -> {
                _uiState.value = state.copy(error = "Password must be at least 6 characters")
                return
            }
            state.password != state.confirmPassword -> {
                _uiState.value = state.copy(error = "Passwords do not match")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)

            when (val result = authRepository.createUser(
                email = state.email,
                password = state.password,
                name = state.name,
                employeeId = state.employeeId,
                role = UserRole.STAFF
            )) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = true
                    )
                    onSuccess()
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

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
