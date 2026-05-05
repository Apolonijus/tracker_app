package com.rokas.basketballtracker.ui

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.geometry.Offset

internal data class CourtZone(
    val label: String,
    val shotTypeName: String
)

internal data class HeatmapCell(
    val x: Float,
    val y: Float,
    val zoneLabel: String?
)

internal data class HeatmapBoundary(
    val start: Offset,
    val end: Offset
)

internal data class ShotCloudCell(
    val x: Float,
    val y: Float,
    val intensity: Float,
    val sampleWeight: Float
)

internal enum class StatsMapMode {
    Zone,
    ShotCloud
}

internal enum class ShotCloudMode {
    Volume,
    Efficiency
}

internal val LocalAppLanguage = compositionLocalOf { AppLanguage.English }

internal data class ZoneTap(
    val zone: CourtZone,
    val x: Float,
    val y: Float
)

internal data class CourtMarker(
    val x: Float,
    val y: Float
)
