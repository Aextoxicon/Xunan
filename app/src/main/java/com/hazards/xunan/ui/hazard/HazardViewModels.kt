package com.hazards.xunan.ui.hazard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazards.xunan.data.model.HazardDetailDto
import com.hazards.xunan.data.model.HazardDto
import com.hazards.xunan.data.model.HazardListItemDto
import com.hazards.xunan.data.model.HazardRequest
import com.hazards.xunan.data.model.HazardStatusRequest
import com.hazards.xunan.data.model.RoomDto
import com.hazards.xunan.data.model.UserDto
import com.hazards.xunan.data.repository.XunanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

data class HazardListUiState(
    val loading: Boolean = true,
    val hazards: List<HazardListItemDto> = emptyList(),
    val error: String? = null,
)

class HazardListViewModel(private val repository: XunanRepository) : ViewModel() {
    private val _state = MutableStateFlow(HazardListUiState())
    val state: StateFlow<HazardListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val result = repository.getHazards()
            _state.update {
                it.copy(loading = false, hazards = result.getOrNull() ?: emptyList(), error = result.exceptionOrNull()?.message)
            }
        }
    }
}

data class HazardReportUiState(
    val loading: Boolean = true,
    val rooms: List<RoomDto> = emptyList(),
    val users: List<UserDto> = emptyList(),
    val submitting: Boolean = false,
    val error: String? = null,
    val result: HazardDto? = null,
)

class HazardReportViewModel(
    private val repository: XunanRepository,
    private val userId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(HazardReportUiState())
    val state: StateFlow<HazardReportUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val rooms = repository.getRooms()
            val users = repository.getUsers()
            _state.update {
                it.copy(
                    loading = false,
                    rooms = rooms.getOrNull() ?: emptyList(),
                    users = users.getOrNull() ?: emptyList(),
                    error = rooms.exceptionOrNull()?.message ?: users.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun submit(
        roomId: String,
        description: String,
        level: String,
        photoKeys: List<String>,
        assigneeId: String,
        dueDate: String,
    ) {
        if (userId.isBlank() || roomId.isBlank() || assigneeId.isBlank() || description.isBlank() || photoKeys.isEmpty()) {
            _state.update { it.copy(error = "请完整填写隐患信息并上传照片") }
            return
        }
        val dueAt = runCatching {
            LocalDate.parse(dueDate).atTime(18, 0).atOffset(ZoneOffset.ofHours(8)).toInstant().toString()
        }.getOrNull()
        if (dueAt == null) {
            _state.update { it.copy(error = "整改期限格式应为 YYYY-MM-DD") }
            return
        }
        val request = HazardRequest(
            clientUuid = UUID.randomUUID().toString(),
            roomId = roomId,
            description = description,
            level = level,
            photoKeys = photoKeys,
            assigneeId = assigneeId,
            createdBy = userId,
            dueAt = dueAt,
        )
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val result = repository.createHazard(request)
            _state.update {
                it.copy(submitting = false, result = result.getOrNull(), error = result.exceptionOrNull()?.message)
            }
        }
    }
}

data class HazardDetailUiState(
    val loading: Boolean = true,
    val hazard: HazardDetailDto? = null,
    val updating: Boolean = false,
    val error: String? = null,
)

class HazardDetailViewModel(
    private val repository: XunanRepository,
    private val userId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(HazardDetailUiState())
    val state: StateFlow<HazardDetailUiState> = _state.asStateFlow()
    private var loadedId: String? = null

    fun load(id: String) {
        if (loadedId == id && _state.value.hazard != null) return
        loadedId = id
        viewModelScope.launch {
            val result = repository.getHazard(id)
            _state.update { it.copy(loading = false, updating = false, hazard = result.getOrNull(), error = result.exceptionOrNull()?.message) }
        }
    }

    fun updateStatus(note: String) {
        val hazard = _state.value.hazard ?: return
        val next = nextStatus[hazard.status] ?: return
        if (userId.isBlank()) {
            _state.update { it.copy(error = "登录状态失效，请重新登录") }
            return
        }
        val request = HazardStatusRequest(UUID.randomUUID().toString(), next, userId, note.takeIf(String::isNotBlank))
        _state.update { it.copy(updating = true, error = null) }
        viewModelScope.launch {
            val result = repository.updateHazardStatus(hazard.id, request)
            if (result.isSuccess) {
                loadedId = null
                load(hazard.id)
            } else {
                _state.update { it.copy(updating = false, error = result.exceptionOrNull()?.message) }
            }
        }
    }

    private companion object {
        val nextStatus = mapOf("待整改" to "整改中", "整改中" to "待验收", "待验收" to "已闭环")
    }
}
