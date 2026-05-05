package com.rokas.basketballtracker.domain.insights

data class Insight(
    val id: String,
    val type: InsightType,
    val title: String,
    val message: String,
    val severity: InsightSeverity = InsightSeverity.INFO,
    val confidence: Float? = null,
    val confidenceLabel: String? = null,
    val priority: Int = 0,
    val sampleSize: Int = 0,
    val impact: Double = 0.0,
    val period: InsightPeriod = InsightPeriod.LONG_TERM,
    val meaning: String? = null,
    val nextAction: String? = null
)

enum class InsightType {
    STRENGTH,
    WEAKNESS,
    TREND_UP,
    TREND_DOWN,
    CONSISTENCY,
    FATIGUE,
    WARMUP,
    VOLUME_PATTERN,
    SHOT_DISTRIBUTION,
    FREE_THROW
}

enum class InsightSeverity {
    POSITIVE,
    INFO,
    WARNING
}

enum class InsightPeriod {
    LATEST_WINDOW,
    LONG_TERM
}
