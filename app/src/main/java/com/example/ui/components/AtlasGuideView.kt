package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AtlasConnectedMetrics
import com.example.data.AtlasPillarId
import com.example.data.AtlasReferenceData
import com.example.data.AtlasWorkspaceState
import com.example.data.BudgetAllocationEntity
import com.example.data.ExpenseEntity
import com.example.data.FieldRecordEntity
import com.example.data.GrantEntity
import com.example.data.IndicatorEntity
import com.example.data.LogicalNodeEntity
import com.example.data.ParsedWorkbook
import com.example.data.ProjectEntity
import com.example.data.SecurityControlEntity
import com.example.data.XlsxWorkbookExporter
import com.example.data.computeAtlasMetrics
import com.example.data.formatEuroInt
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AtlasGuideSection(
    project: ProjectEntity?,
    atlasState: AtlasWorkspaceState?,
    logicalNodes: List<LogicalNodeEntity>,
    indicators: List<IndicatorEntity>,
    grants: List<GrantEntity>,
    budgetAllocations: List<BudgetAllocationEntity>,
    expenses: List<ExpenseEntity>,
    fieldRecords: List<FieldRecordEntity>,
    securityControls: List<SecurityControlEntity>,
    onRequestCreateProject: () -> Unit,
    onUpdateAtlas: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onResetAtlas: () -> Unit,
    onSyncToLogicalFramework: () -> Unit,
    onPullFromLogicalFramework: () -> Unit,
    onSyncActivitiesToFinance: (grantId: String) -> Unit,
    onOpenWorkbookInViewer: (ParsedWorkbook) -> Unit,
    onNotify: (String) -> Unit,
) {
    var activePillarModal by remember { mutableStateOf<AtlasPillarId?>(null) }
    var showDossier by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val effectiveState = remember(project, atlasState) {
        atlasState ?: project?.let { AtlasWorkspaceState.emptyForProject(it) }
            ?: AtlasWorkspaceState(projectId = "guide", projectName = "Guía Metodológica Atlas")
    }

    val metrics = remember(
        effectiveState, project, logicalNodes, indicators, grants, budgetAllocations, expenses, fieldRecords, securityControls
    ) {
        computeAtlasMetrics(
            state = effectiveState,
            project = project,
            logicalNodes = logicalNodes,
            indicators = indicators,
            grants = grants,
            allocations = budgetAllocations,
            expenses = expenses,
            fieldRecords = fieldRecords,
            securityControls = securityControls,
        )
    }

    val projectWorkbook = remember(project, effectiveState, metrics, logicalNodes, indicators, grants, expenses) {
        XlsxWorkbookExporter.buildAtlasProjectWorkbook(
            project = project,
            state = effectiveState,
            metrics = metrics,
            logicalNodes = logicalNodes,
            indicators = indicators,
            grants = grants,
            expenses = expenses,
        )
    }

    val saveProjectXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(XlsxWorkbookExporter.XLSX_MIME_TYPE),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        XlsxWorkbookExporter.writeParsedWorkbookAsXlsx(projectWorkbook, out)
                    } ?: error("No se pudo guardar el libro .xlsx")
                }
            }.onSuccess {
                onNotify("Excel '${projectWorkbook.fileName}' descargado (${projectWorkbook.sheets.size} pestañas).")
            }.onFailure { err ->
                onNotify(err.message ?: "Error al descargar el Excel")
            }
        }
    }

    val projectGrants = remember(grants, project) {
        if (project == null) emptyList() else grants.filter { it.projectId == project.id }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Atlas Social · Guía Viva Conectada",
            title = if (project != null) "Guía de ${project.code} · ${project.name}" else "Manual del Tercer Sector (6 áreas)",
            subtitle = "Cada proyecto creado tiene su propia guía conectada con Marco Lógico, Indicadores, Finanzas, Campo y Seguridad.",
        )

        if (project == null) {
            SendaCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Crea o selecciona un proyecto arriba para guardar su taller personalizado. Mientras tanto puedes consultar todas las áreas de la guía.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onRequestCreateProject, modifier = Modifier.fillMaxWidth()) {
                    Text("Crear Proyecto para Conectar Atlas")
                }
            }
        } else {
            SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyMetricPill("Madurez Atlas", "${metrics.overallReadinessPct}%", Modifier.weight(1f))
                    KeyMetricPill("Presupuesto Atlas", formatEuroInt(metrics.grandTotalBudget), Modifier.weight(1f))
                    KeyMetricPill("Nodos EML", "${metrics.roomLogicalNodesCount}", Modifier.weight(0.75f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showDossier = true },
                        modifier = Modifier.weight(1f).testTag("atlas_open_dossier_btn"),
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ficha", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenWorkbookInViewer(projectWorkbook) },
                        modifier = Modifier.weight(1f).testTag("atlas_open_excel_btn"),
                    ) {
                        Icon(Icons.Filled.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver Excel", maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { saveProjectXlsxLauncher.launch(projectWorkbook.fileName) },
                    modifier = Modifier.fillMaxWidth().testTag("atlas_export_xlsx_btn"),
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Descargar Excel del Proyecto (.xlsx)")
                }
            }
        }

        // 6-Area Index Cards
        AtlasPillarId.entries.forEach { pillar ->
            val liveSummary = when (pillar) {
                AtlasPillarId.SENSIBILIZACION -> "${metrics.totalVolunteersCount} voluntarios · ${effectiveState.awarenessSessionsCount} sesiones previas"
                AtlasPillarId.INTERVENCION -> "${metrics.smartValidCount}/5 SMART · ${metrics.roomLogicalNodesCount} nodos Room"
                AtlasPillarId.RECURSOS -> "${formatEuroInt(metrics.grandTotalBudget)} Atlas · ${formatEuroInt(metrics.roomGrantsTotalAmount)} subv. Room"
                AtlasPillarId.MARKETING -> "${effectiveState.marketingChannels.size} canales · ${formatEuroInt(metrics.grossFundraising)} captación"
                AtlasPillarId.DIRECCION -> "${metrics.governanceScore}/${AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.size} gobernanza · ${metrics.roomSecurityEnabledCount}/${metrics.roomSecurityTotalCount} seg."
                AtlasPillarId.INNOVACION -> "Madurez ${effectiveState.innovationReadiness}/5 · ${formatEuroInt(metrics.totalInnovationCost)} pilotos"
            }

            SendaCard(
                modifier = Modifier
                    .clickable { activePillarModal = pillar }
                    .testTag("atlas_pillar_card_${pillar.order}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadge(
                        text = if (pillar.isPrePhase) "Fase previa · ${pillar.order}" else "Bloque ${pillar.order}",
                        backgroundColor = if (pillar.isPrePhase) EmeraldSoft else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (pillar.isPrePhase) EmeraldVerified else MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Abrir guía", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(pillar.shortName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(pillar.leadSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Text(liveSummary, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    activePillarModal?.let { pillar ->
        AtlasPillarSheetDialog(
            pillar = pillar,
            hasProject = project != null,
            state = effectiveState,
            metrics = metrics,
            projectGrants = projectGrants,
            onUpdate = onUpdateAtlas,
            onSyncToLogicalFramework = onSyncToLogicalFramework,
            onPullFromLogicalFramework = onPullFromLogicalFramework,
            onSyncActivitiesToFinance = onSyncActivitiesToFinance,
            onDownloadAtlasXlsx = { saveProjectXlsxLauncher.launch(projectWorkbook.fileName) },
            onNotify = onNotify,
            onDismiss = { activePillarModal = null },
        )
    }

    if (showDossier && project != null) {
        AtlasDossierDialog(
            project = project,
            state = effectiveState,
            metrics = metrics,
            onUpdateProjectName = { name -> onUpdateAtlas { it.copy(projectName = name) } },
            onDownloadXlsx = { saveProjectXlsxLauncher.launch(projectWorkbook.fileName) },
            onResetAtlas = onResetAtlas,
            onNotify = onNotify,
            onDismiss = { showDossier = false },
        )
    }
}

@Composable
private fun AtlasPillarSheetDialog(
    pillar: AtlasPillarId,
    hasProject: Boolean,
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    projectGrants: List<GrantEntity>,
    onUpdate: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onSyncToLogicalFramework: () -> Unit,
    onPullFromLogicalFramework: () -> Unit,
    onSyncActivitiesToFinance: (grantId: String) -> Unit,
    onDownloadAtlasXlsx: () -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var tabIdx by remember(pillar) { mutableIntStateOf(if (hasProject) 1 else 0) } // 0=Guía, 1=Taller, 2=Herramientas

    BackHandler { onDismiss() }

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
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a Atlas")
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Bloque ${pillar.order} · ${pillar.shortName}", style = MaterialTheme.typography.titleMedium)
                                Text(state.projectName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(selected = tabIdx == 0, onClick = { tabIdx = 0 }, label = { Text("1. Guía") })
                            FilterChip(selected = tabIdx == 1, onClick = { tabIdx = 1 }, label = { Text("2. Taller") })
                            FilterChip(selected = tabIdx == 2, onClick = { tabIdx = 2 }, label = { Text("3. Recursos") })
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
                    when (tabIdx) {
                        0 -> AtlasPillarKnowledgeModules(pillarId = pillar)
                        1 -> {
                            if (!hasProject) {
                                SendaCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)) {
                                    Text(
                                        text = "Estás viendo el taller en modo lectura. Crea o selecciona un proyecto para guardar cambios en Room.",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            when (pillar) {
                                AtlasPillarId.SENSIBILIZACION -> AwarenessVolunteerWorkshop(state, metrics, onUpdate)
                                AtlasPillarId.INTERVENCION -> InterventionWorkshop(state, metrics, onUpdate, onSyncToLogicalFramework, onPullFromLogicalFramework)
                                AtlasPillarId.RECURSOS -> ResourcesFinanceWorkshop(state, metrics, projectGrants, onUpdate, onSyncActivitiesToFinance, onDownloadAtlasXlsx)
                                AtlasPillarId.MARKETING -> MarketingFundraisingWorkshop(state, metrics, onUpdate)
                                AtlasPillarId.DIRECCION -> GovernanceWorkshop(state, metrics, onUpdate)
                                AtlasPillarId.INNOVACION -> InnovationWorkshop(state, metrics, onUpdate)
                            }
                        }
                        else -> AtlasPillarToolbox(pillarId = pillar, state = state, metrics = metrics, onNotify = onNotify)
                    }
                }
            }
        }
    }
}
