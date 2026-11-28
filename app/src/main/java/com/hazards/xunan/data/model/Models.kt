package com.hazards.xunan.data.model

import com.squareup.moshi.Json

data class ApiResponse<T>(
    val ok: Boolean,
    val data: T? = null,
    val error: ApiError? = null,
)

data class ApiError(
    val code: String,
    val message: String,
    val issues: List<ValidationIssue>? = null,
)

data class ApiErrorEnvelope(val error: ApiError? = null)

data class ValidationIssue(
    val path: List<Any>? = null,
    val message: String? = null,
)

data class LoginRequest(val name: String, val password: String)

data class UserDto(val id: String, val name: String, val role: String)

data class LoginDto(
    val token: String,
    @param:Json(name = "token_type") val tokenType: String,
    @param:Json(name = "expires_at") val expiresAt: String,
    val user: UserDto,
)

data class RoomDto(
    val id: String,
    val code: String,
    val name: String,
    val location: String?,
    val active: Boolean,
)

data class CheckItemDto(
    @param:Json(name = "item_code") val itemCode: String,
    val category: String,
    @param:Json(name = "item_name") val itemName: String,
    @param:Json(name = "photo_required_when_abnormal") val photoRequiredWhenAbnormal: Boolean,
)

data class CheckItemsData(
    @param:Json(name = "room_id") val roomId: String,
    val items: List<CheckItemDto>,
)

data class LocationDto(val latitude: Double, val longitude: Double)

data class InspectionItemRequest(
    @param:Json(name = "item_code") val itemCode: String,
    val result: String,
    @param:Json(name = "photo_keys") val photoKeys: List<String> = emptyList(),
    val remark: String? = null,
)

data class InspectionRequest(
    @param:Json(name = "client_uuid") val clientUuid: String,
    @param:Json(name = "room_id") val roomId: String,
    @param:Json(name = "inspector_id") val inspectorId: String,
    @param:Json(name = "inspected_at") val inspectedAt: String,
    val location: LocationDto? = null,
    val items: List<InspectionItemRequest>,
)

data class InspectionDto(
    val id: String,
    @param:Json(name = "record_no") val recordNo: String,
    val score: Double?,
    @param:Json(name = "created_at") val createdAt: String,
    val duplicated: Boolean? = null,
)

data class HazardRequest(
    @param:Json(name = "client_uuid") val clientUuid: String,
    @param:Json(name = "room_id") val roomId: String,
    @param:Json(name = "inspection_id") val inspectionId: String? = null,
    @param:Json(name = "inspection_item_id") val inspectionItemId: String? = null,
    val description: String,
    val level: String,
    @param:Json(name = "photo_keys") val photoKeys: List<String>,
    @param:Json(name = "assignee_id") val assigneeId: String,
    @param:Json(name = "created_by") val createdBy: String,
    @param:Json(name = "due_at") val dueAt: String,
)

data class HazardDto(
    val id: String,
    @param:Json(name = "hazard_no") val hazardNo: String,
    val status: String,
    @param:Json(name = "created_at") val createdAt: String,
    val duplicated: Boolean? = null,
)

data class HazardListItemDto(
    val id: String,
    @param:Json(name = "hazard_no") val hazardNo: String,
    @param:Json(name = "room_id") val roomId: String,
    @param:Json(name = "room_name") val roomName: String?,
    val description: String,
    val level: String,
    @param:Json(name = "photo_keys") val photoKeys: List<String>,
    @param:Json(name = "assignee_id") val assigneeId: String,
    @param:Json(name = "created_by") val createdBy: String,
    @param:Json(name = "due_at") val dueAt: String,
    val status: String,
    @param:Json(name = "closed_at") val closedAt: String?,
    @param:Json(name = "created_at") val createdAt: String,
    @param:Json(name = "updated_at") val updatedAt: String,
    @param:Json(name = "remind_count") val remindCount: Int,
    @param:Json(name = "last_reminded_at") val lastRemindedAt: String?,
    val overdue: Boolean,
    @param:Json(name = "escalated_level") val escalatedLevel: String,
)

data class HazardDetailDto(
    val id: String,
    @param:Json(name = "hazard_no") val hazardNo: String,
    @param:Json(name = "room_id") val roomId: String,
    @param:Json(name = "room_name") val roomName: String?,
    @param:Json(name = "inspection_id") val inspectionId: String?,
    @param:Json(name = "inspection_item_id") val inspectionItemId: String?,
    val description: String,
    val level: String,
    @param:Json(name = "photo_keys") val photoKeys: List<String>,
    @param:Json(name = "assignee_id") val assigneeId: String,
    @param:Json(name = "created_by") val createdBy: String,
    @param:Json(name = "due_at") val dueAt: String,
    val status: String,
    @param:Json(name = "closed_at") val closedAt: String?,
    @param:Json(name = "created_at") val createdAt: String,
    @param:Json(name = "updated_at") val updatedAt: String,
    @param:Json(name = "status_history") val statusHistory: List<StatusHistoryDto>,
    @param:Json(name = "remind_count") val remindCount: Int,
    @param:Json(name = "last_reminded_at") val lastRemindedAt: String?,
    val overdue: Boolean,
    @param:Json(name = "escalated_level") val escalatedLevel: String,
)

data class StatusHistoryDto(
    val status: String,
    val at: String,
    @param:Json(name = "operator_id") val operatorId: String? = null,
    val note: String? = null,
    val action: String? = null,
)

data class HazardListData(
    val hazards: List<HazardListItemDto>,
    val total: Int,
    val limit: Int,
    val offset: Int,
)

data class UsersData(val users: List<UserDto>)

data class HazardStatusRequest(
    @param:Json(name = "client_uuid") val clientUuid: String,
    val status: String,
    @param:Json(name = "operator_id") val operatorId: String,
    val note: String? = null,
)

data class HazardStatusDto(
    val id: String,
    @param:Json(name = "hazard_no") val hazardNo: String,
    val status: String,
    @param:Json(name = "due_at") val dueAt: String,
    @param:Json(name = "closed_at") val closedAt: String?,
    @param:Json(name = "updated_at") val updatedAt: String,
    val duplicated: Boolean? = null,
)

data class OverviewDto(
    @param:Json(name = "pending_count") val pendingCount: Int,
    @param:Json(name = "overdue_count") val overdueCount: Int,
    @param:Json(name = "closed_count") val closedCount: Int,
    @param:Json(name = "total_count") val totalCount: Int,
    @param:Json(name = "closure_rate") val closureRate: Double,
    @param:Json(name = "room_ranking") val roomRanking: List<RoomRankingDto>,
    val trend: List<TrendDto>,
)

data class RoomRankingDto(
    @param:Json(name = "room_id") val roomId: String,
    val name: String,
    @param:Json(name = "hazard_count") val hazardCount: Int,
)

data class TrendDto(val day: String, val created: Int, val closed: Int)

data class PresignRequest(
    @param:Json(name = "file_name") val fileName: String,
    @param:Json(name = "content_type") val contentType: String,
    @param:Json(name = "file_size") val fileSize: Long,
)

data class PresignDto(
    @param:Json(name = "object_key") val objectKey: String,
    @param:Json(name = "upload_url") val uploadUrl: String,
    val method: String,
    val headers: Map<String, String>,
    @param:Json(name = "expires_at") val expiresAt: String,
)
