package com.rokas.basketballtracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BasketballDao {
    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Query("UPDATE sessions SET endedAt = :endedAt, note = :note WHERE id = :sessionId")
    suspend fun endSession(sessionId: Long, endedAt: Long, note: String?)

    @Query("UPDATE sessions SET name = :name WHERE id = :sessionId")
    suspend fun updateSessionName(sessionId: Long, name: String)

    @Query("UPDATE sessions SET note = :note WHERE id = :sessionId")
    suspend fun updateSessionNote(sessionId: Long, note: String?)

    @Query("UPDATE sessions SET startedAt = :startedAt, endedAt = :endedAt, note = :note WHERE id = :sessionId")
    suspend fun updateSessionMetadata(sessionId: Long, startedAt: Long, endedAt: Long?, note: String?)

    @Query("DELETE FROM sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("SELECT * FROM sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions WHERE endedAt IS NULL ORDER BY startedAt DESC")
    suspend fun getActiveSessions(): List<SessionEntity>

    @Query("UPDATE sessions SET endedAt = :endedAt WHERE id IN (:sessionIds)")
    suspend fun endSessions(sessionIds: List<Long>, endedAt: Long)

    @Query("SELECT * FROM sessions WHERE id = :sessionId LIMIT 1")
    fun observeSession(sessionId: Long): Flow<SessionEntity?>

    @Query(
        """
        SELECT s.id, s.name, s.startedAt, s.endedAt, s.note,
        COUNT(a.id) AS attempts,
        COALESCE(SUM(CASE WHEN a.made THEN 1 ELSE 0 END), 0) AS makes
        FROM sessions s
        LEFT JOIN shot_attempts a ON a.sessionId = s.id
        GROUP BY s.id
        ORDER BY s.startedAt DESC
        """
    )
    fun observeSessionSummaries(): Flow<List<SessionSummary>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertShotTypes(types: List<ShotTypeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replaceShotTypes(types: List<ShotTypeEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertShotType(type: ShotTypeEntity): Long

    @Query("SELECT * FROM shot_types WHERE name = :name LIMIT 1")
    suspend fun getShotTypeByName(name: String): ShotTypeEntity?

    @Query("SELECT * FROM shot_types ORDER BY isDefault DESC, name ASC")
    fun observeShotTypes(): Flow<List<ShotTypeEntity>>

    @Insert
    suspend fun insertShotAttempt(attempt: ShotAttemptEntity): Long

    @Insert
    suspend fun insertShotAttempts(attempts: List<ShotAttemptEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replaceShotAttempts(attempts: List<ShotAttemptEntity>)

    @Insert
    suspend fun insertBatchEntry(entry: BatchEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replaceBatchEntries(entries: List<BatchEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replaceSessions(entries: List<SessionEntity>)

    @Query(
        """
        SELECT b.id, b.sessionId, b.shotTypeId, b.zoneName, b.attempts, b.makes, b.isExact, b.x, b.y, b.createdAt, t.name AS shotTypeName
        FROM batch_entries b
        INNER JOIN shot_types t ON t.id = b.shotTypeId
        WHERE b.sessionId = :sessionId
        ORDER BY b.createdAt DESC
        """
    )
    fun observeBatchEntriesForSession(sessionId: Long): Flow<List<BatchEntryWithType>>

    @Query("DELETE FROM shot_attempts WHERE batchEntryId = :batchEntryId")
    suspend fun deleteAttemptsForBatch(batchEntryId: Long)

    @Query("DELETE FROM batch_entries WHERE id = :batchEntryId")
    suspend fun deleteBatchEntry(batchEntryId: Long)

    @Query(
        """
        UPDATE batch_entries
        SET shotTypeId = :shotTypeId,
            zoneName = :zoneName,
            attempts = :attempts,
            makes = :makes,
            isExact = :isExact,
            x = :x,
            y = :y
        WHERE id = :batchEntryId
        """
    )
    suspend fun updateBatchEntry(
        batchEntryId: Long,
        shotTypeId: Long,
        zoneName: String,
        attempts: Int,
        makes: Int,
        isExact: Boolean,
        x: Float,
        y: Float
    )

    @Query(
        """
        SELECT a.id, a.batchEntryId, a.sessionId, a.shotTypeId, a.made, a.isExact, a.x, a.y, a.distanceFeet, a.createdAt, t.name AS shotTypeName
        FROM shot_attempts a
        INNER JOIN shot_types t ON t.id = a.shotTypeId
        WHERE a.sessionId = :sessionId
        ORDER BY a.createdAt DESC
        """
    )
    fun observeAttemptsForSession(sessionId: Long): Flow<List<ShotAttemptWithType>>

    @Query(
        """
        SELECT a.id, a.batchEntryId, a.sessionId, a.shotTypeId, a.made, a.isExact, a.x, a.y, a.distanceFeet, a.createdAt, t.name AS shotTypeName
        FROM shot_attempts a
        INNER JOIN shot_types t ON t.id = a.shotTypeId
        ORDER BY a.createdAt DESC
        """
    )
    fun observeAllAttempts(): Flow<List<ShotAttemptWithType>>

    @Query(
        """
        SELECT t.name AS shotTypeName,
        COUNT(a.id) AS attempts,
        COALESCE(SUM(CASE WHEN a.made THEN 1 ELSE 0 END), 0) AS makes
        FROM shot_attempts a
        INNER JOIN shot_types t ON t.id = a.shotTypeId
        WHERE a.sessionId = :sessionId
        GROUP BY a.shotTypeId
        ORDER BY attempts DESC, shotTypeName ASC
        """
    )
    fun observeShotTypeStats(sessionId: Long): Flow<List<ShotTypeStat>>

    @Query("SELECT * FROM sessions ORDER BY startedAt ASC")
    suspend fun getAllSessions(): List<SessionEntity>

    @Query("SELECT * FROM shot_types ORDER BY id ASC")
    suspend fun getAllShotTypes(): List<ShotTypeEntity>

    @Query("SELECT * FROM batch_entries ORDER BY createdAt ASC")
    suspend fun getAllBatchEntries(): List<BatchEntryEntity>

    @Query("SELECT * FROM shot_attempts ORDER BY createdAt ASC")
    suspend fun getAllShotAttempts(): List<ShotAttemptEntity>

    @Query("DELETE FROM shot_attempts")
    suspend fun clearShotAttempts()

    @Query("DELETE FROM batch_entries")
    suspend fun clearBatchEntries()

    @Query("DELETE FROM sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM shot_types")
    suspend fun clearShotTypes()

    @Transaction
    suspend fun replaceAllData(
        sessions: List<SessionEntity>,
        shotTypes: List<ShotTypeEntity>,
        batchEntries: List<BatchEntryEntity>,
        shotAttempts: List<ShotAttemptEntity>
    ) {
        clearShotAttempts()
        clearBatchEntries()
        clearSessions()
        clearShotTypes()
        if (shotTypes.isNotEmpty()) replaceShotTypes(shotTypes)
        if (sessions.isNotEmpty()) replaceSessions(sessions)
        if (batchEntries.isNotEmpty()) replaceBatchEntries(batchEntries)
        if (shotAttempts.isNotEmpty()) replaceShotAttempts(shotAttempts)
    }

    @Transaction
    suspend fun insertBatchWithAttempts(
        batchEntry: BatchEntryEntity,
        attempts: List<ShotAttemptEntity>
    ): Long {
        val batchEntryId = insertBatchEntry(batchEntry)
        if (attempts.isNotEmpty()) {
            insertShotAttempts(attempts.map { it.copy(batchEntryId = batchEntryId) })
        }
        return batchEntryId
    }

    @Transaction
    suspend fun updateBatchWithAttempts(
        batchEntryId: Long,
        shotTypeId: Long,
        zoneName: String,
        attempts: Int,
        makes: Int,
        isExact: Boolean,
        x: Float,
        y: Float,
        rebuiltAttempts: List<ShotAttemptEntity>
    ) {
        updateBatchEntry(
            batchEntryId = batchEntryId,
            shotTypeId = shotTypeId,
            zoneName = zoneName,
            attempts = attempts,
            makes = makes,
            isExact = isExact,
            x = x,
            y = y
        )
        deleteAttemptsForBatch(batchEntryId)
        if (rebuiltAttempts.isNotEmpty()) {
            insertShotAttempts(rebuiltAttempts.map { it.copy(batchEntryId = batchEntryId) })
        }
    }
}
