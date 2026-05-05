package com.rokas.basketballtracker

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rokas.basketballtracker.data.BasketballDatabase
import com.rokas.basketballtracker.data.BasketballRepository
import com.rokas.basketballtracker.ui.AppLanguage
import com.rokas.basketballtracker.ui.BasketballTrackerApp
import com.rokas.basketballtracker.ui.CourtZoneClassifier
import com.rokas.basketballtracker.ui.BasketballTrackerViewModel
import com.rokas.basketballtracker.ui.BasketballTrackerViewModelFactory
import com.rokas.basketballtracker.ui.pick
import com.rokas.basketballtracker.ui.theme.BasketballTrackerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BasketballTrackerRoot()
        }
    }
}

@Composable
private fun BasketballTrackerRoot() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("hooptrack_settings", Context.MODE_PRIVATE)
    }
    var language by remember {
        mutableStateOf(AppLanguage.fromCode(prefs.getString("language", AppLanguage.English.code)))
    }
    remember {
        CourtZoneClassifier.initialize(context.applicationContext)
    }
    val repository = remember {
        BasketballRepository(BasketballDatabase.getInstance(context).basketballDao())
    }
    val scope = rememberCoroutineScope()
    val viewModel: BasketballTrackerViewModel = viewModel(
        factory = BasketballTrackerViewModelFactory(repository)
    )
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = repository.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                        writer.write(json)
                    } ?: error("Could not open export destination.")
                    Toast.makeText(
                        context,
                        language.pick("Backup exported.", "Atsargine kopija issaugota."),
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure {
                    Toast.makeText(
                        context,
                        language.pick("Export failed.", "Eksportuoti nepavyko."),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Could not read selected backup.")
                    repository.importBackupJson(json)
                    Toast.makeText(
                        context,
                        language.pick("Backup imported.", "Atsargine kopija importuota."),
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure {
                    Toast.makeText(
                        context,
                        language.pick("Import failed.", "Importuoti nepavyko."),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    BasketballTrackerTheme {
        BasketballTrackerApp(
            viewModel = viewModel,
            language = language,
            onLanguageChange = {
                language = it
                prefs.edit().putString("language", it.code).apply()
            },
            onExportBackup = {
                exportLauncher.launch("hooptrack-backup.json")
            },
            onImportBackup = {
                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            }
        )
    }
}
