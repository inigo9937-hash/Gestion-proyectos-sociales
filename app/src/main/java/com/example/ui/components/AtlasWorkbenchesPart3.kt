package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AtlasConnectedMetrics
import com.example.data.AtlasPilotItem
import com.example.data.AtlasPillarId
import com.example.data.AtlasReferenceData
import com.example.data.AtlasWorkspaceState
import com.example.data.formatEuroInt
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified

@Composable
fun GovernanceWorkshop(
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    onUpdate: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
) {
    var viewMode by remember { mutableIntStateOf(0) } // 0=Niveles y Escenarios, 1=Actores
    var selectedScenarioIdx by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Conexión con Seguridad y Auditoría Senda", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Controles técnicos activos en Room: ${metrics.roomSecurityEnabledCount}/${metrics.roomSecurityTotalCount} · Gobernanza Atlas: ${metrics.governanceScore}/${AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = viewMode == 0, onClick = { viewMode = 0 }, label = { Text("Niveles y Desviaciones") })
            FilterChip(selected = viewMode == 1, onClick = { viewMode = 1 }, label = { Text("Actores y Stakeholders") })
        }

        if (viewMode == 0) {
            val scenario = AtlasReferenceData.GOVERNANCE_SCENARIOS[selectedScenarioIdx]
            SendaCard {
                Text("3 Niveles de Decisión (Capacidad Real Primero)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                AtlasReferenceData.GOVERNANCE_LEVELS.forEach { lvl ->
                    val isPrimary = lvl.name == scenario.primaryLevel
                    SendaCard(
                        containerColor = if (isPrimary) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.padding(vertical = 3.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(lvl.name, style = MaterialTheme.typography.labelLarge)
                            if (isPrimary) StatusBadge("DECISOR CLAVE", EmeraldSoft, EmeraldVerified)
                        }
                        Text(lvl.scope, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Escenarios Críticos de Ejecución", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AtlasReferenceData.GOVERNANCE_SCENARIOS.forEachIndexed { idx, sc ->
                        FilterChip(selected = idx == selectedScenarioIdx, onClick = { selectedScenarioIdx = idx }, label = { Text(sc.title) })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Alerta: ${scenario.trigger}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Acción correctiva: ${scenario.earlyCorrectiveAction}", style = MaterialTheme.typography.bodySmall)
                Text("Control de calidad: ${scenario.qualityCheck}", style = MaterialTheme.typography.bodySmall)
                Text("Evidencia: ${scenario.accountabilityOutput}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        } else {
            AtlasReferenceData.STAKEHOLDERS_MAP.forEach { st ->
                SendaCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(st.actor, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusBadge("${st.position} (${st.strength})", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Propósito: ${st.purpose}", style = MaterialTheme.typography.bodySmall)
                    Text("Mecanismo: ${st.mechanism}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Auditoría de Gobernanza y Evidencia", style = MaterialTheme.typography.titleSmall)
                StatusBadge("${metrics.governanceScore}/${AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.size}", EmeraldSoft, EmeraldVerified)
            }
            Spacer(modifier = Modifier.height(6.dp))
            AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.forEach { item ->
                val checked = state.governanceChecklist[item.id] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdate { curr -> curr.copy(governanceChecklist = curr.governanceChecklist + (item.id to !checked)) } }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Checkbox(checked = checked, onCheckedChange = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${item.area} · ${item.label}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun InnovationWorkshop(
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    onUpdate: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
) {
    var newTitle by remember { mutableStateOf("") }
    var newFocus by remember { mutableStateOf("") }
    var newMetric by remember { mutableStateOf("") }
    var newCostText by remember { mutableStateOf("850") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KeyMetricPill("Madurez Oslo", "${state.innovationReadiness}/5", Modifier.weight(1f))
                KeyMetricPill("Pilotos Validados", "${metrics.validatedPilotsCount}/${state.innovationPilots.size}", Modifier.weight(1f))
                KeyMetricPill("Inversión Activa", formatEuroInt(metrics.totalInnovationCost), Modifier.weight(1f))
            }
        }

        SendaCard {
            Text("1. Tipología de Innovación Social (Manual de Oslo)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AtlasReferenceData.INNOVATION_TYPES.forEach { t ->
                    FilterChip(selected = state.innovationType == t, onClick = { onUpdate { it.copy(innovationType = t) } }, label = { Text(t) })
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.innovationHypothesis,
                onValueChange = { v -> onUpdate { it.copy(innovationHypothesis = v) } },
                label = { Text("2. Hipótesis verificable («Si introducimos X, mediremos Y mejora»)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("atlas_innovation_hypothesis"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text("3. Escala de Madurez y Transferibilidad (${state.innovationReadiness}/5)", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AtlasReferenceData.INNOVATION_READINESS_LEVELS.forEach { (lvl, title, note) ->
                    FilterChip(
                        selected = state.innovationReadiness == lvl,
                        onClick = { onUpdate { it.copy(innovationReadiness = lvl) } },
                        label = { Text("$title · $note") },
                    )
                }
            }
        }

        SendaCard {
            Text("4. Cartera de Prototipos y Pilotos", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Los pilotos marcados como 'Descartado' dejan de sumar al presupuesto conservando su aprendizaje.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            state.innovationPilots.forEach { pilot ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pilot.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${pilot.focus} · Métrica: ${pilot.validationMetric} · ${formatEuroInt(pilot.pilotCost)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onUpdate { it.copy(innovationPilots = it.innovationPilots.filterNot { p -> p.id == pilot.id }) } }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Quitar piloto")
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AtlasReferenceData.PILOT_STATUSES.forEach { st ->
                            FilterChip(
                                selected = pilot.status == st,
                                onClick = {
                                    onUpdate { curr ->
                                        curr.copy(innovationPilots = curr.innovationPilots.map { if (it.id == pilot.id) it.copy(status = st) else it })
                                    }
                                },
                                label = { Text(st) },
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Nuevo piloto I+D+i *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = newFocus, onValueChange = { newFocus = it }, label = { Text("Foco") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = newMetric, onValueChange = { newMetric = it }, label = { Text("Métrica prueba") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = newCostText, onValueChange = { newCostText = it }, label = { Text("Coste (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (newTitle.isNotBlank()) {
                        val item = AtlasPilotItem(
                            id = "pil_${System.currentTimeMillis()}",
                            title = newTitle.trim(),
                            focus = newFocus.ifBlank { "Mejora de cobertura o adherencia" },
                            validationMetric = newMetric.ifBlank { "Comparativa frente a línea base" },
                            pilotCost = (newCostText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            status = "En diseño",
                        )
                        onUpdate { it.copy(innovationPilots = it.innovationPilots + item) }
                        newTitle = ""
                        newFocus = ""
                        newMetric = ""
                    }
                },
                enabled = newTitle.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Añadir piloto I+D+i")
            }
        }

        SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Control Ético y Transferencia", style = MaterialTheme.typography.titleSmall)
                StatusBadge("${metrics.innovationChecklistScore}/${AtlasReferenceData.INNOVATION_CHECKLIST_ITEMS.size}", EmeraldSoft, EmeraldVerified)
            }
            Spacer(modifier = Modifier.height(6.dp))
            AtlasReferenceData.INNOVATION_CHECKLIST_ITEMS.forEach { item ->
                val checked = state.innovationChecklist[item.id] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdate { curr -> curr.copy(innovationChecklist = curr.innovationChecklist + (item.id to !checked)) } }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Checkbox(checked = checked, onCheckedChange = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${item.area} · ${item.label}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun AtlasPillarKnowledgeModules(pillarId: AtlasPillarId) {
    val modules = remember(pillarId) { AtlasReferenceData.modulesForPillar(pillarId) }
    var expandedId by remember(pillarId) { mutableStateOf(modules.firstOrNull()?.id ?: "") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        modules.forEach { mod ->
            val isOpen = expandedId == mod.id
            SendaCard(modifier = Modifier.clickable { expandedId = if (isOpen) "" else mod.id }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${mod.indexLabel} · ${if (mod.isExpandedDepth) "Ampliación operativa" else "Base metodológica"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(mod.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Icon(if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = "Expandir módulo")
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(mod.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AnimatedVisibility(visible = isOpen) {
                    Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        mod.keyPoints.forEach { kp ->
                            Column {
                                Text(kp.heading, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(kp.detail, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                            Text("Criterio práctico", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(mod.operationalTip, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AtlasPillarToolbox(
    pillarId: AtlasPillarId,
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    onNotify: (String) -> Unit,
) {
    var stageFilter by remember { mutableStateOf("Todas") }
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current

    val kits = remember(pillarId, stageFilter) {
        AtlasReferenceData.INTERNAL_KITS.filter { it.pillarId == pillarId && (stageFilter == "Todas" || it.stage == stageFilter) }
    }
    val links = remember(pillarId, stageFilter) {
        AtlasReferenceData.EXTERNAL_LINKS.filter { it.pillarId == pillarId && (stageFilter == "Todas" || it.stage == stageFilter) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todas", "Elaboración", "Desarrollo", "Evaluación").forEach { stage ->
                FilterChip(selected = stageFilter == stage, onClick = { stageFilter = stage }, label = { Text(stage) })
            }
        }

        Text("Recursos propios con tus datos actuales", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        if (kits.isEmpty()) {
            SendaCard { Text("Selecciona 'Todas' para ver todas las plantillas del bloque.", style = MaterialTheme.typography.bodySmall) }
        } else {
            kits.forEach { kit ->
                SendaCard {
                    StatusBadge("${kit.stage} · ${kit.formatLabel}", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(kit.title, style = MaterialTheme.typography.titleSmall)
                    Text(kit.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val text = AtlasReferenceData.buildKitExportText(kit.id, state, metrics)
                            clipboard.setText(AnnotatedString(text))
                            onNotify("Plantilla '${kit.title}' copiada al portapapeles.")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar ficha / CSV con datos del proyecto")
                    }
                }
            }
        }

        Text("Recursos externos verificados (guías, BOE y portales)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        links.forEach { ext ->
            SendaCard(modifier = Modifier.clickable { uriHandler.openUri(ext.url) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${ext.stage} · ${ext.organization}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(ext.title, style = MaterialTheme.typography.titleSmall)
                        Text(ext.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.OpenInNew, contentDescription = "Abrir ${ext.title}", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
