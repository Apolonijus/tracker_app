package com.rokas.basketballtracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun LogStartTab(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    var selectedStartDate by remember { mutableStateOf(System.currentTimeMillis()) }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PremiumHero(
                title = tr("Start a new session", "Pradekite nauja sesija"),
                subtitle = tr(
                    "Jump straight into the court logger, track zones, and keep your reps organized.",
                    "Greitai pradekite zymeti metimus aiksteleje, sekite zonas ir tvarkingai saugokite rezultatus."
                )
            )
        }
        item {
            GlassCard {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(tr("Ready to train", "Pasiruose treniruotei"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(tr("Tap below to open a fresh session. The middle tab will always bring you back to the active logger.", "Spauskite zemiau, kad atidarytumete nauja sesija. Vidurinis skirtukas visada grazins i aktyvu zymejima."), color = TextMuted)
                    DateSelectorRow(
                        label = tr("Session date", "Sesijos data"),
                        timestamp = selectedStartDate,
                        onDateSelected = { selectedStartDate = it }
                    )
                    Button(
                        onClick = { viewModel.startSession(selectedStartDate) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF6D3B3),
                            contentColor = Color(0xFF2C150D)
                        )
                    ) {
                        Icon(Icons.Outlined.SportsBasketball, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Start Session", "Pradeti sesija"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { ShotTypeEditorCard(state, viewModel) }
    }
}

@Composable
internal fun ActiveSessionTab(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    var exactMode by remember { mutableStateOf(false) }
    var pendingZone by remember { mutableStateOf<ZoneTap?>(null) }
    var pendingExactSpot by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var showFreeThrowDialog by remember { mutableStateOf(false) }
    var showEndSessionDialog by remember { mutableStateOf(false) }
    var showDeleteActiveSessionDialog by remember { mutableStateOf(false) }
    var customExactType by remember { mutableStateOf<String?>(null) }
    var marker by remember { mutableStateOf<CourtMarker?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SessionHeaderCard(state.currentAttempts.size, { showEndSessionDialog = true }, exactMode) { exactMode = !exactMode } }
        item { FreeThrowCard { showFreeThrowDialog = true } }
        item {
            SessionCourt(
                exactMode = exactMode,
                marker = marker,
                onZoneClick = {
                    marker = CourtMarker(it.x, it.y)
                    pendingZone = it
                },
                onExactSpotClick = { x, y ->
                    marker = CourtMarker(x, y)
                    pendingExactSpot = x to y
                }
            )
        }
        item { CurrentSessionStatsCard(state.currentStats) }
        item {
            ActiveSessionBatchesCard(
                batches = state.currentBatchEntries,
                onDelete = viewModel::deleteBatchEntry,
                onDeleteSession = { showDeleteActiveSessionDialog = true }
            )
        }
    }

    pendingZone?.let { zone ->
        BatchEntryDialog(
            title = zone.zone.label,
            subtitle = zone.zone.shotTypeName,
            onDismiss = { pendingZone = null; marker = null },
            onSave = { attempts, makes ->
                viewModel.logZoneBatch(zone.zone.shotTypeName, attempts, makes, zone.x, zone.y)
                pendingZone = null
                marker = null
            }
        )
    }

    if (showFreeThrowDialog) {
        BatchEntryDialog(
            title = tr("Free Throws", "Baudos"),
            subtitle = tr("Separate option", "Atskiras pasirinkimas"),
            onDismiss = { showFreeThrowDialog = false },
            onSave = { attempts, makes ->
                viewModel.logFreeThrows(attempts, makes)
                showFreeThrowDialog = false
            }
        )
    }

    pendingExactSpot?.let { (x, y) ->
        ExactSpotDialog(
            shotTypes = state.shotTypes,
            selectedCustom = customExactType,
            onSelectedCustomChange = { customExactType = it },
            onDismiss = { pendingExactSpot = null; marker = null },
            onSave = { shotTypeName, attempts, makes ->
                viewModel.logExactBatch(shotTypeName, attempts, makes, x, y)
                pendingExactSpot = null
                marker = null
            }
        )
    }

    if (showEndSessionDialog) {
        EndSessionDialog(
            onDismiss = { showEndSessionDialog = false },
            onSave = { note ->
                showEndSessionDialog = false
                viewModel.endSession(note)
            }
        )
    }

    if (showDeleteActiveSessionDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteActiveSessionDialog = false },
            title = { Text(tr("Delete current session?", "Istrinti dabartine sesija?")) },
            text = {
                Text(
                    tr("This will remove the whole active session and all shots you logged in it.", "Tai istrins visa aktyvia sesija ir visus joje pazymetus metimus."),
                    color = TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteActiveSessionDialog = false
                        viewModel.deleteActiveSession()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD94C35),
                        contentColor = Color.White
                    )
                ) {
                    Text(tr("Delete", "Istrinti"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteActiveSessionDialog = false }) {
                    Text(tr("Cancel", "Atsaukti"))
                }
            }
        )
    }
}
