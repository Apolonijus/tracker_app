package com.rokas.basketballtracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rokas.basketballtracker.domain.insights.FreeThrowInsightSummary
import com.rokas.basketballtracker.domain.insights.Insight
import com.rokas.basketballtracker.domain.insights.InsightGenerator
import com.rokas.basketballtracker.domain.insights.InsightInput
import com.rokas.basketballtracker.domain.insights.PeriodSummary
import com.rokas.basketballtracker.domain.insights.PeriodSummaryGenerator
import com.rokas.basketballtracker.domain.insights.SessionInsightSummary
import com.rokas.basketballtracker.domain.insights.ShotTypeInsightStat
import com.rokas.basketballtracker.domain.insights.ZoneInsightStat
import com.rokas.basketballtracker.data.BasketballRepository
import com.rokas.basketballtracker.data.BatchEntryWithType
import com.rokas.basketballtracker.data.SessionEntity
import com.rokas.basketballtracker.data.SessionSummary
import com.rokas.basketballtracker.data.ShotAttemptWithType
import com.rokas.basketballtracker.data.ShotTypeEntity
import com.rokas.basketballtracker.data.ShotTypeStat
import com.rokas.basketballtracker.data.ZoneStat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class AppTab {
    Sessions,
    Log,
    Stats
}

private const val FREE_THROW_X = 0.5f
private const val FREE_THROW_Y = 0.58f

data class TrackerUiState(
    val activeSession: SessionEntity? = null,
    val shotTypes: List<ShotTypeEntity> = emptyList(),
    val sessionSummaries: List<SessionSummary> = emptyList(),
    val currentAttempts: List<ShotAttemptWithType> = emptyList(),
    val currentStats: List<ShotTypeStat> = emptyList(),
    val currentBatchEntries: List<BatchEntryWithType> = emptyList(),
    val allAttempts: List<ShotAttemptWithType> = emptyList(),
    val fieldGoalAttempts: List<ShotAttemptWithType> = emptyList(),
    val exactFieldGoalAttempts: List<ShotAttemptWithType> = emptyList(),
    val overallShotStats: List<ShotTypeStat> = emptyList(),
    val shotTypeTrendStats: List<ShotTypeTrendStat> = emptyList(),
    val zoneStats: List<ZoneStat> = emptyList(),
    val latestWindowInsights: List<Insight> = emptyList(),
    val longTermInsights: List<Insight> = emptyList(),
    val nextSessionFocus: Insight? = null,
    val trainingReport: PeriodSummary? = null,
    val freeThrowStats: FreeThrowStats = FreeThrowStats(),
    val bestSession: SessionSummary? = null,
    val recentSessions: List<SessionSummary> = emptyList(),
    val selectedSessionId: Long? = null,
    val selectedSession: SessionEntity? = null,
    val selectedSessionBatches: List<BatchEntryWithType> = emptyList(),
    val customShotTypeDraft: String = "",
    val selectedTab: AppTab = AppTab.Log
)

data class FreeThrowSessionStat(
    val sessionId: Long,
    val sessionName: String,
    val startedAt: Long,
    val attempts: Int,
    val makes: Int
)

data class FreeThrowStats(
    val allTimeAttempts: Int = 0,
    val allTimeMakes: Int = 0,
    val lastFiveAttempts: Int = 0,
    val lastFiveMakes: Int = 0,
    val trendDeltaPct: Int = 0,
    val recentSessions: List<FreeThrowSessionStat> = emptyList()
)

data class ShotTypeTrendStat(
    val shotTypeName: String,
    val allTimeAttempts: Int,
    val allTimeMakes: Int,
    val lastFiveAttempts: Int,
    val lastFiveMakes: Int,
    val trendDeltaPct: Int
)

private data class RepositoryCoreState(
    val activeSession: SessionEntity?,
    val shotTypes: List<ShotTypeEntity>,
    val sessionSummaries: List<SessionSummary>,
    val selectedSession: SessionEntity?,
    val selectedSessionId: Long?
)

