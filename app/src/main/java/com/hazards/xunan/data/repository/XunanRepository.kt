package com.hazards.xunan.data.repository

import com.hazards.xunan.data.local.SyncQueue
import com.hazards.xunan.data.model.ApiResponse
import com.hazards.xunan.data.model.CheckItemDto
import com.hazards.xunan.data.model.HazardDetailDto
import com.hazards.xunan.data.model.HazardDto
import com.hazards.xunan.data.model.HazardListData
import com.hazards.xunan.data.model.HazardListItemDto
import com.hazards.xunan.data.model.HazardRequest
import com.hazards.xunan.data.model.HazardStatusDto
import com.hazards.xunan.data.model.HazardStatusRequest
import com.hazards.xunan.data.model.InspectionDto
import com.hazards.xunan.data.model.InspectionRequest
import com.hazards.xunan.data.model.OverviewDto
import com.hazards.xunan.data.model.PresignDto
import com.hazards.xunan.data.model.PresignRequest
import com.hazards.xunan.data.model.RoomDto
import com.hazards.xunan.data.model.RoomRankingDto
import com.hazards.xunan.data.model.StatusHistoryDto
import com.hazards.xunan.data.model.TrendDto
import com.hazards.xunan.data.model.UserDto
import com.hazards.xunan.data.remote.ApiException
import com.hazards.xunan.data.remote.XunanApi
import com.hazards.xunan.data.remote.apiCall
import com.squareup.moshi.Moshi
import java.io.IOException
import java.time.Instant

interface XunanRepository {
    suspend fun getRooms(): Result<List<RoomDto>>
    suspend fun getCheckItems(roomId: String): Result<List<CheckItemDto>>
    suspend fun getOverview(): Result<OverviewDto>
    suspend fun createInspection(body: InspectionRequest): Result<InspectionDto>
    suspend fun createHazard(body: HazardRequest): Result<HazardDto>
    suspend fun getHazards(): Result<List<HazardListItemDto>>
    suspend fun getHazard(id: String): Result<HazardDetailDto>
    suspend fun getUsers(): Result<List<UserDto>>
    suspend fun updateHazardStatus(id: String, body: HazardStatusRequest): Result<HazardStatusDto>
    suspend fun presign(body: PresignRequest): Result<PresignDto>
}

class QueuedException : IOException("已保存到待同步队列")

class RemoteXunanRepository(
    private val api: XunanApi,
    private val moshi: Moshi,
    private val syncQueue: SyncQueue,
) : XunanRepository {
    override suspend fun getRooms(): Result<List<RoomDto>> =
        apiCall { api.getRooms() }.map { it.rooms }

    override suspend fun getCheckItems(roomId: String): Result<List<CheckItemDto>> =
        apiCall { api.getCheckItems(roomId) }.map { it.items }

    override suspend fun getOverview(): Result<OverviewDto> = apiCall { api.getOverview() }

    override suspend fun createInspection(body: InspectionRequest): Result<InspectionDto> = write(
        call = { api.createInspection(body) },
        type = SyncQueue.TYPE_INSPECTION,
        payload = moshi.adapter(InspectionRequest::class.java).toJson(body),
    )

    override suspend fun createHazard(body: HazardRequest): Result<HazardDto> = write(
        call = { api.createHazard(body) },
        type = SyncQueue.TYPE_HAZARD,
        payload = moshi.adapter(HazardRequest::class.java).toJson(body),
    )

    override suspend fun getHazards(): Result<List<HazardListItemDto>> =
        apiCall { api.getHazards() }.map { it.hazards }

    override suspend fun getHazard(id: String): Result<HazardDetailDto> = apiCall { api.getHazard(id) }

    override suspend fun getUsers(): Result<List<UserDto>> =
        apiCall { api.getUsers() }.map { it.users }

    override suspend fun updateHazardStatus(id: String, body: HazardStatusRequest): Result<HazardStatusDto> = write(
        call = { api.updateHazardStatus(id, body) },
        type = SyncQueue.TYPE_STATUS,
        payload = moshi.adapter(HazardStatusRequest::class.java).toJson(body),
        targetId = id,
    )

    override suspend fun presign(body: PresignRequest): Result<PresignDto> = apiCall { api.presign(body) }

    private suspend fun <T> write(
        call: suspend () -> ApiResponse<T>,
        type: String,
        payload: String,
        targetId: String? = null,
    ): Result<T> = apiCall(call).recoverCatching { error ->
        if (error !is IOException) throw error
        syncQueue.enqueue(type, payload, targetId)
        throw QueuedException()
    }
}

class DemoXunanRepository : XunanRepository {
    private val rooms = listOf(
        RoomDto("1", "A101", "电子实训室", "教学楼 A 座 1 楼", true),
        RoomDto("2", "B203", "智能制造实训室", "教学楼 B 座 2 楼", true),
    )
    private val checkItems = listOf(
        CheckItemDto("elec.socket", "用电", "插座与线路无破损", true),
        CheckItemDto("fire.extinguisher", "消防", "灭火器压力正常", true),
    )

    override suspend fun getRooms(): Result<List<RoomDto>> = Result.success(rooms)

    override suspend fun getCheckItems(roomId: String): Result<List<CheckItemDto>> =
        if (rooms.any { it.id == roomId }) Result.success(checkItems)
        else Result.failure(ApiException("not_found", "实训室不存在"))

