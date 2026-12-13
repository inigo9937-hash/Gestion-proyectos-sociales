package com.example.ui.components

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AtlasConnectedMetrics
import com.example.data.AtlasReferenceData
import com.example.data.AtlasWorkspaceState
import com.example.data.VolunteerRolePlan
import com.example.data.formatEuroInt
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import kotlin.math.roundToInt

@Composable
fun AwarenessVolunteerWorkshop(
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    onUpdate: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=Sensibilización, 1=Voluntariado
    var newRole by remember { mutableStateOf("") }
    var newTraining by remember { mutableStateOf("Acogida básica y RGPD (4 h)") }
    var newVolunteersText by remember { mutableStateOf("4") }
    var newHoursText by remember { mutableStateOf("25") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                label = { Text("Sensibilización previa") },
                modifier = Modifier.testTag("atlas_sens_tab_0"),
            )
            FilterChip(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                label = { Text("Voluntariado (${metrics.totalVolunteersCount})") },
                modifier = Modifier.testTag("atlas_sens_tab_1"),
            )
        }

        if (activeTab == 0) {
            SendaCard {
                Text(
                    text = "1. Mensaje clave comunitario (sin estigma ni asistencialismo)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.awarenessMessage,
                    onValueChange = { v -> onUpdate { it.copy(awarenessMessage = v) } },
                    label = { Text("Narrativa de derechos y acogida del proyecto") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("atlas_awareness_message"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "2. Espacios y agentes locales activados (${state.awarenessTargets.size}/${AtlasReferenceData.AWARENESS_TARGET_OPTIONS.size})",
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(6.dp))
                AtlasReferenceData.AWARENESS_TARGET_OPTIONS.forEach { target ->
                    val checked = target in state.awarenessTargets
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdate { curr ->
                                    val next = if (checked) curr.awarenessTargets - target else curr.awarenessTargets + target
                                    curr.copy(awarenessTargets = next)
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = target, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Charlas y acciones previas: ${state.awarenessSessionsCount} sesiones",
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = state.awarenessSessionsCount.toFloat(),
                    onValueChange = { v -> onUpdate { it.copy(awarenessSessionsCount = v.roundToInt()) } },
                    valueRange = 0f..24f,
                )
                Text(
                    text = "Partida sensibilización previa: ${formatEuroInt(state.awarenessBudget)}",
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = state.awarenessBudget.toFloat().coerceIn(0f, 3000f),
                    onValueChange = { v -> onUpdate { it.copy(awarenessBudget = ((v / 50f).roundToInt() * 50).toDouble()) } },
                    valueRange = 0f..3000f,
                )
            }
        } else {
            SendaCard {
                Text(
                    text = "Plan de voluntariado (${metrics.totalVolunteersCount} pers. · ${metrics.totalPlannedVolunteerHours} h/año)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Las horas planificadas aquí se sincronizan con Recursos Humanos (Área 02).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (state.volunteerRoles.isEmpty()) {
                    Text(
                        text = "Sin perfiles voluntarios añadidos todavía.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    state.volunteerRoles.forEach { roleItem ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = roleItem.role, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${roleItem.volunteersCount} pers. × ${roleItem.hoursPerVolunteerYear} h/año = ${roleItem.volunteersCount * roleItem.hoursPerVolunteerYear} h · ${roleItem.initialTraining}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = {
                                    onUpdate { curr ->
                                        val nextRoles = curr.volunteerRoles.filterNot { it.id == roleItem.id }
                                        curr.copy(
                                            volunteerRoles = nextRoles,
                                            volunteerHoursTotal = nextRoles.sumOf { it.volunteersCount * it.hoursPerVolunteerYear },
                                        )
                                    }
                                },
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar perfil ${roleItem.role}")
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = newRole,
                    onValueChange = { newRole = it },
                    label = { Text("Nuevo perfil voluntario *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newVolunteersText,
                        onValueChange = { newVolunteersText = it },
                        label = { Text("Personas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = newHoursText,
                        onValueChange = { newHoursText = it },
                        label = { Text("H/año c/u") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = newTraining,
                    onValueChange = { newTraining = it },
                    label = { Text("Formación de acogida") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (newRole.isNotBlank()) {
                            val item = VolunteerRolePlan(
                                id = "vol_${System.currentTimeMillis()}",
                                role = newRole.trim(),
                                volunteersCount = (newVolunteersText.toIntOrNull() ?: 1).coerceAtLeast(1),
                                hoursPerVolunteerYear = (newHoursText.toIntOrNull() ?: 20).coerceAtLeast(1),
                                initialTraining = newTraining.ifBlank { "Acogida inicial (4 h)" },
                                insured = true,
                            )
                            onUpdate { curr ->
                                val next = curr.volunteerRoles + item
                                curr.copy(
                                    volunteerRoles = next,
                                    volunteerHoursTotal = next.sumOf { it.volunteersCount * it.hoursPerVolunteerYear },
                                )
                            }
                            newRole = ""
                        }
                    },
                    enabled = newRole.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().testTag("atlas_add_volunteer_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Añadir perfil voluntario")
                }
            }
        }

        // Control Ley 45/2015
        SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Control Ley 45/2015 del Voluntariado", style = MaterialTheme.typography.titleSmall)
                StatusBadge(
                    text = "${metrics.volunteerComplianceScore}/${AtlasReferenceData.VOLUNTEER_COMPLIANCE_ITEMS.size}",
                    backgroundColor = if (metrics.volunteerComplianceScore == AtlasReferenceData.VOLUNTEER_COMPLIANCE_ITEMS.size) EmeraldSoft else AmberSoft,
                    contentColor = if (metrics.volunteerComplianceScore == AtlasReferenceData.VOLUNTEER_COMPLIANCE_ITEMS.size) EmeraldVerified else AmberAlert,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            AtlasReferenceData.VOLUNTEER_COMPLIANCE_ITEMS.forEach { item ->
                val checked = state.volunteerComplianceChecks[item.id] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onUpdate { curr ->
                                curr.copy(
                                    volunteerComplianceChecks = curr.volunteerComplianceChecks + (item.id to !checked)
                                )
                            }
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Checkbox(checked = checked, onCheckedChange = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${item.area} · ${item.label}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
fun InterventionWorkshop(
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    onUpdate: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onSyncToLogicalFramework: () -> Unit,
    onPullFromLogicalFramework: () -> Unit,
) {
    var mode by remember { mutableIntStateOf(0) } // 0=Árbol, 1=EML/SMART, 2=Ciclo 4 fases, 3=Evaluación
    var activePhaseIdx by remember { mutableIntStateOf(0) }
    var newCause by remember { mutableStateOf("") }
    var newEffect by remember { mutableStateOf("") }
    var newComponent by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Conexión directa con Marco Lógico Room
        SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Conexión con Marco Lógico e Indicadores", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${metrics.roomLogicalNodesCount} nodos en Room · ${metrics.roomActiveIndicatorsCount}/${metrics.roomIndicatorsCount} indicadores activos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButtonSync(
                    label = "Enviar a Marco Lógico",
                    onClick = onSyncToLogicalFramework,
                    modifier = Modifier.weight(1f).testTag("atlas_push_eml_btn"),
                )
                OutlinedButton(
                    onClick = onPullFromLogicalFramework,
                    modifier = Modifier.weight(1f).testTag("atlas_pull_eml_btn"),
                ) {
                    Text("Traer de Room")
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Árbol y Territorio", "EML · SMART · CCT", "Ciclo 4 Fases", "Matriz Evaluación").forEachIndexed { idx, label ->
                FilterChip(
                    selected = mode == idx,
                    onClick = { mode = idx },
                    label = { Text(label) },
                    modifier = Modifier.testTag("atlas_int_mode_$idx"),
                )
            }
        }

        when (mode) {
            0 -> {
                SendaCard {
                    StatusBadge(
                        text = "EVITAR FALACIA: NO FORMULAR COMO 'FALTA DE UN SERVICIO'",
                        backgroundColor = AmberSoft,
                        contentColor = AmberAlert,
                        icon = Icons.Filled.Warning,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.centralProblem,
                        onValueChange = { v -> onUpdate { it.copy(centralProblem = v) } },
                        label = { Text("Tronco · Problema central (déficit real de la población)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("atlas_central_problem"),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.physicalLocation,
                            onValueChange = { v -> onUpdate { it.copy(physicalLocation = v) } },
                            label = { Text("Localización física") },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = state.territorialScope,
                            onValueChange = { v -> onUpdate { it.copy(territorialScope = v) } },
                            label = { Text("Ámbito territorial") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Raíces · Causas (${state.causes.size})", style = MaterialTheme.typography.titleSmall)
                    state.causes.forEachIndexed { idx, cause ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("• $cause", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                onUpdate { curr -> curr.copy(causes = curr.causes.filterIndexed { i, _ -> i != idx }) }
                            }) { Icon(Icons.Filled.Delete, contentDescription = "Quitar causa") }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newCause,
                            onValueChange = { newCause = it },
                            label = { Text("Añadir causa raíz") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                if (newCause.isNotBlank()) {
                                    onUpdate { it.copy(causes = it.causes + newCause.trim()) }
                                    newCause = ""
                                }
                            },
                            enabled = newCause.isNotBlank(),
                        ) { Text("+") }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Copa · Efectos si no se actúa (${state.effects.size})", style = MaterialTheme.typography.titleSmall)
                    state.effects.forEachIndexed { idx, eff ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("• $eff", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                onUpdate { curr -> curr.copy(effects = curr.effects.filterIndexed { i, _ -> i != idx }) }
                            }) { Icon(Icons.Filled.Delete, contentDescription = "Quitar efecto") }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newEffect,
                            onValueChange = { newEffect = it },
                            label = { Text("Añadir efecto") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                if (newEffect.isNotBlank()) {
                                    onUpdate { it.copy(effects = it.effects + newEffect.trim()) }
                                    newEffect = ""
                                }
                            },
                            enabled = newEffect.isNotBlank(),
                        ) { Text("+") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.directBeneficiaries,
                        onValueChange = { v -> onUpdate { it.copy(directBeneficiaries = v) } },
                        label = { Text("Destinatarios directos caracterizados") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = state.indirectBeneficiaries,
                        onValueChange = { v -> onUpdate { it.copy(indirectBeneficiaries = v) } },
                        label = { Text("Destinatarios indirectos") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            1 -> {
                SendaCard {
                    Text("Lógica Vertical EML y Fórmula CCT", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.finObjective,
                        onValueChange = { v -> onUpdate { it.copy(finObjective = v) } },
                        label = { Text("4. Fin (Objetivo General / Impacto)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.smartObjective,
                        onValueChange = { v -> onUpdate { it.copy(smartObjective = v) } },
                        label = { Text("3. Propósito único (Objetivo Específico SMART)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("atlas_smart_objective"),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("2. Componentes / Resultados (${state.components.size})", style = MaterialTheme.typography.labelLarge)
                    state.components.forEachIndexed { idx, comp ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("R${idx + 1}. $comp", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                onUpdate { curr -> curr.copy(components = curr.components.filterIndexed { i, _ -> i != idx }) }
                            }) { Icon(Icons.Filled.Delete, contentDescription = "Eliminar componente") }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newComponent,
                            onValueChange = { newComponent = it },
                            label = { Text("Añadir componente / servicio") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                if (newComponent.isNotBlank()) {
                                    onUpdate { it.copy(components = it.components + newComponent.trim()) }
                                    newComponent = ""
                                }
                            },
                            enabled = newComponent.isNotBlank(),
                        ) { Text("+") }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Desglose CCT del indicador", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = state.cctQuantity, onValueChange = { v -> onUpdate { it.copy(cctQuantity = v) } }, label = { Text("Cantidad (cuánto)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = state.cctQuality, onValueChange = { v -> onUpdate { it.copy(cctQuality = v) } }, label = { Text("Calidad (criterio de logro)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = state.cctTime, onValueChange = { v -> onUpdate { it.copy(cctTime = v) } }, label = { Text("Tiempo (plazo exacto)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = state.baselineNote, onValueChange = { v -> onUpdate { it.copy(baselineNote = v) } }, label = { Text("Línea de base") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = state.verificationMethod, onValueChange = { v -> onUpdate { it.copy(verificationMethod = v) } }, label = { Text("Medio de verificación") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }

                // SMART Audit
                SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Auditoría SMART", style = MaterialTheme.typography.titleSmall)
                        StatusBadge(
                            text = "${metrics.smartValidCount}/5 " + if (metrics.smartValidCount == 5) "VÁLIDO" else "REVISAR",
                            backgroundColor = if (metrics.smartValidCount == 5) EmeraldSoft else AmberSoft,
                            contentColor = if (metrics.smartValidCount == 5) EmeraldVerified else AmberAlert,
                            icon = if (metrics.smartValidCount == 5) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AtlasReferenceData.SMART_CRITERIA.forEach { (key, title, question) ->
                        val checked = state.smartChecks[key] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdate { curr -> curr.copy(smartChecks = curr.smartChecks + (key to !checked)) }
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(title, style = MaterialTheme.typography.labelLarge)
                                Text(question, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            2 -> {
                SendaCard {
                    Text("Ciclo Secuencial de 4 Fases", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AtlasReferenceData.CYCLE_PHASES.forEachIndexed { idx, ph ->
                            FilterChip(
                                selected = activePhaseIdx == idx,
                                onClick = { activePhaseIdx = idx },
                                label = { Text("${ph.step}: ${ph.name}") },
                            )
                        }
                    }
                    val phase = AtlasReferenceData.CYCLE_PHASES[activePhaseIdx]
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("${phase.step} · ${phase.name}", style = MaterialTheme.typography.titleMedium)
                    Text(phase.focus, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(phase.deliverables, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("4 errores frecuentes a evitar antes de presentar:", style = MaterialTheme.typography.labelLarge, color = AmberAlert)
                    Spacer(modifier = Modifier.height(4.dp))
                    listOf(
                        "1. Objetivos vagos o multidimensionales imposibles de medir.",
                        "2. Mezclar en un mismo enunciado propósito, resultados y actividades.",
                        "3. Empezar por actividades y deducir después qué objetivos logran.",
                        "4. Metas desproporcionadas para el tiempo y presupuesto disponibles.",
                    ).forEach { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            else -> {
                SendaCard {
                    Text("Modalidad de Evaluación", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AtlasReferenceData.EVALUATOR_MODES.forEach { (id, label, _) ->
                            FilterChip(
                                selected = state.evaluatorType == id,
                                onClick = { onUpdate { it.copy(evaluatorType = id) } },
                                label = { Text(label) },
                            )
                        }
                    }
                    val activeEval = AtlasReferenceData.EVALUATOR_MODES.firstOrNull { it.first == state.evaluatorType }
                    if (activeEval != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(activeEval.third, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Matriz de Evaluación de 4 Niveles (CCT + Triangulación)", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    listOf(
                        Triple("Fin / General (Impacto ex post)", state.finObjective.ifBlank { "Por definir en EML" }, "Estadística pública + grupos de discusión"),
                        Triple("Propósito SMART (Eficacia)", "${state.cctQuantity.ifBlank { "Cant." }} · ${state.cctQuality.ifBlank { "Cal." }} · ${state.cctTime.ifBlank { "Plazo" }}", state.verificationMethod.ifBlank { "Censo / escala + entrevistas" }),
                        Triple("Componentes (Producto)", "${state.components.size} componente(s) entregados", "Actas, partes de asistencia y observación"),
                        Triple("Actividades (Eficiencia)", "${state.activityItems.size} tareas · ${formatEuroInt(metrics.totalActivitiesCost)}", "Contabilidad analítica y coste por participante"),
                    ).forEach { (lvl, ind, tech) ->
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        Text(lvl, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(ind, style = MaterialTheme.typography.bodySmall)
                        Text("Técnica: $tech", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilledTonalButtonSync(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(onClick = onClick, modifier = modifier) {
        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, maxLines = 1)
    }
}
