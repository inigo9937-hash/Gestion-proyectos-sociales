package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AtlasConnectedMetrics
import com.example.data.AtlasReferenceData
import com.example.data.AtlasWorkspaceState
import com.example.data.ProjectEntity
import com.example.data.formatEuroInt

@Composable
fun AtlasDossierDialog(
    project: ProjectEntity,
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    onUpdateProjectName: (String) -> Unit,
    onDownloadXlsx: () -> Unit,
    onResetAtlas: () -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val summaryText = buildString {
        appendLine("FICHA EJECUTIVA INTEGRAL: ${state.projectName} (${project.code})")
        appendLine("Territorio: ${project.region} · Sector: ${project.sector} · Cobertura: ${project.currentCoveragePct}% (piso ${project.coverageFloorPct}%)")
        appendLine("Madurez Atlas: ${metrics.overallReadinessPct}%")
        appendLine()
        appendLine("00 · SENSIBILIZACIÓN Y VOLUNTARIADO (Ley 45/2015)")
        appendLine("- Espacios locales: ${state.awarenessTargets.size} · Sesiones: ${state.awarenessSessionsCount} (${formatEuroInt(metrics.awarenessBudget)})")
        appendLine("- Voluntariado: ${metrics.totalVolunteersCount} personas (${metrics.totalPlannedVolunteerHours} h/año) · Control Ley 45/2015: ${metrics.volunteerComplianceScore}/${AtlasReferenceData.VOLUNTEER_COMPLIANCE_ITEMS.size}")
        appendLine()
        appendLine("01 · INTERVENCIÓN TÉCNICA Y MARCO LÓGICO")
        appendLine("- Problema central: ${state.centralProblem.ifBlank { "(Sin redactar)" }}")
        appendLine("- Propósito SMART (${metrics.smartValidCount}/5): ${state.smartObjective.ifBlank { "(Sin redactar)" }}")
        appendLine("- Evaluación: ${state.evaluatorType} · Room: ${metrics.roomLogicalNodesCount} nodos EML, ${metrics.roomActiveIndicatorsCount}/${metrics.roomIndicatorsCount} indicadores activos")
        appendLine()
        appendLine("02 · RECURSOS, FINANZAS Y ESPAÑA")
        appendLine("- Presupuesto Atlas: ${formatEuroInt(metrics.grandTotalBudget)} (Indirectos ${state.indirectRatePct}% · Imprevistos ${state.contingencyRatePct}%)")
        appendLine("- Conexión Finanzas Room: Subvenciones ${formatEuroInt(metrics.roomGrantsTotalAmount)} · Ejecutado ${formatEuroInt(metrics.roomExecutedExpensesTotal)}")
        appendLine("- Requisitos sede electrónica España: ${metrics.filingScore}/${AtlasReferenceData.SPANISH_FILING_CHECKLIST.size}")
        appendLine()
        appendLine("03 · MARKETING Y FUNDRAISING")
        appendLine("- Canales: ${state.marketingChannels.size} · Visibilidad: ${metrics.visibilityScore}/3")
        appendLine("- Captación bruta/neta: ${formatEuroInt(metrics.grossFundraising)} / ${formatEuroInt(metrics.netFundraising)}")
        appendLine()
        appendLine("04 · DIRECCIÓN Y GOBERNANZA")
        appendLine("- Controles gobernanza: ${metrics.governanceScore}/${AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.size} · Seguridad RBAC/ISO: ${metrics.roomSecurityEnabledCount}/${metrics.roomSecurityTotalCount}")
        appendLine()
        appendLine("05 · I+D+i SOCIAL (OSLO)")
        appendLine("- Tipología: ${state.innovationType} (Madurez ${state.innovationReadiness}/5)")
        appendLine("- Pilotos validados: ${metrics.validatedPilotsCount}/${state.innovationPilots.size} · Inversión activa: ${formatEuroInt(metrics.totalInnovationCost)}")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(tonalElevation = 2.dp, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cerrar ficha")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ficha Ejecutiva Consolidada", style = MaterialTheme.typography.titleMedium)
                            Text("${project.code} · Atlas Social + Datos Room", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Ficha Social ${project.code}")
                                    putExtra(Intent.EXTRA_TEXT, summaryText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Compartir ficha"))
                            },
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Compartir resumen")
                        }
                    }
                }
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SendaCard {
                        OutlinedTextField(
                            value = state.projectName,
                            onValueChange = onUpdateProjectName,
                            label = { Text("Título en la Guía Atlas") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeyMetricPill("Madurez Atlas", "${metrics.overallReadinessPct}%", Modifier.weight(1f))
                            KeyMetricPill("Presupuesto", formatEuroInt(metrics.grandTotalBudget), Modifier.weight(1f))
                        }
                    }
                }

                item {
                    DossierBlockCard("00 · Sensibilización y Voluntariado") {
                        Text("Espacios activados: ${state.awarenessTargets.size} · Sesiones: ${state.awarenessSessionsCount} (${formatEuroInt(metrics.awarenessBudget)})", style = MaterialTheme.typography.bodySmall)
                        Text("Voluntariado: ${metrics.totalVolunteersCount} pers. (${metrics.totalPlannedVolunteerHours} h/año) · Ley 45/2015: ${metrics.volunteerComplianceScore}/4", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    DossierBlockCard("01 · Intervención Técnica y Room EML") {
                        Text("Problema: ${state.centralProblem.ifBlank { "Pendiente de definir" }}", style = MaterialTheme.typography.bodySmall)
                        Text("Objetivo SMART (${metrics.smartValidCount}/5): ${state.smartObjective.ifBlank { "Pendiente de definir" }}", style = MaterialTheme.typography.bodySmall)
                        Text("Room: ${metrics.roomLogicalNodesCount} nodos · ${metrics.roomActiveIndicatorsCount}/${metrics.roomIndicatorsCount} indicadores activos · ${metrics.roomFieldRecordsCount} registros campo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                item {
                    DossierBlockCard("02 · Recursos, Finanzas y España") {
                        Text("Presupuesto planificado Atlas: ${formatEuroInt(metrics.grandTotalBudget)} (RR.HH. ${formatEuroInt(metrics.totalStaffCost)})", style = MaterialTheme.typography.bodySmall)
                        Text("Finanzas Room: Subvenciones ${formatEuroInt(metrics.roomGrantsTotalAmount)} · Ejecutado ${formatEuroInt(metrics.roomExecutedExpensesTotal)}", style = MaterialTheme.typography.bodySmall)
                        Text("Trámites convocatoria España: ${metrics.filingScore}/${AtlasReferenceData.SPANISH_FILING_CHECKLIST.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                item {
                    DossierBlockCard("03 · Marketing y Fundraising") {
                        Text("Canales activos: ${state.marketingChannels.size} · Visibilidad: ${metrics.visibilityScore}/3", style = MaterialTheme.typography.bodySmall)
                        Text("Captación bruta / neta: ${formatEuroInt(metrics.grossFundraising)} / ${formatEuroInt(metrics.netFundraising)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    DossierBlockCard("04 · Dirección y Gobernanza") {
                        Text("Controles gobernanza Atlas: ${metrics.governanceScore}/${AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.size}", style = MaterialTheme.typography.bodySmall)
                        Text("Controles Seguridad Room: ${metrics.roomSecurityEnabledCount}/${metrics.roomSecurityTotalCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                item {
                    DossierBlockCard("05 · I+D+i Social (Manual de Oslo)") {
                        Text("${state.innovationType} · Madurez ${state.innovationReadiness}/5", style = MaterialTheme.typography.bodySmall)
                        Text("Pilotos validados: ${metrics.validatedPilotsCount}/${state.innovationPilots.size} · Activos: ${formatEuroInt(metrics.totalInnovationCost)}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onDownloadXlsx,
                            modifier = Modifier.fillMaxWidth().testTag("dossier_download_xlsx_btn"),
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Descargar Excel del Proyecto (.xlsx)")
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(summaryText))
                                onNotify("Ficha técnica copiada al portapapeles.")
                            },
                            modifier = Modifier.fillMaxWidth().testTag("dossier_copy_btn"),
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar ficha técnica")
                        }
                        OutlinedButton(
                            onClick = {
                                onResetAtlas()
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restablecer guía de este proyecto")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DossierBlockCard(
    title: String,
    content: @Composable () -> Unit,
) {
    SendaCard {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        content()
    }
}