private data class RepositoryMetricsState(
    val currentAttempts: List<ShotAttemptWithType>,
    val currentStats: List<ShotTypeStat>,
    val currentBatchEntries: List<BatchEntryWithType>,
    val allAttempts: List<ShotAttemptWithType>,
    val selectedSessionBatches: List<BatchEntryWithType>
)

@OptIn(ExperimentalCoroutinesApi::class)
class BasketballTrackerViewModel(
    private val repository: BasketballRepository
) : ViewModel() {
    private val insightGenerator = InsightGenerator()
    private val periodSummaryGenerator = PeriodSummaryGenerator(insightGenerator)
    private val customShotTypeDraft = MutableStateFlow("")
    private val selectedTab = MutableStateFlow(AppTab.Log)
    private val selectedSessionId = MutableStateFlow<Long?>(null)

    private val activeSession = repository.activeSession
    private val shotTypes = repository.shotTypes
    private val sessionSummaries = repository.sessionSummaries
    private val allAttempts = repository.allAttempts

    private val currentAttempts = activeSession.flatMapLatest { session ->
        if (session == null) flowOf(emptyList()) else repository.attemptsForSession(session.id)
    }

    private val currentStats = activeSession.flatMapLatest { session ->
        if (session == null) flowOf(emptyList()) else repository.shotTypeStats(session.id)
    }

    private val currentBatchEntries = activeSession.flatMapLatest { session ->
        if (session == null) flowOf(emptyList()) else repository.batchEntriesForSession(session.id)
    }

    private val selectedSession = selectedSessionId.flatMapLatest { sessionId ->
        if (sessionId == null) flowOf(null) else repository.session(sessionId)
    }

    private val selectedSessionBatches = selectedSessionId.flatMapLatest { sessionId ->
        if (sessionId == null) flowOf(emptyList()) else repository.batchEntriesForSession(sessionId)
    }

    private val repositoryCore = combine(
        activeSession,
        shotTypes,
        sessionSummaries,
        selectedSession,
        selectedSessionId
    ) { active, types, summaries, detailSession, detailSessionId ->
        RepositoryCoreState(
            activeSession = active,
            shotTypes = types,
            sessionSummaries = summaries,
            selectedSession = detailSession,
            selectedSessionId = detailSessionId
        )
    }

    private val repositoryMetrics = combine(
        currentAttempts,
        currentStats,
        currentBatchEntries,
        allAttempts,
        selectedSessionBatches
    ) { attempts, stats, batchEntries, everyAttempt, detailBatches ->
        RepositoryMetricsState(
            currentAttempts = attempts,
            currentStats = stats,
            currentBatchEntries = batchEntries,
            allAttempts = everyAttempt,
            selectedSessionBatches = detailBatches
        )
    }

    private val repositoryState = combine(
        repositoryCore,
        repositoryMetrics
    ) { core, metrics ->
        val fieldGoalAttempts = metrics.allAttempts.filterNot { TrackerAnalytics.isFreeThrow(it.shotTypeName) }
        val exactFieldGoalAttempts = fieldGoalAttempts.filter { it.isExact }
        val insightInput = buildInsightInput(
            summaries = core.sessionSummaries,
            fieldGoalAttempts = fieldGoalAttempts,
            allAttempts = metrics.allAttempts
        )
        val latestWindowInsights = insightGenerator.generateLatestWindow(insightInput)
        val longTermInsights = insightGenerator.generateLongTerm(insightInput)
        val nextSessionFocus = insightGenerator.selectNextSessionFocus(
            latestWindowInsights = latestWindowInsights,
            longTermInsights = longTermInsights
        )
        TrackerUiState(
            activeSession = core.activeSession,
            shotTypes = core.shotTypes,
            sessionSummaries = core.sessionSummaries,
            currentAttempts = metrics.currentAttempts,
            currentStats = metrics.currentStats,
            currentBatchEntries = metrics.currentBatchEntries,
            allAttempts = metrics.allAttempts,
            fieldGoalAttempts = fieldGoalAttempts,
            exactFieldGoalAttempts = exactFieldGoalAttempts,
            overallShotStats = TrackerAnalytics.buildOverallShotStats(fieldGoalAttempts),
            shotTypeTrendStats = TrackerAnalytics.buildShotTypeTrendStats(fieldGoalAttempts, core.sessionSummaries),
            zoneStats = TrackerAnalytics.buildZoneStats(fieldGoalAttempts),
            latestWindowInsights = latestWindowInsights,
            longTermInsights = longTermInsights,
            nextSessionFocus = nextSessionFocus,
            trainingReport = periodSummaryGenerator.generateTrainingReport(
                input = insightInput,
                latestWindowInsights = latestWindowInsights,
                longTermInsights = longTermInsights,
                nextSessionFocus = nextSessionFocus
            ),
            freeThrowStats = TrackerAnalytics.buildFreeThrowStats(metrics.allAttempts, core.sessionSummaries),
            bestSession = core.sessionSummaries.filter { it.attempts > 0 }
                .maxWithOrNull(compareBy<SessionSummary> { TrackerAnalytics.ratio(it) }.thenBy { it.attempts }),
            recentSessions = core.sessionSummaries.take(5),
            selectedSessionId = core.selectedSessionId,
            selectedSession = core.selectedSession,
            selectedSessionBatches = metrics.selectedSessionBatches
        )
    }

    private val selectionState = combine(
        customShotTypeDraft,
        selectedTab
    ) { customDraft, tab ->
        TrackerUiState(
            customShotTypeDraft = customDraft,
            selectedTab = tab
        )
    }

    val uiState: StateFlow<TrackerUiState> = combine(
        repositoryState,
        selectionState
    ) { repositoryUi, selectionUi ->
        repositoryUi.copy(
            customShotTypeDraft = selectionUi.customShotTypeDraft,
            selectedTab = selectionUi.selectedTab
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrackerUiState())

    init {
        viewModelScope.launch {
            repository.ensureDefaultShotTypes()
        }
    }

    fun updateSelectedTab(tab: AppTab) {
        selectedTab.value = tab
    }

    fun openSessionDetail(sessionId: Long) {
        selectedSessionId.value = sessionId
        selectedTab.value = AppTab.Sessions
    }

    fun closeSessionDetail() {
        selectedSessionId.value = null
    }

    fun updateCustomShotTypeDraft(value: String) {
        customShotTypeDraft.value = value
    }

    fun addCustomShotType() {
        val name = customShotTypeDraft.value.trim()
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addShotType(name)
            customShotTypeDraft.value = ""
        }
    }

    fun startSession(startedAt: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.startSession(
                defaultSessionName(uiState.value.sessionSummaries, startedAt),
                startedAt
            )
            selectedTab.value = AppTab.Log
        }
    }

    fun endSession(note: String = "") {
        val sessionId = uiState.value.activeSession?.id ?: return
        viewModelScope.launch {
            if (uiState.value.currentAttempts.isEmpty()) {
                repository.deleteSession(sessionId)
            } else {
                repository.endSession(sessionId, note)
            }
            selectedTab.value = AppTab.Sessions
        }
    }

    fun logZoneBatch(
        shotTypeName: String,
        attempts: Int,
        makes: Int,
        x: Float,
        y: Float
    ) {
        val sessionId = uiState.value.activeSession?.id ?: return
        val zone = zoneAt(x, y) ?: return
        val anchor = zoneAnchor(zone.label)
        viewModelScope.launch {
            val shotTypeId = repository.getOrCreateShotTypeId(shotTypeName)
            repository.logShotsBatch(
                sessionId = sessionId,
                shotTypeId = shotTypeId,
                zoneName = zone.label,
                makes = makes,
                attempts = attempts,
                isExact = false,
                x = anchor.first,
                y = anchor.second,
                distanceFeet = estimateDistanceFeet(anchor.first, anchor.second)
            )
        }
    }

    fun logExactBatch(
        shotTypeName: String,
        attempts: Int,
        makes: Int,
        x: Float,
        y: Float
    ) {
        val sessionId = uiState.value.activeSession?.id ?: return
        val zone = zoneAt(x, y) ?: return
        viewModelScope.launch {
            val shotTypeId = repository.getOrCreateShotTypeId(shotTypeName)
            repository.logShotsBatch(
                sessionId = sessionId,
                shotTypeId = shotTypeId,
                zoneName = zone.label,
                makes = makes,
                attempts = attempts,
                isExact = true,
                x = x,
                y = y,
                distanceFeet = estimateDistanceFeet(x, y)
            )
        }
    }

    fun logFreeThrows(attempts: Int, makes: Int) {
        logZoneBatch(
            shotTypeName = "Free Throw",
            attempts = attempts,
            makes = makes,
            x = FREE_THROW_X,
            y = FREE_THROW_Y
        )
    }

    fun renameSelectedSession(name: String) {
        val sessionId = uiState.value.selectedSessionId ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updateSessionName(sessionId, name)
        }
    }

    fun updateSelectedSessionDate(newStartedAt: Long) {
        val session = uiState.value.selectedSession ?: return
        viewModelScope.launch {
            val delta = newStartedAt - session.startedAt
            repository.updateSessionMetadata(
                sessionId = session.id,
                startedAt = newStartedAt,
                endedAt = session.endedAt?.plus(delta),
                note = session.note
            )
        }
    }

    fun updateSelectedSessionNote(note: String) {
        val sessionId = uiState.value.selectedSessionId ?: return
        viewModelScope.launch {
            repository.updateSessionNote(sessionId, note)
        }
    }

    fun deleteActiveSession() {
        val sessionId = uiState.value.activeSession?.id ?: return
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            selectedTab.value = AppTab.Log
        }
    }

    fun deleteSelectedSession() {
        val sessionId = uiState.value.selectedSessionId ?: return
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            selectedSessionId.value = null
            if (selectedTab.value != AppTab.Sessions) {
                selectedTab.value = AppTab.Sessions
            }
        }
    }

    fun updateBatchEntry(
        batchEntryId: Long,
        shotTypeName: String,
        zoneName: String,
        attempts: Int,
        makes: Int,
        x: Float,
        y: Float
    ) {
        val sessionId = uiState.value.selectedSessionId ?: return
        val existingBatch = uiState.value.selectedSessionBatches.firstOrNull { it.id == batchEntryId } ?: return
        val isExact = existingBatch.isExact
        val storedPosition = if (isExact) {
            x to y
        } else {
            zoneAnchor(zoneName)
        }
        viewModelScope.launch {
            repository.updateBatchEntry(
                batchEntryId = batchEntryId,
                shotTypeName = shotTypeName,
                zoneName = zoneName,
                attempts = attempts,
                makes = makes,
                isExact = isExact,
                sessionId = sessionId,
                x = storedPosition.first,
                y = storedPosition.second,
                distanceFeet = estimateDistanceFeet(storedPosition.first, storedPosition.second)
            )
        }
    }

    fun addBatchEntryToSelectedSession(
        shotTypeName: String,
        attempts: Int,
        makes: Int,
        x: Float,
        y: Float
    ) {
        val sessionId = uiState.value.selectedSessionId ?: return
        val zone = zoneAt(x, y) ?: return
        val anchor = zoneAnchor(zone.label)
        viewModelScope.launch {
            val shotTypeId = repository.getOrCreateShotTypeId(shotTypeName)
            repository.logShotsBatch(
                sessionId = sessionId,
                shotTypeId = shotTypeId,
                zoneName = zone.label,
                makes = makes,
                attempts = attempts,
                isExact = false,
                x = anchor.first,
                y = anchor.second,
                distanceFeet = estimateDistanceFeet(anchor.first, anchor.second)
            )
        }
    }

    fun deleteBatchEntry(batchEntryId: Long) {
        viewModelScope.launch {
            repository.deleteBatchEntry(batchEntryId)
        }
    }

    fun undoLastBatchInActiveSession() {
        val lastBatchId = uiState.value.currentBatchEntries.firstOrNull()?.id ?: return
        viewModelScope.launch {
            repository.deleteBatchEntry(lastBatchId)
        }
    }

    fun undoLastBatchInSelectedSession() {
        val lastBatchId = uiState.value.selectedSessionBatches.firstOrNull()?.id ?: return
        viewModelScope.launch {
            repository.deleteBatchEntry(lastBatchId)
        }
    }

    private fun estimateDistanceFeet(x: Float, y: Float): Int {
        val hoopX = 0.5f
        val hoopY = 0.92f
        val dx = (x - hoopX) * 50f
        val dy = (hoopY - y) * 47f
        return sqrt(dx * dx + dy * dy).roundToInt().coerceAtLeast(1)
    }

    private fun zoneAnchor(zoneName: String): Pair<Float, Float> {
        return when (zoneName) {
            "Paint" -> 0.5f to 0.73f
            "Right Baseline Mid" -> 0.18f to 0.73f
            "Right Elbow" -> 0.18f to 0.47f
            "Free Throw Area" -> 0.5f to 0.42f
            "Left Elbow" -> 0.82f to 0.47f
            "Left Baseline Mid" -> 0.82f to 0.73f
            "Right Corner 3" -> 0.08f to 0.76f
            "Right Wing 3" -> 0.14f to 0.42f
            "Top 3" -> 0.5f to 0.29f
            "Left Wing 3" -> 0.86f to 0.42f
            "Left Corner 3" -> 0.92f to 0.76f
            "Half-Court Shot" -> 0.5f to 0.08f
            else -> 0.5f to 0.5f
        }
    }

    private fun buildInsightInput(
        summaries: List<SessionSummary>,
        fieldGoalAttempts: List<ShotAttemptWithType>,
        allAttempts: List<ShotAttemptWithType>
    ): InsightInput {
        val summaryById = summaries.associateBy { it.id }
        val allSessions = fieldGoalAttempts
            .groupBy { it.sessionId }
            .mapNotNull { (sessionId, attempts) ->
                val summary = summaryById[sessionId] ?: return@mapNotNull null
                val made = attempts.count { it.made }
                val total = attempts.size
                SessionInsightSummary(
                    sessionId = sessionId,
                    startedAt = summary.startedAt,
                    endedAt = summary.endedAt,
                    totalAttempts = total,
                    madeAttempts = made,
                    accuracy = if (total == 0) 0.0 else made.toDouble() / total.toDouble() * 100.0
                )
            }
            .sortedByDescending { it.startedAt }

        val referenceTime = allSessions.maxOfOrNull { it.startedAt } ?: 0L
        val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L
        val recentSessions = allSessions.filter {
            it.startedAt <= referenceTime && it.startedAt > referenceTime - sevenDaysMs
        }
        val previousSessions = allSessions.filter {
            it.startedAt <= referenceTime - sevenDaysMs &&
                it.startedAt > referenceTime - (sevenDaysMs * 2L)
        }

        val recentSessionIds = recentSessions.map { it.sessionId }.toSet()
        val recentAttempts = fieldGoalAttempts.filter { it.sessionId in recentSessionIds }

        val zoneStats = fieldGoalAttempts
            .groupBy { classifyZoneLabel(it.x, it.y) }
            .map { (zoneName, attempts) ->
                val made = attempts.count { it.made }
                ZoneInsightStat(
                    zone = zoneName,
                    attempts = attempts.size,
                    made = made,
                    accuracy = if (attempts.isEmpty()) 0.0 else made.toDouble() / attempts.size.toDouble() * 100.0
                )
            }
            .sortedByDescending { it.attempts }

        val recentZoneStats = recentAttempts
            .groupBy { classifyZoneLabel(it.x, it.y) }
            .map { (zoneName, attempts) ->
                val made = attempts.count { it.made }
                ZoneInsightStat(
                    zone = zoneName,
                    attempts = attempts.size,
                    made = made,
                    accuracy = if (attempts.isEmpty()) 0.0 else made.toDouble() / attempts.size.toDouble() * 100.0
                )
            }
            .sortedByDescending { it.attempts }

        val shotTypeStats = fieldGoalAttempts
            .groupBy { it.shotTypeName }
            .map { (shotTypeName, attempts) ->
                val made = attempts.count { it.made }
                ShotTypeInsightStat(
                    shotType = shotTypeName,
                    attempts = attempts.size,
                    made = made,
                    accuracy = if (attempts.isEmpty()) 0.0 else made.toDouble() / attempts.size.toDouble() * 100.0
                )
            }
            .sortedByDescending { it.attempts }

        val freeThrowSummaries = allAttempts
            .filter { TrackerAnalytics.isFreeThrow(it.shotTypeName) }
            .groupBy { it.sessionId }
            .mapNotNull { (sessionId, attempts) ->
                val summary = summaryById[sessionId] ?: return@mapNotNull null
                val made = attempts.count { it.made }
                val total = attempts.size
                FreeThrowInsightSummary(
                    sessionId = summary.id,
                    attempts = total,
                    made = made,
                    accuracy = if (total == 0) 0.0 else made.toDouble() / total.toDouble() * 100.0
                )
            }
            .sortedByDescending { summary ->
                summaryById[summary.sessionId]?.startedAt ?: 0L
            }

        return InsightInput(
            allSessions = allSessions,
            recentSessions = recentSessions,
            previousSessions = previousSessions,
            zoneStats = zoneStats,
            recentZoneStats = recentZoneStats,
            shotTypeStats = shotTypeStats,
            freeThrowSummaries = freeThrowSummaries,
            totalAttempts = fieldGoalAttempts.size,
            overallAccuracy = attemptAccuracy(fieldGoalAttempts),
            recentAccuracy = recentSessions.takeIf { it.isNotEmpty() }?.sessionWeightedAccuracy(),
            previousAccuracy = previousSessions.takeIf { it.isNotEmpty() }?.sessionWeightedAccuracy()
        )
    }

    private fun attemptAccuracy(attempts: List<ShotAttemptWithType>): Double {
        if (attempts.isEmpty()) return 0.0
        val made = attempts.count { it.made }
        return made.toDouble() / attempts.size.toDouble() * 100.0
    }

    private fun List<SessionInsightSummary>.sessionWeightedAccuracy(): Double {
        val totalAttempts = sumOf { it.totalAttempts }
        if (totalAttempts == 0) return 0.0
        val madeAttempts = sumOf { it.madeAttempts }
        return madeAttempts.toDouble() / totalAttempts.toDouble() * 100.0
    }

    private fun defaultSessionName(summaries: List<SessionSummary>, startedAt: Long): String {
        val formatter = SimpleDateFormat("MM-dd", Locale.getDefault())
        val baseName = "Session of ${formatter.format(Date(startedAt))}"
        val usedNumbers = summaries.mapNotNull { summary ->
            when {
                summary.name == baseName -> 1
                summary.name.startsWith("$baseName #") -> {
                    summary.name.removePrefix("$baseName #").toIntOrNull()
                }
                else -> null
            }
        }.toSet()

        if (1 !in usedNumbers) return baseName

        var suffix = 2
        while (suffix in usedNumbers) {
            suffix++
        }
        return "$baseName #$suffix"
    }
}

class BasketballTrackerViewModelFactory(
    private val repository: BasketballRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BasketballTrackerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BasketballTrackerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
