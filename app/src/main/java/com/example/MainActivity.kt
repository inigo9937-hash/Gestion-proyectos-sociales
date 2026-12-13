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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import com.example.data.XlsxWorkbookParser
import com.example.ui.MainTab
import com.example.ui.SendaViewModel
import com.example.ui.components.SendaTopStatusBar
import com.example.ui.components.WorkbookMobileViewerDialog
import com.example.ui.components.XlsxImportDialog
import com.example.ui.components.XlsxLoaderDialog
import com.example.ui.screens.FieldScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.ImpactScreen
import com.example.ui.screens.IndicatorsScreen
import com.example.ui.screens.SecurityScreen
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

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showXlsxLoader by remember { mutableStateOf(false) }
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
                    onOpenSecurity = { activeTab = MainTab.SEGURIDAD },
                    onOpenWorkbook = openBundledWorkbook,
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
                                fieldRecordCount = fieldRecords.size,
                                outboxCount = syncOutbox.size,
                                grantCount = grants.size,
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
                                onOpenXlsxPicker = openXlsxLoader,
                                onOpenBundledWorkbook = openBundledWorkbook,
                            )

                            MainTab.INDICADORES -> IndicatorsScreen(
                                hasActiveOrg = activeOrgId != null,
                                indicators = indicators,
                                measurements = measurements,
                                alerts = alerts,
                                selectedFilter = selectedIndicatorFilter,
                                onSelectFilter = viewModel::setIndicatorFilter,
                                onCreateIndicator = viewModel::createIndicator,
                                onRecordMeasurement = viewModel::recordMeasurement,
                                onResolveAlert = viewModel::resolveAlert,
                                onOpenXlsxPicker = openXlsxLoader,
                            )

                            MainTab.CAMPO -> FieldScreen(
                                hasActiveOrg = activeOrgId != null,
                                isOfflineMode = isOfflineMode,
                                isSyncing = isSyncing,
                                syncMode = syncMode,
                                conflictPolicy = conflictPolicy,
                                indicators = indicators,
                                formFields = formFields,
                                fieldRecords = fieldRecords,
                                consents = consents,
                                appeals = appeals,
                                outboxItems = syncOutbox,
                                documents = documents,
                                maskName = viewModel::maskBeneficiaryName,
                                onSubmitRecord = viewModel::submitFieldRecord,
                                onAddFormField = viewModel::addCustomFormField,
                                onDeleteFormField = viewModel::deleteFormField,
                                onRecordConsent = viewModel::recordConsent,
                                onSubmitAppeal = viewModel::submitAppeal,
                                onAdvanceAppealStatus = viewModel::advanceAppealStatus,
                                onRegisterDocument = viewModel::registerDocument,
                                onSetSyncMode = viewModel::setSyncMode,
                                onSetConflictPolicy = viewModel::setConflictPolicy,
                                onTriggerSync = viewModel::triggerSync,
                                onSimulateConflict = viewModel::simulateConflict,
                                onClearSyncedOutbox = viewModel::clearSyncedOutbox,
                                onToggleDocCache = viewModel::toggleDocumentCache,
                                onOpenXlsxPicker = openXlsxLoader,
                            )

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

                            MainTab.SEGURIDAD -> SecurityScreen(
                                activeRole = activeRole,
                                mfaVerified = mfaVerified,
                                controls = securityControls,
                                auditLogs = auditLogs,
                                onSelectRole = viewModel::selectRole,
                                onVerifyMfa = viewModel::verifyMfa,
                                onLockMfa = viewModel::lockMfa,
                                onToggleControl = viewModel::toggleSecurityControl,
                                onAddCustomControl = viewModel::addCustomSecurityControl,
                            )
                        }
                    }
                }
            }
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
        MainTab.INDICADORES -> if (selected) Icons.Filled.Assessment else Icons.Outlined.Assessment
        MainTab.CAMPO -> if (selected) Icons.Filled.EditNote else Icons.Outlined.EditNote
        MainTab.FINANZAS -> if (selected) Icons.Filled.AccountBalance else Icons.Outlined.AccountBalance
        MainTab.SEGURIDAD -> if (selected) Icons.Filled.Security else Icons.Outlined.Security
    }

    if (tab == MainTab.CAMPO && pendingCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(pendingCount.toString())
                }
            },
        ) {
            Icon(imageVector = icon, contentDescription = tab.title)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.title)
    }
}
