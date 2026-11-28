package com.hazards.xunan.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazards.xunan.data.local.SyncQueue
import com.hazards.xunan.data.model.OverviewDto
import com.hazards.xunan.data.model.RoomDto
import com.hazards.xunan.data.repository.XunanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val overview: OverviewDto? = null,
    val rooms: List<RoomDto> = emptyList(),
    val pendingCount: Int = 0,
    val error: String? = null,
)

class HomeViewModel(
    private val repository: XunanRepository,
    syncQueue: SyncQueue,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            syncQueue.pending.collect { operations -> _state.update { it.copy(pendingCount = operations.size) } }
        }
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val overview = repository.getOverview()
            val rooms = repository.getRooms()
            _state.update {
                it.copy(
                    loading = false,
                    overview = overview.getOrNull(),
                    rooms = rooms.getOrNull() ?: emptyList(),
                    error = overview.exceptionOrNull()?.message ?: rooms.exceptionOrNull()?.message,
                )
            }
        }
    }
}
