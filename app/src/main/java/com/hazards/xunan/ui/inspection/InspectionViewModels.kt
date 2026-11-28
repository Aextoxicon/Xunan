package com.hazards.xunan.ui.inspection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazards.xunan.data.model.CheckItemDto
import com.hazards.xunan.data.model.InspectionDto
import com.hazards.xunan.data.model.InspectionItemRequest
import com.hazards.xunan.data.model.InspectionRequest
import com.hazards.xunan.data.model.RoomDto
import com.hazards.xunan.data.repository.XunanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID

data class RoomListUiState(
    val loading: Boolean = true,
    val rooms: List<RoomDto> = emptyList(),
    val error: String? = null,
)

class RoomListViewModel(private val repository: XunanRepository) : ViewModel() {
    private val _state = MutableStateFlow(RoomListUiState())
    val state: StateFlow<RoomListUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.getRooms()
            _state.update {
                it.copy(
                    loading = false,
                    rooms = result.getOrNull() ?: emptyList(),
                    error = result.exceptionOrNull()?.message,
                )
            }
        }
    }
}

data class ChecklistItemState(
    val item: CheckItemDto,
    val result: String = "normal",
    val remark: String = "",
    val photoKey: String? = null,
)

data class ChecklistUiState(
    val loading: Boolean = true,
    val items: List<ChecklistItemState> = emptyList(),
    val submitting: Boolean = false,
    val error: String? = null,
    val result: InspectionDto? = null,
)

class ChecklistViewModel(
    private val repository: XunanRepository,
    private val userId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(ChecklistUiState())
    val state: StateFlow<ChecklistUiState> = _state.asStateFlow()
    private var loadedRoomId: String? = null

    fun load(roomId: String) {
        if (loadedRoomId == roomId) return
        loadedRoomId = roomId
        viewModelScope.launch {
            val result = repository.getCheckItems(roomId)
            _state.update {
                it.copy(
                    loading = false,
                    items = result.getOrNull()?.map(::ChecklistItemState) ?: emptyList(),
                    error = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun setResult(index: Int, result: String) {
        _state.update { state ->
            state.copy(items = state.items.mapIndexed { itemIndex, item ->
                if (itemIndex == index) item.copy(result = result) else item
            })
        }
    }

    fun setRemark(index: Int, remark: String) {
        _state.update { state ->
            state.copy(items = state.items.mapIndexed { itemIndex, item ->
                if (itemIndex == index) item.copy(remark = remark) else item
            })
        }
    }

    fun setPhoto(index: Int, key: String) {
        _state.update { state ->
            state.copy(items = state.items.mapIndexed { itemIndex, item ->
                if (itemIndex == index) item.copy(photoKey = key) else item
            })
        }
    }

    fun submit(roomId: String) {
        if (userId.isBlank()) {
            _state.update { it.copy(error = "登录状态失效，请重新登录") }
            return
        }
        if (_state.value.items.any { it.result == "abnormal" && it.photoKey.isNullOrBlank() }) {
            _state.update { it.copy(error = "异常项必须先上传照片") }
            return
        }
        val request = InspectionRequest(
            clientUuid = UUID.randomUUID().toString(),
            roomId = roomId,
            inspectorId = userId,
            inspectedAt = Instant.now().toString(),
            items = _state.value.items.map {
                InspectionItemRequest(
                    itemCode = it.item.itemCode,
                    result = it.result,
                    photoKeys = it.photoKey?.let(::listOf) ?: emptyList(),
                    remark = it.remark.takeIf(String::isNotBlank),
                )
            },
        )
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val result = repository.createInspection(request)
            _state.update {
                it.copy(
                    submitting = false,
                    result = result.getOrNull(),
                    error = result.exceptionOrNull()?.message,
                )
            }
        }
    }
}
