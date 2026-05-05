package com.rokas.basketballtracker.domain.insights

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InsightGeneratorTest {

    private val generator = InsightGenerator()

    @Test
    fun `report generators include recent trend and long-term strength and weakness`() {
        val input = InsightInput(
            allSessions = listOf(
                SessionInsightSummary(1, 1_000L, null, 80, 48, 60.0),
                SessionInsightSummary(2, 900L, null, 75, 42, 56.0),
                SessionInsightSummary(3, 800L, null, 70, 28, 40.0),
                SessionInsightSummary(4, 700L, null, 65, 24, 36.9)
            ),
            recentSessions = listOf(
                SessionInsightSummary(1, 1_000L, null, 80, 48, 60.0),
                SessionInsightSummary(2, 900L, null, 75, 42, 56.0)
            ),
            previousSessions = listOf(
                SessionInsightSummary(3, 800L, null, 70, 28, 40.0),
                SessionInsightSummary(4, 700L, null, 65, 24, 36.9)
            ),
            zoneStats = listOf(
                ZoneInsightStat("Left Wing 3", 60, 19, 31.7),
                ZoneInsightStat("Right Elbow", 55, 39, 70.9)
            ),
            recentZoneStats = emptyList(),
            shotTypeStats = listOf(
                ShotTypeInsightStat("Three", 90, 36, 40.0)
            ),
            freeThrowSummaries = emptyList(),
            totalAttempts = 290,
            overallAccuracy = 48.0,
            recentAccuracy = 58.0,
            previousAccuracy = 38.0
        )

        val latestWindowInsights = generator.generateLatestWindow(input)
        val longTermInsights = generator.generateLongTerm(input)

        assertTrue(longTermInsights.any { it.type == InsightType.STRENGTH && it.id == "strength_Right Elbow" })
        assertTrue(longTermInsights.any { it.type == InsightType.WEAKNESS && it.id == "weakness_Left Wing 3" })
        val nextSessionFocus = generator.selectNextSessionFocus(latestWindowInsights, longTermInsights)
        assertTrue(nextSessionFocus != null)
    }

    @Test
    fun `training report uses latest training window label`() {
        val input = InsightInput(
            allSessions = listOf(
                SessionInsightSummary(1, 1_000L, null, 60, 36, 60.0),
                SessionInsightSummary(2, 900L, null, 55, 31, 56.4),
                SessionInsightSummary(3, 800L, null, 60, 24, 40.0),
                SessionInsightSummary(4, 700L, null, 58, 21, 36.2)
            ),
            recentSessions = listOf(
                SessionInsightSummary(1, 1_000L, null, 60, 36, 60.0),
                SessionInsightSummary(2, 900L, null, 55, 31, 56.4)
            ),
            previousSessions = listOf(
                SessionInsightSummary(3, 800L, null, 60, 24, 40.0),
                SessionInsightSummary(4, 700L, null, 58, 21, 36.2)
            ),
            zoneStats = listOf(
                ZoneInsightStat("Top 3", 20, 10, 50.0)
            ),
            recentZoneStats = emptyList(),
            shotTypeStats = listOf(
                ShotTypeInsightStat("Three", 30, 15, 50.0)
            ),
            freeThrowSummaries = emptyList(),
            totalAttempts = 120,
            overallAccuracy = 48.0,
            recentAccuracy = 58.0,
            previousAccuracy = 38.0
        )

        val latestWindowInsights = generator.generateLatestWindow(input)
        val longTermInsights = generator.generateLongTerm(input)
        val nextSessionFocus = generator.selectNextSessionFocus(latestWindowInsights, longTermInsights)
        val summary = PeriodSummaryGenerator(generator).generateTrainingReport(
            input = input,
            latestWindowInsights = latestWindowInsights,
            longTermInsights = longTermInsights,
            nextSessionFocus = nextSessionFocus
        )

        requireNotNull(summary)
        assertEquals("Latest Training Window", summary.periodLabel)
        assertTrue(summary.summary.isNotBlank())
    }
}
