package com.rokas.basketballtracker.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

@Composable
internal fun PremiumHero(title: String, subtitle: String) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, Hairline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeroGradient)
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Black)
                Text(subtitle, color = Color(0xFFFFE5D7))
            }
        }
    }
}

@Composable
internal fun DateSelectorRow(
    label: String,
    timestamp: Long,
    onDateSelected: (Long) -> Unit
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelLarge)
        Button(
            onClick = {
                val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        onDateSelected(updateDateKeepingTime(timestamp, year, month, dayOfMonth))
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4B2216),
                contentColor = Color(0xFFFFD6C9)
            )
        ) {
            Text(formatDateOnly(timestamp), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun StatsListCard(title: String, items: List<Triple<String, Int, Int>>) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (items.isEmpty()) {
                Text(tr("No stats yet.", "Statistikos dar nera."), color = TextMuted)
            } else {
                items.forEach { (label, attempts, makes) ->
                    val percentage = if (attempts == 0) 0 else makes * 100 / attempts
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(localizeShotType(label, LocalAppLanguage.current), color = Color.White, fontWeight = FontWeight.Bold)
                            Text("$makes/$attempts - $percentage%", color = TextMuted)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(10.dp).background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(999.dp))) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((percentage / 100f).coerceIn(0.04f, 1f))
                                    .height(10.dp)
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFFFC580), Color(0xFF9FE3D4))), RoundedCornerShape(999.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MiniStatLine(label: String, value: String, trailing: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Text(trailing, color = Color(0xFFFFD3AE), fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun StickyNoteBadge() {
    Box(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(width = 18.dp, height = 18.dp)) {
            val paper = Color(0xFFFFD36E)
            val fold = Color(0xFFFFE8A6)
            val line = Color(0xFF8A5B17)

            drawRoundRect(color = paper, cornerRadius = CornerRadius(4f, 4f))
            drawPath(
                path = Path().apply {
                    moveTo(size.width * 0.62f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height * 0.38f)
                    close()
                },
                color = fold
            )
            drawLine(color = line.copy(alpha = 0.55f), start = Offset(size.width * 0.24f, size.height * 0.48f), end = Offset(size.width * 0.72f, size.height * 0.48f), strokeWidth = 1.6f)
            drawLine(color = line.copy(alpha = 0.48f), start = Offset(size.width * 0.24f, size.height * 0.66f), end = Offset(size.width * 0.62f, size.height * 0.66f), strokeWidth = 1.6f)
        }
    }
}

@Composable
internal fun SessionNoteDialog(
    sessionName: String,
    note: String,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Session Note", "Sesijos pastaba")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(sessionName, color = Color.White, fontWeight = FontWeight.Bold)
                Text(note, color = TextMuted)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Close", "Uzdaryti"))
            }
        }
    )
}

@Composable
internal fun StatSummaryCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    detail: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Hairline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
            Text(value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp)
            Text(detail, color = Color(0xFFFFD3AE), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun EmptyStateCard(title: String, text: String) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            androidx.compose.material3.Icon(Icons.Outlined.History, contentDescription = null, tint = Color(0xFFFFC89C), modifier = Modifier.size(28.dp))
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text(text, color = TextMuted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun MiniPill(label: String, value: String) {
    Box(modifier = Modifier.background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 10.dp)) {
        Column {
            Text(value, color = Color.White, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
internal fun GlassCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceGlass),
        border = BorderStroke(1.dp, Hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}
