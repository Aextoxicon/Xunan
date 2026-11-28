package com.hazards.xunan.data.remote

import com.hazards.xunan.data.auth.SessionStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val store: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isLogin = request.url.encodedPath.endsWith("/auth/login")
        val token = store.session.value?.token
        val authenticated = if (!isLogin && !token.isNullOrBlank()) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        val response = chain.proceed(authenticated)
        if (response.code == 401 && !isLogin) {
            store.clear()
        }
        return response
    }
}
