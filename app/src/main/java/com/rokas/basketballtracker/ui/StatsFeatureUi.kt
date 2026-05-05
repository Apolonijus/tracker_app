package com.rokas.basketballtracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokas.basketballtracker.R
import com.rokas.basketballtracker.domain.insights.Insight
import com.rokas.basketballtracker.domain.insights.InsightSeverity
import com.rokas.basketballtracker.domain.insights.PeriodSummary
import com.rokas.basketballtracker.data.SessionSummary
import com.rokas.basketballtracker.data.ShotAttemptWithType
import com.rokas.basketballtracker.data.ShotTypeStat
import com.rokas.basketballtracker.data.ZoneStat

@Composable
internal fun SmartInsightsCard(
    latestWindowInsights: List<Insight>,
    longTermInsights: List<Insight>,
    nextSessionFocus: Insight?,
    trainingReport: PeriodSummary?
) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Training Report", "Treniruotes ataskaita"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(
                tr(
                    "A coaching-style read on what changed recently, what holds you back, and what to do next.",
                    "Trenerio stiliaus apzvalga apie tai, kas pasikeite, kas stabdo ir ka daryti toliau."
                ),
                color = TextMuted
            )

            if (trainingReport != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, Hairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(trainingReport.periodLabel, color = TextMuted, style = MaterialTheme.typography.labelLarge)
                        Text(trainingReport.headline, color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        Text(trainingReport.summary, color = Color(0xFFFFE4D2))
                        trainingReport.focusSuggestion?.let { suggestion ->
                            Text(suggestion, color = Color(0xFFFFD58E), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (latestWindowInsights.isEmpty() && longTermInsights.isEmpty()) {
                Text(
                    tr(
                        "Not enough recent data for reliable insights yet. Log a few more sessions to unlock patterns.",
                        "Dar nepakanka nauju duomenu patikimoms izvalgoms. Pazymekite dar kelias sesijas, kad atsirastu aiskesni modeliai."
                    ),
                    color = TextMuted
                )
            } else {
                if (latestWindowInsights.isNotEmpty()) {
                    Text(tr("Latest Training Window", "Naujausias treniruociu langas"), color = Color.White, fontWeight = FontWeight.ExtraBold)
                    latestWindowInsights.forEach { insight ->
                        InsightCard(insight)
                    }
                }
                if (longTermInsights.isNotEmpty()) {
                    Text(tr("Long-Term Patterns", "Ilgalaikiai modeliai"), color = Color.White, fontWeight = FontWeight.ExtraBold)
                    longTermInsights.forEach { insight ->
                        InsightCard(insight)
                    }
                }
                nextSessionFocus?.let { insight ->
                    Text(tr("Next Session Focus", "Kitos sesijos akcentas"), color = Color.White, fontWeight = FontWeight.ExtraBold)
                    InsightCard(insight, emphasizeAction = true)
                }
            }
        }
    }
}

@Composable
private fun InsightCard(insight: Insight, emphasizeAction: Boolean = false) {
    val accent = when (insight.severity) {
        InsightSeverity.POSITIVE -> Color(0xFF69E48D)
        InsightSeverity.INFO -> Color(0xFFFFD36E)
        InsightSeverity.WARNING -> Color(0xFFFF8A7A)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(insight.title, color = Color.White, fontWeight = FontWeight.Bold)
                val confidenceText = buildString {
                    insight.confidenceLabel?.let { append(it) }
                    if (insight.sampleSize > 0) {
                        if (isNotEmpty()) append(" - ")
                        append("${insight.sampleSize} attempts")
                    }
                }
                if (confidenceText.isNotEmpty()) {
                    Text(confidenceText, color = accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            Text(insight.message, color = Color(0xFFFFE4D2))
            insight.meaning?.let {
                Text(it, color = TextMuted)
            }
            if (emphasizeAction) {
                insight.nextAction?.let {
                    Text(it, color = Color(0xFFFFD58E), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun FormSnapshotCard(sessions: List<SessionSummary>) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Recent Form", "Naujausia forma"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (sessions.isEmpty()) {
                Text(tr("Finish a few sessions to see your trend.", "Uzbaikite kelias sesijas, kad pamatytumete savo tendencija."), color = TextMuted)
            } else {
                val lastFive = sessions.take(5)
                val attempts = lastFive.sumOf { it.attempts }
                val makes = lastFive.sumOf { it.makes }
                val pct = if (attempts == 0) 0 else makes * 100 / attempts
                val latest = lastFive.first()
                val latestPct = if (latest.attempts == 0) 0 else latest.makes * 100 / latest.attempts
                MiniStatLine(tr("Last ${lastFive.size} sessions", "Paskutines ${lastFive.size} sesijos"), "$makes/$attempts", "$pct%")
                MiniStatLine(tr("Most recent session", "Naujausia sesija"), latest.name, "$latestPct%")
            }
        }
    }
}

@Composable
internal fun ZoneHighlightsCard(stats: List<ZoneStat>) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Zone Highlights", "Zonu apzvalga"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (stats.isEmpty()) {
                Text(tr("No zone data yet.", "Zonu duomenu dar nera."), color = TextMuted)
            } else {
                val volumeZone = stats.maxByOrNull { it.attempts }
                val bestZone = stats.filter { it.attempts >= 3 }.maxByOrNull { zoneRatio(it) } ?: stats.maxByOrNull { zoneRatio(it) }
                val coldZone = stats.filter { it.attempts >= 3 }.minByOrNull { zoneRatio(it) } ?: stats.minByOrNull { zoneRatio(it) }

                volumeZone?.let { MiniStatLine(tr("Most used zone", "Dazniausia zona"), localizeZoneName(it.zoneName, LocalAppLanguage.current), "${it.attempts} ${tr("attempts", "bandymai")}") }
                bestZone?.let { MiniStatLine(tr("Hot zone", "Karsta zona"), localizeZoneName(it.zoneName, LocalAppLanguage.current), "${it.makes}/${it.attempts} - ${safePct(it)}%") }
                coldZone?.let { MiniStatLine(tr("Cold zone", "Salta zona"), localizeZoneName(it.zoneName, LocalAppLanguage.current), "${it.makes}/${it.attempts} - ${safePct(it)}%") }
            }
        }
    }
}

