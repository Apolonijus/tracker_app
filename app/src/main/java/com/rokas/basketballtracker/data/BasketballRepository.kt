package com.rokas.basketballtracker.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class BasketballRepository(
    private val dao: BasketballDao
) {
    val activeSession: Flow<SessionEntity?> = dao.observeActiveSession()
    val shotTypes: Flow<List<ShotTypeEntity>> = dao.observeShotTypes()
    val sessionSummaries: Flow<List<SessionSummary>> = dao.observeSessionSummaries()
    val allAttempts: Flow<List<ShotAttemptWithType>> = dao.observeAllAttempts()

    suspend fun ensureDefaultShotTypes() {
        dao.insertShotTypes(
            listOf(
                ShotTypeEntity(name = "Three", isDefault = true),
                ShotTypeEntity(name = "Mid-Range", isDefault = true),
                ShotTypeEntity(name = "Layup", isDefault = true)
            )
        )
    }

    suspend fun startSession(name: String, startedAt: Long = System.currentTimeMillis()): Long {
        val activeSessions = dao.getActiveSessions()
        if (activeSessions.isNotEmpty()) {
            val canonicalSession = activeSessions.first()
            val staleSessionIds = activeSessions.drop(1).map { it.id }
            if (staleSessionIds.isNotEmpty()) {
                dao.endSessions(staleSessionIds, System.currentTimeMillis())
            }
            return canonicalSession.id
        }
        return dao.insertSession(
            SessionEntity(
                name = name,
                startedAt = startedAt,
                note = null
            )
        )
    }

    suspend fun endSession(sessionId: Long, note: String?) {
        dao.endSession(sessionId, System.currentTimeMillis(), note?.trim()?.takeIf { it.isNotBlank() })
    }

    fun session(sessionId: Long): Flow<SessionEntity?> = dao.observeSession(sessionId)

    suspend fun updateSessionName(sessionId: Long, name: String) {
        dao.updateSessionName(sessionId, name.trim())
    }

    suspend fun updateSessionNote(sessionId: Long, note: String?) {
        dao.updateSessionNote(sessionId, note?.trim()?.takeIf { it.isNotBlank() })
    }

    suspend fun updateSessionMetadata(sessionId: Long, startedAt: Long, endedAt: Long?, note: String?) {
        dao.updateSessionMetadata(sessionId, startedAt, endedAt, note?.trim()?.takeIf { it.isNotBlank() })
    }

    suspend fun deleteSession(sessionId: Long) {
        dao.deleteSession(sessionId)
    }

    suspend fun addShotType(name: String) {
        dao.insertShotType(ShotTypeEntity(name = name.trim()))
    }

    suspend fun getOrCreateShotTypeId(name: String): Long {
        val existing = dao.getShotTypeByName(name.trim())
        if (existing != null) return existing.id

        val insertedId = dao.insertShotType(ShotTypeEntity(name = name.trim()))
        return if (insertedId > 0) insertedId else dao.getShotTypeByName(name.trim())?.id ?: 0
    }

    suspend fun logShot(
        sessionId: Long,
        shotTypeId: Long,
        made: Boolean,
        x: Float,
        y: Float,
        distanceFeet: Int
    ) {
        val now = System.currentTimeMillis()
        dao.insertBatchWithAttempts(
            batchEntry = BatchEntryEntity(
                sessionId = sessionId,
                shotTypeId = shotTypeId,
                zoneName = "Exact Spot",
                attempts = 1,
                makes = if (made) 1 else 0,
                isExact = true,
                x = x,
                y = y,
                createdAt = now
            ),
            attempts = listOf(
                ShotAttemptEntity(
                    batchEntryId = 0,
                    sessionId = sessionId,
                    shotTypeId = shotTypeId,
                    made = made,
                    isExact = true,
                    x = x,
                    y = y,
                    distanceFeet = distanceFeet,
                    createdAt = now
                )
            )
        )
    }

    suspend fun logShotsBatch(
        sessionId: Long,
        shotTypeId: Long,
        zoneName: String,
        makes: Int,
        attempts: Int,
        isExact: Boolean,
        x: Float,
        y: Float,
        distanceFeet: Int
    ) {
        val safeAttempts = attempts.coerceAtLeast(1)
        val safeMakes = makes.coerceIn(0, safeAttempts)
        val now = System.currentTimeMillis()
        val entries = buildList {
            repeat(safeMakes) { index ->
                add(
                    ShotAttemptEntity(
                        batchEntryId = 0,
                        sessionId = sessionId,
                        shotTypeId = shotTypeId,
                        made = true,
                        isExact = isExact,
                        x = x,
                        y = y,
                        distanceFeet = distanceFeet,
                        createdAt = now + index
                    )
                )
            }
            repeat(safeAttempts - safeMakes) { index ->
                add(
                    ShotAttemptEntity(
                        batchEntryId = 0,
                        sessionId = sessionId,
                        shotTypeId = shotTypeId,
                        made = false,
                        isExact = isExact,
                        x = x,
                        y = y,
                        distanceFeet = distanceFeet,
                        createdAt = now + safeMakes + index
                    )
                )
            }
        }
        dao.insertBatchWithAttempts(
            batchEntry = BatchEntryEntity(
                sessionId = sessionId,
                shotTypeId = shotTypeId,
                zoneName = zoneName,
                attempts = safeAttempts,
                makes = safeMakes,
                isExact = isExact,
                x = x,
                y = y,
                createdAt = now
            ),
            attempts = entries
        )
    }

    fun batchEntriesForSession(sessionId: Long): Flow<List<BatchEntryWithType>> {
        return dao.observeBatchEntriesForSession(sessionId)
    }

    suspend fun updateBatchEntry(
        batchEntryId: Long,
        shotTypeName: String,
        zoneName: String,
        attempts: Int,
        makes: Int,
        isExact: Boolean,
        sessionId: Long,
        x: Float,
        y: Float,
        distanceFeet: Int
    ) {
        val shotTypeId = getOrCreateShotTypeId(shotTypeName)
        val rebuiltAttempts = buildRebuiltAttempts(
            batchEntryId = batchEntryId,
            sessionId = sessionId,
            shotTypeId = shotTypeId,
            makes = makes,
            attempts = attempts,
            isExact = isExact,
            x = x,
            y = y,
            distanceFeet = distanceFeet
        )
        dao.updateBatchWithAttempts(
            batchEntryId = batchEntryId,
            shotTypeId = shotTypeId,
            zoneName = zoneName,
            attempts = attempts.coerceAtLeast(1),
            makes = makes.coerceIn(0, attempts.coerceAtLeast(1)),
            isExact = isExact,
            x = x,
            y = y,
            rebuiltAttempts = rebuiltAttempts
        )
    }

    suspend fun deleteBatchEntry(batchEntryId: Long) {
        dao.deleteBatchEntry(batchEntryId)
    }

    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("sessions", JSONArray().apply {
            dao.getAllSessions().forEach { session ->
                put(
                    JSONObject().apply {
                        put("id", session.id)
                        put("name", session.name)
                        put("startedAt", session.startedAt)
                        put("endedAt", session.endedAt ?: JSONObject.NULL)
                        put("note", session.note ?: JSONObject.NULL)
                    }
                )
            }
        })
        root.put("shotTypes", JSONArray().apply {
            dao.getAllShotTypes().forEach { type ->
                put(
                    JSONObject().apply {
                        put("id", type.id)
                        put("name", type.name)
                        put("isDefault", type.isDefault)
                    }
                )
            }
        })
        root.put("batchEntries", JSONArray().apply {
            dao.getAllBatchEntries().forEach { entry ->
                put(
                    JSONObject().apply {
                        put("id", entry.id)
                        put("sessionId", entry.sessionId)
                        put("shotTypeId", entry.shotTypeId)
                        put("zoneName", entry.zoneName)
                        put("attempts", entry.attempts)
                        put("makes", entry.makes)
                        put("isExact", entry.isExact)
                        put("x", entry.x.toDouble())
                        put("y", entry.y.toDouble())
                        put("createdAt", entry.createdAt)
                    }
                )
            }
        })
        root.put("shotAttempts", JSONArray().apply {
            dao.getAllShotAttempts().forEach { attempt ->
                put(
                    JSONObject().apply {
                        put("id", attempt.id)
                        put("batchEntryId", attempt.batchEntryId)
                        put("sessionId", attempt.sessionId)
                        put("shotTypeId", attempt.shotTypeId)
                        put("made", attempt.made)
                        put("isExact", attempt.isExact)
                        put("x", attempt.x.toDouble())
                        put("y", attempt.y.toDouble())
                        put("distanceFeet", attempt.distanceFeet)
                        put("createdAt", attempt.createdAt)
                    }
                )
            }
        })
        return root.toString(2)
    }

    suspend fun importBackupJson(json: String) {
        val root = JSONObject(json)
        BackupValidator.validate(root)
        val sessions = root.getJSONArray("sessions").toSessionEntities()
        val shotTypes = root.getJSONArray("shotTypes").toShotTypeEntities()
        val batchEntries = root.getJSONArray("batchEntries").toBatchEntryEntities()
        val shotAttempts = root.getJSONArray("shotAttempts").toShotAttemptEntities()
        dao.replaceAllData(
            sessions = sessions,
            shotTypes = shotTypes,
            batchEntries = batchEntries,
            shotAttempts = shotAttempts
        )
    }

    private fun buildRebuiltAttempts(
        batchEntryId: Long,
        sessionId: Long,
        shotTypeId: Long,
        makes: Int,
        attempts: Int,
        isExact: Boolean,
        x: Float,
        y: Float,
        distanceFeet: Int
    ): List<ShotAttemptEntity> {
        val safeAttempts = attempts.coerceAtLeast(1)
        val safeMakes = makes.coerceIn(0, safeAttempts)
        val now = System.currentTimeMillis()
        return buildList {
            repeat(safeMakes) { index ->
                add(
                    ShotAttemptEntity(
                        batchEntryId = batchEntryId,
                        sessionId = sessionId,
                        shotTypeId = shotTypeId,
                        made = true,
                        isExact = isExact,
                        x = x,
                        y = y,
                        distanceFeet = distanceFeet,
                        createdAt = now + index
                    )
                )
            }
            repeat(safeAttempts - safeMakes) { index ->
                add(
                    ShotAttemptEntity(
                        batchEntryId = batchEntryId,
                        sessionId = sessionId,
                        shotTypeId = shotTypeId,
                        made = false,
                        isExact = isExact,
                        x = x,
                        y = y,
                        distanceFeet = distanceFeet,
                        createdAt = now + safeMakes + index
                    )
                )
            }
        }
    }

    fun attemptsForSession(sessionId: Long): Flow<List<ShotAttemptWithType>> {
        return dao.observeAttemptsForSession(sessionId)
    }

    fun shotTypeStats(sessionId: Long): Flow<List<ShotTypeStat>> {
        return dao.observeShotTypeStats(sessionId)
    }
}

