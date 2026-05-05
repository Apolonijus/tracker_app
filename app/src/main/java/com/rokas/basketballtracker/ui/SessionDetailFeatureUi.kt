package com.rokas.basketballtracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun SessionDetailTab(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    val session = state.selectedSession ?: return
    var renameDraft by remember(session.id) { mutableStateOf(session.name) }
    var sessionDateDraft by remember(session.id, session.startedAt) { mutableStateOf(session.startedAt) }
    var noteDraft by remember(session.id, session.note) { mutableStateOf(session.note.orEmpty()) }
    var editingBatch by remember { mutableStateOf<com.rokas.basketballtracker.data.BatchEntryWithType?>(null) }
    var showDeleteSessionDialog by remember(session.id) { mutableStateOf(false) }
    var addingBatch by remember(session.id) { mutableStateOf(false) }
    var pendingAddedZone by remember(session.id) { mutableStateOf<ZoneTap?>(null) }
    var pendingMapMarker by remember(session.id) { mutableStateOf<CourtMarker?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = viewModel::closeSessionDetail) {
                            Text(tr("Back", "Atgal"))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Session Detail", "Sesijos perziura"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedTextField(
                        value = renameDraft,
                        onValueChange = { renameDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr("Session name", "Sesijos pavadinimas")) },
                        singleLine = true
                    )
                    DateSelectorRow(
                        label = tr("Session date", "Sesijos data"),
                        timestamp = sessionDateDraft,
                        onDateSelected = {
                            sessionDateDraft = it
                            viewModel.updateSelectedSessionDate(it)
                        }
                    )
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr("Session note", "Sesijos pastaba")) },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                        minLines = 2
                    )
                    Button(
                        onClick = { viewModel.renameSelectedSession(renameDraft) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
                    ) {
                        Text(tr("Save Session Name", "Issaugoti pavadinima"), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.updateSelectedSessionNote(noteDraft) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4B2216),
                            contentColor = Color(0xFFFFD6C9)
                        )
                    ) {
                        Text(tr("Save Note", "Issaugoti pastaba"), fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { showDeleteSessionDialog = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(tr("Delete Session", "Istrinti sesija"), color = Color(0xFFFFA68B), fontWeight = FontWeight.Bold)
                    }
                    Text(formatDate(sessionDateDraft), color = TextMuted)
                }
            }
        }
        if (state.selectedSessionBatches.isNotEmpty()) {
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("Editing Tools", "Redagavimo irankiai"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text(tr("Add a missing spot, retap an existing one, or undo the latest batch quickly.", "Pridekite pamirsta taska, perzymekite esama vieta arba greitai atsaukite paskutini irasa."), color = TextMuted)
                        }
                        Spacer(Modifier.width(12.dp))
                        TextButton(onClick = viewModel::undoLastBatchInSelectedSession) {
                            Text(tr("Undo Last", "Atsaukti paskutini"), color = Color(0xFFFFC56E), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            StatsListCard(
                tr("Session Breakdown", "Sesijos santrauka"),
                state.selectedSessionBatches
                    .groupBy { it.shotTypeName }
                    .map { (name, entries) -> Triple(name, entries.sumOf { it.attempts }, entries.sumOf { it.makes }) }
            )
        }
        item {
            SessionShotMapCard(
                batches = state.selectedSessionBatches,
                addingBatch = addingBatch,
                marker = pendingMapMarker,
                onToggleAdd = {
                    addingBatch = !addingBatch
                    if (!addingBatch) {
                        pendingAddedZone = null
                        pendingMapMarker = null
                    }
                },
                onCourtTap = { zoneTap ->
                    if (addingBatch) {
                        pendingAddedZone = zoneTap
                        pendingMapMarker = CourtMarker(zoneTap.x, zoneTap.y)
                    }
                }
            )
        }
        item {
            GlassCard {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(tr("Logged Batches", "Issaugotos serijos"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    if (state.selectedSessionBatches.isEmpty()) {
                        Text(tr("No batch entries in this session.", "Sioje sesijoje dar nera seriju."), color = TextMuted)
                    } else {
                        state.selectedSessionBatches.forEach { batch ->
                            BatchEntryRow(
                                batch = batch,
                                onEdit = { editingBatch = batch },
                                onDelete = { viewModel.deleteBatchEntry(batch.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    editingBatch?.let { batch ->
        EditBatchDialog(
            batch = batch,
            shotTypes = state.shotTypes,
            onDismiss = { editingBatch = null },
            onSave = { shotTypeName, zoneName, attempts, makes, x, y ->
                viewModel.updateBatchEntry(
                    batchEntryId = batch.id,
                    shotTypeName = shotTypeName,
                    zoneName = zoneName,
                    attempts = attempts,
                    makes = makes,
                    x = x,
                    y = y
                )
                editingBatch = null
            }
        )
    }

    pendingAddedZone?.let { zone ->
        BatchEntryDialog(
            title = localizeZoneName(zone.zone.label, LocalAppLanguage.current),
            subtitle = tr("Add new", "Prideti nauja") + " " + localizeShotType(zone.zone.shotTypeName, LocalAppLanguage.current) + " " + tr("batch", "serija"),
            onDismiss = {
                pendingAddedZone = null
                pendingMapMarker = null
            },
            onSave = { attempts, makes ->
                viewModel.addBatchEntryToSelectedSession(
                    shotTypeName = zone.zone.shotTypeName,
                    attempts = attempts,
                    makes = makes,
                    x = zone.x,
                    y = zone.y
                )
                pendingAddedZone = null
                pendingMapMarker = null
                addingBatch = false
            }
        )
    }

    if (showDeleteSessionDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteSessionDialog = false },
            title = { Text(tr("Delete session?", "Istrinti sesija?")) },
            text = {
                Text(
                    tr("This will permanently remove", "Tai negriztamai istrins") + " ${session.name} " + tr("and all of its logged batches.", "ir visas jos issaugotas serijas."),
                    color = TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteSessionDialog = false
                        viewModel.deleteSelectedSession()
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
                TextButton(onClick = { showDeleteSessionDialog = false }) {
                    Text(tr("Cancel", "Atsaukti"))
                }
            }
        )
    }
}
