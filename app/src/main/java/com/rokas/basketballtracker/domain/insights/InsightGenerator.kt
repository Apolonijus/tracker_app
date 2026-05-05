package com.rokas.basketballtracker.domain.insights

import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

object InsightThresholds {
    const val MIN_ZONE_ATTEMPTS = 10
    const val MIN_SESSION_COUNT_FOR_TRENDS = 4
    const val MIN_RECENT_ATTEMPTS = 30
    const val MIN_TREND_DIFFERENCE_PERCENT = 5.0
    const val MIN_FT_SESSIONS = 3
    const val MIN_SHOT_TYPE_ATTEMPTS = 20
}

class InsightGenerator {

    fun generateLatestWindow(input: InsightInput): List<Insight> {
        if (input.recentSessions.isEmpty()) return emptyList()
        return buildList {
            detectRecentTrend(input)?.let(::add)
            detectFreeThrowWindowInsight(input)?.let(::add)
        }.sortedByDescending { it.priority }
            .take(3)
    }

    fun generateLongTerm(input: InsightInput): List<Insight> {
        return buildList {
            detectStrongestReliableArea(input)?.let(::add)
            detectWeakestHighVolumeArea(input)?.let(::add)
            detectShotDistribution(input)?.let(::add)
            detectVolumePattern(input)?.let(::add)
            detectFreeThrowConsistency(input)?.let(::add)
        }.sortedByDescending { it.priority }
            .take(4)
    }

    fun selectNextSessionFocus(
        latestWindowInsights: List<Insight>,
        longTermInsights: List<Insight>
    ): Insight? {
        return (latestWindowInsights + longTermInsights)
            .filter { it.nextAction != null }
            .sortedWith(
                compareByDescending<Insight> { it.severity == InsightSeverity.WARNING }
                    .thenByDescending { it.priority }
                    .thenByDescending { it.impact }
            )
            .firstOrNull()
    }

    private fun detectStrongestReliableArea(input: InsightInput): Insight? {
        val best = input.zoneStats
            .filter { it.attempts >= InsightThresholds.MIN_ZONE_ATTEMPTS }
            .maxByOrNull { it.accuracy }
            ?: return null

        return buildInsight(
            id = "strength_${best.zone}",
            type = InsightType.STRENGTH,
            title = "Strongest reliable area",
            message = "${best.zone} has been your most reliable zone over time at ${best.accuracy.formatPercent()} across ${best.attempts} attempts.",
            severity = InsightSeverity.POSITIVE,
            sampleSize = best.attempts,
            impact = best.accuracy,
            period = InsightPeriod.LONG_TERM,
            meaning = "This is a dependable scoring area you can lean on when you want a steady base in training.",
            nextAction = "Next session: keep this zone in your routine, but use it after you challenge a weaker area first."
        )
    }

    private fun detectWeakestHighVolumeArea(input: InsightInput): Insight? {
        val volumeThreshold = maxOf(
            InsightThresholds.MIN_ZONE_ATTEMPTS,
            (input.totalAttempts * 0.15).roundToInt()
        )
        val weakest = input.zoneStats
            .filter { it.attempts >= volumeThreshold }
            .minByOrNull { it.accuracy }
            ?: return null

        val share = weakest.attempts.toDouble() / input.totalAttempts.coerceAtLeast(1).toDouble() * 100.0
        return buildInsight(
            id = "weakness_${weakest.zone}",
            type = InsightType.WEAKNESS,
            title = "Weakest high-volume area",
            message = "${weakest.zone} is your lowest-efficiency high-volume zone at ${weakest.accuracy.formatPercent()} over ${weakest.attempts} attempts.",
            severity = InsightSeverity.WARNING,
            sampleSize = weakest.attempts,
            impact = 100.0 - weakest.accuracy,
            period = InsightPeriod.LONG_TERM,
            meaning = "Because ${weakest.zone} makes up ${share.formatPercent()} of your tracked shots, improving it could raise your overall percentage quickly.",
            nextAction = "Next session: start with 20-30 focused shots from ${weakest.zone.lowercase()} before returning to your normal routine."
        )
    }

