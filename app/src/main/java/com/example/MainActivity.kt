package com.example

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ParsedWorkbook
import com.example.data.XlsxWorkbookExporter
import com.example.data.XlsxWorkbookParser
import com.example.ui.MainTab
import com.example.ui.SendaViewModel
import com.example.ui.components.LibrarySheetDialog
import com.example.ui.components.SendaTopStatusBar
import com.example.ui.components.WorkbookMobileViewerDialog
import com.example.ui.components.XlsxImportDialog
import com.example.ui.components.XlsxLoaderDialog
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.ImpactScreen
import com.example.ui.screens.InnovationAndEvalScreen
import com.example.ui.screens.MarketingScreen
import com.example.ui.screens.SecuritySheetDialog
import com.example.ui.theme.SendaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SendaTheme {
                SendaAppRoot()
            }
        }
    }
}

@Composable
fun SendaAppRoot(viewModel: SendaViewModel = viewModel()) {
    var activeTab by rememberSaveable { mutableStateOf(MainTab.IMPACTO) }
    val snackbarHostState = remember { SnackbarHostState() }

    val organizations by viewModel.organizations.collectAsStateWithLifecycle()
    val activeOrgId by viewModel.activeOrgId.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.activeProjectId.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val mfaVerified by viewModel.mfaVerified.collectAsStateWithLifecycle()
    val ethicsFramework by viewModel.ethicsFramework.collectAsStateWithLifecycle()
    val needWeight by viewModel.needWeight.collectAsStateWithLifecycle()
    val barrierWeight by viewModel.barrierWeight.collectAsStateWithLifecycle()
    val syncMode by viewModel.syncMode.collectAsStateWithLifecycle()
    val conflictPolicy by viewModel.conflictPolicy.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val selectedIndicatorFilter by viewModel.selectedIndicatorFilter.collectAsStateWithLifecycle()

    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val policyVersions by viewModel.policyVersions.collectAsStateWithLifecycle()
    val logicalNodes by viewModel.logicalNodes.collectAsStateWithLifecycle()
    val indicators by viewModel.indicators.collectAsStateWithLifecycle()
    val measurements by viewModel.measurements.collectAsStateWithLifecycle()
    val alerts by viewModel.alerts.collectAsStateWithLifecycle()
    val formFields by viewModel.formFields.collectAsStateWithLifecycle()
    val fieldRecords by viewModel.fieldRecords.collectAsStateWithLifecycle()
    val consents by viewModel.consents.collectAsStateWithLifecycle()
    val appeals by viewModel.appeals.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val grants by viewModel.grants.collectAsStateWithLifecycle()
    val budgetAllocations by viewModel.budgetAllocations.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val syncOutbox by viewModel.syncOutbox.collectAsStateWithLifecycle()
    val securityControls by viewModel.securityControls.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val pendingOutboxCount by viewModel.pendingOutboxCount.collectAsStateWithLifecycle()
    val atlasState by viewModel.activeAtlasState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showXlsxLoader by remember { mutableStateOf(false) }
    var showLibrarySheet by remember { mutableStateOf(false) }
    var showSecuritySheet by remember { mutableStateOf(false) }
    var viewingWorkbook by remember { mutableStateOf<ParsedWorkbook?>(null) }
    var importTarget by remember { mutableStateOf<Pair<ParsedWorkbook, Int>?>(null) }

    val xlsxPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val fileName = resolveDisplayName(context, uri)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        XlsxWorkbookParser.parse(fileName, stream)
                    } ?: error("No se pudo abrir el archivo seleccionado.")
                }
            }.onSuccess { workbook ->
                showXlsxLoader = false
                viewingWorkbook = workbook
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.message ?: "Error al leer el libro Excel.")
            }
        }
    }

    val openBundledWorkbook: () -> Unit = {
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.resources.openRawResource(R.raw.plataforma_completa).use { stream ->
                        XlsxWorkbookParser.parse("plataforma-seguimiento-evaluacion-completo.csv", stream)
                    }
                }
            }.onSuccess { workbook ->
                showXlsxLoader = false
                viewingWorkbook = workbook
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.message ?: "No se pudo abrir el libro adjunto.")
            }
        }
    }

    val downloadBundledXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(XlsxWorkbookExporter.XLSX_MIME_TYPE),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val workbook = context.resources.openRawResource(R.raw.plataforma_completa).use { stream ->
                        XlsxWorkbookParser.parse("plataforma-seguimiento-evaluacion-completo.csv", stream)
                    }
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        XlsxWorkbookExporter.writeParsedWorkbookAsXlsx(workbook, out)
                    } ?: error("No se pudo guardar el archivo Excel (.xlsx).")
                }
            }.onSuccess {
                snackbarHostState.showSnackbar("Libro de 18 hojas descargado en formato .xlsx.")
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.message ?: "Error al descargar el libro Excel.")
            }
        }
    }

    val openXlsxLoader = {
        showXlsxLoader = true
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (activeTab != MainTab.IMPACTO) {
        BackHandler {
            activeTab = MainTab.IMPACTO
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                SendaTopStatusBar(
                    isOfflineMode = isOfflineMode,
                    pendingOutboxCount = pendingOutboxCount,
                    activeRole = activeRole,
                    mfaVerified = mfaVerified,
                    onToggleOffline = viewModel::toggleOfflineMode,
                    onOpenSecurity = { showSecuritySheet = true },
                    onOpenWorkbook = { showLibrarySheet = true },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = { TabIcon(tab = tab, selected = selected, pendingCount = pendingOutboxCount) },
                                label = {
                                    Text(
                                        text = tab.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail {
                        MainTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = { TabIcon(tab = tab, selected = selected, pendingCount = pendingOutboxCount) },
                                label = { Text(tab.title) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp),
                    ) {
                        when (activeTab) {
                            MainTab.IMPACTO -> ImpactScreen(
                                organizations = organizations,
                                activeOrgId = activeOrgId,
                                projects = projects,
                                selectedProjectId = selectedProjectId,
                                policyVersions = policyVersions,
                                logicalNodes = logicalNodes,
                                indicators = indicators,
                                fieldRecords = fieldRecords,
                                outboxCount = syncOutbox.size,
                                grants = grants,
                                budgetAllocations = budgetAllocations,
                                expenses = expenses,
                                securityControls = securityControls,
                                atlasState = atlasState,
                                ethicsFramework = ethicsFramework,
                                needWeight = needWeight,
                                barrierWeight = barrierWeight,
                                onSelectOrg = viewModel::selectOrganization,
                                onCreateOrg = viewModel::createOrganization,
                                onSelectProject = viewModel::selectProject,
                                onCreateProject = viewModel::createProject,
                                onCreateLogicalNode = viewModel::createLogicalNode,
                                onSelectEthics = viewModel::setEthicsFramework,
                                onWeightsChange = viewModel::setWeights,
                                onSavePolicyVersion = viewModel::savePolicyVersion,
                                onUpdateAtlas = viewModel::updateAtlasWorkspace,
                                onResetAtlas = viewModel::resetAtlasWorkspace,
                                onSyncAtlasToLogicalFramework = viewModel::syncAtlasToLogicalFramework,
                                onPullLogicalFrameworkIntoAtlas = viewModel::pullLogicalFrameworkIntoAtlas,
                                onSyncAtlasActivitiesToFinance = viewModel::syncAtlasActivitiesToFinance,
                                onOpenWorkbookInViewer = { wb -> viewingWorkbook = wb },
                                onOpenLibrary = { showLibrarySheet = true },
                                onNotify = viewModel::notifyBanner,
                            )

                            MainTab.MARKETING -> {
                                val currentProject = projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()
                                MarketingScreen(
                                    project = currentProject,
                                    atlasState = atlasState,
                                    logicalNodes = logicalNodes,
                                    indicators = indicators,
                                    grants = grants,
                                    budgetAllocations = budgetAllocations,
                                    expenses = expenses,
                                    fieldRecords = fieldRecords,
                                    securityControls = securityControls,
                                    onUpdateAtlas = viewModel::updateAtlasWorkspace,
                                    onNotify = viewModel::notifyBanner,
                                )
                            }

                            MainTab.FINANZAS -> FinanceScreen(
                                hasActiveOrg = activeOrgId != null,
                                grants = grants,
                                allocations = budgetAllocations,
                                expenses = expenses,
                                onCreateGrant = viewModel::createGrant,
                                onCreateAllocation = viewModel::createBudgetAllocation,
                                onRecordExpense = viewModel::recordExpense,
                                onAdvanceExpenseState = viewModel::advanceExpenseState,
                                onOpenXlsxPicker = openXlsxLoader,
                            )

                            MainTab.IDI -> {
                                val currentProject = projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()
                                InnovationAndEvalScreen(
                                    hasActiveOrg = activeOrgId != null,
                                    project = currentProject,
                                    atlasState = atlasState,
                                    logicalNodes = logicalNodes,
                                    indicators = indicators,
                                    measurements = measurements,
                                    alerts = alerts,
                                    selectedIndicatorFilter = selectedIndicatorFilter,
                                    grants = grants,
                                    budgetAllocations = budgetAllocations,
                                    expenses = expenses,
                                    fieldRecords = fieldRecords,
                                    securityControls = securityControls,
                                    onUpdateAtlas = viewModel::updateAtlasWorkspace,
                                    onSelectIndicatorFilter = viewModel::setIndicatorFilter,
                                    onCreateIndicator = viewModel::createIndicator,
                                    onRecordMeasurement = viewModel::recordMeasurement,
                                    onResolveAlert = viewModel::resolveAlert,
                                    onOpenXlsxPicker = openXlsxLoader,
                                    onNotify = viewModel::notifyBanner,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showSecuritySheet) {
            SecuritySheetDialog(
                activeRole = activeRole,
                mfaVerified = mfaVerified,
                controls = securityControls,
                auditLogs = auditLogs,
                onSelectRole = viewModel::selectRole,
                onVerifyMfa = viewModel::verifyMfa,
                onLockMfa = viewModel::lockMfa,
                onToggleControl = viewModel::toggleSecurityControl,
                onAddCustomControl = viewModel::addCustomSecurityControl,
                onDismiss = { showSecuritySheet = false },
            )
        }

        if (showLibrarySheet) {
            LibrarySheetDialog(
                orgCount = organizations.size,
                projectCount = projects.size,
                indicatorCount = indicators.size,
                recordCount = fieldRecords.size,
                grantCount = grants.size,
                onOpenBundledWorkbook = openBundledWorkbook,
                onDownloadBundledXlsx = {
                    downloadBundledXlsxLauncher.launch("plataforma-seguimiento-evaluacion-completo.xlsx")
                },
                onOpenXlsxPicker = openXlsxLoader,
                onDismiss = { showLibrarySheet = false },
            )
        }

        if (showXlsxLoader) {
            XlsxLoaderDialog(
                hasActiveOrg = activeOrgId != null,
                onQuickCreateOrg = viewModel::createOrganization,
                onOpenBundledWorkbook = openBundledWorkbook,
                onPickFileFromDevice = {
                    xlsxPickerLauncher.launch(arrayOf("*/*"))
                },
                onPastedWorkbookReady = { workbook ->
                    showXlsxLoader = false
                    viewingWorkbook = workbook
                },
                onDismiss = { showXlsxLoader = false },
            )
        }

        viewingWorkbook?.let { workbook ->
            WorkbookMobileViewerDialog(
                workbook = workbook,
                hasActiveOrg = activeOrgId != null,
                onQuickCreateOrg = viewModel::createOrganization,
                onImportSheet = { sheetIdx ->
                    importTarget = workbook to sheetIdx
                },
                onNotify = viewModel::notifyBanner,
                onDismiss = { viewingWorkbook = null },
            )
        }

        importTarget?.let { (workbook, initialSheetIdx) ->
            XlsxImportDialog(
                workbook = workbook,
                initialSheetIdx = initialSheetIdx,
                indicators = indicators,
                grants = grants,
                onDismiss = { importTarget = null },
                onImportFieldRecords = viewModel::importXlsxFieldRecords,
                onImportIndicators = viewModel::importXlsxIndicators,
                onImportBudgetAllocations = viewModel::importXlsxBudgetAllocations,
                onImportExpenses = viewModel::importXlsxExpenses,
                onArchiveWorkbook = viewModel::registerImportedWorkbookDocument,
            )
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0) return cursor.getString(idx) ?: "libro.xlsx"
        }
    }
    return uri.lastPathSegment ?: "libro.xlsx"
}

@Composable
private fun TabIcon(
    tab: MainTab,
    selected: Boolean,
    pendingCount: Int,
) {
    val icon = when (tab) {
        MainTab.IMPACTO -> if (selected) Icons.Filled.Public else Icons.Outlined.Public
        MainTab.MARKETING -> if (selected) Icons.Filled.Campaign else Icons.Outlined.Campaign
        MainTab.FINANZAS -> if (selected) Icons.Filled.AccountBalance else Icons.Outlined.AccountBalance
        MainTab.IDI -> if (selected) Icons.Filled.Science else Icons.Outlined.Science
    }
    Icon(imageVector = icon, contentDescription = tab.title)
}
