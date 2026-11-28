package com.hazards.xunan.data.auth

import com.hazards.xunan.data.model.LoginDto
import com.hazards.xunan.data.model.LoginRequest
import com.hazards.xunan.data.model.UserDto
import com.hazards.xunan.data.remote.AuthApi
import com.hazards.xunan.data.remote.apiCall
import kotlinx.coroutines.flow.StateFlow

class AuthRepository(
    private val api: AuthApi,
    private val store: SessionStore,
) {
    val session: StateFlow<LoginDto?> = store.session

    suspend fun login(name: String, password: String) =
        apiCall { api.login(LoginRequest(name, password)) }.onSuccess(store::save)

    suspend fun me(): Result<UserDto> = apiCall { api.me() }

    fun logout() = store.clear()
}