    private fun detectRecentTrend(input: InsightInput): Insight? {
        val recent = input.recentAccuracy ?: return null
        val previous = input.previousAccuracy ?: return null
        val recentAttempts = input.recentSessions.sumOf { it.totalAttempts }
        val previousAttempts = input.previousSessions.sumOf { it.totalAttempts }

        if (input.recentSessions.size < InsightThresholds.MIN_SESSION_COUNT_FOR_TRENDS / 2) return null
        if (input.previousSessions.size < InsightThresholds.MIN_SESSION_COUNT_FOR_TRENDS / 2) return null
        if (recentAttempts < InsightThresholds.MIN_RECENT_ATTEMPTS) return null

        val diff = recent - previous
        if (abs(diff) < InsightThresholds.MIN_TREND_DIFFERENCE_PERCENT) return null

        val improved = diff > 0
        return buildInsight(
            id = if (improved) "recent_trend_up" else "recent_trend_down",
            type = if (improved) InsightType.TREND_UP else InsightType.TREND_DOWN,
            title = if (improved) "Recent improvement" else "Recent dip",
            message = if (improved) {
                "Your latest training window improved by ${diff.formatPoints()} compared with the previous 7-day training window."
            } else {
                "Your latest training window dropped by ${abs(diff).formatPoints()} compared with the previous 7-day training window."
            },
            severity = if (improved) InsightSeverity.POSITIVE else InsightSeverity.WARNING,
            sampleSize = recentAttempts + previousAttempts,
            impact = abs(diff),
            period = InsightPeriod.LATEST_WINDOW,
            meaning = if (improved) {
                "Something in your recent routine is working, so it is worth keeping your setup consistent next session."
            } else {
                "This is big enough to matter, so the next session should focus on shot quality before volume."
            },
            nextAction = if (improved) {
                "Next session: repeat the same warm-up and shot order that led into this stronger window."
            } else {
                "Next session: trim volume slightly and retest your first 2-3 shooting blocks with more control."
            }
        )
    }

    private fun detectFreeThrowWindowInsight(input: InsightInput): Insight? {
        val recentIds = input.recentSessions.map { it.sessionId }.toSet()
        val previousIds = input.previousSessions.map { it.sessionId }.toSet()
        val recentFreeThrows = input.freeThrowSummaries.filter { it.sessionId in recentIds }
        val previousFreeThrows = input.freeThrowSummaries.filter { it.sessionId in previousIds }

        val recentAttempts = recentFreeThrows.sumOf { it.attempts }
        val previousAttempts = previousFreeThrows.sumOf { it.attempts }
        if (recentAttempts < 10 || previousAttempts < 10) return null

        val recentAccuracy = recentFreeThrows.freeThrowWeightedAccuracy()
        val previousAccuracy = previousFreeThrows.freeThrowWeightedAccuracy()
        val diff = recentAccuracy - previousAccuracy
        if (abs(diff) < 8.0) return null

        val improved = diff > 0
        return buildInsight(
            id = if (improved) "ft_trend_up" else "ft_trend_down",
            type = InsightType.FREE_THROW,
            title = if (improved) "Free throw form improved" else "Free throw dip",
            message = if (improved) {
                "Your free throw accuracy improved by ${diff.formatPoints()} in the latest training window."
            } else {
                "Your free throw accuracy fell by ${abs(diff).formatPoints()} in the latest training window."
            },
            severity = if (improved) InsightSeverity.POSITIVE else InsightSeverity.WARNING,
            sampleSize = recentAttempts + previousAttempts,
            impact = abs(diff),
            period = InsightPeriod.LATEST_WINDOW,
            meaning = if (improved) {
                "Your routine looks more repeatable right now, which is exactly what you want from the line."
            } else {
                "Free throws are sensitive to routine drift, so even a short dip is worth correcting early."
            },
            nextAction = "Next session: shoot free throws in fixed sets of 10 and keep the exact same routine each time."
        )
    }

    private fun detectFreeThrowConsistency(input: InsightInput): Insight? {
        val freeThrows = input.freeThrowSummaries.filter { it.attempts >= 5 }
        if (freeThrows.size < InsightThresholds.MIN_FT_SESSIONS) return null

        val min = freeThrows.minOf { it.accuracy }
        val max = freeThrows.maxOf { it.accuracy }
        val range = max - min
        if (range < 20.0) return null

        return buildInsight(
            id = "ft_consistency",
            type = InsightType.FREE_THROW,
            title = "Free throw consistency",
            message = "Your free throw percentage swings from ${min.formatPercent()} to ${max.formatPercent()} across sessions.",
            severity = InsightSeverity.WARNING,
            sampleSize = freeThrows.sumOf { it.attempts },
            impact = range,
            period = InsightPeriod.LONG_TERM,
            meaning = "That range is wide enough to suggest your free throw routine is not settling the same way every session.",
            nextAction = "Next session: keep your free throw routine identical in every set and write down each set of 10 separately."
        )
    }

