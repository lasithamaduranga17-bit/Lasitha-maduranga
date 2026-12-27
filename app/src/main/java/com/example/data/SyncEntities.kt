package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object SyncStatus {
    const val PENDING = "PENDING"
    const val SYNCED = "SYNCED"
}

@Entity(
    tableName = "sync_queue",
    indices = [Index(value = ["status"]), Index(value = ["createdAt"])],
)
data class SyncQueueItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityId: String,
    val action: String, // CREATE, UPDATE, DELETE
    val summary: String,
    val status: String = SyncStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val syncedAt: Long? = null,
)

/**
 * Abstraction for uploading queued offline records once a cloud backend (e.g., Firebase)
 * is connected. No mock uploads are performed when no backend is configured.
 */
interface CloudSyncTransport {
    val isCloudBackendConnected: Boolean
    suspend fun pushItems(items: List<SyncQueueItem>): Result<Int>
}

object UnconfiguredCloudTransport : CloudSyncTransport {
    override val isCloudBackendConnected: Boolean = false

    override suspend fun pushItems(items: List<SyncQueueItem>): Result<Int> {
        return Result.failure(
            IllegalStateException("Cloud backend (Firebase) is not connected yet.")
        )
    }
}
