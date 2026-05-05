package com.rokas.basketballtracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreenContent(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PremiumHero(
                title = tr("Settings", "Nustatymai"),
                subtitle = tr(
                    "Choose your language and protect your local data with backup tools.",
                    "Pasirinkite kalba ir apsaugokite vietinius duomenis atsargines kopijos irankiais."
                )
            )
        }
        item {
            GlassCard {
                androidx.compose.foundation.layout.Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(tr("Language", "Kalba"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = language == AppLanguage.English,
                            onClick = { onLanguageChange(AppLanguage.English) },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = language == AppLanguage.Lithuanian,
                            onClick = { onLanguageChange(AppLanguage.Lithuanian) },
                            label = { Text("Lietuviu") }
                        )
                    }
                }
            }
        }
        item {
            GlassCard {
                androidx.compose.foundation.layout.Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(tr("Backup & Restore", "Atsargine kopija ir atkurimas"), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(
                        tr(
                            "Export a full JSON backup or import one later to restore all sessions on this device.",
                            "Eksportuokite pilna JSON atsargine kopija arba importuokite ja veliau, kad atstatytumete visas sesijas siame irenginyje."
                        ),
                        color = TextMuted
                    )
                    Button(
                        onClick = onExportBackup,
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
                    ) {
                        Text(tr("Export Backup", "Eksportuoti kopija"), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onImportBackup,
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4B2216),
                            contentColor = Color(0xFFFFD6C9)
                        )
                    ) {
                        Text(tr("Import Backup", "Importuoti kopija"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