internal fun JSONArray.toSessionEntities(): List<SessionEntity> {
    return List(length()) { index ->
        val item = getJSONObject(index)
        SessionEntity(
            id = item.getLong("id"),
            name = item.getString("name"),
            startedAt = item.getLong("startedAt"),
            endedAt = item.optLongOrNull("endedAt"),
            note = item.optStringOrNull("note")
        )
    }
}

internal fun JSONArray.toShotTypeEntities(): List<ShotTypeEntity> {
    return List(length()) { index ->
        val item = getJSONObject(index)
        ShotTypeEntity(
            id = item.getLong("id"),
            name = item.getString("name"),
            isDefault = item.optBoolean("isDefault", false)
        )
    }
}

internal fun JSONArray.toBatchEntryEntities(): List<BatchEntryEntity> {
    return List(length()) { index ->
        val item = getJSONObject(index)
        BatchEntryEntity(
            id = item.getLong("id"),
            sessionId = item.getLong("sessionId"),
            shotTypeId = item.getLong("shotTypeId"),
            zoneName = item.getString("zoneName"),
            attempts = item.getInt("attempts"),
            makes = item.getInt("makes"),
            isExact = item.optBoolean("isExact", true),
            x = item.getDouble("x").toFloat(),
            y = item.getDouble("y").toFloat(),
            createdAt = item.getLong("createdAt")
        )
    }
}

internal fun JSONArray.toShotAttemptEntities(): List<ShotAttemptEntity> {
    return List(length()) { index ->
        val item = getJSONObject(index)
        ShotAttemptEntity(
            id = item.getLong("id"),
            batchEntryId = item.getLong("batchEntryId"),
            sessionId = item.getLong("sessionId"),
            shotTypeId = item.getLong("shotTypeId"),
            made = item.getBoolean("made"),
            isExact = item.optBoolean("isExact", true),
            x = item.getDouble("x").toFloat(),
            y = item.getDouble("y").toFloat(),
            distanceFeet = item.getInt("distanceFeet"),
            createdAt = item.getLong("createdAt")
        )
    }
}

internal fun JSONObject.optLongOrNull(key: String): Long? {
    return if (isNull(key)) null else getLong(key)
}

internal fun JSONObject.optStringOrNull(key: String): String? {
    return if (isNull(key) || !has(key)) null else getString(key)
}
