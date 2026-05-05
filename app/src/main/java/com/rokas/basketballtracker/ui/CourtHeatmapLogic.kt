package com.rokas.basketballtracker.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.rokas.basketballtracker.data.ShotAttemptWithType
import com.rokas.basketballtracker.data.ZoneStat
import kotlin.math.abs
import kotlin.math.exp

internal data class TrendPresentation(
    val label: String,
    val color: Color
)

internal fun safePct(zone: ZoneStat): Int {
    return if (zone.attempts == 0) 0 else zone.makes * 100 / zone.attempts
}

internal fun pct(makes: Int, attempts: Int): Int {
    return if (attempts == 0) 0 else makes * 100 / attempts
}

internal fun zoneRatio(zone: ZoneStat): Float {
    return if (zone.attempts == 0) 0f else zone.makes.toFloat() / zone.attempts.toFloat()
}

internal fun trendPresentation(deltaPct: Int): TrendPresentation {
    return when {
        deltaPct >= 10 -> TrendPresentation("↑↑ ${deltaPct}%", Color(0xFF47E66B))
        deltaPct >= 4 -> TrendPresentation("↑ ${deltaPct}%", Color(0xFF8FE3B5))
        deltaPct <= -10 -> TrendPresentation("↓↓ ${abs(deltaPct)}%", Color(0xFFFF5E57))
        deltaPct <= -4 -> TrendPresentation("↓ ${abs(deltaPct)}%", Color(0xFFFFA25A))
        else -> TrendPresentation("→ ${abs(deltaPct)}%", Color(0xFFFFD36E))
    }
}

internal fun trendPresentationSafe(deltaPct: Int): TrendPresentation {
    return when {
        deltaPct >= 10 -> TrendPresentation("++ ${deltaPct}%", Color(0xFF47E66B))
        deltaPct >= 4 -> TrendPresentation("+ ${deltaPct}%", Color(0xFF8FE3B5))
        deltaPct <= -10 -> TrendPresentation("-- ${abs(deltaPct)}%", Color(0xFFFF5E57))
        deltaPct <= -4 -> TrendPresentation("- ${abs(deltaPct)}%", Color(0xFFFFA25A))
        else -> TrendPresentation("= ${abs(deltaPct)}%", Color(0xFFFFD36E))
    }
}

internal fun heatColorForZone(zoneName: String, percentage: Int): Color {
    val (minPct, maxPct) = when (zoneFamily(zoneName)) {
        "three" -> 18f to 45f
        "paint" -> 42f to 72f
        else -> 24f to 52f
    }
    val normalized = ((percentage - minPct) / (maxPct - minPct)).coerceIn(0f, 1f)
    val cold = Color(0xFFF8FBFF)
    val cool = Color(0xFF7FB2FF)
    val hot = Color(0xFFD83E33)
    val blended = if (normalized < 0.45f) {
        lerp(cold, cool, normalized / 0.45f)
    } else {
        lerp(cool, hot, (normalized - 0.45f) / 0.55f)
    }
    return blended.copy(alpha = 0.76f)
}

internal fun buildHeatmapCells(width: Float, height: Float, cellSize: Float): List<HeatmapCell> {
    val cells = ArrayList<HeatmapCell>()
    var y = 0f
    while (y < height) {
        var x = 0f
        while (x < width) {
            val nx = ((x + cellSize * 0.5f) / width).coerceIn(0f, 1f)
            val ny = ((y + cellSize * 0.5f) / height).coerceIn(0f, 1f)
            cells += HeatmapCell(x = x, y = y, zoneLabel = zoneAt(nx, ny)?.label)
            x += cellSize
        }
        y += cellSize
    }
    return cells
}

internal fun buildHeatmapBoundaries(width: Float, height: Float, cellSize: Float): List<HeatmapBoundary> {
    val boundaries = ArrayList<HeatmapBoundary>()
    var y = 0f
    while (y < height - cellSize) {
        var x = 0f
        while (x < width - cellSize) {
            val here = zoneAt(
                ((x + cellSize * 0.5f) / width).coerceIn(0f, 1f),
                ((y + cellSize * 0.5f) / height).coerceIn(0f, 1f)
            )?.label
            val right = zoneAt(
                ((x + cellSize * 1.5f) / width).coerceIn(0f, 1f),
                ((y + cellSize * 0.5f) / height).coerceIn(0f, 1f)
            )?.label
            val down = zoneAt(
                ((x + cellSize * 0.5f) / width).coerceIn(0f, 1f),
                ((y + cellSize * 1.5f) / height).coerceIn(0f, 1f)
            )?.label

            if (here != null && right != null && here != right) {
                boundaries += HeatmapBoundary(
                    start = androidx.compose.ui.geometry.Offset(x + cellSize, y),
                    end = androidx.compose.ui.geometry.Offset(x + cellSize, y + cellSize)
                )
            }
            if (here != null && down != null && here != down) {
                boundaries += HeatmapBoundary(
                    start = androidx.compose.ui.geometry.Offset(x, y + cellSize),
                    end = androidx.compose.ui.geometry.Offset(x + cellSize, y + cellSize)
                )
            }
            x += cellSize
        }
        y += cellSize
    }
    return boundaries
}

