package com.hazards.xunan.data.remote

import com.hazards.xunan.BuildConfig
import com.hazards.xunan.data.auth.SessionStore
import com.hazards.xunan.data.model.ApiErrorEnvelope
import com.hazards.xunan.data.model.ApiResponse
import com.hazards.xunan.data.model.ValidationIssue
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object NetworkModule {
    val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    fun create(sessionStore: SessionStore): ApiContainer {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionStore))
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        return ApiContainer(
            retrofit.create(XunanApi::class.java),
            retrofit.create(AuthApi::class.java),
        )
    }
}

data class ApiContainer(val xunan: XunanApi, val auth: AuthApi)

class ApiException(
    val code: String,
    message: String,
    val issues: List<ValidationIssue>? = null,
) : Exception(message)

suspend fun <T> apiCall(call: suspend () -> ApiResponse<T>): Result<T> = try {
    val response = call()
    if (response.ok && response.data != null) {
        Result.success(response.data)
    } else {
        Result.failure(
            ApiException(
                response.error?.code ?: "unknown_error",
                response.error?.message ?: "请求失败",
                response.error?.issues,
            ),
        )
    }
} catch (error: HttpException) {
    val body = runCatching { error.response()?.errorBody()?.string() }.getOrNull()
    val apiError = runCatching {
        NetworkModule.moshi.adapter(ApiErrorEnvelope::class.java).fromJson(body.orEmpty())?.error
    }.getOrNull()
    Result.failure(
        ApiException(
            apiError?.code ?: "http_${error.code()}",
            apiError?.message ?: error.message().orEmpty(),
            apiError?.issues,
        ),
    )
} catch (error: CancellationException) {
    throw error
} catch (error: Exception) {
    Result.failure(error)
}
