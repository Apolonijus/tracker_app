package com.rokas.basketballtracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val PageGradient = Brush.verticalGradient(
    listOf(Color(0xFF120C0A), Color(0xFF21120E), Color(0xFF2E1A12), Color(0xFF130E0C))
)
internal val HeroGradient = Brush.linearGradient(
    listOf(Color(0xFFE96D2E), Color(0xFFCA4622), Color(0xFF61210F))
)
internal val SurfaceGlass = Color(0xFFEFE1D4).copy(alpha = 0.12f)
internal val Hairline = Color(0xFFFFE1CC).copy(alpha = 0.18f)
internal val TextMuted = Color(0xFFD5BBAE)
internal val ZoneBorder = Color(0xFF5A2D19).copy(alpha = 0.72f)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BasketballTrackerApp(
    viewModel: BasketballTrackerViewModel,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showingSettings by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalAppLanguage provides language) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            when {
                                showingSettings -> tr("Settings", "Nustatymai")
                                state.selectedTab == AppTab.Sessions -> tr("Sessions", "Sesijos")
                                state.selectedTab == AppTab.Log -> if (state.activeSession == null) tr("Log Session", "Nauja sesija") else state.activeSession?.name ?: tr("Log Session", "Nauja sesija")
                                else -> tr("Stats", "Statistika")
                            }
                        )
                    },
                    actions = {
                        IconButton(onClick = { showingSettings = !showingSettings }) {
                            Icon(Icons.Outlined.Settings, contentDescription = tr("Settings", "Nustatymai"))
                        }
                    }
                )
            },
            bottomBar = {
                if (!showingSettings) {
                    NavigationBar(containerColor = Color(0xFF1D120E)) {
                        listOf(
                            Triple(AppTab.Sessions, tr("Sessions", "Sesijos"), Icons.Outlined.History),
                            Triple(AppTab.Log, tr("Log", "Zymeti"), Icons.Outlined.SportsBasketball),
                            Triple(AppTab.Stats, tr("Stats", "Statistika"), Icons.Outlined.BarChart)
                        ).forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.updateSelectedTab(tab) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageGradient)
                    .padding(innerPadding)
            ) {
                if (showingSettings) {
                    SettingsTab(
                        language = language,
                        onLanguageChange = onLanguageChange,
                        onExportBackup = onExportBackup,
                        onImportBackup = onImportBackup
                    )
                } else {
                    when (state.selectedTab) {
                        AppTab.Sessions -> SessionsTab(state, viewModel)
                        AppTab.Log -> LogTab(state, viewModel)
                        AppTab.Stats -> StatsTab(state)
                    }
                }
            }
        }
    }
}

@Composable
internal fun tr(english: String, lithuanian: String): String {
    return LocalAppLanguage.current.pick(english, lithuanian)
}

@Composable
private fun SessionsTab(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    SessionsScreenContent(state, viewModel)
}

@Composable
private fun LogTab(state: TrackerUiState, viewModel: BasketballTrackerViewModel) {
    LogScreenContent(state, viewModel)
}

@Composable
private fun StatsTab(state: TrackerUiState) {
    StatsScreenContent(state)
}

@Composable
private fun SettingsTab(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    SettingsScreenContent(language, onLanguageChange, onExportBackup, onImportBackup)
}

internal fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

internal fun formatDateOnly(timestamp: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

internal fun updateDateKeepingTime(timestamp: Long, year: Int, month: Int, dayOfMonth: Int): Long {
    val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
    calendar.set(Calendar.YEAR, year)
    calendar.set(Calendar.MONTH, month)
    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
    return calendar.timeInMillis
}


