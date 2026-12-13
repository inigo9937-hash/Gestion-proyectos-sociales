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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AtlasActivityLineItem
import com.example.data.AtlasConnectedMetrics
import com.example.data.AtlasMaterialResource
import com.example.data.AtlasReferenceData
import com.example.data.AtlasStaffMember
import com.example.data.AtlasWorkspaceState
import com.example.data.GrantEntity
import com.example.data.formatEuroInt
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import kotlin.math.roundToInt

@Composable
fun ResourcesFinanceWorkshop(
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    projectGrants: List<GrantEntity>,
    onUpdate: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onSyncActivitiesToFinance: (grantId: String) -> Unit,
    onDownloadAtlasXlsx: () -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=RRHH, 1=Materiales, 2=Actividades, 3=Doble Entrada, 4=España
    var newRole by remember { mutableStateOf("") }
    var newHoursText by remember { mutableStateOf("20") }
    var newGrossText by remember { mutableStateOf("1600") }

    var newMatName by remember { mutableStateOf("") }
    var newMatCategory by remember { mutableStateOf("Equipamiento") }
    var newMatOwnership by remember { mutableStateOf("Alquilado") }
    var newMatCostText by remember { mutableStateOf("600") }

    var newActResult by remember { mutableStateOf("R2 · Atención directa") }
    var newActName by remember { mutableStateOf("") }
    var newActUnit by remember { mutableStateOf("Horas") }
    var newActQtyText by remember { mutableStateOf("20") }
    var newActUnitCostText by remember { mutableStateOf("25") }

    var selectedGrantIdx by remember { mutableIntStateOf(0) }
    var selectedSubsidyId by remember { mutableStateOf(AtlasReferenceData.SPANISH_SUBSIDY_LINES.first().id) }
    val uriHandler = LocalUriHandler.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Resumen Presupuestario + Regla 10% / 5% + Descarga XLSX
        SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Presupuesto Vivo Atlas vs. Finanzas Room", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Total Atlas: ${formatEuroInt(metrics.grandTotalBudget)} · Subvenciones Room: ${formatEuroInt(metrics.roomGrantsTotalAmount)} · Ejecutado: ${formatEuroInt(metrics.roomExecutedExpensesTotal)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val indirectOk = state.indirectRatePct <= 10.0
            val contingencyOk = state.contingencyRatePct <= 5.0
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(
                    text = "Indirectos ${String.format("%.1f", state.indirectRatePct)}% " + if (indirectOk) "(≤10%)" else "(EXCEDE)",
                    backgroundColor = if (indirectOk) EmeraldSoft else AmberSoft,
                    contentColor = if (indirectOk) EmeraldVerified else AmberAlert,
                )
                StatusBadge(
                    text = "Imprevistos ${String.format("%.1f", state.contingencyRatePct)}% " + if (contingencyOk) "(≤5%)" else "(EXCEDE)",
                    backgroundColor = if (contingencyOk) EmeraldSoft else AmberSoft,
                    contentColor = if (contingencyOk) EmeraldVerified else AmberAlert,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onDownloadAtlasXlsx,
                modifier = Modifier.fillMaxWidth().testTag("atlas_download_xlsx_btn"),
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Descargar Excel del Proyecto (.xlsx)")
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("RR.HH.", "Materiales y Eval.", "Por Actividades", "Doble Entrada", "Subvenciones España").forEachIndexed { idx, label ->
                FilterChip(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    label = { Text(label) },
                    modifier = Modifier.testTag("atlas_rec_tab_$idx"),
                )
            }
        }

        when (activeTab) {
            0 -> {
                SendaCard {
                    Text("Plantilla Remunerada (${formatEuroInt(metrics.totalStaffCost)}/año)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    state.staff.forEach { member ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.role, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${member.hoursPerWeek}h/sem · ${formatEuroInt(member.grossMonthlySalary)}/mes + ${member.employerSocialSecurityPct}% SS → ${formatEuroInt(member.annualTotalCost())}/año",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onUpdate { it.copy(staff = it.staff.filterNot { s -> s.id == member.id }) } }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Quitar puesto")
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newRole, onValueChange = { newRole = it }, label = { Text("Puesto remunerado *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newHoursText, onValueChange = { newHoursText = it }, label = { Text("H/sem") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newGrossText, onValueChange = { newGrossText = it }, label = { Text("Bruto/mes (€)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (newRole.isNotBlank()) {
                                val st = AtlasStaffMember(
                                    id = "st_${System.currentTimeMillis()}",
                                    role = newRole.trim(),
                                    contractType = "Convenio Intervención Social",
                                    hoursPerWeek = (newHoursText.toIntOrNull() ?: 20).coerceIn(1, 40),
                                    grossMonthlySalary = (newGrossText.toDoubleOrNull() ?: 1600.0).coerceAtLeast(100.0),
                                    employerSocialSecurityPct = 31.5,
                                    months = 12,
                                )
                                onUpdate { it.copy(staff = it.staff + st) }
                                newRole = ""
                            }
                        },
                        enabled = newRole.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Añadir puesto RR.HH.")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Voluntariado complementario: ${state.volunteerHoursTotal} h/año", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = state.volunteerHoursTotal.toFloat().coerceIn(0f, 1500f),
                        onValueChange = { v -> onUpdate { it.copy(volunteerHoursTotal = ((v / 20f).roundToInt() * 20)) } },
                        valueRange = 0f..1500f,
                    )
                }
            }

            1 -> {
                SendaCard {
                    Text("Materiales, Espacios y Evaluación", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    state.materials.forEach { mat ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${mat.name} (${mat.ownership})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("${mat.category} · ${formatEuroInt(mat.estimatedCost)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onUpdate { it.copy(materials = it.materials.filterNot { m -> m.id == mat.id }) } }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Quitar recurso")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newMatName, onValueChange = { newMatName = it }, label = { Text("Recurso o partida *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Propio", "Cedido", "Alquilado", "Adquirido").forEach { own ->
                            FilterChip(selected = newMatOwnership == own, onClick = { newMatOwnership = own }, label = { Text(own) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Equipamiento", "Espacio", "Servicios", "Ayudas directas").forEach { cat ->
                            FilterChip(selected = newMatCategory == cat, onClick = { newMatCategory = cat }, label = { Text(cat) })
                        }
                    }
                    if (newMatOwnership == "Alquilado" || newMatOwnership == "Adquirido") {
                        OutlinedTextField(
                            value = newMatCostText,
                            onValueChange = { newMatCostText = it },
                            label = { Text("Coste imputado (€)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (newMatName.isNotBlank()) {
                                val cost = if (newMatOwnership == "Propio" || newMatOwnership == "Cedido") 0.0 else (newMatCostText.toDoubleOrNull() ?: 0.0)
                                val item = AtlasMaterialResource(
                                    id = "mat_${System.currentTimeMillis()}",
                                    name = newMatName.trim(),
                                    category = newMatCategory,
                                    ownership = newMatOwnership,
                                    estimatedCost = cost.coerceAtLeast(0.0),
                                )
                                onUpdate { it.copy(materials = it.materials + item) }
                                newMatName = ""
                            }
                        },
                        enabled = newMatName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Añadir recurso material") }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Costes de evaluación y línea de base: ${formatEuroInt(state.evaluationCost)}", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = state.evaluationCost.toFloat().coerceIn(0f, 4000f),
                        onValueChange = { v -> onUpdate { it.copy(evaluationCost = ((v / 50f).roundToInt() * 50).toDouble()) } },
                        valueRange = 0f..4000f,
                    )
                    Text("Gastos indirectos (${String.format("%.1f", state.indirectRatePct)}% · Máx. 10%):", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = state.indirectRatePct.toFloat().coerceIn(0f, 20f),
                        onValueChange = { v -> onUpdate { it.copy(indirectRatePct = ((v * 2).roundToInt() / 2.0)) } },
                        valueRange = 0f..20f,
                    )
                    Text("Imprevistos (${String.format("%.1f", state.contingencyRatePct)}% · Máx. 5%):", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = state.contingencyRatePct.toFloat().coerceIn(0f, 12f),
                        onValueChange = { v -> onUpdate { it.copy(contingencyRatePct = ((v * 2).roundToInt() / 2.0)) } },
                        valueRange = 0f..12f,
                    )
                }
            }

            2 -> {
                SendaCard {
                    Text("Presupuesto por Actividades (${formatEuroInt(metrics.totalActivitiesCost)})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    state.activityItems.forEach { act ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(act.resultGroup, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(act.activity, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("${act.quantity} ${act.unit} × ${formatEuroInt(act.unitCost)} = ${formatEuroInt(act.totalCost)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onUpdate { it.copy(activityItems = it.activityItems.filterNot { a -> a.id == act.id }) } }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar actividad")
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("R1 · Diagnóstico", "R2 · Atención directa", "R3 · Evaluación").forEach { res ->
                            FilterChip(selected = newActResult == res, onClick = { newActResult = res }, label = { Text(res) })
                        }
                    }
                    OutlinedTextField(value = newActName, onValueChange = { newActName = it }, label = { Text("Actividad o tarea *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = newActUnit, onValueChange = { newActUnit = it }, label = { Text("Unidad") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newActQtyText, onValueChange = { newActQtyText = it }, label = { Text("Cant.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(value = newActUnitCostText, onValueChange = { newActUnitCostText = it }, label = { Text("€/ud") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.8f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (newActName.isNotBlank()) {
                                val item = AtlasActivityLineItem(
                                    id = "act_${System.currentTimeMillis()}",
                                    resultGroup = newActResult,
                                    activity = newActName.trim(),
                                    unit = newActUnit.ifBlank { "Horas" },
                                    quantity = (newActQtyText.toIntOrNull() ?: 1).coerceAtLeast(0),
                                    unitCost = (newActUnitCostText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                )
                                onUpdate { it.copy(activityItems = it.activityItems + item) }
                                newActName = ""
                            }
                        },
                        enabled = newActName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Añadir actividad presupuestada") }

                    Spacer(modifier = Modifier.height(10.dp))
                    if (projectGrants.isEmpty()) {
                        Text(
                            text = "Crea una subvención en la pestaña 'Finanzas' para transferir estas actividades como partidas planificadas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        val safeIdx = selectedGrantIdx.coerceIn(0, projectGrants.lastIndex)
                        val targetGrant = projectGrants[safeIdx]
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            projectGrants.forEachIndexed { idx, g ->
                                FilterChip(selected = idx == safeIdx, onClick = { selectedGrantIdx = idx }, label = { Text(g.name) })
                            }
                        }
                        OutlinedButton(
                            onClick = { onSyncActivitiesToFinance(targetGrant.id) },
                            enabled = state.activityItems.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().testTag("atlas_sync_finance_btn"),
                        ) {
                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enviar partidas a '${targetGrant.name}'")
                        }
                    }
                }
            }

            3 -> {
                val mix = state.fundingMix
                SendaCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Matriz de Doble Entrada (8 partidas × 4 fuentes)", style = MaterialTheme.typography.titleSmall)
                        StatusBadge(
                            text = "${mix.totalPct}%",
                            backgroundColor = if (mix.totalPct == 100) EmeraldSoft else AmberSoft,
                            contentColor = if (mix.totalPct == 100) EmeraldVerified else AmberAlert,
                            icon = if (mix.totalPct == 100) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Aportación propia: ${mix.ownContributionPct}% (${formatEuroInt(metrics.grandTotalBudget * mix.ownContributionPct / 100.0)})", style = MaterialTheme.typography.labelMedium)
                    Slider(value = mix.ownContributionPct.toFloat(), onValueChange = { v -> onUpdate { it.copy(fundingMix = it.fundingMix.copy(ownContributionPct = v.roundToInt())) } }, valueRange = 0f..100f)

                    Text("2. Beneficiarios / Especie: ${mix.beneficiaryValuedPct}% (${formatEuroInt(metrics.grandTotalBudget * mix.beneficiaryValuedPct / 100.0)})", style = MaterialTheme.typography.labelMedium)
                    Slider(value = mix.beneficiaryValuedPct.toFloat(), onValueChange = { v -> onUpdate { it.copy(fundingMix = it.fundingMix.copy(beneficiaryValuedPct = v.roundToInt())) } }, valueRange = 0f..100f)

                    Text("3. Actividades propias / RSC: ${mix.privateFundraisingPct}% (${formatEuroInt(metrics.grandTotalBudget * mix.privateFundraisingPct / 100.0)})", style = MaterialTheme.typography.labelMedium)
                    Slider(value = mix.privateFundraisingPct.toFloat(), onValueChange = { v -> onUpdate { it.copy(fundingMix = it.fundingMix.copy(privateFundraisingPct = v.roundToInt())) } }, valueRange = 0f..100f)

                    Text("4. Subvención pública externa: ${mix.publicGrantPct}% (${formatEuroInt(metrics.grandTotalBudget * mix.publicGrantPct / 100.0)})", style = MaterialTheme.typography.labelMedium)
                    Slider(value = mix.publicGrantPct.toFloat(), onValueChange = { v -> onUpdate { it.copy(fundingMix = it.fundingMix.copy(publicGrantPct = v.roundToInt())) } }, valueRange = 0f..100f)
                }
            }

            else -> {
                val selectedLine = AtlasReferenceData.SPANISH_SUBSIDY_LINES.firstOrNull { it.id == selectedSubsidyId }
                    ?: AtlasReferenceData.SPANISH_SUBSIDY_LINES.first()
                SendaCard {
                    Text("Líneas de Subvención en España (LGS 38/2003)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AtlasReferenceData.SPANISH_SUBSIDY_LINES.forEach { line ->
                            FilterChip(
                                selected = line.id == selectedLine.id,
                                onClick = { selectedSubsidyId = line.id },
                                label = { Text(line.name) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(selectedLine.organism, style = MaterialTheme.typography.labelLarge)
                    Text("Ámbito: ${selectedLine.scope}", style = MaterialTheme.typography.bodySmall)
                    Text("Requisitos: ${selectedLine.requirements}", style = MaterialTheme.typography.bodySmall)
                    Text("Justificación: ${selectedLine.justification}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    selectedLine.links.forEach { lnk ->
                        OutlinedButton(
                            onClick = { uriHandler.openUri(lnk.url) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${lnk.label} (${lnk.domain})", maxLines = 1)
                        }
                    }
                }

                SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Control previo sede electrónica", style = MaterialTheme.typography.titleSmall)
                        StatusBadge("${metrics.filingScore}/${AtlasReferenceData.SPANISH_FILING_CHECKLIST.size}", EmeraldSoft, EmeraldVerified)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AtlasReferenceData.SPANISH_FILING_CHECKLIST.forEach { item ->
                        val checked = state.filingChecks[item.id] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdate { curr -> curr.copy(filingChecks = curr.filingChecks + (item.id to !checked)) }
                                }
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
    }
}

@Composable
fun MarketingFundraisingWorkshop(
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    onUpdate: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
) {
    var mode by remember { mutableIntStateOf(0) } // 0=Difusión, 1=Visibilidad, 2=Fundraising

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KeyMetricPill("Captación Bruta", formatEuroInt(metrics.grossFundraising), Modifier.weight(1f))
                KeyMetricPill("Ingreso Neto", formatEuroInt(metrics.netFundraising), Modifier.weight(1f))
                KeyMetricPill("ROI", "${String.format("%.1f", metrics.roiRatio)}x", Modifier.weight(0.7f))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Canales (${state.marketingChannels.size})", "Visibilidad (${metrics.visibilityScore}/3)", "Fundraising").forEachIndexed { idx, label ->
                FilterChip(selected = mode == idx, onClick = { mode = idx }, label = { Text(label) })
            }
        }

        when (mode) {
            0 -> {
                AtlasReferenceData.MARKETING_CHANNEL_LIBRARY.forEach { ch ->
                    val active = ch.name in state.marketingChannels
                    SendaCard(
                        containerColor = if (active) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.clickable {
                            onUpdate { curr ->
                                val next = if (active) curr.marketingChannels - ch.name else curr.marketingChannels + ch.name
                                curr.copy(marketingChannels = next)
                            }
                        },
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(ch.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            StatusBadge(if (active) "ACTIVO" else "INACTIVO", if (active) EmeraldSoft else MaterialTheme.colorScheme.surfaceVariant, if (active) EmeraldVerified else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Público: ${ch.audience} · ${ch.format}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(ch.contentFocus, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            1 -> {
                SendaCard {
                    Text("Auditoría de Visibilidad Institucional", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    AtlasReferenceData.VISIBILITY_AUDIT_QUESTIONS.forEach { q ->
                        val checked = state.visibilityChecks[q.id] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdate { curr -> curr.copy(visibilityChecks = curr.visibilityChecks + (q.id to !checked)) } }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(q.label, style = MaterialTheme.typography.labelLarge)
                                Text(q.question, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            else -> {
                SendaCard {
                    Text("Simulador de Captación Privada", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Socios/as recurrentes: ${state.recurringDonorsTarget} (${formatEuroInt(metrics.annualRecurringIncome)}/año)", style = MaterialTheme.typography.labelLarge)
                    Slider(value = state.recurringDonorsTarget.toFloat().coerceIn(0f, 300f), onValueChange = { v -> onUpdate { it.copy(recurringDonorsTarget = ((v / 5f).roundToInt() * 5)) } }, valueRange = 0f..300f)

                    Text("Cuota media mensual: ${formatEuroInt(state.averageMonthlyGift)}/mes", style = MaterialTheme.typography.labelLarge)
                    Slider(value = state.averageMonthlyGift.toFloat().coerceIn(5f, 50f), onValueChange = { v -> onUpdate { it.copy(averageMonthlyGift = v.roundToInt().toDouble()) } }, valueRange = 5f..50f)

                    Text("Alianzas pymes/RSC: ${state.corporateSponsorsCount} convenios (${formatEuroInt(metrics.corporateIncome)}/año)", style = MaterialTheme.typography.labelLarge)
                    Slider(value = state.corporateSponsorsCount.toFloat().coerceIn(0f, 10f), onValueChange = { v -> onUpdate { it.copy(corporateSponsorsCount = v.roundToInt()) } }, valueRange = 0f..10f)

                    Text("Presupuesto campaña: ${formatEuroInt(state.fundraisingBudget)}", style = MaterialTheme.typography.labelLarge)
                    Slider(value = state.fundraisingBudget.toFloat().coerceIn(0f, 8000f), onValueChange = { v -> onUpdate { it.copy(fundraisingBudget = ((v / 100f).roundToInt() * 100).toDouble()) } }, valueRange = 0f..8000f)
                }
            }
        }
    }
}
