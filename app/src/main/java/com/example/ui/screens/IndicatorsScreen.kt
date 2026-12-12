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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Addchart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AlertEntity
import com.example.data.IndicatorEntity
import com.example.data.IndicatorType
import com.example.data.MeasurementEntity
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.components.StatusBadge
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
fun IndicatorsScreen(
    hasActiveOrg: Boolean,
    indicators: List<IndicatorEntity>,
    measurements: List<MeasurementEntity>,
    alerts: List<AlertEntity>,
    selectedFilter: IndicatorType?,
    onSelectFilter: (IndicatorType?) -> Unit,
    onCreateIndicator: (
        logicalNodeCode: String,
        name: String,
        type: IndicatorType,
        isOutcomeNotOutput: Boolean,
        formula: String,
        smartSummary: String,
        proxyNote: String,
        verificationSource: String,
        dataOwner: String,
        backupOwner: String,
        frequency: String,
        validationRule: String,
        teamDecisionAction: String,
        baselineValue: Double,
        baselineDate: String,
        targetValue: Double,
        targetDate: String,
        alertThreshold: Double,
        criticalThreshold: Double,
        unit: String,
    ) -> Unit,
    onRecordMeasurement: (IndicatorEntity, Double, String, String?) -> Unit,
    onResolveAlert: (String, String) -> Unit,
    onOpenXlsxPicker: () -> Unit,
) {
    var quarterlyCadence by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var measuringIndicator by remember { mutableStateOf<IndicatorEntity?>(null) }
    var resolvingAlert by remember { mutableStateOf<AlertEntity?>(null) }

    val filtered = remember(indicators, selectedFilter) {
        if (selectedFilter == null) indicators else indicators.filter { it.type == selectedFilter }
    }
    val openAlerts = remember(alerts) { alerts.filter { !it.isResolved } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader(
                        eyebrow = "Indicadores SMART (#4) y Flujo (#10)",
                        title = "Tablero, Frescura y Alertas",
                        subtitle = "Un indicador solo pasa a Activo si tiene fórmula, línea base, meta, fuente, responsable y regla de decisión.",
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onOpenXlsxPicker,
                        modifier = Modifier.testTag("open_xlsx_indicators_btn"),
                    ) {
                        Icon(Icons.Filled.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(".xlsx")
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        enabled = hasActiveOrg,
                        modifier = Modifier.testTag("open_create_indicator_btn"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Indicador")
                    }
                }
            }
        }

        // Active Alerts Queue
        if (openAlerts.isNotEmpty()) {
            item {
                SendaCard(containerColor = CrimsonSoft.copy(alpha = 0.45f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = CrimsonError)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Alertas de Umbral Activas (${openAlerts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrimsonError,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    openAlerts.forEach { al ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = al.message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(onClick = { resolvingAlert = al }) {
                                Text("Decidir")
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Real-Data Reporting Cadence Card
        item {
            SendaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (quarterlyCadence) "Cadencia Trimestral" else "Cadencia Mensual",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    OutlinedButton(onClick = { quarterlyCadence = !quarterlyCadence }) {
                        Text(if (quarterlyCadence) "Ver Mensual" else "Ver Trimestral")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (indicators.isEmpty()) {
                    Text(
                        text = if (hasActiveOrg) {
                            "Sin indicadores todavía. Crea indicadores SMART para ver la frescura del dato y su tendencia."
                        } else {
                            "Crea una organización en 'Impacto' para configurar tus indicadores."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val actualRatios = indicators.map { (it.currentValue / it.targetValue).toFloat().coerceIn(0f, 1f) }
                    val targetRatios = indicators.map { 1.0f }
                    val labels = indicators.map { it.logicalNodeCode.ifBlank { it.type.label.take(4) } }
                    CadenceTrendChart(actualRatios, targetRatios, labels)
                }
            }
        }

        // Type Filters
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { onSelectFilter(null) },
                    label = { Text("Todos (${indicators.size})") },
                )
                IndicatorType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedFilter == type,
                        onClick = { onSelectFilter(if (selectedFilter == type) null else type) },
                        label = { Text(type.label) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                SendaCard {
                    Text(
                        text = "No hay indicadores en esta vista. Usa '+ Indicador' para definir fórmula, línea base, meta, Data Owner, suplente y umbrales.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { indicator ->
                val indMeasurements = measurements.filter { it.indicatorId == indicator.id }
                IndicatorSmartCard(
                    indicator = indicator,
                    measurementCount = indMeasurements.size,
                    onOpenMeasure = { measuringIndicator = indicator },
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateIndicatorDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { node, name, type, isOut, formula, smart, proxy, source, owner, backup, freq, valid, action, baseV, baseD, targV, targD, alTh, crTh, unit ->
                onCreateIndicator(node, name, type, isOut, formula, smart, proxy, source, owner, backup, freq, valid, action, baseV, baseD, targV, targD, alTh, crTh, unit)
                showCreateDialog = false
            },
        )
    }

    measuringIndicator?.let { ind ->
        val existing = measurements.filter { it.indicatorId == ind.id }
        RecordMeasurementDialog(
            indicator = ind,
            latestMeasurementId = existing.firstOrNull()?.id,
            onDismiss = { measuringIndicator = null },
            onConfirm = { value, source, voidsId ->
                onRecordMeasurement(ind, value, source, voidsId)
                measuringIndicator = null
            },
        )
    }

    resolvingAlert?.let { al ->
        ResolveAlertDialog(
            alert = al,
            onDismiss = { resolvingAlert = null },
            onConfirm = { note ->
                onResolveAlert(al.id, note)
                resolvingAlert = null
            },
        )
    }
}

@Composable
private fun IndicatorSmartCard(
    indicator: IndicatorEntity,
    measurementCount: Int,
    onOpenMeasure: () -> Unit,
) {
    val progress = (indicator.currentValue / indicator.targetValue).toFloat().coerceIn(0f, 1f)
    val pct = (progress * 100).roundToInt()
    val freshnessLabel = if (indicator.lastMeasurementAt == null) "Sin dato" else "Al día ($measurementCount med.)"

    SendaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge(indicator.type.label.uppercase(), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                StatusBadge(
                    if (indicator.isActive) "ACTIVO" else "BORRADOR",
                    if (indicator.isActive) EmeraldSoft else AmberSoft,
                    if (indicator.isActive) EmeraldVerified else AmberAlert,
                )
                StatusBadge(
                    freshnessLabel,
                    if (indicator.lastMeasurementAt == null) SoftTerracotta else EmeraldSoft,
                    if (indicator.lastMeasurementAt == null) WarmTerracotta else EmeraldVerified,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(text = indicator.name, style = MaterialTheme.typography.titleMedium)
        Text(text = "Fórmula: ${indicator.formula.ifBlank { "Sin definir" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Base (${indicator.baselineDate}): ${indicator.baselineValue.toInt()} → Actual: ${indicator.currentValue.toInt()} / Meta (${indicator.targetDate}): ${indicator.targetValue.toInt()} ${indicator.unit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Text(text = "$pct%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp))

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PersonPin, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Owner: ${indicator.dataOwner} (Supl.: ${indicator.backupOwner.ifBlank { "N/A" }}) · ${indicator.frequency}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Rule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Fuente: ${indicator.verificationSource} · Validación: ${indicator.validationRule}", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.TrackChanges, contentDescription = null, modifier = Modifier.size(14.dp), tint = WarmTerracotta)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Decisión (Alerta ≤${indicator.alertThreshold.toInt()} / Crít. ≤${indicator.criticalThreshold.toInt()}): ${indicator.teamDecisionAction}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = indicator.proxyNote.ifBlank { indicator.smartSummary },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Button(onClick = onOpenMeasure) {
                Icon(Icons.Filled.Addchart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Medir")
            }
        }
    }
}

@Composable
private fun CadenceTrendChart(actualPoints: List<Float>, targetPoints: List<Float>, labels: List<String>) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val targetColor = WarmTerracotta
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp).padding(horizontal = 12.dp, vertical = 6.dp)) {
            val w = size.width
            val h = size.height
            val stepX = if (actualPoints.size > 1) w / (actualPoints.size - 1) else w
            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
            }
            if (targetPoints.size > 1) {
                val tp = Path()
                targetPoints.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = h - (v.coerceIn(0f, 1f) * h)
                    if (idx == 0) tp.moveTo(x, y) else tp.lineTo(x, y)
                }
                drawPath(tp, targetColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
            }
            if (actualPoints.size > 1) {
                val ap = Path()
                actualPoints.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = h - (v.coerceIn(0f, 1f) * h)
                    if (idx == 0) ap.moveTo(x, y) else ap.lineTo(x, y)
                }
                drawPath(ap, primaryColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
            }
            actualPoints.forEachIndexed { idx, v ->
                val x = if (actualPoints.size == 1) w / 2f else idx * stepX
                val y = h - (v.coerceIn(0f, 1f) * h)
                drawCircle(primaryColor, radius = 9f, center = Offset(x, y))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { Text(text = it, style = MaterialTheme.typography.labelSmall) }
        }
    }
}

@Composable
private fun CreateIndicatorDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, IndicatorType, Boolean, String, String, String, String, String, String, String, String, String, Double, String, Double, String, Double, Double, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var nodeCode by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(IndicatorType.RESULTADO) }
    var isOutcome by remember { mutableStateOf(true) }
    var formula by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var backupOwner by remember { mutableStateOf("") }
    var freq by remember { mutableStateOf("Mensual") }
    var validation by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("") }
    var proxy by remember { mutableStateOf("") }
    var baseVal by remember { mutableStateOf("") }
    var baseDate by remember { mutableStateOf("") }
    var targVal by remember { mutableStateOf("") }
    var targDate by remember { mutableStateOf("") }
    var alertTh by remember { mutableStateOf("") }
    var critTh by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Indicador (Regla SMART 3.4)") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre *") }, singleLine = true) }
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IndicatorType.entries.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = {
                                    selectedType = t
                                    isOutcome = t == IndicatorType.RESULTADO || t == IndicatorType.IMPACTO || t == IndicatorType.SOSTENIBILIDAD
                                },
                                label = { Text(t.label) },
                            )
                        }
                    }
                }
                item { OutlinedTextField(value = formula, onValueChange = { formula = it }, label = { Text("Definición / Fórmula *") }) }
                item { OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Medio de verificación *") }) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Data Owner *") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = backupOwner, onValueChange = { backupOwner = it }, label = { Text("Suplente") }, modifier = Modifier.weight(1f))
                    }
                }
                item { OutlinedTextField(value = action, onValueChange = { action = it }, label = { Text("Regla de decisión *") }) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = baseVal, onValueChange = { baseVal = it }, label = { Text("L. Base") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = baseDate, onValueChange = { baseDate = it }, label = { Text("Fecha base *") }, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = targVal, onValueChange = { targVal = it }, label = { Text("Meta *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = targDate, onValueChange = { targDate = it }, label = { Text("Fecha meta *") }, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = alertTh, onValueChange = { alertTh = it }, label = { Text("Umbral alerta") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = critTh, onValueChange = { critTh = it }, label = { Text("Umbral crít.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unidad *") }, modifier = Modifier.weight(1f))
                    }
                }
                item { OutlinedTextField(value = nodeCode, onValueChange = { nodeCode = it }, label = { Text("Código Nodo Marco Lógico") }, singleLine = true) }
                item { OutlinedTextField(value = validation, onValueChange = { validation = it }, label = { Text("Regla validación entrada") }) }
                item { OutlinedTextField(value = proxy, onValueChange = { proxy = it }, label = { Text("Nota Proxy (si aplica)") }) }
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Diaria", "Semanal", "Mensual", "Trimestral").forEach { f ->
                            FilterChip(selected = freq == f, onClick = { freq = f }, label = { Text(f) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tv = targVal.toDoubleOrNull()
                    if (name.isNotBlank() && tv != null && tv > 0.0) {
                        val bv = baseVal.toDoubleOrNull() ?: 0.0
                        onConfirm(
                            nodeCode.ifBlank { "R1" },
                            name,
                            selectedType,
                            isOutcome,
                            formula,
                            "$name: $bv → $tv $unit",
                            proxy,
                            source,
                            owner,
                            backupOwner,
                            freq,
                            validation.ifBlank { "Rango válido y consentimiento" },
                            action,
                            bv,
                            baseDate,
                            tv,
                            targDate,
                            alertTh.toDoubleOrNull() ?: (tv * 0.6),
                            critTh.toDoubleOrNull() ?: (tv * 0.4),
                            unit.ifBlank { "unid." },
                        )
                    }
                },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun RecordMeasurementDialog(
    indicator: IndicatorEntity,
    latestMeasurementId: String?,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, String?) -> Unit,
) {
    var valueText by remember { mutableStateOf("") }
    var sourceText by remember { mutableStateOf("") }
    var voidLast by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Medición (Solo Agregado)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = indicator.name, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text("Valor medido (${indicator.unit}) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = sourceText,
                    onValueChange = { sourceText = it },
                    label = { Text("Medio de verificación / fuente *") },
                    singleLine = true,
                )
                if (latestMeasurementId != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = voidLast, onCheckedChange = { voidLast = it })
                        Text("Anula medición anterior ($latestMeasurementId)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = valueText.toDoubleOrNull()
                    if (v != null && sourceText.isNotBlank()) {
                        onConfirm(v, sourceText, if (voidLast) latestMeasurementId else null)
                    }
                },
            ) { Text("Registrar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun ResolveAlertDialog(
    alert: AlertEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var decisionNote by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atender Alerta (${alert.severity})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = alert.message, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = decisionNote,
                    onValueChange = { decisionNote = it },
                    label = { Text("Decisión y acción correctiva *") },
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (decisionNote.isNotBlank()) onConfirm(decisionNote) }) { Text("Cerrar Alerta") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
