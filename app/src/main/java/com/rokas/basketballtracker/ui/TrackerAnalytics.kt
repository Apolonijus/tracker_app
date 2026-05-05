package com.rokas.basketballtracker.ui

import com.rokas.basketballtracker.data.SessionSummary
import com.rokas.basketballtracker.data.ShotAttemptWithType
import com.rokas.basketballtracker.data.ShotTypeStat
import com.rokas.basketballtracker.data.ZoneStat

internal object TrackerAnalytics {
    fun buildOverallShotStats(attempts: List<ShotAttemptWithType>): List<ShotTypeStat> {
        return attempts
            .groupBy { it.shotTypeName }
            .map { (shotTypeName, values) ->
                ShotTypeStat(
                    shotTypeName = shotTypeName,
                    attempts = values.size,
                    makes = values.count { it.made }
                )
            }
            .sortedByDescending { it.attempts }
    }

    fun buildZoneStats(attempts: List<ShotAttemptWithType>): List<ZoneStat> {
        return attempts
            .groupBy { classifyZoneLabel(it.x, it.y) }
            .map { (zoneName, values) ->
                ZoneStat(
                    zoneName = zoneName,
                    attempts = values.size,
                    makes = values.count { it.made }
                )
            }
            .sortedByDescending { it.attempts }
    }

    fun buildShotTypeTrendStats(
        attempts: List<ShotAttemptWithType>,
        summaries: List<SessionSummary>
    ): List<ShotTypeTrendStat> {
        if (attempts.isEmpty()) return emptyList()

        val recentSessionIds = summaries.take(5).map { it.id }.toSet()
        return attempts
            .groupBy { it.shotTypeName }
            .map { (shotTypeName, values) ->
                val allTimeAttempts = values.size
                val allTimeMakes = values.count { it.made }
                val lastFiveValues = values.filter { it.sessionId in recentSessionIds }
                val lastFiveAttempts = lastFiveValues.size
                val lastFiveMakes = lastFiveValues.count { it.made }
                val allTimePct = if (allTimeAttempts == 0) 0 else allTimeMakes * 100 / allTimeAttempts
                val lastFivePct = if (lastFiveAttempts == 0) allTimePct else lastFiveMakes * 100 / lastFiveAttempts

                ShotTypeTrendStat(
                    shotTypeName = shotTypeName,
                    allTimeAttempts = allTimeAttempts,
                    allTimeMakes = allTimeMakes,
                    lastFiveAttempts = lastFiveAttempts,
                    lastFiveMakes = lastFiveMakes,
                    trendDeltaPct = lastFivePct - allTimePct
                )
            }
            .sortedWith(compareBy<ShotTypeTrendStat> { shotTypeSortOrder(it.shotTypeName) }.thenByDescending { it.allTimeAttempts })
    }

    fun buildFreeThrowStats(
        attempts: List<ShotAttemptWithType>,
        summaries: List<SessionSummary>
    ): FreeThrowStats {
        val freeThrowAttempts = attempts.filter { isFreeThrow(it.shotTypeName) }
        if (freeThrowAttempts.isEmpty()) return FreeThrowStats()

        val summaryById = summaries.associateBy { it.id }
        val sessionStats = freeThrowAttempts
            .groupBy { it.sessionId }
            .mapNotNull { (sessionId, values) ->
                val summary = summaryById[sessionId] ?: return@mapNotNull null
                FreeThrowSessionStat(
                    sessionId = sessionId,
                    sessionName = summary.name,
                    startedAt = summary.startedAt,
                    attempts = values.size,
                    makes = values.count { it.made }
                )
            }
            .sortedByDescending { it.startedAt }

        val lastFive = sessionStats.take(5)
        val allTimeAttempts = freeThrowAttempts.size
        val allTimeMakes = freeThrowAttempts.count { it.made }
        val lastFiveAttempts = lastFive.sumOf { it.attempts }
        val lastFiveMakes = lastFive.sumOf { it.makes }
        val lastFivePct = if (lastFiveAttempts == 0) 0 else (lastFiveMakes * 100 / lastFiveAttempts)
        val allTimePct = if (allTimeAttempts == 0) 0 else allTimeMakes * 100 / allTimeAttempts

        return FreeThrowStats(
            allTimeAttempts = allTimeAttempts,
            allTimeMakes = allTimeMakes,
            lastFiveAttempts = lastFiveAttempts,
            lastFiveMakes = lastFiveMakes,
            trendDeltaPct = lastFivePct - allTimePct,
            recentSessions = lastFive
        )
    }

    fun ratio(summary: SessionSummary): Double {
        return if (summary.attempts == 0) 0.0 else summary.makes.toDouble() / summary.attempts.toDouble()
    }

    fun isFreeThrow(shotTypeName: String): Boolean {
        return shotTypeName.equals("Free Throw", ignoreCase = true)
    }

    fun shotTypeSortOrder(shotTypeName: String): Int {
        return when {
            shotTypeName.equals("Layup", ignoreCase = true) -> 0
            shotTypeName.equals("Mid-Range", ignoreCase = true) -> 1
            shotTypeName.equals("Three", ignoreCase = true) -> 2
            else -> 3
        }
    }
}
