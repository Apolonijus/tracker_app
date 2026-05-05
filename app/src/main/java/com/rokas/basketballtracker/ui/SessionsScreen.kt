package com.rokas.basketballtracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SessionsScreenContent(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    if (state.selectedSessionId != null && state.selectedSession != null) {
        SessionDetailTab(state, viewModel)
        return
    }

    var notePreviewSession by remember { mutableStateOf<com.rokas.basketballtracker.data.SessionSummary?>(null) }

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
                        title = tr("Your training archive", "Jusu treniruociu archyvas"),
                        subtitle = tr(
                            "Review every workout, compare percentages, and keep a clean history of your reps.",
                            "Perziurekite kiekviena treniruote, lyginkite procentus ir laikykite tvarkinga metimu istorija."
                        )
                    )
                }
            }
        }
        if (state.sessionSummaries.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                        EmptyStateCard(
                            tr("No sessions yet", "Sesiju dar nera"),
                            tr("Your completed workouts will appear here once you finish a session.", "Baigtos treniruotes cia atsiras, kai uzbaigsite sesija.")
                        )
                    }
                }
            }
        } else {
            items(state.sessionSummaries) { session ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
                        SessionHistoryCard(
                            session = session,
                            onOpen = { viewModel.openSessionDetail(session.id) },
                            onOpenNote = { notePreviewSession = session }
                        )
                    }
                }
            }
        }
    }

    notePreviewSession?.let { session ->
        SessionNoteDialog(
            sessionName = session.name,
            note = session.note.orEmpty(),
            onDismiss = { notePreviewSession = null }
        )
    }
}
