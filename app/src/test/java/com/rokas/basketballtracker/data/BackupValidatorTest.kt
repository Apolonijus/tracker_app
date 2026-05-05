package com.rokas.basketballtracker.data

import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupValidatorTest {

    @Test
    fun `validate accepts well formed backup`() {
        BackupValidator.validate(validBackup())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate rejects unsupported version`() {
        val backup = validBackup()
        backup.put("version", 99)
        BackupValidator.validate(backup)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate rejects missing shot type reference`() {
        val backup = validBackup()
        backup.getJSONArray("batchEntries").getJSONObject(0).put("shotTypeId", 999)
        BackupValidator.validate(backup)
    }

    @Test
    fun `validate error mentions problem`() {
        val backup = validBackup()
        backup.remove("sessions")
        try {
            BackupValidator.validate(backup)
        } catch (error: IllegalArgumentException) {
            assertTrue(error.message.orEmpty().contains("sessions"))
        }
    }

    private fun validBackup(): JSONObject {
        return JSONObject(
            """
            {
              "version": 1,
              "sessions": [
                {"id": 1, "name": "Session 1", "startedAt": 1000, "endedAt": 2000, "note": null}
              ],
              "shotTypes": [
                {"id": 1, "name": "Three", "isDefault": true}
              ],
              "batchEntries": [
                {"id": 10, "sessionId": 1, "shotTypeId": 1, "zoneName": "Top 3", "attempts": 5, "makes": 3, "x": 0.5, "y": 0.3, "createdAt": 1500}
              ],
              "shotAttempts": [
                {"id": 100, "batchEntryId": 10, "sessionId": 1, "shotTypeId": 1, "made": true, "x": 0.5, "y": 0.3, "distanceFeet": 23, "createdAt": 1501}
              ]
            }
            """.trimIndent()
        )
    }
}
