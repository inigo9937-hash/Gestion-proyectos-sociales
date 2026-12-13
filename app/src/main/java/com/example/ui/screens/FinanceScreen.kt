package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BudgetAllocationEntity
import com.example.data.ExpenseEntity
import com.example.data.FinancialState
import com.example.data.GrantEntity
import com.example.ui.components.KeyMetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.SyncStatusChip
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SoftTerracotta
import com.example.ui.theme.WarmTerracotta
import kotlin.math.roundToInt

@Composable
fun FinanceScreen(
    hasActiveOrg: Boolean,
    grants: List<GrantEntity>,
    allocations: List<BudgetAllocationEntity>,
    expenses: List<ExpenseEntity>,
    onCreateGrant: (
        name: String,
        donor: String,
        eligibleCategoriesCsv: String,
        maxIndirectPct: Int,
        restrictionRule: String,
        totalAmount: Double,
        periodLabel: String,
    ) -> Unit,
    onCreateAllocation: (
        grantId: String,
        phase: String,
        costCategory: String,
        description: String,
        plannedAmount: Double,
    ) -> Unit,
    onRecordExpense: (
        grant: GrantEntity,
        phase: String,
        costCategory: String,
        financialState: FinancialState,
        description: String,
        amount: Double,
        receiptCode: String,
    ) -> Unit,
    onAdvanceExpenseState: (ExpenseEntity, FinancialState) -> Unit,
    onOpenXlsxPicker: () -> Unit,
) {
    var showGrantDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }

    val activeExpenses = remember(expenses) { expenses.filter { it.financialState != FinancialState.ANULADO } }
    val totalPlanned = allocations.sumOf { it.plannedAmount }
    val totalCommitted = activeExpenses.filter { it.financialState == FinancialState.COMPROMETIDO }.sumOf { it.amount }
    val totalAccrued = activeExpenses.filter {
        it.financialState == FinancialState.DEVENGADO || it.financialState == FinancialState.PAGADO
    }.sumOf { it.amount }
    val totalPaid = activeExpenses.filter { it.financialState == FinancialState.PAGADO }.sumOf { it.amount }
    val totalAvailable = totalPlanned - totalCommitted - totalAccrued

    val plannedMaterial = allocations.filter { it.costCategory == "MATERIAL" }.sumOf { it.plannedAmount }
    val spentMaterial = activeExpenses.filter { it.costCategory == "MATERIAL" }.sumOf { it.amount }
    val plannedPersonal = allocations.filter { it.costCategory == "PERSONAL" }.sumOf { it.plannedAmount }
    val spentPersonal = activeExpenses.filter { it.costCategory == "PERSONAL" }.sumOf { it.amount }
    val plannedIndirect = allocations.filter { it.costCategory == "INDIRECTOS" }.sumOf { it.plannedAmount }
    val spentIndirect = activeExpenses.filter { it.costCategory == "INDIRECTOS" }.sumOf { it.amount }

    val phases = listOf("Fase 1: Diagnóstico", "Fase 2: Despliegue", "Fase 3: Consolidación")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionHeader(
                eyebrow = "Módulo Financiero ONG (#6)",
                title = "Subvenciones, 5 Saldos y Segregación",
                subtitle = "Controla Planeado, Comprometido, Devengado, Pagado y Disponible por fase con separación de funciones (6.5).",
            )
        }

        if (!hasActiveOrg) {
            item {
                SendaCard(containerColor = AmberSoft) {
                    Text(
                        text = "Primero crea una Organización en la pestaña 'Proyectos' para habilitar la contabilidad aislada de subvenciones.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberAlert,
                    )
                }
            }
        }

        // Quick Creation Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { showGrantDialog = true },
                    enabled = hasActiveOrg,
                    modifier = Modifier.weight(1f).testTag("open_create_grant_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Subvención")
                }
                OutlinedButton(
                    onClick = { showBudgetDialog = true },
                    enabled = hasActiveOrg && grants.isNotEmpty(),
                    modifier = Modifier.weight(1f).testTag("open_create_budget_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Partida")
                }
                Button(
                    onClick = { showExpenseDialog = true },
                    enabled = hasActiveOrg && grants.isNotEmpty(),
                    modifier = Modifier.weight(1f).testTag("open_add_expense_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Movimiento")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenXlsxPicker,
                modifier = Modifier.fillMaxWidth().testTag("open_xlsx_finance_btn"),
            ) {
                Icon(Icons.Filled.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Importar pestañas desde Excel (.xlsx)")
            }
        }

        // 5 Real-time Balances & Cost Split
        item {
            SendaCard {
                Text(text = "5 Saldos en Tiempo Real (Espec. 6.3)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyMetricPill(label = "Planeado", value = "€${totalPlanned.toInt()}", modifier = Modifier.weight(1f))
                    KeyMetricPill(label = "Comprometido", value = "€${totalCommitted.toInt()}", modifier = Modifier.weight(1f))
                    KeyMetricPill(label = "Devengado", value = "€${totalAccrued.toInt()}", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyMetricPill(label = "Pagado", value = "€${totalPaid.toInt()}", modifier = Modifier.weight(1f))
                    KeyMetricPill(label = "Disponible", value = "€${totalAvailable.toInt()}", modifier = Modifier.weight(1f))
                }
                if (totalPlanned > 0.0 || totalCommitted > 0.0 || totalAccrued > 0.0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    BudgetComparisonChart(
                        plannedMaterial = plannedMaterial,
                        spentMaterial = spentMaterial,
                        plannedPersonal = plannedPersonal,
                        spentPersonal = spentPersonal,
                        plannedIndirect = plannedIndirect,
                        spentIndirect = spentIndirect,
                    )
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Crea una subvención, planifica partidas (Material, Personal, Indirectos) y registra compromisos o devengos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Phase-by-phase breakdown
        item {
            Text(text = "Planificación y Desviación por Fase", style = MaterialTheme.typography.titleMedium)
        }
        items(phases) { phase ->
            val phaseAlloc = allocations.filter { it.phase == phase }
            val phaseExp = activeExpenses.filter { it.phase == phase }
            val matPlan = phaseAlloc.filter { it.costCategory == "MATERIAL" }.sumOf { it.plannedAmount }
            val matReal = phaseExp.filter { it.costCategory == "MATERIAL" }.sumOf { it.amount }
            val perPlan = phaseAlloc.filter { it.costCategory == "PERSONAL" }.sumOf { it.plannedAmount }
            val perReal = phaseExp.filter { it.costCategory == "PERSONAL" }.sumOf { it.amount }
            val indPlan = phaseAlloc.filter { it.costCategory == "INDIRECTOS" }.sumOf { it.plannedAmount }
            val indReal = phaseExp.filter { it.costCategory == "INDIRECTOS" }.sumOf { it.amount }
            val phasePlanTotal = matPlan + perPlan + indPlan
            val phaseRealTotal = matReal + perReal + indReal
            val ratio = if (phasePlanTotal > 0) (phaseRealTotal / phasePlanTotal).toFloat() else 0f
            val pct = (ratio * 100).roundToInt()

            SendaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = phase, style = MaterialTheme.typography.titleMedium)
                    StatusBadge(
                        text = "$pct% comprometido/dev.",
                        backgroundColor = when {
                            pct > 100 -> CrimsonSoft
                            pct >= 85 -> AmberSoft
                            else -> EmeraldSoft
                        },
                        contentColor = when {
                            pct > 100 -> CrimsonError
                            pct >= 85 -> AmberAlert
                            else -> EmeraldVerified
                        },
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { ratio.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = if (pct > 100) CrimsonError else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Mat: €${matReal.toInt()}/€${matPlan.toInt()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Engineering, contentDescription = null, modifier = Modifier.size(14.dp), tint = WarmTerracotta)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Per: €${perReal.toInt()}/€${perPlan.toInt()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(text = "Ind: €${indReal.toInt()}/€${indPlan.toInt()}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Donor Grants
        item {
            Text(text = "Subvenciones Registradas (${grants.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (grants.isEmpty()) {
            item {
                SendaCard {
                    Text(
                        text = "No hay subvenciones registradas todavía. Pulsa '+ Subvención' para iniciar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(grants, key = { it.id }) { grant ->
                val spentForGrant = activeExpenses.filter { it.grantId == grant.id }.sumOf { it.amount }
                val pct = ((spentForGrant / grant.totalAmount) * 100).roundToInt()
                SendaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = grant.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${grant.donor} · ${grant.periodLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        StatusBadge(
                            text = "$pct%",
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Elegible: ${grant.eligibleCategoriesCsv} · Máx. indirectos: ${grant.maxIndirectPct}%",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(text = "Restricción: ${grant.restrictionRule}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Comprometido/Devengado: €${spentForGrant.toInt()} de €${grant.totalAmount.toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Latest Expenses Ledger with Segregation of Duties transitions
        if (expenses.isNotEmpty()) {
            item {
                Text(text = "Libro de Movimientos y Aprobación (${expenses.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(expenses, key = { it.id }) { exp ->
                val stateBg = when (exp.financialState) {
                    FinancialState.COMPROMETIDO -> AmberSoft
                    FinancialState.DEVENGADO -> MaterialTheme.colorScheme.primaryContainer
                    FinancialState.PAGADO -> EmeraldSoft
                    FinancialState.ANULADO -> CrimsonSoft
                }
                val stateFg = when (exp.financialState) {
                    FinancialState.COMPROMETIDO -> AmberAlert
                    FinancialState.DEVENGADO -> MaterialTheme.colorScheme.primary
                    FinancialState.PAGADO -> EmeraldVerified
                    FinancialState.ANULADO -> CrimsonError
                }
                SendaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = exp.description, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${exp.phase} · ${exp.costCategory} · Ref ${exp.receiptCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "€${exp.amount.toInt()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            SyncStatusChip(status = exp.syncStatus)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(text = exp.financialState.label, backgroundColor = stateBg, contentColor = stateFg)
                        Text(
                            text = "Reg: ${exp.registeredByRole}" +
                                if (exp.approvedByRole != null) " · Aprob: ${exp.approvedByRole}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (exp.financialState == FinancialState.COMPROMETIDO || exp.financialState == FinancialState.DEVENGADO) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (exp.financialState == FinancialState.COMPROMETIDO) {
                                OutlinedButton(
                                    onClick = { onAdvanceExpenseState(exp, FinancialState.DEVENGADO) },
                                    modifier = Modifier.weight(1f).testTag("approve_devengado_${exp.id}"),
                                ) {
                                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Aprobar Devengado")
                                }
                                OutlinedButton(
                                    onClick = { onAdvanceExpenseState(exp, FinancialState.ANULADO) },
                                ) {
                                    Text("Anular")
                                }
                            } else {
                                Button(
                                    onClick = { onAdvanceExpenseState(exp, FinancialState.PAGADO) },
                                    modifier = Modifier.fillMaxWidth().testTag("approve_pagado_${exp.id}"),
                                ) {
                                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Aprobar Pago (Segregación 6.5)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGrantDialog) {
        CreateGrantDialog(
            onDismiss = { showGrantDialog = false },
            onConfirm = { name, donor, eligibleCsv, maxIndirectPct, rule, amount, period ->
                onCreateGrant(name, donor, eligibleCsv, maxIndirectPct, rule, amount, period)
                showGrantDialog = false
            },
        )
    }

    if (showBudgetDialog) {
        CreateBudgetDialog(
            grants = grants,
            phases = phases,
            onDismiss = { showBudgetDialog = false },
            onConfirm = { grantId, phase, category, desc, amount ->
                onCreateAllocation(grantId, phase, category, desc, amount)
                showBudgetDialog = false
            },
        )
    }

    if (showExpenseDialog) {
        AddExpenseDialog(
            grants = grants,
            phases = phases,
            onDismiss = { showExpenseDialog = false },
            onConfirm = { grant, phase, category, state, desc, amount, receipt ->
                onRecordExpense(grant, phase, category, state, desc, amount, receipt)
                showExpenseDialog = false
            },
        )
    }
}

@Composable
private fun BudgetComparisonChart(
    plannedMaterial: Double,
    spentMaterial: Double,
    plannedPersonal: Double,
    spentPersonal: Double,
    plannedIndirect: Double,
    spentIndirect: Double,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryGhost = primary.copy(alpha = 0.25f)
    val accent = WarmTerracotta
    val accentGhost = accent.copy(alpha = 0.25f)
    val indirect = AmberAlert
    val indirectGhost = indirect.copy(alpha = 0.25f)
    val maxVal = maxOf(
        plannedMaterial,
        spentMaterial,
        plannedPersonal,
        spentPersonal,
        plannedIndirect,
        spentIndirect,
        1.0,
    ).toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
            val barWidth = size.width * 0.10f
            val h = size.height

            val matPlanH = (plannedMaterial.toFloat() / maxVal) * h
            val matRealH = (spentMaterial.toFloat() / maxVal) * h
            drawRect(primaryGhost, Offset(size.width * 0.06f, h - matPlanH), Size(barWidth, matPlanH))
            drawRect(primary, Offset(size.width * 0.18f, h - matRealH), Size(barWidth, matRealH))

            val perPlanH = (plannedPersonal.toFloat() / maxVal) * h
            val perRealH = (spentPersonal.toFloat() / maxVal) * h
            drawRect(accentGhost, Offset(size.width * 0.39f, h - perPlanH), Size(barWidth, perPlanH))
            drawRect(accent, Offset(size.width * 0.51f, h - perRealH), Size(barWidth, perRealH))

            val indPlanH = (plannedIndirect.toFloat() / maxVal) * h
            val indRealH = (spentIndirect.toFloat() / maxVal) * h
            drawRect(indirectGhost, Offset(size.width * 0.72f, h - indPlanH), Size(barWidth, indPlanH))
            drawRect(indirect, Offset(size.width * 0.84f, h - indRealH), Size(barWidth, indRealH))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StatusBadge("Mat: €${spentMaterial.toInt()}/€${plannedMaterial.toInt()}", EmeraldSoft, EmeraldVerified)
            StatusBadge("Per: €${spentPersonal.toInt()}/€${plannedPersonal.toInt()}", SoftTerracotta, WarmTerracotta)
            StatusBadge("Ind: €${spentIndirect.toInt()}/€${plannedIndirect.toInt()}", AmberSoft, AmberAlert)
        }
    }
}

@Composable
private fun CreateGrantDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int, String, Double, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var donor by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("") }
    var maxIndirectText by remember { mutableStateOf("") }
    var rule by remember { mutableStateOf("") }
    val selectedCategories = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Subvención") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre subvención *") }, singleLine = true)
                OutlinedTextField(value = donor, onValueChange = { donor = it }, label = { Text("Donante / Financiador *") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Monto (€) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = maxIndirectText,
                        onValueChange = { maxIndirectText = it },
                        label = { Text("Tope Ind. % *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text("Categorías elegibles *:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("MATERIAL", "PERSONAL", "INDIRECTOS").forEach { cat ->
                        val active = cat in selectedCategories
                        FilterChip(
                            selected = active,
                            onClick = { if (active) selectedCategories.remove(cat) else selectedCategories.add(cat) },
                            label = { Text(cat) },
                        )
                    }
                }
                OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text("Periodo de vigencia *") }, singleLine = true)
                OutlinedTextField(value = rule, onValueChange = { rule = it }, label = { Text("Regla o restricción de uso *") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    val maxInd = maxIndirectText.toIntOrNull()
                    if (name.isNotBlank() && donor.isNotBlank() && amt != null && amt > 0.0 &&
                        maxInd != null && selectedCategories.isNotEmpty() &&
                        period.isNotBlank() && rule.isNotBlank()
                    ) {
                        onConfirm(
                            name,
                            donor,
                            selectedCategories.joinToString(","),
                            maxInd,
                            rule,
                            amt,
                            period,
                        )
                    }
                },
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

@Composable
private fun CreateBudgetDialog(
    grants: List<GrantEntity>,
    phases: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Double) -> Unit,
) {
    var selectedGrant by remember { mutableStateOf(grants.firstOrNull()?.id ?: "") }
    var selectedPhase by remember { mutableStateOf(phases.first()) }
    var selectedCategory by remember { mutableStateOf("MATERIAL") }
    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Planificar Partida Presupuestaria") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    grants.forEach { g ->
                        FilterChip(selected = selectedGrant == g.id, onClick = { selectedGrant = g.id }, label = { Text(g.name.take(18)) })
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    phases.forEach { ph ->
                        FilterChip(selected = selectedPhase == ph, onClick = { selectedPhase = ph }, label = { Text(ph.substringBefore(":")) })
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("MATERIAL", "PERSONAL", "INDIRECTOS").forEach { cat ->
                        FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción de la partida *") }, singleLine = true)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Presupuesto asignado (€) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (selectedGrant.isNotBlank() && description.isNotBlank() && amt != null && amt > 0.0) {
                        onConfirm(selectedGrant, selectedPhase, selectedCategory, description, amt)
                    }
                },
            ) {
                Text("Planificar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

@Composable
private fun AddExpenseDialog(
    grants: List<GrantEntity>,
    phases: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (GrantEntity, String, String, FinancialState, String, Double, String) -> Unit,
) {
    var selectedGrantId by remember { mutableStateOf(grants.firstOrNull()?.id ?: "") }
    var selectedPhase by remember { mutableStateOf(phases.first()) }
    var selectedCategory by remember { mutableStateOf("MATERIAL") }
    var selectedState by remember { mutableStateOf(FinancialState.COMPROMETIDO) }
    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var receiptText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Movimiento (Offline-First)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    grants.forEach { g ->
                        FilterChip(selected = selectedGrantId == g.id, onClick = { selectedGrantId = g.id }, label = { Text(g.name.take(18)) })
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    phases.forEach { ph ->
                        FilterChip(selected = selectedPhase == ph, onClick = { selectedPhase = ph }, label = { Text(ph.substringBefore(":")) })
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("MATERIAL", "PERSONAL", "INDIRECTOS").forEach { cat ->
                        FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(FinancialState.COMPROMETIDO, FinancialState.DEVENGADO).forEach { st ->
                        FilterChip(selected = selectedState == st, onClick = { selectedState = st }, label = { Text(st.label) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Concepto del gasto *") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Monto (€) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = receiptText,
                        onValueChange = { receiptText = it },
                        label = { Text("Comprobante *") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val grant = grants.firstOrNull { it.id == selectedGrantId }
                    val amt = amountText.toDoubleOrNull()
                    if (grant != null && description.isNotBlank() && amt != null && amt > 0.0 && receiptText.isNotBlank()) {
                        onConfirm(grant, selectedPhase, selectedCategory, selectedState, description, amt, receiptText)
                    }
                },
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
