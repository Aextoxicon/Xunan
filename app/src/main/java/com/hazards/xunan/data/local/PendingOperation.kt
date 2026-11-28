package com.hazards.xunan.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.hazards.xunan.data.model.HazardRequest
import com.hazards.xunan.data.model.HazardStatusRequest
import com.hazards.xunan.data.model.InspectionRequest
import com.hazards.xunan.data.remote.ApiException
import com.hazards.xunan.data.remote.XunanApi
import com.hazards.xunan.data.remote.apiCall
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Entity(tableName = "pending_operations")
data class PendingOperation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val payload: String,
    val targetId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface PendingOperationDao {
    @Query("SELECT * FROM pending_operations ORDER BY id")
    fun observeAll(): Flow<List<PendingOperation>>

    @Query("SELECT * FROM pending_operations ORDER BY id LIMIT 1")
    suspend fun first(): PendingOperation?

    @Insert
    suspend fun insert(operation: PendingOperation): Long

    @Query("DELETE FROM pending_operations WHERE id = :id")
    suspend fun delete(id: Long)
}

@Database(entities = [PendingOperation::class], version = 1, exportSchema = false)
abstract class XunanDatabase : RoomDatabase() {
    abstract fun pendingOperationDao(): PendingOperationDao
}

class SyncQueue(
    private val dao: PendingOperationDao,
    private val api: XunanApi,
    private val moshi: Moshi,
) {
    private val mutex = Mutex()

    val pending: Flow<List<PendingOperation>> = dao.observeAll()

    suspend fun enqueue(type: String, payload: String, targetId: String? = null) {
        dao.insert(PendingOperation(type = type, payload = payload, targetId = targetId))
    }

    suspend fun flush(): Result<Unit> = mutex.withLock {
        // 后续状态流转可能依赖前一条创建操作，必须保持入队顺序。
        var operation = dao.first()
        while (operation != null) {
            val current = operation
            val result = runCatching {
                when (current.type) {
                    TYPE_INSPECTION -> {
                        val body = moshi.adapter(InspectionRequest::class.java).fromJson(current.payload)!!
                        apiCall { api.createInspection(body) }.getOrThrow()
                    }
                    TYPE_HAZARD -> {
                        val body = moshi.adapter(HazardRequest::class.java).fromJson(current.payload)!!
                        apiCall { api.createHazard(body) }.getOrThrow()
                    }
                    TYPE_STATUS -> {
                        val body = moshi.adapter(HazardStatusRequest::class.java).fromJson(current.payload)!!
                        apiCall { api.updateHazardStatus(current.targetId!!, body) }.getOrThrow()
                    }
                    else -> throw ApiException("unknown_operation", "未知待同步操作")
                }
            }
            if (result.isFailure) return@withLock Result.failure(result.exceptionOrNull()!!)
            dao.delete(current.id)
            operation = dao.first()
        }
        Result.success(Unit)
    }

    companion object {
        const val TYPE_INSPECTION = "inspection"
        const val TYPE_HAZARD = "hazard"
        const val TYPE_STATUS = "hazard_status"
    }
}
