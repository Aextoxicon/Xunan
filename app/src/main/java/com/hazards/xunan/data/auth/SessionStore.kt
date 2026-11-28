package com.hazards.xunan.data.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.hazards.xunan.data.model.LoginDto
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.OffsetDateTime

class SessionStore(context: Context, moshi: Moshi) {
    private val preferences = EncryptedSharedPreferences.create(
        context,
        "xunan_session",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )
    private val adapter = moshi.adapter(LoginDto::class.java)
    private val _session = MutableStateFlow(read())
    val session: StateFlow<LoginDto?> = _session.asStateFlow()

    fun save(value: LoginDto) {
        preferences.edit().putString(KEY, adapter.toJson(value)).apply()
        _session.value = value
    }

    fun clear() {
        preferences.edit().remove(KEY).apply()
        _session.value = null
    }

    private fun read(): LoginDto? {
        val json = preferences.getString(KEY, null) ?: return null
        val value = runCatching { adapter.fromJson(json) }.getOrNull() ?: return null
        val expired = runCatching {
            OffsetDateTime.parse(value.expiresAt).isBefore(OffsetDateTime.now())
        }.getOrDefault(true)
        if (expired) {
            preferences.edit().remove(KEY).apply()
            return null
        }
        return value
    }

    private companion object {
        const val KEY = "login"
    }
}
