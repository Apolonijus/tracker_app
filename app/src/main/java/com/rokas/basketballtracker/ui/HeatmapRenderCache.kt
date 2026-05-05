package com.rokas.basketballtracker.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.rokas.basketballtracker.data.ShotAttemptWithType
import com.rokas.basketballtracker.data.ZoneStat

private const val RENDER_WIDTH = 320f
private const val RENDER_HEIGHT = 224f
private const val ZONE_CELL_SIZE = 6f
private const val SHOT_CLOUD_CELL_SIZE = 6f

private val precomputedHeatmapCells by lazy {
    buildHeatmapCells(RENDER_WIDTH, RENDER_HEIGHT, ZONE_CELL_SIZE)
}

private val precomputedHeatmapBoundaries by lazy {
    buildHeatmapBoundaries(RENDER_WIDTH, RENDER_HEIGHT, ZONE_CELL_SIZE)
}

private object RenderedHeatmapMemo {
    private const val MAX_ENTRIES = 8

    private val zoneCache = object : LinkedHashMap<Int, androidx.compose.ui.graphics.ImageBitmap>(MAX_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, androidx.compose.ui.graphics.ImageBitmap>?): Boolean {
            return size > MAX_ENTRIES
        }
    }

    private val cloudCache = object : LinkedHashMap<Int, androidx.compose.ui.graphics.ImageBitmap>(MAX_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, androidx.compose.ui.graphics.ImageBitmap>?): Boolean {
            return size > MAX_ENTRIES
        }
    }

    fun getZone(key: Int): androidx.compose.ui.graphics.ImageBitmap? = synchronized(zoneCache) { zoneCache[key] }
    fun putZone(key: Int, value: androidx.compose.ui.graphics.ImageBitmap): androidx.compose.ui.graphics.ImageBitmap {
        synchronized(zoneCache) { zoneCache[key] = value }
        return value
    }

    fun getCloud(key: Int): androidx.compose.ui.graphics.ImageBitmap? = synchronized(cloudCache) { cloudCache[key] }
    fun putCloud(key: Int, value: androidx.compose.ui.graphics.ImageBitmap): androidx.compose.ui.graphics.ImageBitmap {
        synchronized(cloudCache) { cloudCache[key] = value }
        return value
    }
}

internal fun renderZoneHeatmapBitmap(stats: List<ZoneStat>): androidx.compose.ui.graphics.ImageBitmap {
    val cacheKey = stats
        .sortedBy { it.zoneName }
        .fold(17) { acc, stat ->
            (((acc * 31 + stat.zoneName.hashCode()) * 31 + stat.makes) * 31 + stat.attempts)
        }
    RenderedHeatmapMemo.getZone(cacheKey)?.let { return it }

    val bitmap = Bitmap.createBitmap(RENDER_WIDTH.toInt(), RENDER_HEIGHT.toInt(), Bitmap.Config.ARGB_8888).apply {
        val canvas = Canvas(this)
        val statMap = stats.associateBy { it.zoneName }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb((0.26f * 255).toInt(), 255, 255, 255)
            strokeWidth = 1.2f
        }

        precomputedHeatmapCells.forEach { cell ->
            val zoneLabel = cell.zoneLabel ?: return@forEach
            val stat = statMap[zoneLabel]
            val color = when {
                stat == null || stat.attempts == 0 -> androidx.compose.ui.graphics.Color.White.copy(alpha = 0.06f)
                else -> heatColorForZone(zoneLabel, safePct(stat))
            }
            fillPaint.color = color.toArgb()
            canvas.drawRect(cell.x, cell.y, cell.x + ZONE_CELL_SIZE + 1f, cell.y + ZONE_CELL_SIZE + 1f, fillPaint)
        }

        precomputedHeatmapBoundaries.forEach { boundary ->
            canvas.drawLine(boundary.start.x, boundary.start.y, boundary.end.x, boundary.end.y, linePaint)
        }
    }.asImageBitmap()

    return RenderedHeatmapMemo.putZone(cacheKey, bitmap)
}

internal fun renderShotCloudBitmap(
    attempts: List<ShotAttemptWithType>,
    shotCloudMode: ShotCloudMode
): androidx.compose.ui.graphics.ImageBitmap {
    val cacheKey = attempts.fold(shotCloudMode.hashCode()) { acc, attempt ->
        var next = acc * 31 + attempt.id.hashCode()
        next = next * 31 + attempt.made.hashCode()
        next = next * 31 + attempt.x.toBits()
        next = next * 31 + attempt.y.toBits()
        next
    }
    RenderedHeatmapMemo.getCloud(cacheKey)?.let { return it }

    val bitmap = Bitmap.createBitmap(RENDER_WIDTH.toInt(), RENDER_HEIGHT.toInt(), Bitmap.Config.ARGB_8888).apply {
        val canvas = Canvas(this)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cells = buildShotCloudCells(RENDER_WIDTH, RENDER_HEIGHT, SHOT_CLOUD_CELL_SIZE, attempts, shotCloudMode)
        cells.forEach { cell ->
            val color = shotCloudColor(cell.intensity, cell.sampleWeight, shotCloudMode)
            if (color.alpha > 0.02f) {
                fillPaint.color = color.toArgb()
                canvas.drawRect(cell.x, cell.y, cell.x + SHOT_CLOUD_CELL_SIZE + 1f, cell.y + SHOT_CLOUD_CELL_SIZE + 1f, fillPaint)
            }
        }
    }.asImageBitmap()

    return RenderedHeatmapMemo.putCloud(cacheKey, bitmap)
}
