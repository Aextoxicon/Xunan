package com.hazards.xunan.data.remote

import com.hazards.xunan.data.model.ApiResponse
import com.hazards.xunan.data.model.CheckItemsData
import com.hazards.xunan.data.model.HazardDetailDto
import com.hazards.xunan.data.model.HazardDto
import com.hazards.xunan.data.model.HazardListData
import com.hazards.xunan.data.model.HazardRequest
import com.hazards.xunan.data.model.HazardStatusDto
import com.hazards.xunan.data.model.HazardStatusRequest
import com.hazards.xunan.data.model.InspectionDto
import com.hazards.xunan.data.model.InspectionRequest
import com.hazards.xunan.data.model.OverviewDto
import com.hazards.xunan.data.model.PresignDto
import com.hazards.xunan.data.model.PresignRequest
import com.hazards.xunan.data.model.RoomDto
import com.hazards.xunan.data.model.UsersData
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface XunanApi {
    @POST("inspections")
    suspend fun createInspection(@Body body: InspectionRequest): ApiResponse<InspectionDto>

    @POST("hazards")
    suspend fun createHazard(@Body body: HazardRequest): ApiResponse<HazardDto>

    @GET("hazards")
    suspend fun getHazards(): ApiResponse<HazardListData>

    @GET("hazards/{id}")
    suspend fun getHazard(@Path("id") id: String): ApiResponse<HazardDetailDto>

    @GET("users")
    suspend fun getUsers(): ApiResponse<UsersData>

    @PATCH("hazards/{id}/status")
    suspend fun updateHazardStatus(
        @Path("id") id: String,
        @Body body: HazardStatusRequest,
    ): ApiResponse<HazardStatusDto>

    @GET("stats/overview")
    suspend fun getOverview(): ApiResponse<OverviewDto>

    @GET("rooms")
    suspend fun getRooms(): ApiResponse<RoomsData>

    @GET("check-items")
    suspend fun getCheckItems(@Query("room_id") roomId: String): ApiResponse<CheckItemsData>

    @POST("uploads/presign")
    suspend fun presign(@Body body: PresignRequest): ApiResponse<PresignDto>
}

data class RoomsData(
    val rooms: List<RoomDto>,
)