    private fun detectShotDistribution(input: InsightInput): Insight? {
        if (input.totalAttempts < 50) return null

        val dominant = input.shotTypeStats
            .filter { it.attempts >= InsightThresholds.MIN_SHOT_TYPE_ATTEMPTS }
            .maxByOrNull { it.attempts }
            ?: return null

        val share = dominant.attempts.toDouble() / input.totalAttempts.toDouble() * 100.0
        if (share < 60.0) return null

        return buildInsight(
            id = "shot_distribution_${dominant.shotType}",
            type = InsightType.SHOT_DISTRIBUTION,
            title = "Shot selection pattern",
            message = "${dominant.shotType} makes up ${share.formatPercent()} of your tracked attempts.",
            severity = InsightSeverity.INFO,
            sampleSize = dominant.attempts,
            impact = share - 50.0,
            period = InsightPeriod.LONG_TERM,
            meaning = "Your training is heavily tilted there, so other shot types may not be getting enough reps to improve.",
            nextAction = "Next session: keep your main ${dominant.shotType.lowercase()} block, but add one smaller block from a less-used shot type."
        )
    }

    private fun detectVolumePattern(input: InsightInput): Insight? {
        val highVolume = input.allSessions.filter { it.totalAttempts >= 100 }
        val mediumVolume = input.allSessions.filter { it.totalAttempts in 50..99 }
        if (highVolume.size < 2 || mediumVolume.size < 2) return null

        val highAccuracy = highVolume.weightedAccuracy()
        val mediumAccuracy = mediumVolume.weightedAccuracy()
        val diff = mediumAccuracy - highAccuracy
        if (diff < 7.0) return null

        return buildInsight(
            id = "volume_efficiency_drop",
            type = InsightType.VOLUME_PATTERN,
            title = "Long-session drop-off",
            message = "Your accuracy is ${diff.formatPoints()} lower in very high-volume sessions than in medium-volume sessions.",
            severity = InsightSeverity.WARNING,
            sampleSize = highVolume.sumOf { it.totalAttempts } + mediumVolume.sumOf { it.totalAttempts },
            impact = diff,
            period = InsightPeriod.LONG_TERM,
            meaning = "Longer sessions may be pushing you past your best quality window, which can drag down both confidence and percentage.",
            nextAction = "Next session: split your workout into 3 shorter blocks and compare the accuracy of each block."
        )
    }

    private fun buildInsight(
        id: String,
        type: InsightType,
        title: String,
        message: String,
        severity: InsightSeverity,
        sampleSize: Int,
        impact: Double,
        period: InsightPeriod,
        meaning: String,
        nextAction: String
    ): Insight {
        val confidence = confidenceFromAttempts(sampleSize)
        return Insight(
            id = id,
            type = type,
            title = title,
            message = message,
            severity = severity,
            confidence = confidence,
            confidenceLabel = confidenceLabel(sampleSize),
            priority = calculatePriority(severity, impact, sampleSize, period),
            sampleSize = sampleSize,
            impact = impact,
            period = period,
            meaning = meaning,
            nextAction = nextAction
        )
    }

    private fun calculatePriority(
        severity: InsightSeverity,
        impact: Double,
        sampleSize: Int,
        period: InsightPeriod
    ): Int {
        val severityWeight = when (severity) {
            InsightSeverity.WARNING -> 300
            InsightSeverity.POSITIVE -> 220
            InsightSeverity.INFO -> 160
        }
        val periodWeight = when (period) {
            InsightPeriod.LATEST_WINDOW -> 60
            InsightPeriod.LONG_TERM -> 30
        }
        return severityWeight + periodWeight + impact.roundToInt() + (sampleSize / 8)
    }

    private fun confidenceFromAttempts(attempts: Int): Float {
        return (attempts / 60f).coerceIn(0.2f, 1f)
    }

    private fun confidenceLabel(attempts: Int): String {
        return when {
            attempts >= 80 -> "Strong signal"
            attempts >= 30 -> "Solid signal"
            else -> "Early signal"
        }
    }
}

fun Double.formatPercent(): String = "${round(this).toInt()}%"

fun Double.formatPoints(): String = "${round(this).toInt()} percentage points"

fun List<SessionInsightSummary>.weightedAccuracy(): Double {
    val attempts = sumOf { it.totalAttempts }
    if (attempts == 0) return 0.0
    val made = sumOf { it.madeAttempts }
    return made.toDouble() / attempts.toDouble() * 100.0
}

fun List<FreeThrowInsightSummary>.freeThrowWeightedAccuracy(): Double {
    val attempts = sumOf { it.attempts }
    if (attempts == 0) return 0.0
    val made = sumOf { it.made }
    return made.toDouble() / attempts.toDouble() * 100.0
}
