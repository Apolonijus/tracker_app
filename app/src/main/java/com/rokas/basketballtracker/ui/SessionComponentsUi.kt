package com.rokas.basketballtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokas.basketballtracker.R
import com.rokas.basketballtracker.data.BatchEntryWithType
import com.rokas.basketballtracker.data.SessionSummary
import com.rokas.basketballtracker.data.ShotAttemptWithType
import com.rokas.basketballtracker.data.ShotTypeEntity
import com.rokas.basketballtracker.data.ShotTypeStat

@Composable
internal fun SessionShotMapCard(
    batches: List<BatchEntryWithType>,
    addingBatch: Boolean,
    marker: CourtMarker?,
    onToggleAdd: () -> Unit,
    onCourtTap: (ZoneTap) -> Unit
) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Shot Map", "Metimu zemelapis"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Button(
                    onClick = onToggleAdd,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (addingBatch) Color(0xFFFFC56E) else Color(0xFFF6D3B3),
                        contentColor = Color(0xFF2C150D)
                    )
                ) {
                    Text(if (addingBatch) tr("Cancel Add", "Atsaukti pridejima") else tr("Add Spot", "Prideti taska"), fontWeight = FontWeight.Bold)
                }
            }
            Text(
                when {
                    addingBatch -> tr("Tap the court to add a new batch from that zone.", "Paspauskite aiksteleje, kad prideti nauja serija is tos zonos.")
                    batches.isEmpty() -> tr("Log shots in a session to see them placed on the court.", "Uzsisekite metimus sesijoje ir jie pasirodys aiksteleje.")
                    else -> tr("Each marker is a saved batch location. The number shows attempts from that spot.", "Kiekvienas taskas rodo issaugota serijos vieta. Skaicius rodo bandymu kieki is to tasko.")
                },
                color = TextMuted
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(283f / 198f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFFE8C383))
                    .border(1.dp, ZoneBorder.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
            ) {
                Image(painter = painterResource(id = R.drawable.court_bw), contentDescription = "Saved shot map", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(addingBatch) {
                            if (addingBatch) {
                                detectTapGestures { offset ->
                                    val x = (offset.x / size.width).coerceIn(0.02f, 0.98f)
                                    val y = (offset.y / size.height).coerceIn(0.04f, 0.96f)
                                    zoneAt(x, y)?.let { onCourtTap(ZoneTap(it, x, y)) }
                                }
                            }
                        }
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    batches.forEach { batch ->
                        val cx = size.width * batch.x
                        val cy = size.height * batch.y
                        val accuracy = if (batch.attempts == 0) 0f else batch.makes.toFloat() / batch.attempts.toFloat()
                        val markerColor = when {
                            accuracy >= 0.6f -> Color(0xFF72E0B4)
                            accuracy >= 0.4f -> Color(0xFFFFC56E)
                            else -> Color(0xFFFF8A80)
                        }
                        drawCircle(color = Color(0xFF1D120E).copy(alpha = 0.42f), radius = 23f, center = Offset(cx + 2f, cy + 4f))
                        drawCircle(color = markerColor, radius = 21f, center = Offset(cx, cy))
                        drawCircle(color = Color.White.copy(alpha = 0.92f), radius = 21f, center = Offset(cx, cy), style = Stroke(width = 3f))
                    }
                    marker?.let {
                        val markerX = size.width * it.x
                        val markerY = size.height * it.y
                        drawCircle(color = Color.White.copy(alpha = 0.95f), radius = 18f, center = Offset(markerX, markerY), style = Stroke(width = 3f))
                        drawLine(color = Color(0xFFD62828), start = Offset(markerX - 12f, markerY - 12f), end = Offset(markerX + 12f, markerY + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                        drawLine(color = Color(0xFFD62828), start = Offset(markerX + 12f, markerY - 12f), end = Offset(markerX - 12f, markerY + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                    }
                }
                batches.forEach { batch ->
                    val ratio = if (batch.attempts == 0) 0 else batch.makes * 100 / batch.attempts
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(start = ((maxWidth * batch.x) - 18.dp).coerceAtLeast(0.dp), top = ((maxHeight * batch.y) - 18.dp).coerceAtLeast(0.dp)).size(36.dp),
                        shape = CircleShape,
                        color = Color.Transparent,
                        shadowElevation = 0.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = batch.attempts.toString(), color = Color(0xFF1B110D), fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(start = ((maxWidth * batch.x) + 16.dp).coerceAtLeast(0.dp), top = ((maxHeight * batch.y) - 8.dp).coerceAtLeast(0.dp)),
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF1A100C).copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, Hairline)
                    ) {
                        Text(text = "${batch.zoneName}  $ratio%", color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
internal fun SessionHeaderCard(shotCount: Int, onEnd: () -> Unit, exactMode: Boolean, onToggleMode: () -> Unit) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Active Session", "Aktyvi sesija"), color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(tr("Use zone mode for fast logging or exact mode when you want the precise shot spot.", "Naudokite zonu rezima greitam zymejimui arba tikslu rezima, kai reikia tikslios metimo vietos."), color = TextMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = exactMode,
                    onClick = onToggleMode,
                    label = { Text(if (exactMode) tr("Exact Spot", "Tikslus taskas") else tr("Zone Mode", "Zonu rezimas")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFFFC69B),
                        selectedLabelColor = Color(0xFF2C140D),
                        containerColor = Color.White.copy(alpha = 0.08f),
                        labelColor = Color.White
                    )
                )
                MiniPill(tr("Shots", "Metimai"), shotCount.toString())
            }
            Button(onClick = onEnd, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4B2216), contentColor = Color(0xFFFFD6C9))) {
                androidx.compose.material3.Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(tr("End Session", "Baigti sesija"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun FreeThrowCard(onOpen: () -> Unit) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Free Throws", "Baudos"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(tr("Quick entry outside the court map.", "Greitas ivedimas uz aiksteles zemelapio."), color = TextMuted)
            Button(onClick = onOpen, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text(tr("Log", "Zymeti"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun SessionCourt(exactMode: Boolean, marker: CourtMarker?, onZoneClick: (ZoneTap) -> Unit, onExactSpotClick: (Float, Float) -> Unit) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(tr("Court", "Aikstele"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(if (exactMode) tr("Tap anywhere to log the exact spot.", "Paspauskite bet kur, kad pazymetumete tikslu taska.") else tr("Tap the court and the app classifies the zone automatically.", "Paspauskite aiksteleje ir programele automatiskai nustatys zona."), color = TextMuted)
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().aspectRatio(283f / 198f).clip(RoundedCornerShape(28.dp)).background(Color(0xFFE8C383)).border(1.dp, ZoneBorder.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
            ) {
                Image(painter = painterResource(id = R.drawable.court_bw), contentDescription = "Basketball court", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                Box(modifier = Modifier.fillMaxSize().pointerInput(exactMode) {
                    detectTapGestures { offset ->
                        val x = (offset.x / size.width).coerceIn(0.02f, 0.98f)
                        val y = (offset.y / size.height).coerceIn(0.04f, 0.96f)
                        if (exactMode) onExactSpotClick(x, y) else zoneAt(x, y)?.let { onZoneClick(ZoneTap(it, x, y)) }
                    }
                })
                marker?.let {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val markerX = size.width * it.x
                        val markerY = size.height * it.y
                        drawCircle(color = Color.White.copy(alpha = 0.9f), radius = 18f, center = Offset(markerX, markerY), style = Stroke(width = 3f))
                        drawLine(color = Color(0xFFD62828), start = Offset(markerX - 12f, markerY - 12f), end = Offset(markerX + 12f, markerY + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                        drawLine(color = Color(0xFFD62828), start = Offset(markerX + 12f, markerY - 12f), end = Offset(markerX - 12f, markerY + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}

@Composable
internal fun BatchEntryDialog(title: String, subtitle: String, onDismiss: () -> Unit, onSave: (attempts: Int, makes: Int) -> Unit) {
    var attempts by remember { mutableStateOf("10") }
    var makes by remember { mutableStateOf("7") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(subtitle, color = TextMuted)
                OutlinedTextField(value = attempts, onValueChange = { attempts = it.filter(Char::isDigit) }, label = { Text(tr("How many shot", "Kiek mesta")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = makes, onValueChange = { makes = it.filter(Char::isDigit) }, label = { Text(tr("How many made", "Kiek pataikyta")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                val attemptValue = attempts.toIntOrNull() ?: 0
                val makeValue = makes.toIntOrNull() ?: 0
                if (attemptValue > 0 && makeValue in 0..attemptValue) onSave(attemptValue, makeValue)
            }) { Text(tr("Save", "Issaugoti")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Atsaukti")) } }
    )
}

@Composable
internal fun EndSessionDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Finish Session", "Baigti sesija")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tr("Add an optional note for this workout. It will appear in your session history as a small sticker.", "Pridekite pasirenkama pastaba siai treniruotei. Ji bus matoma sesiju istorijoje kaip mazas lipdukas."), color = TextMuted)
                OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr("Session note", "Sesijos pastaba")) }, shape = RoundedCornerShape(18.dp), minLines = 3)
            }
        },
        confirmButton = { Button(onClick = { onSave(note) }) { Text(tr("Save & Finish", "Issaugoti ir baigti")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Atsaukti")) } }
    )
}

@Composable
internal fun ExactSpotDialog(shotTypes: List<ShotTypeEntity>, selectedCustom: String?, onSelectedCustomChange: (String?) -> Unit, onDismiss: () -> Unit, onSave: (shotTypeName: String, attempts: Int, makes: Int) -> Unit) {
    var attempts by remember { mutableStateOf("5") }
    var makes by remember { mutableStateOf("3") }
    var selectedType by remember { mutableStateOf(selectedCustom ?: shotTypes.firstOrNull()?.name.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Exact Spot Entry", "Tikslaus tasko irasas")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    shotTypes.forEach { type ->
                        FilterChip(selected = selectedType == type.name, onClick = { selectedType = type.name; onSelectedCustomChange(type.name) }, label = { Text(type.name) })
                    }
                }
                OutlinedTextField(value = attempts, onValueChange = { attempts = it.filter(Char::isDigit) }, label = { Text(tr("How many shot", "Kiek mesta")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = makes, onValueChange = { makes = it.filter(Char::isDigit) }, label = { Text(tr("How many made", "Kiek pataikyta")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                val attemptValue = attempts.toIntOrNull() ?: 0
                val makeValue = makes.toIntOrNull() ?: 0
                if (selectedType.isNotBlank() && attemptValue > 0 && makeValue in 0..attemptValue) onSave(selectedType, attemptValue, makeValue)
            }) { Text(tr("Save", "Issaugoti")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Atsaukti")) } }
    )
}

@Composable
internal fun ShotTypeEditorCard(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    val customTypes = state.shotTypes.filter { !it.isDefault && it.name != "Free Throw" }
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Custom Shot Types", "Pasirinkti metimu tipai"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(tr("Default types stay fixed. Add extra categories only when you need them.", "Numatytieji tipai lieka tie patys. Papildomas kategorijas pridekite tik kai ju reikia."), color = TextMuted)
            OutlinedTextField(value = state.customShotTypeDraft, onValueChange = viewModel::updateCustomShotTypeDraft, modifier = Modifier.fillMaxWidth(), label = { Text(tr("Add a custom shot type", "Prideti pasirinkta metimo tipa")) }, shape = RoundedCornerShape(18.dp), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            Button(onClick = viewModel::addCustomShotType, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                androidx.compose.material3.Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(tr("Save Custom Type", "Issaugoti tipa"), fontWeight = FontWeight.Bold)
            }
            if (customTypes.isEmpty()) {
                Text(tr("No custom shot types yet.", "Pasirinktu metimu tipu dar nera."), color = TextMuted)
            } else {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    customTypes.forEach { shotType ->
                        FilterChip(
                            selected = false,
                            onClick = {},
                            enabled = false,
                            label = { Text(shotType.name) },
                            leadingIcon = { androidx.compose.material3.Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                            colors = FilterChipDefaults.filterChipColors(
                                disabledContainerColor = Color.White.copy(alpha = 0.08f),
                                disabledLabelColor = Color.White,
                                disabledLeadingIconColor = Color(0xFFFFD3AE)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CurrentSessionStatsCard(stats: List<ShotTypeStat>) {
    StatsListCard(tr("Current Session", "Dabartine sesija"), stats.map { Triple(it.shotTypeName, it.attempts, it.makes) })
}

@Composable
internal fun ActiveSessionBatchesCard(batches: List<BatchEntryWithType>, onDelete: (Long) -> Unit, onDeleteSession: () -> Unit) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Session Shots", "Sesijos metimai"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(tr("See what you already logged in this session and remove a batch if needed.", "Matykite, ka jau uzfiksavote sioje sesijoje, ir jei reikia istrinkite serija."), color = TextMuted)
            if (batches.isEmpty()) {
                Text(tr("No shots logged yet.", "Metimu dar neuzfiksuota."), color = TextMuted)
            } else {
                batches.forEach { batch ->
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White.copy(alpha = 0.05f), border = BorderStroke(1.dp, Hairline)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${localizeZoneName(batch.zoneName, LocalAppLanguage.current)} - ${localizeShotType(batch.shotTypeName, LocalAppLanguage.current)}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("${batch.makes}/${batch.attempts} ${tr("made", "pataikyta")}", color = TextMuted)
                            }
                            Spacer(Modifier.width(12.dp))
                            TextButton(onClick = { onDelete(batch.id) }) {
                                Text(tr("Delete", "Istrinti"), color = Color(0xFFFFA68B), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                TextButton(onClick = onDeleteSession, modifier = Modifier.align(Alignment.End)) {
                    Text(tr("Delete Session", "Istrinti sesija"), color = Color(0xFFFFA68B), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun SessionHistoryCard(session: SessionSummary, onOpen: () -> Unit, onOpenNote: () -> Unit) {
    val percentage = if (session.attempts == 0) 0 else session.makes * 100 / session.attempts
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(session.name, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text(formatDate(session.startedAt), color = TextMuted, textAlign = TextAlign.Center)
            session.note?.takeIf { it.isNotBlank() }?.let {
                Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFFFD36E).copy(alpha = 0.10f), border = BorderStroke(1.dp, Color(0xFFFFD36E).copy(alpha = 0.28f)), onClick = onOpenNote) {
                    StickyNoteBadge()
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                MiniPill(tr("Makes", "Pataikyta"), session.makes.toString())
                MiniPill(tr("Attempts", "Bandymai"), session.attempts.toString())
                MiniPill("Pct", "$percentage%")
            }
            TextButton(onClick = onOpen) { Text(tr("Open Detail", "Atidaryti")) }
        }
    }
}

@Composable
internal fun BatchEntryRow(batch: BatchEntryWithType, onEdit: () -> Unit, onDelete: () -> Unit) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${localizeZoneName(batch.zoneName, LocalAppLanguage.current)} - ${localizeShotType(batch.shotTypeName, LocalAppLanguage.current)}", color = Color.White, fontWeight = FontWeight.Bold)
            Text("${batch.makes}/${batch.attempts} ${tr("made", "pataikyta")}", color = TextMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEdit, shape = RoundedCornerShape(14.dp)) { Text(tr("Edit", "Redaguoti")) }
                TextButton(onClick = onDelete) { Text(tr("Delete", "Istrinti")) }
            }
        }
    }
}

@Composable
internal fun EditBatchDialog(batch: BatchEntryWithType, shotTypes: List<ShotTypeEntity>, onDismiss: () -> Unit, onSave: (shotTypeName: String, zoneName: String, attempts: Int, makes: Int, x: Float, y: Float) -> Unit) {
    var selectedType by remember(batch.id) { mutableStateOf(batch.shotTypeName) }
    var zoneName by remember(batch.id) { mutableStateOf(batch.zoneName) }
    var attempts by remember(batch.id) { mutableStateOf(batch.attempts.toString()) }
    var makes by remember(batch.id) { mutableStateOf(batch.makes.toString()) }
    var x by remember(batch.id) { mutableStateOf(batch.x) }
    var y by remember(batch.id) { mutableStateOf(batch.y) }
    var retapMode by remember(batch.id) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Edit Batch", "Redaguoti serija")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    shotTypes.forEach { type ->
                        FilterChip(selected = selectedType == type.name, onClick = { selectedType = type.name }, label = { Text(type.name) })
                    }
                }
                TextButton(onClick = { retapMode = !retapMode }) {
                    Text(if (retapMode) tr("Cancel Retap", "Atsaukti perzymejima") else tr("Change Spot On Court", "Keisti vieta aiksteleje"))
                }
                if (retapMode) {
                    EditSpotCourt(marker = CourtMarker(x, y), onZoneTap = { zoneTap ->
                        x = zoneTap.x
                        y = zoneTap.y
                        zoneName = zoneTap.zone.label
                        if (selectedType != "Free Throw") selectedType = zoneTap.zone.shotTypeName
                    })
                }
                OutlinedTextField(value = zoneName, onValueChange = { zoneName = it }, label = { Text(tr("Zone name", "Zonos pavadinimas")) }, singleLine = true)
                OutlinedTextField(value = attempts, onValueChange = { attempts = it.filter(Char::isDigit) }, label = { Text(tr("Attempts", "Bandymai")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = makes, onValueChange = { makes = it.filter(Char::isDigit) }, label = { Text(tr("Makes", "Pataikyta")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                val attemptValue = attempts.toIntOrNull() ?: 0
                val makeValue = makes.toIntOrNull() ?: 0
                if (attemptValue > 0 && makeValue in 0..attemptValue) {
                    Text(tr("Current percentage", "Dabartinis procentas") + ": ${makeValue * 100 / attemptValue}%", color = TextMuted)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val attemptValue = attempts.toIntOrNull() ?: 0
                val makeValue = makes.toIntOrNull() ?: 0
                if (selectedType.isNotBlank() && zoneName.isNotBlank() && attemptValue > 0 && makeValue in 0..attemptValue) {
                    onSave(selectedType, zoneName, attemptValue, makeValue, x, y)
                }
            }) { Text(tr("Save", "Issaugoti")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Atsaukti")) } }
    )
}

@Composable
internal fun EditSpotCourt(marker: CourtMarker, onZoneTap: (ZoneTap) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().aspectRatio(283f / 198f).clip(RoundedCornerShape(20.dp)).background(Color(0xFFE8C383)).border(1.dp, ZoneBorder.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
    ) {
        Image(painter = painterResource(id = R.drawable.court_bw), contentDescription = "Retap court", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        Box(modifier = Modifier.fillMaxSize().pointerInput(Unit) {
            detectTapGestures { offset ->
                val x = (offset.x / size.width).coerceIn(0.02f, 0.98f)
                val y = (offset.y / size.height).coerceIn(0.04f, 0.96f)
                zoneAt(x, y)?.let { onZoneTap(ZoneTap(it, x, y)) }
            }
        })
        Canvas(modifier = Modifier.fillMaxSize()) {
            val markerX = size.width * marker.x
            val markerY = size.height * marker.y
            drawCircle(color = Color.White.copy(alpha = 0.95f), radius = 18f, center = Offset(markerX, markerY), style = Stroke(width = 3f))
            drawLine(color = Color(0xFFD62828), start = Offset(markerX - 12f, markerY - 12f), end = Offset(markerX + 12f, markerY + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(color = Color(0xFFD62828), start = Offset(markerX + 12f, markerY - 12f), end = Offset(markerX - 12f, markerY + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
    }
}
