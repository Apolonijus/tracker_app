package com.rokas.basketballtracker.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.rokas.basketballtracker.R
import kotlin.math.roundToInt

data class CourtZoneDefinition(
    val label: String,
    val shotTypeName: String
)

private data class ZoneColor(
    val zone: CourtZoneDefinition,
    val r: Int,
    val g: Int,
    val b: Int
)

object CourtZoneClassifier {
    private var midMask: Bitmap? = null
    private var threeMask: Bitmap? = null

    private val midZones = listOf(
        ZoneColor(CourtZoneDefinition("Paint", "Layup"), 255, 0, 179),
        ZoneColor(CourtZoneDefinition("Free Throw Area", "Mid-Range"), 0, 254, 33),
        ZoneColor(CourtZoneDefinition("Right Elbow", "Mid-Range"), 0, 104, 255),
        ZoneColor(CourtZoneDefinition("Left Elbow", "Mid-Range"), 255, 255, 0),
        ZoneColor(CourtZoneDefinition("Right Baseline Mid", "Mid-Range"), 242, 0, 0),
        ZoneColor(CourtZoneDefinition("Left Baseline Mid", "Mid-Range"), 0, 251, 254)
    )

    private val threeZones = listOf(
        ZoneColor(CourtZoneDefinition("Half-Court Shot", "Half-Court Shot"), 255, 0, 179),
        ZoneColor(CourtZoneDefinition("Right Corner 3", "Three"), 235, 0, 15),
        ZoneColor(CourtZoneDefinition("Right Wing 3", "Three"), 1, 235, 50),
        ZoneColor(CourtZoneDefinition("Top 3", "Three"), 11, 11, 249),
        ZoneColor(CourtZoneDefinition("Left Wing 3", "Three"), 238, 255, 1),
        ZoneColor(CourtZoneDefinition("Left Corner 3", "Three"), 0, 254, 243)
    )

    fun initialize(context: Context) {
        if (midMask != null && threeMask != null) return
        midMask = BitmapFactory.decodeResource(context.resources, R.drawable.court_midrange_mask)
        threeMask = BitmapFactory.decodeResource(context.resources, R.drawable.court_three_mask)
    }

    fun classify(x: Float, y: Float): CourtZoneDefinition? {
        val clampedX = x.coerceIn(0f, 1f)
        val clampedY = y.coerceIn(0f, 1f)

        classifyFromMask(midMask, midZones, clampedX, clampedY)?.let { return it }
        classifyFromMask(threeMask, threeZones, clampedX, clampedY)?.let { return it }
        return null
    }

    private fun classifyFromMask(
        bitmap: Bitmap?,
        entries: List<ZoneColor>,
        x: Float,
        y: Float
    ): CourtZoneDefinition? {
        bitmap ?: return null

        val px = (x * (bitmap.width - 1)).roundToInt().coerceIn(0, bitmap.width - 1)
        val py = (y * (bitmap.height - 1)).roundToInt().coerceIn(0, bitmap.height - 1)

        val votes = linkedMapOf<CourtZoneDefinition, Int>()
        val offsets = listOf(
            0 to 0,
            -3 to 0,
            3 to 0,
            0 to -3,
            0 to 3,
            -2 to -2,
            2 to -2,
            -2 to 2,
            2 to 2
        )

        offsets.forEach { (dx, dy) ->
            val sx = (px + dx).coerceIn(0, bitmap.width - 1)
            val sy = (py + dy).coerceIn(0, bitmap.height - 1)
            val pixel = bitmap.getPixel(sx, sy)
            val r = android.graphics.Color.red(pixel)
            val g = android.graphics.Color.green(pixel)
            val b = android.graphics.Color.blue(pixel)

            val nearest = entries.minByOrNull { colorDistanceSq(r, g, b, it) } ?: return@forEach
            val distance = colorDistanceSq(r, g, b, nearest)
            if (distance < 12_000) {
                votes[nearest.zone] = (votes[nearest.zone] ?: 0) + 1
            }
        }

        return votes.maxByOrNull { it.value }?.key
    }

    private fun colorDistanceSq(r: Int, g: Int, b: Int, zone: ZoneColor): Int {
        val dr = r - zone.r
        val dg = g - zone.g
        val db = b - zone.b
        return dr * dr + dg * dg + db * db
    }
}

fun classifyCourtZone(x: Float, y: Float): CourtZoneDefinition? {
    return CourtZoneClassifier.classify(x, y)
}

fun classifyZoneLabel(x: Float, y: Float): String {
    return classifyCourtZone(x, y)?.label ?: "Unknown"
}
