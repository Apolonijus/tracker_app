package com.rokas.basketballtracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StatsScreenContent(state: TrackerUiState) {
    var statsMapMode by remember { mutableStateOf(StatsMapMode.Zone) }
    var shotCloudMode by remember { mutableStateOf(ShotCloudMode.Volume) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    PremiumHero(
                        title = tr("Premium-style stats", "Issami statistika"),
                        subtitle = tr(
                            "See your total percentages, zone efficiency, best session, and recent training trend at a glance.",
                            "Vienu zvilgsniu matykite bendrus procentus, zonu efektyvuma, geriausia sesija ir naujausia forma."
                        )
                    )
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    SmartInsightsCard(
                        latestWindowInsights = state.latestWindowInsights,
                        longTermInsights = state.longTermInsights,
                        nextSessionFocus = state.nextSessionFocus,
                        trainingReport = state.trainingReport
                    )
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    ShotTypeTrendTableCard(state.shotTypeTrendStats)
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    OverallStatsCard(state.overallShotStats)
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    FormSnapshotCard(state.recentSessions)
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    ZoneHighlightsCard(state.zoneStats)
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    StatsMapCard(
                        zoneStats = state.zoneStats,
                        attempts = state.exactFieldGoalAttempts,
                        statsMapMode = statsMapMode,
                        onStatsMapModeChange = { statsMapMode = it },
                        shotCloudMode = shotCloudMode,
                        onShotCloudModeChange = { shotCloudMode = it }
                    )
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    FreeThrowStatsCard(state.freeThrowStats)
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    ZoneStatsCard(state.zoneStats)
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    BestSessionCard(state.bestSession)
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                    RecentSessionsCard(state.recentSessions)
                }
            }
        }
    }
}
