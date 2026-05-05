package com.rokas.basketballtracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val note: String? = null
)

@Entity(
    tableName = "shot_types",
    indices = [Index(value = ["name"], unique = true)]
)
data class ShotTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isDefault: Boolean = false
)

@Entity(
    tableName = "shot_attempts",
    foreignKeys = [
        ForeignKey(
            entity = BatchEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["batchEntryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ShotTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["shotTypeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("batchEntryId"), Index("sessionId"), Index("shotTypeId")]
)
data class ShotAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchEntryId: Long,
    val sessionId: Long,
    val shotTypeId: Long,
    val made: Boolean,
    val isExact: Boolean = false,
    val x: Float,
    val y: Float,
    val distanceFeet: Int,
    val createdAt: Long
)

@Entity(
    tableName = "batch_entries",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ShotTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["shotTypeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("shotTypeId")]
)
data class BatchEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val shotTypeId: Long,
    val zoneName: String,
    val attempts: Int,
    val makes: Int,
    val isExact: Boolean = false,
    val x: Float,
    val y: Float,
    val createdAt: Long
)

data class ShotTypeStat(
    val shotTypeName: String,
    val attempts: Int,
    val makes: Int
)

data class SessionSummary(
    val id: Long,
    val name: String,
    val startedAt: Long,
    val endedAt: Long?,
    val note: String?,
    val attempts: Int,
    val makes: Int
)

data class ShotAttemptWithType(
    val id: Long,
    val batchEntryId: Long,
    val sessionId: Long,
    val shotTypeId: Long,
    val made: Boolean,
    val isExact: Boolean,
    val x: Float,
    val y: Float,
    val distanceFeet: Int,
    val createdAt: Long,
    val shotTypeName: String
)

data class BatchEntryWithType(
    val id: Long,
    val sessionId: Long,
    val shotTypeId: Long,
    val zoneName: String,
    val attempts: Int,
    val makes: Int,
    val isExact: Boolean,
    val x: Float,
    val y: Float,
    val createdAt: Long,
    val shotTypeName: String
)

data class ZoneStat(
    val zoneName: String,
    val attempts: Int,
    val makes: Int
)
