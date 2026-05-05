package com.rokas.basketballtracker.domain.insights

data class PeriodSummary(
    val periodLabel: String,
    val headline: String,
    val summary: String,
    val focusSuggestion: String?
)

class PeriodSummaryGenerator(
    private val insightGenerator: InsightGenerator = InsightGenerator()
) {
    fun generateTrainingReport(
        input: InsightInput,
        latestWindowInsights: List<Insight>,
        longTermInsights: List<Insight>,
        nextSessionFocus: Insight?
    ): PeriodSummary? {
        if (input.recentSessions.isEmpty() && longTermInsights.isEmpty()) {
            return null
        }

        val leadInsight = latestWindowInsights.firstOrNull()
            ?: longTermInsights.firstOrNull()
            ?: return null

        val headline = when {
            leadInsight.type == InsightType.TREND_UP ->
                "Your latest training window is moving in the right direction."
            leadInsight.type == InsightType.TREND_DOWN ->
                "Your latest training window dipped, but the report shows where to focus."
            leadInsight.severity == InsightSeverity.WARNING ->
                "Your training report points to one area that could lift your overall results."
            else ->
                "Your latest training window already shows a few clear patterns."
        }

        val summaryParts = buildList {
            latestWindowInsights.firstOrNull()?.let { add(it.message) }
            longTermInsights.firstOrNull()?.meaning?.let { add(it) }
            nextSessionFocus?.nextAction?.let { add(it) }
        }

        return PeriodSummary(
            periodLabel = "Latest Training Window",
            headline = headline,
            summary = summaryParts.joinToString(" "),
            focusSuggestion = nextSessionFocus?.nextAction ?: createFocusSuggestion(latestWindowInsights + longTermInsights)
        )
    }

    private fun createFocusSuggestion(insights: List<Insight>): String? {
        val weakness = insights.firstOrNull { it.type == InsightType.WEAKNESS }
        val fatigue = insights.firstOrNull { it.type == InsightType.VOLUME_PATTERN || it.type == InsightType.FATIGUE }

        return when {
            weakness?.nextAction != null -> weakness.nextAction
            fatigue?.nextAction != null -> fatigue.nextAction
            insights.any { it.type == InsightType.FREE_THROW } -> "Next session: keep your free throw routine the same in every set."
            else -> null
        }
    }
}
