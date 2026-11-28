package com.hazards.xunan.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazards.xunan.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun login(name: String, password: String) {
        _state.update { it.copy(loading = true, error = null, loggedIn = false) }
        viewModelScope.launch {
            val result = repository.login(name, password)
            _state.update {
                if (result.isSuccess) it.copy(loading = false, loggedIn = true)
                else it.copy(loading = false, error = result.exceptionOrNull()?.message ?: "登录失败")
            }
        }
    }
}
