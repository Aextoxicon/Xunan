package com.hazards.xunan.data.remote

import com.hazards.xunan.data.model.ApiResponse
import com.hazards.xunan.data.model.LoginDto
import com.hazards.xunan.data.model.LoginRequest
import com.hazards.xunan.data.model.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginDto>

    @GET("auth/me")
    suspend fun me(): ApiResponse<UserDto>
}