    override suspend fun getOverview(): Result<OverviewDto> = Result.success(
        OverviewDto(
            pendingCount = 12,
            overdueCount = 3,
            closedCount = 40,
            totalCount = 55,
            closureRate = 0.7273,
            roomRanking = listOf(RoomRankingDto("1", "电子实训室", 8), RoomRankingDto("2", "智能制造实训室", 5)),
            trend = listOf(
                TrendDto("2026-11-24", 4, 2),
                TrendDto("2026-11-25", 6, 3),
                TrendDto("2026-11-26", 5, 4),
            ),
        ),
    )

    override suspend fun createInspection(body: InspectionRequest): Result<InspectionDto> = Result.success(
        InspectionDto(
            id = Instant.now().toEpochMilli().toString(),
            recordNo = "XJ-DEMO-${Instant.now().toEpochMilli()}",
            score = 100.0,
            createdAt = Instant.now().toString(),
        ),
    )

    override suspend fun createHazard(body: HazardRequest): Result<HazardDto> = Result.success(
        HazardDto(
            id = Instant.now().toEpochMilli().toString(),
            hazardNo = "HZ-DEMO-${Instant.now().toEpochMilli()}",
            status = "待整改",
            createdAt = Instant.now().toString(),
        ),
    )

    override suspend fun getHazards(): Result<List<HazardListItemDto>> = Result.success(
        listOf(
            HazardListItemDto(
                id = "1",
                hazardNo = "HZ-DEMO-1",
                roomId = "1",
                roomName = "电子实训室",
                description = "灭火器压力不足",
                level = "较大",
                photoKeys = emptyList(),
                assigneeId = "1",
                createdBy = "1",
                dueAt = Instant.now().plusSeconds(86400).toString(),
                status = "待整改",
                closedAt = null,
                createdAt = Instant.now().toString(),
                updatedAt = Instant.now().toString(),
                remindCount = 0,
                lastRemindedAt = null,
                overdue = false,
                escalatedLevel = "较大",
            ),
        ),
    )

    override suspend fun getHazard(id: String): Result<HazardDetailDto> {
        val item = getHazards().getOrThrow().first()
        return Result.success(
            HazardDetailDto(
                id = item.id,
                hazardNo = item.hazardNo,
                roomId = item.roomId,
                roomName = item.roomName,
                inspectionId = null,
                inspectionItemId = null,
                description = item.description,
                level = item.level,
                photoKeys = item.photoKeys,
                assigneeId = item.assigneeId,
                createdBy = item.createdBy,
                dueAt = item.dueAt,
                status = item.status,
                closedAt = item.closedAt,
                createdAt = item.createdAt,
                updatedAt = item.updatedAt,
                statusHistory = listOf(StatusHistoryDto(item.status, item.createdAt)),
                remindCount = item.remindCount,
                lastRemindedAt = item.lastRemindedAt,
                overdue = item.overdue,
                escalatedLevel = item.escalatedLevel,
            ),
        )
    }

    override suspend fun getUsers(): Result<List<UserDto>> = Result.success(
        listOf(UserDto("1", "张三", "inspector"), UserDto("2", "李四", "admin")),
    )

    override suspend fun updateHazardStatus(id: String, body: HazardStatusRequest): Result<HazardStatusDto> =
        Result.success(
            HazardStatusDto(
                id = id,
                hazardNo = "HZ-DEMO-$id",
                status = body.status,
                dueAt = Instant.now().plusSeconds(7 * 24 * 3600).toString(),
                closedAt = if (body.status == "已闭环") Instant.now().toString() else null,
                updatedAt = Instant.now().toString(),
            ),
        )

    override suspend fun presign(body: PresignRequest): Result<PresignDto> =
        Result.failure(ApiException("demo_mode", "演示模式不提供文件上传"))
}

class FallbackXunanRepository(
    private val remote: XunanRepository,
    private val demo: XunanRepository,
) : XunanRepository {
    override suspend fun getRooms(): Result<List<RoomDto>> = remote.getRooms().recoverCatching { demo.getRooms().getOrThrow() }
    override suspend fun getCheckItems(roomId: String): Result<List<CheckItemDto>> =
        remote.getCheckItems(roomId).recoverCatching { demo.getCheckItems(roomId).getOrThrow() }
    override suspend fun getOverview(): Result<OverviewDto> = remote.getOverview().recoverCatching { demo.getOverview().getOrThrow() }
    override suspend fun getHazards(): Result<List<HazardListItemDto>> =
        remote.getHazards().recoverCatching { demo.getHazards().getOrThrow() }
    override suspend fun getHazard(id: String): Result<HazardDetailDto> =
        remote.getHazard(id).recoverCatching { demo.getHazard(id).getOrThrow() }
    override suspend fun getUsers(): Result<List<UserDto>> = remote.getUsers()
    override suspend fun createInspection(body: InspectionRequest): Result<InspectionDto> = remote.createInspection(body)
    override suspend fun createHazard(body: HazardRequest): Result<HazardDto> = remote.createHazard(body)
    override suspend fun updateHazardStatus(id: String, body: HazardStatusRequest): Result<HazardStatusDto> =
        remote.updateHazardStatus(id, body)
    override suspend fun presign(body: PresignRequest): Result<PresignDto> = remote.presign(body)
}
