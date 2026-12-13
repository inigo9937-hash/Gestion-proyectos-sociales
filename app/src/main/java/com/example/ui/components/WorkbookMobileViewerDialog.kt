package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import com.example.data.ParsedSheet
import com.example.data.ParsedWorkbook
import com.example.data.SheetBlock
import com.example.data.XlsxWorkbookExporter
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkbookMobileViewerDialog(
    workbook: ParsedWorkbook,
    hasActiveOrg: Boolean,
    onQuickCreateOrg: (name: String, taxId: String, sector: String) -> Unit,
    onImportSheet: (sheetIdx: Int) -> Unit,
    onNotify: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    var selectedSheetIdx by remember(workbook) { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateOrgPrompt by remember { mutableStateOf(false) }
    val chipListState = rememberLazyListState()
    val bodyListState = rememberLazyListState()
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    val suggestedXlsxName = remember(workbook.fileName) {
        val base = workbook.fileName.substringBeforeLast('.').ifBlank { "libro_senda" }
        "$base.xlsx"
    }

    val saveXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(XlsxWorkbookExporter.XLSX_MIME_TYPE),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        XlsxWorkbookExporter.writeParsedWorkbookAsXlsx(workbook, out)
                    } ?: error("No se pudo escribir el archivo .xlsx")
                }
            }.onSuccess {
                onNotify("Excel descargado: $suggestedXlsxName (${workbook.sheets.size} hojas)")
            }.onFailure { err ->
                onNotify(err.message ?: "Error al descargar el Excel")
            }
        }
    }

    val safeSheetIdx = selectedSheetIdx.coerceIn(0, (workbook.sheets.lastIndex).coerceAtLeast(0))
    val activeSheet = workbook.sheets.getOrNull(safeSheetIdx)

    LaunchedEffect(safeSheetIdx) {
        if (workbook.sheets.isNotEmpty()) {
            chipListState.animateScrollToItem(safeSheetIdx)
            bodyListState.scrollToItem(0)
        }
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
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("close_workbook_viewer_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Cerrar visor",
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = workbook.fileName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${workbook.sheets.size} hojas · Vista móvil · ${workbook.sizeKb} KB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { saveXlsxLauncher.launch(suggestedXlsxName) },
                                modifier = Modifier.testTag("viewer_download_xlsx_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = "Descargar Excel (.xlsx)",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(
                                onClick = {
                                    runCatching {
                                        XlsxWorkbookExporter.shareWorkbookViaIntent(context, workbook, suggestedXlsxName)
                                    }.onFailure {
                                        onNotify("No se pudo abrir el selector para compartir.")
                                    }
                                },
                                modifier = Modifier.testTag("viewer_share_xlsx_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Compartir Excel (.xlsx)",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (activeSheet != null && activeSheet.rows.isNotEmpty()) {
                                FilledTonalButton(
                                    onClick = {
                                        if (hasActiveOrg) {
                                            onImportSheet(safeSheetIdx)
                                        } else {
                                            showCreateOrgPrompt = true
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("viewer_import_tab_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TableView,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Importar")
                                }
                            }
                        }

                        // Horizontal scrollable sheet tabs
                        LazyRow(
                            state = chipListState,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            itemsIndexed(workbook.sheets) { idx, sh ->
                                val selected = idx == safeSheetIdx
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedSheetIdx = idx
                                        searchQuery = ""
                                    },
                                    label = { Text("${idx + 1}. ${sh.name}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("viewer_sheet_chip_$idx"),
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (workbook.sheets.size > 1) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = {
                                    if (safeSheetIdx > 0) {
                                        selectedSheetIdx = safeSheetIdx - 1
                                        searchQuery = ""
                                    }
                                },
                                enabled = safeSheetIdx > 0,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                                Text("Anterior")
                            }
                            Text(
                                text = "Hoja ${safeSheetIdx + 1} de ${workbook.sheets.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(
                                onClick = {
                                    if (safeSheetIdx < workbook.sheets.lastIndex) {
                                        selectedSheetIdx = safeSheetIdx + 1
                                        searchQuery = ""
                                    }
                                },
                                enabled = safeSheetIdx < workbook.sheets.lastIndex,
                            ) {
                                Text("Siguiente")
                                Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            if (activeSheet == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Este libro no contiene hojas legibles.")
                }
            } else {
                val query = searchQuery.trim().lowercase()
                val sectionsToShow: List<SheetBlock> = remember(activeSheet, query) {
                    val baseSections = activeSheet.sections.ifEmpty {
                        if (activeSheet.rows.isNotEmpty()) {
                            listOf(SheetBlock(activeSheet.name, activeSheet.headers, activeSheet.rows))
                        } else {
                            emptyList()
                        }
                    }
                    if (query.isEmpty()) {
                        baseSections
                    } else {
                        baseSections.mapNotNull { block ->
                            val matchingRows = block.rows.filter { row ->
                                row.any { cell -> cell.lowercase().contains(query) }
                            }
                            val titleMatches = block.title.lowercase().contains(query)
                            if (matchingRows.isNotEmpty() || titleMatches) {
                                block.copy(rows = if (matchingRows.isNotEmpty()) matchingRows else block.rows)
                            } else {
                                null
                            }
                        }
                    }
                }

                val expandedState = remember(safeSheetIdx) { mutableStateMapOf<String, Boolean>() }

                LazyColumn(
                    state = bodyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Search bar
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Buscar en ${activeSheet.name}...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("viewer_search_input"),
                        )
                    }

                    // Sheet Intro & Instructions Card
                    if (activeSheet.introLines.isNotEmpty() &&
                        (query.isEmpty() || activeSheet.introLines.any { it.lowercase().contains(query) })
                    ) {
                        item {
                            SheetIntroCard(sheet = activeSheet)
                        }
                    }

                    // Sections inside the active sheet
                    sectionsToShow.forEachIndexed { blockIdx, block ->
                        val isCatalogSheet = activeSheet.name.contains("Listas", ignoreCase = true) &&
                            block.headers.size >= 8

                        item(key = "header_${safeSheetIdx}_$blockIdx") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = block.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(
                                    text = if (isCatalogSheet) {
                                        "${block.headers.size} catálogos"
                                    } else {
                                        "${block.rows.size} filas"
                                    },
                                    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        if (isCatalogSheet) {
                            val columnsToShow = block.headers.indices.mapNotNull { colIdx ->
                                val colTitle = block.headers[colIdx]
                                val options = block.rows.mapNotNull { r ->
                                    r.getOrNull(colIdx)?.trim()?.takeIf { it.isNotEmpty() }
                                }
                                val filteredOptions = if (query.isEmpty() || colTitle.lowercase().contains(query)) {
                                    options
                                } else {
                                    options.filter { it.lowercase().contains(query) }
                                }
                                if (filteredOptions.isEmpty()) null else Triple(colIdx, colTitle, filteredOptions)
                            }
                            itemsIndexed(
                                items = columnsToShow,
                                key = { _, item -> "cat_${safeSheetIdx}_${blockIdx}_${item.first}" },
                            ) { _, (_, colTitle, options) ->
                                SendaCard {
                                    Text(
                                        text = colTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        options.forEach { opt ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                            ) {
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (block.rows.isEmpty()) {
                            item(key = "empty_${safeSheetIdx}_$blockIdx") {
                                SendaCard {
                                    Text(
                                        text = "Solo encabezados: ${block.headers.joinToString(" · ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = block.rows,
                                key = { rowIdx, _ -> "row_${safeSheetIdx}_${blockIdx}_$rowIdx" },
                            ) { rowIdx, row ->
                                val rowKey = "${blockIdx}_$rowIdx"
                                val isExpanded = expandedState[rowKey] == true || query.isNotEmpty()
                                MobileRowCard(
                                    headers = block.headers,
                                    row = row,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        expandedState[rowKey] = !(expandedState[rowKey] ?: false)
                                    },
                                )
                            }
                        }
                    }

                    if (sectionsToShow.isEmpty() && query.isNotEmpty()) {
                        item {
                            SendaCard {
                                Text(
                                    text = "No se encontraron coincidencias para \"$searchQuery\" en ${activeSheet.name}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Sheet Footnotes
                    if (activeSheet.footnotes.isNotEmpty() && query.isEmpty()) {
                        item {
                            SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        activeSheet.footnotes.forEach { note ->
                                            Text(
                                                text = note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateOrgPrompt) {
        QuickOrgBeforeImportDialog(
            onDismiss = { showCreateOrgPrompt = false },
            onConfirm = { name, sector ->
                onQuickCreateOrg(name, "SIN-NIF", sector)
                showCreateOrgPrompt = false
                onImportSheet(safeSheetIdx)
            },
        )
    }
}

@Composable
private fun SheetIntroCard(sheet: ParsedSheet) {
    SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
        sheet.introLines.forEachIndexed { idx, line ->
            when (idx) {
                0 -> {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                1 -> {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                else -> {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileRowCard(
    headers: List<String>,
    row: List<String>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    val nonEmptyPairs = remember(headers, row) {
        headers.indices.mapNotNull { colIdx ->
            val rawVal = row.getOrElse(colIdx) { "" }.trim()
            if (rawVal.isEmpty()) return@mapNotNull null
            val label = headers[colIdx]
            label to formatCellForMobile(label, rawVal)
        }
    }

    if (nonEmptyPairs.isEmpty()) return

    val codeColIdx = remember(headers) {
        headers.indexOfFirst { h ->
            val l = h.lowercase()
            l == "id" || l == "código" || l == "codigo" || l == "n.º" ||
                l == "orden" || l == "nivel" || l == "intento"
        }
    }
    val statusColIdx = remember(headers) {
        headers.indexOfFirst { h ->
            val l = h.lowercase()
            l == "estado" || l == "alerta" || l == "prioridad" ||
                l == "validación" || l == "cumple tope" || l == "cumple smart" ||
                l == "nivel" && headers.any { it.equals("Exposición", ignoreCase = true) }
        }
    }
    val titleColIdx = remember(headers, codeColIdx, statusColIdx) {
        headers.indices.firstOrNull { idx ->
            val l = headers[idx].lowercase()
            idx != codeColIdx && idx != statusColIdx && (
                l.contains("indicador") || l.contains("requisito") || l.contains("punto de verificación") ||
                    l.contains("concepto") || l.contains("resumen") || l.contains("descripción") ||
                    l == "marco" || l == "entidad" || l == "proxy" || l == "resultado" ||
                    l == "reporte" || l == "parámetro" || l == "hoja" || l == "dimensión" ||
                    l == "objeto" || l == "dato o indicador" || l == "regla"
                )
        } ?: headers.indices.firstOrNull { idx ->
            idx != codeColIdx && idx != statusColIdx && row.getOrElse(idx) { "" }.isNotBlank()
        } ?: 0
    }

    val codeValue = if (codeColIdx >= 0) row.getOrElse(codeColIdx) { "" }.trim() else ""
    val statusValue = if (statusColIdx >= 0) row.getOrElse(statusColIdx) { "" }.trim() else ""
    val titleValue = formatCellForMobile(
        headers.getOrElse(titleColIdx) { "" },
        row.getOrElse(titleColIdx) { "" }.trim(),
    ).ifBlank { codeValue }

    val remainingFields = nonEmptyPairs.filterIndexed { _, (label, _) ->
        val idx = headers.indexOf(label)
        idx != codeColIdx && idx != statusColIdx && idx != titleColIdx
    }

    val defaultVisibleCount = 5
    val hasExtra = remainingFields.size > defaultVisibleCount
    val visibleFields = if (isExpanded || !hasExtra) {
        remainingFields
    } else {
        remainingFields.take(defaultVisibleCount)
    }

    val isTotalRow = codeValue.equals("Total", ignoreCase = true) ||
        titleValue.equals("Total", ignoreCase = true)

    SendaCard(
        containerColor = if (isTotalRow) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = if (hasExtra) Modifier.clickable { onToggleExpand() } else Modifier,
    ) {
        if (codeValue.isNotEmpty() || statusValue.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (codeValue.isNotEmpty() && codeColIdx != titleColIdx) {
                    StatusBadge(
                        text = codeValue,
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                if (statusValue.isNotEmpty()) {
                    val (bg, fg) = semanticStatusColors(statusValue)
                    StatusBadge(
                        text = statusValue,
                        backgroundColor = bg,
                        contentColor = fg,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (titleValue.isNotEmpty()) {
            Text(
                text = titleValue,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (visibleFields.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                visibleFields.forEach { (label, value) ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        if (hasExtra) {
            val extraCount = remainingFields.size - defaultVisibleCount
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedVisibility(visible = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isExpanded) "Ocultar detalle" else "Ver $extraCount campos más",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickOrgBeforeImportDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, sector: String) -> Unit,
) {
    var orgName by remember { mutableStateOf("") }
    var orgSector by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear organización para importar") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Puedes consultar el libro libremente sin crear datos. Para guardar pestañas en la base local, indica tu organización:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (orgName.isNotBlank()) {
                        onConfirm(orgName.trim(), orgSector.ifBlank { "Social" })
                    }
                },
                enabled = orgName.isNotBlank(),
            ) {
                Text("Crear y continuar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

@Composable
private fun semanticStatusColors(status: String): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> {
    val norm = status.lowercase()
    return when {
        norm.contains("completa") || norm == "ok" || norm == "sí" || norm == "si" ||
            norm.contains("en rango") || norm.contains("pagado") || norm.contains("verificado") ||
            norm.contains("implementado") || norm.contains("hecho") || norm.contains("activa") ->
            EmeraldSoft to EmeraldVerified
        norm.contains("crítico") || norm.contains("critico") || norm == "no" ||
            norm.contains("sin comprobante") || norm.contains("fuera de periodo") ||
            norm.contains("anulado") || norm.contains("alta") && norm.length <= 5 ||
            norm.contains("vencido") || norm.contains("debe") && norm.length <= 5 ->
            CrimsonSoft to CrimsonError
        else -> AmberSoft to AmberAlert
    }
}

private fun formatCellForMobile(header: String, rawValue: String): String {
    val trimmed = rawValue.trim()
    if (trimmed.isEmpty()) return ""

    // Clean midnight timestamps from Excel CSV exports
    if (trimmed.endsWith(" 00:00:00") && trimmed.length == 19) {
        return trimmed.removeSuffix(" 00:00:00")
    }

    val num = trimmed.toDoubleOrNull()
    if (num != null) {
        val hLower = header.lowercase()
        val isPercentageDecimal = (
            hLower.startsWith("%") ||
                hLower.contains("tope de costos") ||
                hLower.contains("tope de indirectos") ||
                hLower.contains("piso de cobertura") ||
                hLower.contains("sobre el total") ||
                hLower.contains("sobre directos") ||
                trimmed == "0.1" && hLower == "tope"
            ) && num in 0.0..1.0 && (trimmed.contains('.') || num == 0.0 || num == 1.0)

        if (isPercentageDecimal) {
            val pct = num * 100.0
            return if (pct % 1.0 == 0.0) {
                "${pct.toInt()}%"
            } else {
                String.format(Locale.US, "%.1f%%", pct)
            }
        }

        // Format repeating Excel floating point numbers like 7520.833333333333
        if (trimmed.contains('.') && trimmed.substringAfter('.').length > 4) {
            return String.format(Locale.US, "%,.2f", num)
        }
    }

    return trimmed
}
