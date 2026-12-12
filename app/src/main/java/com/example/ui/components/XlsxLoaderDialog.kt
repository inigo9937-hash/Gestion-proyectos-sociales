package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ParsedWorkbook
import com.example.data.XlsxWorkbookParser
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.SoftTerracotta
import com.example.ui.theme.WarmTerracotta

@Composable
fun XlsxLoaderDialog(
    hasActiveOrg: Boolean,
    onQuickCreateOrg: (name: String, taxId: String, sector: String) -> Unit,
    onOpenBundledWorkbook: () -> Unit,
    onPickFileFromDevice: () -> Unit,
    onPastedWorkbookReady: (ParsedWorkbook) -> Unit,
    onDismiss: () -> Unit,
) {
    var orgName by remember { mutableStateOf("") }
    var orgSector by remember { mutableStateOf("") }

    var tabName by remember { mutableStateOf("") }
    var pastedText by remember { mutableStateOf("") }
    val queuedTabs = remember { mutableStateListOf<Pair<String, String>>() }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.TableView, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cargar Excel (.xlsx) o Pegar Tabla")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!hasActiveOrg) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = AmberSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Paso previo: crea tu organización antes de importar",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberAlert,
                            )
                            OutlinedTextField(
                                value = orgName,
                                onValueChange = { orgName = it },
                                label = { Text("Nombre de la organización *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = orgSector,
                                onValueChange = { orgSector = it },
                                label = { Text("Sector (ej. Salud, Educación)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    if (orgName.isNotBlank()) {
                                        onQuickCreateOrg(
                                            orgName.trim(),
                                            "SIN-NIF",
                                            orgSector.ifBlank { "Social" },
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Crear Organización")
                            }
                        }
                    }
                }

                // Highlighted Option: Open bundled 18-sheet workbook in mobile card viewer
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Libro completo adjunto (18 hojas · Vista móvil)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Abre «plataforma-seguimiento-evaluacion-completo.csv» en tarjetas legibles para móvil, con buscador y navegación por pestañas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FilledTonalButton(
                            onClick = onOpenBundledWorkbook,
                            modifier = Modifier.fillMaxWidth().testTag("open_bundled_csv_btn"),
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ver libro de 18 hojas en móvil")
                        }
                    }
                }

                HorizontalDivider()

                // Option 1: Pick file from Android storage
                Text(text = "Opción 1 · Archivo del dispositivo (.xlsx o .csv)", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Selecciona cualquier archivo .xlsx o .csv guardado en Descargas o Drive. Se abrirá en el visor móvil adaptado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onPickFileFromDevice,
                    modifier = Modifier.fillMaxWidth().testTag("pick_device_xlsx_btn"),
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Buscar archivo .xlsx / .csv")
                }

                HorizontalDivider()

                // Option 2: Copy-Paste directly from Excel on PC/Mac
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Opción 2 · Copiar y pegar desde Excel", style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    text = "Si el selector de archivos del emulador no muestra tu archivo, copia las celdas en Excel (Ctrl+C) y pégalas aquí (Ctrl+V). Puedes añadir varias pestañas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = tabName,
                    onValueChange = { tabName = it; errorMsg = null },
                    label = { Text("Nombre de la pestaña (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = pastedText,
                    onValueChange = { pastedText = it; errorMsg = null },
                    label = { Text("Pega aquí las filas copiadas desde Excel *") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("paste_excel_input"),
                )

                if (queuedTabs.isNotEmpty()) {
                    Text(
                        text = "Pestañas listas (${queuedTabs.size}): ${queuedTabs.joinToString(", ") { it.first }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (pastedText.isNotBlank()) {
                                val label = tabName.trim().ifBlank { "Pestaña ${queuedTabs.size + 1}" }
                                queuedTabs.add(label to pastedText)
                                tabName = ""
                                pastedText = ""
                                errorMsg = null
                            }
                        },
                        enabled = pastedText.isNotBlank(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Otra pestaña")
                    }
                    Button(
                        onClick = {
                            val allTabs = queuedTabs.toMutableList()
                            if (pastedText.isNotBlank()) {
                                val label = tabName.trim().ifBlank { "Pestaña ${allTabs.size + 1}" }
                                allTabs.add(label to pastedText)
                            }
                            runCatching {
                                XlsxWorkbookParser.parsePastedSheets("Excel Pegado", allTabs)
                            }.onSuccess { workbook ->
                                onPastedWorkbookReady(workbook)
                            }.onFailure { err ->
                                errorMsg = err.message ?: "No se pudieron leer las celdas pegadas."
                            }
                        },
                        enabled = pastedText.isNotBlank() || queuedTabs.isNotEmpty(),
                        modifier = Modifier.weight(1f).testTag("process_pasted_excel_btn"),
                    ) {
                        Text("Abrir tabla")
                    }
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusBadge(
                        text = errorMsg!!,
                        backgroundColor = SoftTerracotta,
                        contentColor = WarmTerracotta,
                        icon = Icons.Filled.WarningAmber,
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
    )
}