@Composable
internal fun StatsMapCard(
    zoneStats: List<ZoneStat>,
    attempts: List<ShotAttemptWithType>,
    statsMapMode: StatsMapMode,
    onStatsMapModeChange: (StatsMapMode) -> Unit,
    shotCloudMode: ShotCloudMode,
    onShotCloudModeChange: (ShotCloudMode) -> Unit
) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Court Heatmap", "Aiksteles zemelapis"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = statsMapMode == StatsMapMode.Zone, onClick = { onStatsMapModeChange(StatsMapMode.Zone) }, label = { Text(tr("Zones", "Zonos")) })
                FilterChip(selected = statsMapMode == StatsMapMode.ShotCloud, onClick = { onStatsMapModeChange(StatsMapMode.ShotCloud) }, label = { Text(tr("Shot Cloud", "Metimu debesis")) })
                if (statsMapMode == StatsMapMode.ShotCloud) {
                    FilterChip(selected = shotCloudMode == ShotCloudMode.Volume, onClick = { onShotCloudModeChange(ShotCloudMode.Volume) }, label = { Text(tr("Volume", "Kiekis")) })
                    FilterChip(selected = shotCloudMode == ShotCloudMode.Efficiency, onClick = { onShotCloudModeChange(ShotCloudMode.Efficiency) }, label = { Text(tr("Efficiency", "Efektyvumas")) })
                }
            }
            when (statsMapMode) {
                StatsMapMode.Zone -> CourtHeatmapCard(zoneStats)
                StatsMapMode.ShotCloud -> ShotCloudHeatmapCard(attempts, shotCloudMode)
            }
        }
    }
}

