package com.rokas.basketballtracker.data

import org.json.JSONObject

internal object BackupValidator {
    fun validate(root: JSONObject) {
        val version = root.optInt("version", -1)
        require(version == 1) { "Unsupported backup version: $version" }

        val requiredArrays = listOf("sessions", "shotTypes", "batchEntries", "shotAttempts")
        requiredArrays.forEach { key ->
            require(root.has(key)) { "Backup is missing '$key'" }
            require(root.optJSONArray(key) != null) { "Backup field '$key' must be an array" }
        }

        val sessions = root.getJSONArray("sessions").toSessionEntities()
        val shotTypes = root.getJSONArray("shotTypes").toShotTypeEntities()
        val batchEntries = root.getJSONArray("batchEntries").toBatchEntryEntities()
        val shotAttempts = root.getJSONArray("shotAttempts").toShotAttemptEntities()

        require(sessions.map { it.id }.distinct().size == sessions.size) { "Duplicate session ids in backup" }
        require(shotTypes.map { it.id }.distinct().size == shotTypes.size) { "Duplicate shot type ids in backup" }
        require(batchEntries.map { it.id }.distinct().size == batchEntries.size) { "Duplicate batch entry ids in backup" }
        require(shotAttempts.map { it.id }.distinct().size == shotAttempts.size) { "Duplicate shot attempt ids in backup" }

        val sessionIds = sessions.map { it.id }.toSet()
        val shotTypeIds = shotTypes.map { it.id }.toSet()
        val batchEntryIds = batchEntries.map { it.id }.toSet()

        batchEntries.forEach { entry ->
            require(entry.sessionId in sessionIds) { "Batch entry ${entry.id} references missing session ${entry.sessionId}" }
            require(entry.shotTypeId in shotTypeIds) { "Batch entry ${entry.id} references missing shot type ${entry.shotTypeId}" }
            require(entry.attempts > 0) { "Batch entry ${entry.id} must have attempts > 0" }
            require(entry.makes in 0..entry.attempts) { "Batch entry ${entry.id} has invalid makes/attempts" }
        }

        shotAttempts.forEach { attempt ->
            require(attempt.sessionId in sessionIds) { "Shot attempt ${attempt.id} references missing session ${attempt.sessionId}" }
            require(attempt.shotTypeId in shotTypeIds) { "Shot attempt ${attempt.id} references missing shot type ${attempt.shotTypeId}" }
            require(attempt.batchEntryId in batchEntryIds) { "Shot attempt ${attempt.id} references missing batch entry ${attempt.batchEntryId}" }
        }
    }
}
