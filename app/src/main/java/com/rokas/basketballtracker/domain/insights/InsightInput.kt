package com.rokas.basketballtracker.domain.insights

data class ZoneInsightStat(
    val zone: String,
    val attempts: Int,
    val made: Int,
    val accuracy: Double
)

data class ShotTypeInsightStat(
    val shotType: String,
    val attempts: Int,
    val made: Int,
    val accuracy: Double
)

data class SessionInsightSummary(
    val sessionId: Long,
    val startedAt: Long,
    val endedAt: Long?,
    val totalAttempts: Int,
    val madeAttempts: Int,
    val accuracy: Double
)

data class FreeThrowInsightSummary(
    val sessionId: Long,
    val attempts: Int,
    val made: Int,
    val accuracy: Double
)

data class InsightInput(
    val allSessions: List<SessionInsightSummary>,
    val recentSessions: List<SessionInsightSummary>,
    val previousSessions: List<SessionInsightSummary>,
    val zoneStats: List<ZoneInsightStat>,
    val recentZoneStats: List<ZoneInsightStat>,
    val shotTypeStats: List<ShotTypeInsightStat>,
    val freeThrowSummaries: List<FreeThrowInsightSummary>,
    val totalAttempts: Int,
    val overallAccuracy: Double,
    val recentAccuracy: Double?,
    val previousAccuracy: Double?
)