internal fun buildShotCloudCells(
    width: Float,
    height: Float,
    cellSize: Float,
    attempts: List<ShotAttemptWithType>,
    mode: ShotCloudMode
): List<ShotCloudCell> {
    if (attempts.isEmpty()) return emptyList()

    val radiusPx = when (mode) {
        ShotCloudMode.Volume -> 28f
        ShotCloudMode.Efficiency -> 34f
    }
    val sigma = radiusPx * 0.55f
    val twoSigmaSq = 2f * sigma * sigma
    val peakVolume = estimatePeakInfluence(width, height, cellSize, attempts, radiusPx, sigma, ShotCloudMode.Volume)

    val cells = ArrayList<ShotCloudCell>()
    var y = 0f
    while (y < height) {
        var x = 0f
        while (x < width) {
            val centerX = x + cellSize * 0.5f
            val centerY = y + cellSize * 0.5f
            var value = 0f
            var weight = 0f

            attempts.forEach { attempt ->
                val shotX = attempt.x.coerceIn(0f, 1f) * width
                val shotY = attempt.y.coerceIn(0f, 1f) * height
                val dx = centerX - shotX
                val dy = centerY - shotY
                val distanceSq = dx * dx + dy * dy
                if (distanceSq <= radiusPx * radiusPx) {
                    val influence = exp((-distanceSq / twoSigmaSq).toDouble()).toFloat()
                    when (mode) {
                        ShotCloudMode.Volume -> {
                            value += influence
                            weight += influence
                        }
                        ShotCloudMode.Efficiency -> {
                            value += (if (attempt.made) 1f else -1f) * influence
                            weight += influence
                        }
                    }
                }
            }

            val normalizedValue = when (mode) {
                ShotCloudMode.Volume -> if (peakVolume <= 0f) 0f else (value / peakVolume).coerceIn(0f, 1f)
                ShotCloudMode.Efficiency -> if (weight <= 0.01f) 0f else ((value / weight) * 0.5f + 0.5f).coerceIn(0f, 1f)
            }
            val normalizedWeight = when (mode) {
                ShotCloudMode.Volume -> if (peakVolume <= 0f) 0f else (weight / peakVolume).coerceIn(0f, 1f)
                ShotCloudMode.Efficiency -> (weight / 3.5f).coerceIn(0f, 1f)
            }
            cells += ShotCloudCell(x = x, y = y, intensity = normalizedValue, sampleWeight = normalizedWeight)
            x += cellSize
        }
        y += cellSize
    }
    return cells
}

internal fun estimatePeakInfluence(
    width: Float,
    height: Float,
    cellSize: Float,
    attempts: List<ShotAttemptWithType>,
    radiusPx: Float,
    sigma: Float,
    mode: ShotCloudMode
): Float {
    if (attempts.isEmpty()) return 0f
    val twoSigmaSq = 2f * sigma * sigma
    var peak = 0f
    var y = 0f
    while (y < height) {
        var x = 0f
        while (x < width) {
            val centerX = x + cellSize * 0.5f
            val centerY = y + cellSize * 0.5f
            var value = 0f
            attempts.forEach { attempt ->
                val shotX = attempt.x.coerceIn(0f, 1f) * width
                val shotY = attempt.y.coerceIn(0f, 1f) * height
                val dx = centerX - shotX
                val dy = centerY - shotY
                val distanceSq = dx * dx + dy * dy
                if (distanceSq <= radiusPx * radiusPx) {
                    val influence = exp((-distanceSq / twoSigmaSq).toDouble()).toFloat()
                    value += if (mode == ShotCloudMode.Volume) influence else abs(influence)
                }
            }
            peak = maxOf(peak, value)
            x += cellSize * 3f
        }
        y += cellSize * 3f
    }
    return peak
}

internal fun shotCloudColor(intensity: Float, sampleWeight: Float, mode: ShotCloudMode): Color {
    if (sampleWeight <= 0.01f) return Color.Transparent
    return when (mode) {
        ShotCloudMode.Volume -> {
            val base = if (intensity < 0.35f) {
                lerp(Color(0xFFFFFFFF), Color(0xFF7FB2FF), intensity / 0.35f)
            } else {
                lerp(Color(0xFF7FB2FF), Color(0xFFD83E33), ((intensity - 0.35f) / 0.65f).coerceIn(0f, 1f))
            }
            base.copy(alpha = (0.18f + 0.64f * intensity).coerceIn(0.18f, 0.82f))
        }
        ShotCloudMode.Efficiency -> {
            val base = if (intensity < 0.5f) {
                lerp(Color(0xFF7FB2FF), Color(0xFFFFFFFF), intensity / 0.5f)
            } else {
                lerp(Color(0xFFFFFFFF), Color(0xFFD83E33), (intensity - 0.5f) / 0.5f)
            }
            val softenedAlpha = (0.14f + 0.62f * sampleWeight).coerceIn(0.14f, 0.76f)
            base.copy(alpha = softenedAlpha)
        }
    }
}

internal fun zoneFamily(zoneName: String): String {
    return when {
        zoneName.contains("Paint", ignoreCase = true) -> "paint"
        zoneName.contains("3", ignoreCase = true) -> "three"
        else -> "mid"
    }
}

internal fun zoneAt(x: Float, y: Float): CourtZone? {
    val zone = classifyCourtZone(x, y) ?: return null
    return CourtZone(zone.label, zone.shotTypeName)
}