@Composable
private fun CourtHeatmapCard(stats: List<ZoneStat>) {
    val renderedHeatmap = remember(stats) { renderZoneHeatmapBitmap(stats) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(tr("The court is divided into your shooting zones and shaded directly on the floor. Cooler blue means colder, warmer orange-red means hotter.", "Aikstele padalinta i metimu zonas ir nuspalvinta tiesiog ant dangos. Vesiai melyna reiskia salciau, siltesne raudona - karciau."), color = TextMuted)
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().aspectRatio(283f / 198f).clip(RoundedCornerShape(28.dp)).background(Color(0xFFE8C383)).border(1.dp, ZoneBorder.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
        ) {
            Image(painter = painterResource(id = R.drawable.court_bw), contentDescription = "Court heatmap", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
            Image(bitmap = renderedHeatmap, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
        }
    }
}

@Composable
private fun ShotCloudHeatmapCard(attempts: List<ShotAttemptWithType>, shotCloudMode: ShotCloudMode) {
    val meaningfulAttempts = remember(attempts) { attempts.filter { it.x in 0f..1f && it.y in 0f..1f } }
    val renderedCloud = remember(meaningfulAttempts, shotCloudMode) {
        renderShotCloudBitmap(meaningfulAttempts, shotCloudMode)
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            when (shotCloudMode) {
                ShotCloudMode.Volume -> tr("This cloud uses every saved shot location. Hotter areas mean you shoot there more often.", "Sis debesis naudoja kiekviena issaugota metimo vieta. Karsciau pazymetos vietos reiskia, kad ten metate dazniau.")
                ShotCloudMode.Efficiency -> tr("This cloud blends makes and misses by exact spot. Hotter areas mean better efficiency, cooler areas mean weaker results.", "Sis debesis sujungia pataikymus ir prametimus pagal tikslia vieta. Karsciau pazymetos vietos reiskia geresni efektyvuma, vesesnes - silpnesnius rezultatus.")
            },
            color = TextMuted
        )
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().aspectRatio(283f / 198f).clip(RoundedCornerShape(28.dp)).background(Color(0xFFE8C383)).border(1.dp, ZoneBorder.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
        ) {
            Image(painter = painterResource(id = R.drawable.court_bw), contentDescription = "Shot cloud heatmap", modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
            Image(bitmap = renderedCloud, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
        }
        if (meaningfulAttempts.isEmpty()) {
            Text(tr("No saved shot positions yet.", "Issaugotu metimu vietu dar nera."), color = TextMuted)
        }
    }
}

@Composable
internal fun OverallStatsCard(stats: List<ShotTypeStat>) {
    StatsListCard(tr("Field Goal Percentages", "Metimu is zaidimo procentai"), stats.map { Triple(it.shotTypeName, it.attempts, it.makes) })
}

@Composable
internal fun ShotTypeTrendTableCard(stats: List<ShotTypeTrendStat>) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Shot Type Summary", "Metimu tipu suvestine"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(tr("Compare your all-time field goal percentage with your last 5 sessions and see whether each shot type is trending up or down.", "Palyginkite viso laikotarpio metimu is zaidimo procenta su paskutinemis 5 sesijomis ir pamatykite, kurie metimai kyla arba krenta."), color = TextMuted)
            if (stats.isEmpty()) {
                Text(tr("No shot type data yet.", "Metimu tipu duomenu dar nera."), color = TextMuted)
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr("Type", "Tipas"), color = TextMuted, modifier = Modifier.weight(1.25f))
                    Text(tr("All time", "Visa laika"), color = TextMuted, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(tr("Last 5", "Pask. 5"), color = TextMuted, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(tr("Trend", "Tend."), color = TextMuted, modifier = Modifier.weight(0.9f), textAlign = TextAlign.End)
                }
                stats.forEach { stat ->
                    val allTimePct = pct(stat.allTimeMakes, stat.allTimeAttempts)
                    val lastFivePct = if (stat.lastFiveAttempts == 0) allTimePct else pct(stat.lastFiveMakes, stat.lastFiveAttempts)
                    val trend = trendPresentationSafe(stat.trendDeltaPct)
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White.copy(alpha = 0.04f), border = BorderStroke(1.dp, Hairline)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(localizeShotType(stat.shotTypeName, LocalAppLanguage.current), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.25f))
                            Text("$allTimePct%", color = Color(0xFFFFD3AE), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(if (stat.lastFiveAttempts == 0) "-" else "$lastFivePct%", color = Color(0xFFB7E3FF), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(trend.label, color = trend.color, fontWeight = FontWeight.Black, modifier = Modifier.weight(0.9f), textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FreeThrowStatsCard(stats: FreeThrowStats) {
    val allTimePct = if (stats.allTimeAttempts == 0) 0 else stats.allTimeMakes * 100 / stats.allTimeAttempts
    val lastFivePct = if (stats.lastFiveAttempts == 0) 0 else stats.lastFiveMakes * 100 / stats.lastFiveAttempts
    val trendUp = stats.trendDeltaPct >= 0
    val trendColor = if (trendUp) Color(0xFF8FE3B5) else Color(0xFFFF9D8B)
    val trendArrow = if (trendUp) "+" else "-"

    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("Free Throw Trends", "Baudu tendencijos"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (stats.allTimeAttempts == 0) {
                Text(tr("No free throws logged yet.", "Baudu dar neuzfiksuota."), color = TextMuted)
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatSummaryCard(modifier = Modifier.weight(1f), label = tr("All time", "Per visa laika"), value = "$allTimePct%", detail = "${stats.allTimeMakes}/${stats.allTimeAttempts}")
                    StatSummaryCard(modifier = Modifier.weight(1f), label = tr("Last 5 sessions", "Paskutines 5 sesijos"), value = "$lastFivePct%", detail = "${stats.lastFiveMakes}/${stats.lastFiveAttempts}")
                }
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White.copy(alpha = 0.06f), border = BorderStroke(1.dp, Hairline)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("Last 5 vs all-time", "Pask. 5 pries visa laika"), color = TextMuted, style = MaterialTheme.typography.labelMedium)
                            Text(
                                if (trendUp) tr("Your last 5 sessions are above your all-time free throw average.", "Paskutines 5 sesijos yra auksciau jusu viso laikotarpio baudu vidurkio.")
                                else tr("Your last 5 sessions are below your all-time free throw average.", "Paskutines 5 sesijos yra zemiau jusu viso laikotarpio baudu vidurkio."),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text("$trendArrow ${kotlin.math.abs(stats.trendDeltaPct)}pp", color = trendColor, fontWeight = FontWeight.Black, fontSize = 18.sp, maxLines = 1)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("Recent free throw sessions", "Naujausios baudu sesijos"), color = Color.White, fontWeight = FontWeight.Bold)
                    stats.recentSessions.forEach { session ->
                        val pct = if (session.attempts == 0) 0 else session.makes * 100 / session.attempts
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(session.sessionName, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(formatDate(session.startedAt), color = TextMuted, style = MaterialTheme.typography.labelMedium)
                            }
                            Text("${session.makes}/${session.attempts} - $pct%", color = Color(0xFFFFD3AE), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ZoneStatsCard(stats: List<ZoneStat>) {
    StatsListCard(tr("Zone Percentages", "Zonu procentai"), stats.map { Triple(it.zoneName, it.attempts, it.makes) })
}

@Composable
internal fun BestSessionCard(session: SessionSummary?) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tr("Best Overall Session", "Geriausia bendra sesija"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (session == null) {
                Text(tr("No finished sessions yet.", "Baigtu sesiju dar nera."), color = TextMuted)
            } else {
                val pct = if (session.attempts == 0) 0 else session.makes * 100 / session.attempts
                Text(session.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${session.makes}/${session.attempts} - $pct%", color = Color(0xFFFFD3AE))
                Text(formatDate(session.startedAt), color = TextMuted)
            }
        }
    }
}

@Composable
internal fun RecentSessionsCard(sessions: List<SessionSummary>) {
    GlassCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(tr("Last 5 Sessions", "Paskutines 5 sesijos"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (sessions.isEmpty()) {
                Text(tr("No recent sessions yet.", "Nauju sesiju dar nera."), color = TextMuted)
            } else {
                sessions.forEach { session ->
                    val pct = if (session.attempts == 0) 0 else session.makes * 100 / session.attempts
                    Text("${session.name}: ${session.makes}/${session.attempts} - $pct%", color = Color.White)
                }
            }
        }
    }
}
