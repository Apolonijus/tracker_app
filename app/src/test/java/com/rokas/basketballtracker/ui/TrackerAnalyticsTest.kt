package com.rokas.basketballtracker.ui

import com.rokas.basketballtracker.data.SessionSummary
import com.rokas.basketballtracker.data.ShotAttemptWithType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackerAnalyticsTest {

    @Test
    fun `buildOverallShotStats groups and sorts by attempts`() {
        val attempts = listOf(
            attempt("Three", made = true, sessionId = 1),
            attempt("Three", made = false, sessionId = 1),
            attempt("Layup", made = true, sessionId = 1)
        )

        val stats = TrackerAnalytics.buildOverallShotStats(attempts)

        assertEquals(2, stats.size)
        assertEquals("Three", stats[0].shotTypeName)
        assertEquals(2, stats[0].attempts)
        assertEquals(1, stats[0].makes)
        assertEquals("Layup", stats[1].shotTypeName)
    }

    @Test
    fun `buildShotTypeTrendStats compares recent five sessions against all time`() {
        val summaries = (1L..6L).map { id ->
            SessionSummary(
                id = id,
                name = "Session $id",
                startedAt = id,
                endedAt = id + 1,
                note = null,
                attempts = 1,
                makes = 1
            )
        }.reversed()

        val attempts = listOf(
            attempt("Three", made = true, sessionId = 6),
            attempt("Three", made = true, sessionId = 5),
            attempt("Three", made = true, sessionId = 4),
            attempt("Three", made = true, sessionId = 3),
            attempt("Three", made = false, sessionId = 2),
            attempt("Three", made = false, sessionId = 1)
        )

        val trend = TrackerAnalytics.buildShotTypeTrendStats(attempts, summaries).single()

        assertEquals("Three", trend.shotTypeName)
        assertEquals(6, trend.allTimeAttempts)
        assertEquals(4, trend.allTimeMakes)
        assertEquals(5, trend.lastFiveAttempts)
        assertEquals(4, trend.lastFiveMakes)
        assertEquals(14, trend.trendDeltaPct)
    }

    @Test
    fun `buildFreeThrowStats computes recent trend against all time`() {
        val summaries = (1L..7L).map { id ->
            SessionSummary(
                id = id,
                name = "Session $id",
                startedAt = id,
                endedAt = id + 1,
                note = null,
                attempts = 1,
                makes = 1
            )
        }.reversed()

        val attempts = buildList {
            addAll(sessionAttempts(7, makes = 8, attempts = 10))
            addAll(sessionAttempts(6, makes = 8, attempts = 10))
            addAll(sessionAttempts(5, makes = 8, attempts = 10))
            addAll(sessionAttempts(4, makes = 8, attempts = 10))
            addAll(sessionAttempts(3, makes = 8, attempts = 10))
            addAll(sessionAttempts(2, makes = 5, attempts = 10))
            addAll(sessionAttempts(1, makes = 5, attempts = 10))
        }

        val stats = TrackerAnalytics.buildFreeThrowStats(attempts, summaries)

        assertEquals(70, stats.allTimeAttempts)
        assertEquals(50, stats.lastFiveAttempts)
        assertEquals(40, stats.lastFiveMakes)
        assertEquals(9, stats.trendDeltaPct)
        assertEquals(5, stats.recentSessions.size)
        assertTrue(TrackerAnalytics.isFreeThrow("Free Throw"))
    }

    private fun sessionAttempts(sessionId: Long, makes: Int, attempts: Int): List<ShotAttemptWithType> {
        return buildList {
            repeat(makes) { add(attempt("Free Throw", true, sessionId)) }
            repeat(attempts - makes) { add(attempt("Free Throw", false, sessionId)) }
        }
    }

    private fun attempt(shotTypeName: String, made: Boolean, sessionId: Long) = ShotAttemptWithType(
        id = 0,
        batchEntryId = 0,
        sessionId = sessionId,
        shotTypeId = 0,
        made = made,
        isExact = true,
        x = 0.5f,
        y = 0.5f,
        distanceFeet = 10,
        createdAt = sessionId,
        shotTypeName = shotTypeName
    )
}
