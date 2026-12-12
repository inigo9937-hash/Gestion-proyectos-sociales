package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FinancialState
import com.example.data.GrantEntity
import com.example.data.IndicatorEntity
import com.example.data.IndicatorType
import com.example.data.ParsedWorkbook
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SoftTerracotta
import com.example.ui.theme.WarmTerracotta

private enum class XlsxImportTarget(val label: String) {
    FIELD_RECORDS("Registros de Campo"),
    INDICATORS("Indicadores"),
    BUDGET_ALLOCATIONS("Partidas Presupuesto"),
    EXPENSES("Movimientos / Gastos"),
    ARCHIVE_ONLY("Solo Archivar Libro"),
}

@Composable
fun XlsxImportDialog(
    workbook: ParsedWorkbook,
    initialSheetIdx: Int = 0,
    indicators: List<IndicatorEntity>,
    grants: List<GrantEntity>,
    onDismiss: () -> Unit,
    onImportFieldRecords: (
        sheetName: String,
        headers: List<String>,
        rows: List<List<String>>,
        nameCol: Int,
        communityCol: Int,
        needCol: Int?,
        barrierCol: Int?,
        valueCol: Int?,
        indicatorId: String?,
        consentVerified: Boolean,
        createDynamicFields: Boolean,
    ) -> Unit,
    onImportIndicators: (
        sheetName: String,
        rows: List<List<String>>,
        nameCol: Int,
        nodeCol: Int?,
        formulaCol: Int?,
        targetCol: Int?,
        baselineCol: Int?,
        unitCol: Int?,
        ownerCol: Int?,
        sourceCol: Int?,
        defaultType: IndicatorType,
        isOutcomeNotOutput: Boolean,
    ) -> Unit,
    onImportBudgetAllocations: (
        sheetName: String,
        grantId: String,
        rows: List<List<String>>,
        descCol: Int,
        amountCol: Int,
        phaseCol: Int?,
        categoryCol: Int?,
        defaultPhase: String,
        defaultCategory: String,
    ) -> Unit,
    onImportExpenses: (
        sheetName: String,
        grant: GrantEntity,
        rows: List<List<String>>,
        descCol: Int,
        amountCol: Int,
        phaseCol: Int?,
        categoryCol: Int?,
        receiptCol: Int?,
        defaultPhase: String,
        defaultCategory: String,
        initialState: FinancialState,
    ) -> Unit,
    onArchiveWorkbook: (
        fileName: String,
        phase: String,
        sizeKb: Int,
        sha256Short: String,
        sheetCount: Int,
    ) -> Unit,
) {
    var selectedSheetIdx by remember(workbook, initialSheetIdx) {
        mutableIntStateOf(initialSheetIdx.coerceIn(0, (workbook.sheets.lastIndex).coerceAtLeast(0)))
    }
    val importedTabs = remember { mutableStateListOf<Int>() }
    val sheet = workbook.sheets[selectedSheetIdx.coerceIn(0, workbook.sheets.lastIndex)]
    val headers = sheet.headers

    var target by remember { mutableStateOf(XlsxImportTarget.FIELD_RECORDS) }

    // Field Records mapping
    var nameCol by remember { mutableIntStateOf(0) }
    var communityCol by remember { mutableIntStateOf(0) }
    var needCol by remember { mutableStateOf<Int?>(null) }
    var barrierCol by remember { mutableStateOf<Int?>(null) }
    var valueCol by remember { mutableStateOf<Int?>(null) }
    var linkedIndicatorId by remember { mutableStateOf<String?>(null) }
    var consentChecked by remember { mutableStateOf(false) }
    var createDynamicFields by remember { mutableStateOf(true) }

    // Indicators mapping
    var indNameCol by remember { mutableIntStateOf(0) }
    var indNodeCol by remember { mutableStateOf<Int?>(null) }
    var indFormulaCol by remember { mutableStateOf<Int?>(null) }
    var indTargetCol by remember { mutableStateOf<Int?>(null) }
    var indBaselineCol by remember { mutableStateOf<Int?>(null) }
    var indUnitCol by remember { mutableStateOf<Int?>(null) }
    var indOwnerCol by remember { mutableStateOf<Int?>(null) }
    var indSourceCol by remember { mutableStateOf<Int?>(null) }
    var indType by remember { mutableStateOf(IndicatorType.RESULTADO) }
    var indIsOutcome by remember { mutableStateOf(true) }

    // Finance mapping
    var selectedGrantId by remember { mutableStateOf(grants.firstOrNull()?.id ?: "") }
    var finDescCol by remember { mutableIntStateOf(0) }
    var finAmountCol by remember { mutableIntStateOf(0) }
    var finPhaseCol by remember { mutableStateOf<Int?>(null) }
    var finCategoryCol by remember { mutableStateOf<Int?>(null) }
    var finReceiptCol by remember { mutableStateOf<Int?>(null) }
    var defaultPhase by remember { mutableStateOf("Fase 1: Diagnóstico") }
    var defaultCategory by remember { mutableStateOf("MATERIAL") }
    var initialExpenseState by remember { mutableStateOf(FinancialState.COMPROMETIDO) }

    var localError by remember { mutableStateOf<String?>(null) }

    // Smart auto-detection when switching sheet tabs
    LaunchedEffect(selectedSheetIdx) {
        localError = null
        val sNameLower = sheet.name.lowercase()
        target = when {
            sNameLower.contains("indic") || sNameLower.contains("meta") || sNameLower.contains("kpi") ->
                XlsxImportTarget.INDICATORS
            sNameLower.contains("gast") || sNameLower.contains("mov") ->
                XlsxImportTarget.EXPENSES
            sNameLower.contains("presup") || sNameLower.contains("partid") || sNameLower.contains("finan") ->
                XlsxImportTarget.BUDGET_ALLOCATIONS
            else -> XlsxImportTarget.FIELD_RECORDS
        }

        nameCol = findHeader(headers, "nombre", "titular", "benef", "particip", "persona", "hogar") ?: 0
        communityCol = findHeader(headers, "comun", "zona", "local", "municip", "barrio", "region")
            ?: (if (headers.size > 1) 1 else 0)
        needCol = findHeader(headers, "neces")
        barrierCol = findHeader(headers, "barrer")
        valueCol = findHeader(headers, "valor", "dato", "punt", "cant", "metric")

        indNameCol = findHeader(headers, "indicador", "nombre", "titulo") ?: 0
        indNodeCol = findHeader(headers, "nodo", "cod", "nivel")
        indFormulaCol = findHeader(headers, "formul", "calcul")
        indTargetCol = findHeader(headers, "meta", "objetiv")
        indBaselineCol = findHeader(headers, "base", "inicial")
        indUnitCol = findHeader(headers, "unidad", "medida")
        indOwnerCol = findHeader(headers, "respons", "owner", "dueno")
        indSourceCol = findHeader(headers, "fuente", "verif", "medio")

        finDescCol = findHeader(headers, "desc", "concept", "partid", "detalle") ?: 0
        finAmountCol = findHeader(headers, "monto", "import", "total", "eur", "presup", "gasto")
            ?: (if (headers.size > 1) 1 else 0)
        finPhaseCol = findHeader(headers, "fase", "etapa")
        finCategoryCol = findHeader(headers, "categ", "tipo", "rubro")
        finReceiptCol = findHeader(headers, "comprob", "fact", "recib", "ref")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.TableView, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = workbook.fileName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${workbook.sheets.size} pestañas · ${workbook.sizeKb} KB · ${workbook.sha256Short}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 470.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Sheet selector
                Text(text = "1. Elige la pestaña del libro:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    workbook.sheets.forEachIndexed { idx, sh ->
                        val alreadyImported = idx in importedTabs
                        FilterChip(
                            selected = selectedSheetIdx == idx,
                            onClick = { selectedSheetIdx = idx },
                            leadingIcon = if (alreadyImported) {
                                { Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp)) }
                            } else null,
                            label = { Text("${sh.name} (${sh.rows.size})") },
                            modifier = Modifier.testTag("xlsx_tab_$idx"),
                        )
                    }
                }

                // Preview of selected tab
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Columnas (${headers.size}): ${headers.joinToString(" · ")}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        sheet.rows.take(2).forEachIndexed { rIdx, r ->
                            Text(
                                text = "Fila ${rIdx + 1}: ${r.filter { it.isNotBlank() }.take(4).joinToString(" | ")}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (sheet.rows.isEmpty()) {
                            Text(
                                text = "Esta pestaña solo contiene encabezados sin filas de datos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberAlert,
                            )
                        }
                    }
                }

                HorizontalDivider()

                // Destination selector
                Text(text = "2. Destino en Senda M&E:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    XlsxImportTarget.entries.forEach { t ->
                        FilterChip(
                            selected = target == t,
                            onClick = { target = t; localError = null },
                            label = { Text(t.label) },
                        )
                    }
                }

                when (target) {
                    XlsxImportTarget.FIELD_RECORDS -> {
                        ColumnPickerRow("Columna Nombre / Titular *", headers, nameCol) { nameCol = it }
                        ColumnPickerRow("Columna Comunidad / Zona *", headers, communityCol) { communityCol = it }
                        OptionalColumnPickerRow("Columna Necesidad (0-100)", headers, needCol) { needCol = it }
                        OptionalColumnPickerRow("Columna Barreras (0-100)", headers, barrierCol) { barrierCol = it }
                        OptionalColumnPickerRow("Columna Valor métrica", headers, valueCol) { valueCol = it }

                        if (indicators.isNotEmpty()) {
                            Text("Vincular filas a indicador (opcional):", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                FilterChip(
                                    selected = linkedIndicatorId == null,
                                    onClick = { linkedIndicatorId = null },
                                    label = { Text("Sin indicador") },
                                )
                                indicators.forEach { ind ->
                                    FilterChip(
                                        selected = linkedIndicatorId == ind.id,
                                        onClick = { linkedIndicatorId = ind.id },
                                        label = { Text(ind.name.take(20)) },
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = createDynamicFields, onCheckedChange = { createDynamicFields = it })
                            Text("Crear formulario dinámico con las columnas extra", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = consentChecked,
                                onCheckedChange = { consentChecked = it; localError = null },
                                modifier = Modifier.testTag("xlsx_consent_checkbox"),
                            )
                            Text("Consentimiento informado verificado (GDPR Art. 6)", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    XlsxImportTarget.INDICATORS -> {
                        ColumnPickerRow("Columna Nombre Indicador *", headers, indNameCol) { indNameCol = it }
                        OptionalColumnPickerRow("Columna Código Nodo", headers, indNodeCol) { indNodeCol = it }
                        OptionalColumnPickerRow("Columna Fórmula", headers, indFormulaCol) { indFormulaCol = it }
                        OptionalColumnPickerRow("Columna Meta", headers, indTargetCol) { indTargetCol = it }
                        OptionalColumnPickerRow("Columna Línea Base", headers, indBaselineCol) { indBaselineCol = it }
                        OptionalColumnPickerRow("Columna Unidad", headers, indUnitCol) { indUnitCol = it }
                        OptionalColumnPickerRow("Columna Responsable (Data Owner)", headers, indOwnerCol) { indOwnerCol = it }
                        OptionalColumnPickerRow("Columna Fuente Verificación", headers, indSourceCol) { indSourceCol = it }
                        Text("Tipo por defecto:", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            IndicatorType.entries.forEach { t ->
                                FilterChip(selected = indType == t, onClick = { indType = t }, label = { Text(t.label) })
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = indIsOutcome, onCheckedChange = { indIsOutcome = it })
                            Text("Son resultados de cambio (Outcome)", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    XlsxImportTarget.BUDGET_ALLOCATIONS, XlsxImportTarget.EXPENSES -> {
                        if (grants.isEmpty()) {
                            StatusBadge(
                                text = "Primero crea al menos una Subvención en Finanzas.",
                                backgroundColor = AmberSoft,
                                contentColor = AmberAlert,
                                icon = Icons.Filled.WarningAmber,
                            )
                        } else {
                            Text("Subvención destino *:", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                grants.forEach { g ->
                                    FilterChip(
                                        selected = selectedGrantId == g.id,
                                        onClick = { selectedGrantId = g.id },
                                        label = { Text(g.name.take(18)) },
                                    )
                                }
                            }
                            ColumnPickerRow("Columna Concepto / Descripción *", headers, finDescCol) { finDescCol = it }
                            ColumnPickerRow("Columna Monto (€) *", headers, finAmountCol) { finAmountCol = it }
                            OptionalColumnPickerRow("Columna Fase", headers, finPhaseCol) { finPhaseCol = it }
                            OptionalColumnPickerRow("Columna Categoría (Mat/Per/Ind)", headers, finCategoryCol) { finCategoryCol = it }
                            if (target == XlsxImportTarget.EXPENSES) {
                                OptionalColumnPickerRow("Columna Comprobante", headers, finReceiptCol) { finReceiptCol = it }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(FinancialState.COMPROMETIDO, FinancialState.DEVENGADO).forEach { st ->
                                        FilterChip(
                                            selected = initialExpenseState == st,
                                            onClick = { initialExpenseState = st },
                                            label = { Text(st.label) },
                                        )
                                    }
                                }
                            }
                            Text("Si falta categoría/fase, usar:", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("MATERIAL", "PERSONAL", "INDIRECTOS").forEach { cat ->
                                    FilterChip(
                                        selected = defaultCategory == cat,
                                        onClick = { defaultCategory = cat },
                                        label = { Text(cat) },
                                    )
                                }
                            }
                        }
                    }

                    XlsxImportTarget.ARCHIVE_ONLY -> {
                        Text(
                            text = "Registra este libro .xlsx completo en el Repositorio Documental con su huella SHA-256 real y disponibilidad offline.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf("Fase 1: Diagnóstico", "Fase 2: Despliegue", "Fase 3: Consolidación").forEach { ph ->
                                FilterChip(
                                    selected = defaultPhase == ph,
                                    onClick = { defaultPhase = ph },
                                    label = { Text(ph.substringBefore(":")) },
                                )
                            }
                        }
                    }
                }

                if (localError != null) {
                    StatusBadge(
                        text = localError!!,
                        backgroundColor = SoftTerracotta,
                        contentColor = WarmTerracotta,
                        icon = Icons.Filled.WarningAmber,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (target) {
                        XlsxImportTarget.FIELD_RECORDS -> {
                            if (sheet.rows.isEmpty()) {
                                localError = "Esta pestaña no tiene filas para importar."
                            } else if (!consentChecked) {
                                localError = "Marca el consentimiento informado (GDPR)."
                            } else {
                                onImportFieldRecords(
                                    sheet.name,
                                    headers,
                                    sheet.rows,
                                    nameCol,
                                    communityCol,
                                    needCol,
                                    barrierCol,
                                    valueCol,
                                    linkedIndicatorId,
                                    true,
                                    createDynamicFields,
                                )
                                if (selectedSheetIdx !in importedTabs) importedTabs.add(selectedSheetIdx)
                            }
                        }
                        XlsxImportTarget.INDICATORS -> {
                            if (sheet.rows.isEmpty()) {
                                localError = "Esta pestaña no tiene filas para importar."
                            } else {
                                onImportIndicators(
                                    sheet.name,
                                    sheet.rows,
                                    indNameCol,
                                    indNodeCol,
                                    indFormulaCol,
                                    indTargetCol,
                                    indBaselineCol,
                                    indUnitCol,
                                    indOwnerCol,
                                    indSourceCol,
                                    indType,
                                    indIsOutcome,
                                )
                                if (selectedSheetIdx !in importedTabs) importedTabs.add(selectedSheetIdx)
                            }
                        }
                        XlsxImportTarget.BUDGET_ALLOCATIONS -> {
                            val grant = grants.firstOrNull { it.id == selectedGrantId }
                            if (grant == null || sheet.rows.isEmpty()) {
                                localError = "Selecciona una subvención y una pestaña con filas."
                            } else {
                                onImportBudgetAllocations(
                                    sheet.name,
                                    grant.id,
                                    sheet.rows,
                                    finDescCol,
                                    finAmountCol,
                                    finPhaseCol,
                                    finCategoryCol,
                                    defaultPhase,
                                    defaultCategory,
                                )
                                if (selectedSheetIdx !in importedTabs) importedTabs.add(selectedSheetIdx)
                            }
                        }
                        XlsxImportTarget.EXPENSES -> {
                            val grant = grants.firstOrNull { it.id == selectedGrantId }
                            if (grant == null || sheet.rows.isEmpty()) {
                                localError = "Selecciona una subvención y una pestaña con filas."
                            } else {
                                onImportExpenses(
                                    sheet.name,
                                    grant,
                                    sheet.rows,
                                    finDescCol,
                                    finAmountCol,
                                    finPhaseCol,
                                    finCategoryCol,
                                    finReceiptCol,
                                    defaultPhase,
                                    defaultCategory,
                                    initialExpenseState,
                                )
                                if (selectedSheetIdx !in importedTabs) importedTabs.add(selectedSheetIdx)
                            }
                        }
                        XlsxImportTarget.ARCHIVE_ONLY -> {
                            onArchiveWorkbook(
                                workbook.fileName,
                                defaultPhase,
                                workbook.sizeKb,
                                workbook.sha256Short,
                                workbook.sheets.size,
                            )
                            if (selectedSheetIdx !in importedTabs) importedTabs.add(selectedSheetIdx)
                        }
                    }
                },
                modifier = Modifier.testTag("confirm_import_xlsx_tab_btn"),
            ) {
                Text(if (target == XlsxImportTarget.ARCHIVE_ONLY) "Archivar Libro" else "Importar Pestaña")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
    )
}

@Composable
private fun ColumnPickerRow(
    label: String,
    headers: List<String>,
    selectedIdx: Int,
    onSelect: (Int) -> Unit,
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            headers.forEachIndexed { idx, h ->
                FilterChip(
                    selected = selectedIdx == idx,
                    onClick = { onSelect(idx) },
                    label = { Text(h.take(20)) },
                )
            }
        }
    }
}

@Composable
private fun OptionalColumnPickerRow(
    label: String,
    headers: List<String>,
    selectedIdx: Int?,
    onSelect: (Int?) -> Unit,
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = selectedIdx == null,
                onClick = { onSelect(null) },
                label = { Text("Ninguna") },
            )
            headers.forEachIndexed { idx, h ->
                FilterChip(
                    selected = selectedIdx == idx,
                    onClick = { onSelect(idx) },
                    label = { Text(h.take(20)) },
                )
            }
        }
    }
}

private fun findHeader(headers: List<String>, vararg keywords: String): Int? {
    val idx = headers.indexOfFirst { h ->
        val norm = h.lowercase()
        keywords.any { kw -> norm.contains(kw) }
    }
    return if (idx >= 0) idx else null
}
