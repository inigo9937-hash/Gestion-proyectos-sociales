package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlertEntity
import com.example.data.AppealEntity
import com.example.data.AuditLogEntity
import com.example.data.AtlasWorkspaceEntity
import com.example.data.AtlasWorkspaceState
import com.example.data.BudgetAllocationEntity
import com.example.data.ConflictPolicy
import com.example.data.ConsentEntity
import com.example.data.DocumentEvidenceEntity
import com.example.data.DynamicFormFieldEntity
import com.example.data.EthicsFramework
import com.example.data.ExpenseEntity
import com.example.data.FieldRecordEntity
import com.example.data.FinancialState
import com.example.data.GrantEntity
import com.example.data.IndicatorEntity
import com.example.data.IndicatorType
import com.example.data.LogicalNodeEntity
import com.example.data.MeasurementEntity
import com.example.data.OrganizationEntity
import com.example.data.PolicyVersionEntity
import com.example.data.ProjectEntity
import com.example.data.SecurityControlEntity
import com.example.data.SendaDatabase
import com.example.data.SendaRepository
import com.example.data.SyncMode
import com.example.data.SyncOutboxEntity
import com.example.data.SyncStatus
import com.example.data.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class MainTab(val title: String) {
    IMPACTO("Proyectos"),
    MARKETING("Marketing"),
    FINANZAS("Finanzas"),
    IDI("I+D+i"),
}

enum class ImpactSubSection(val label: String) {
    ATLAS("Guía Atlas"),
    MARCO_CAUSALIDAD("Marco y Causalidad"),
    ETICA("Ética"),
}

enum class FieldSubSection(val label: String) {
    CAPTURA("Formulario"),
    OUTBOX("Sincronización"),
    PORTAL("Portal y Derechos"),
    DOCUMENTOS("Documentos"),
}

@OptIn(ExperimentalCoroutinesApi::class)
class SendaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SendaRepository(
        SendaDatabase.getInstance(application).sendaDao()
    )

    private val _selectedOrgId = MutableStateFlow<String?>(null)
    val organizations: StateFlow<List<OrganizationEntity>> = repository.organizations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeOrgId: StateFlow<String?> = combine(_selectedOrgId, organizations) { chosen, list ->
        when {
            chosen != null && list.any { it.id == chosen } -> chosen
            else -> list.firstOrNull()?.id
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _selectedProjectId = MutableStateFlow<String?>(null)

    val projects: StateFlow<List<ProjectEntity>> = activeOrgId
        .flatMapLatest { orgId ->
            if (orgId == null) flowOf(emptyList()) else repository.projects(orgId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProjectId: StateFlow<String?> = combine(_selectedProjectId, projects) { chosen, list ->
        when {
            chosen != null && list.any { it.id == chosen } -> chosen
            else -> list.firstOrNull()?.id
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val policyVersions: StateFlow<List<PolicyVersionEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.policyVersions(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logicalNodes: StateFlow<List<LogicalNodeEntity>> = combine(activeOrgId, activeProjectId) { o, p -> o to p }
        .flatMapLatest { (orgId, projectId) ->
            if (orgId == null || projectId == null) flowOf(emptyList())
            else repository.logicalNodes(orgId, projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val indicators: StateFlow<List<IndicatorEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.indicators(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val measurements: StateFlow<List<MeasurementEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.measurements(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<AlertEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.alerts(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val formFields: StateFlow<List<DynamicFormFieldEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.formFields(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fieldRecords: StateFlow<List<FieldRecordEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.fieldRecords(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consents: StateFlow<List<ConsentEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.consents(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appeals: StateFlow<List<AppealEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.appeals(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documents: StateFlow<List<DocumentEvidenceEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.documents(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val grants: StateFlow<List<GrantEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.grants(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgetAllocations: StateFlow<List<BudgetAllocationEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.budgetAllocations(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.expenses(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncOutbox: StateFlow<List<SyncOutboxEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.syncOutbox(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val securityControls: StateFlow<List<SecurityControlEntity>> = repository.securityControls
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = activeOrgId
        .flatMapLatest { orgId -> if (orgId == null) flowOf(emptyList()) else repository.auditLogs(orgId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingOutboxCount: StateFlow<Int> = syncOutbox
        .map { list -> list.count { it.status != SyncStatus.SYNCED } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val activeAtlasState: StateFlow<AtlasWorkspaceState?> = combine(activeProjectId, projects) { pid, list ->
        if (pid == null) null else list.firstOrNull { it.id == pid }
    }.flatMapLatest { project ->
        if (project == null) {
            flowOf(null)
        } else {
            repository.observeAtlasWorkspace(project.id).map { entity ->
                if (entity == null) {
                    AtlasWorkspaceState.emptyForProject(project)
                } else {
                    AtlasWorkspaceState.fromJsonString(entity.payloadJson, project)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isOfflineMode = MutableStateFlow(true)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    private val _activeRole = MutableStateFlow(UserRole.COORDINATOR)
    val activeRole: StateFlow<UserRole> = _activeRole.asStateFlow()

    private val _mfaVerified = MutableStateFlow(false)
    val mfaVerified: StateFlow<Boolean> = _mfaVerified.asStateFlow()

    private val _ethicsFramework = MutableStateFlow(EthicsFramework.RECOMMENDED)
    val ethicsFramework: StateFlow<EthicsFramework> = _ethicsFramework.asStateFlow()

    private val _needWeight = MutableStateFlow(0.45f)
    val needWeight: StateFlow<Float> = _needWeight.asStateFlow()

    private val _barrierWeight = MutableStateFlow(0.55f)
    val barrierWeight: StateFlow<Float> = _barrierWeight.asStateFlow()

    private val _syncMode = MutableStateFlow(SyncMode.HYBRID)
    val syncMode: StateFlow<SyncMode> = _syncMode.asStateFlow()

    private val _conflictPolicy = MutableStateFlow(ConflictPolicy.BY_DATA_TYPE)
    val conflictPolicy: StateFlow<ConflictPolicy> = _conflictPolicy.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _selectedIndicatorFilter = MutableStateFlow<IndicatorType?>(null)
    val selectedIndicatorFilter: StateFlow<IndicatorType?> = _selectedIndicatorFilter.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureChecklistInitialized()
        }
    }

    fun selectOrganization(orgId: String) {
        _selectedOrgId.value = orgId
        _selectedProjectId.value = null
    }

    fun createOrganization(name: String, taxId: String, sector: String) {
        viewModelScope.launch {
            val role = _activeRole.value
            val id = repository.createOrganization(
                name = name,
                taxId = taxId,
                sector = sector,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _selectedOrgId.value = id
            _statusBannerMessage.value = "Organización '$name' creada con aislamiento de datos."
        }
    }

    fun selectProject(projectId: String) {
        _selectedProjectId.value = projectId
    }

    fun createProject(
        code: String,
        name: String,
        region: String,
        sector: String,
        currentPhase: String,
        reachDifficulty: String,
        beneficiaryCount: Int,
        needScore: Int,
        barrierScore: Int,
        costPerBeneficiary: Double,
        coverageFloorPct: Int,
        currentCoveragePct: Int,
        marginalCostCap: Double,
    ) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            val id = repository.createProject(
                orgId = orgId,
                code = code,
                name = name,
                region = region,
                sector = sector,
                currentPhase = currentPhase,
                reachDifficulty = reachDifficulty,
                beneficiaryCount = beneficiaryCount,
                needScore = needScore,
                barrierScore = barrierScore,
                costPerBeneficiary = costPerBeneficiary,
                coverageFloorPct = coverageFloorPct,
                currentCoveragePct = currentCoveragePct,
                marginalCostCap = marginalCostCap,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _selectedProjectId.value = id
            _statusBannerMessage.value = "Proyecto '$name' creado en la organización activa."
        }
    }

    fun savePolicyVersion(
        coverageFloorPct: Int,
        marginalCostCap: Double,
        reason: String,
    ) {
        val orgId = activeOrgId.value ?: return
        val nextVersion = (policyVersions.value.maxOfOrNull { it.versionNumber } ?: 0) + 1
        viewModelScope.launch {
            val role = _activeRole.value
            repository.savePolicyVersion(
                orgId = orgId,
                nextVersionNumber = nextVersion,
                framework = _ethicsFramework.value,
                needWeight = _needWeight.value,
                barrierWeight = _barrierWeight.value,
                coverageFloorPct = coverageFloorPct,
                marginalCostCap = marginalCostCap,
                reason = reason,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Política de priorización v$nextVersion guardada en bitácora ética."
        }
    }

    fun createLogicalNode(
        level: String,
        code: String,
        parentCode: String?,
        description: String,
        verificationMeans: String,
        assumptions: String,
        assumptionStatus: String,
    ) {
        val orgId = activeOrgId.value ?: return
        val projectId = activeProjectId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            repository.createLogicalNode(
                orgId = orgId,
                projectId = projectId,
                level = level,
                code = code,
                parentCode = parentCode,
                description = description,
                verificationMeans = verificationMeans,
                assumptions = assumptions,
                assumptionStatus = assumptionStatus,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Nodo $level ($code) añadido al Marco Lógico."
        }
    }

    fun createIndicator(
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
    ) {
        val orgId = activeOrgId.value ?: return
        val projectId = activeProjectId.value ?: "sin_proyecto"
        viewModelScope.launch {
            val role = _activeRole.value
            val isActive = repository.createIndicator(
                orgId = orgId,
                projectId = projectId,
                logicalNodeCode = logicalNodeCode,
                name = name,
                type = type,
                isOutcomeNotOutput = isOutcomeNotOutput,
                formula = formula,
                smartSummary = smartSummary,
                proxyNote = proxyNote,
                verificationSource = verificationSource,
                dataOwner = dataOwner,
                backupOwner = backupOwner,
                frequency = frequency,
                validationRule = validationRule,
                teamDecisionAction = teamDecisionAction,
                baselineValue = baselineValue,
                baselineDate = baselineDate,
                targetValue = targetValue,
                targetDate = targetDate,
                alertThreshold = alertThreshold,
                criticalThreshold = criticalThreshold,
                unit = unit,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = if (isActive) {
                "Indicador '$name' ACTIVO (cumple regla SMART + decisión)."
            } else {
                "Indicador '$name' guardado en BORRADOR (faltan campos SMART/decisión)."
            }
        }
    }

    fun recordMeasurement(
        indicator: IndicatorEntity,
        value: Double,
        verificationSource: String,
        voidsMeasurementId: String? = null,
    ) {
        val orgId = activeOrgId.value ?: return
        if (verificationSource.isBlank()) {
            _statusBannerMessage.value = "Integridad 3.4: toda medición exige medio de verificación."
            return
        }
        viewModelScope.launch {
            val role = _activeRole.value
            val alertMsg = repository.recordMeasurement(
                orgId = orgId,
                indicator = indicator,
                value = value,
                verificationSource = verificationSource,
                voidsMeasurementId = voidsMeasurementId,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = alertMsg ?: "Medición registrada (solo agregado) en ${indicator.name}."
        }
    }

    fun resolveAlert(alertId: String, decisionNote: String) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            repository.resolveAlert(orgId, alertId, decisionNote, actorNameForRole(role), role.label)
            _statusBannerMessage.value = "Alerta atendida con decisión registrada."
        }
    }

    fun toggleOfflineMode() {
        val next = !_isOfflineMode.value
        _isOfflineMode.value = next
        _statusBannerMessage.value = if (next) {
            "Modo Campo Sin Conexión activo: SSOT local + Cola Outbox."
        } else {
            "Conectividad disponible: listo para sincronización híbrida."
        }
    }

    fun selectRole(role: UserRole) {
        _activeRole.value = role
        if (!role.canViewPiiWithMfa) {
            _mfaVerified.value = false
        }
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            repository.logAuditEvent(
                orgId = orgId,
                actor = actorNameForRole(role),
                roleLabel = role.label,
                action = "CAMBIO_ROL_RBAC",
                target = "Rol activo → ${role.label}",
            )
        }
    }

    fun verifyMfa(code: String): Boolean {
        return if (code.length == 6 && code.all { it.isDigit() }) {
            _mfaVerified.value = true
            _statusBannerMessage.value = "MFA verificado: PII desbloqueada temporalmente."
            activeOrgId.value?.let { orgId ->
                viewModelScope.launch {
                    repository.logAuditEvent(
                        orgId = orgId,
                        actor = actorNameForRole(_activeRole.value),
                        roleLabel = _activeRole.value.label,
                        action = "MFA_VERIFICADO",
                        target = "Acceso a PII sensible habilitado",
                    )
                }
            }
            true
        } else {
            false
        }
    }

    fun lockMfa() {
        _mfaVerified.value = false
        _statusBannerMessage.value = "Sesión PII bloqueada."
    }

    fun setEthicsFramework(framework: EthicsFramework) {
        _ethicsFramework.value = framework
    }

    fun setWeights(need: Float, barrier: Float) {
        _needWeight.value = need
        _barrierWeight.value = barrier
    }

    fun setIndicatorFilter(type: IndicatorType?) {
        _selectedIndicatorFilter.value = type
    }

    fun setSyncMode(mode: SyncMode) {
        _syncMode.value = mode
    }

    fun setConflictPolicy(policy: ConflictPolicy) {
        _conflictPolicy.value = policy
    }

    fun clearBanner() {
        _statusBannerMessage.value = null
    }

    fun submitFieldRecord(
        formName: String,
        beneficiaryName: String,
        community: String,
        needScore: Int,
        barrierScore: Int,
        recordedValue: Double,
        indicatorId: String?,
        notes: String,
        consentVerified: Boolean,
        fromBeneficiaryPortal: Boolean,
    ) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            val key = repository.submitFieldRecordOfflineFirst(
                orgId = orgId,
                projectId = activeProjectId.value ?: "sin_proyecto",
                formName = formName,
                formVersion = 1,
                beneficiaryName = beneficiaryName,
                community = community,
                needScore = needScore,
                barrierScore = barrierScore,
                recordedValue = recordedValue,
                indicatorId = indicatorId,
                notes = notes,
                consentVerified = consentVerified,
                fromBeneficiaryPortal = fromBeneficiaryPortal,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Guardado en SSOT local (UUID ${key.take(8)}...) y encolado en Outbox."
        }
    }

    fun recordConsent(participantAlias: String, purpose: String, isGranted: Boolean) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            repository.recordConsent(orgId, participantAlias, purpose, isGranted, actorNameForRole(role), role.label)
            _statusBannerMessage.value = if (isGranted) "Consentimiento registrado." else "Consentimiento revocado (prevalece opción restrictiva)."
        }
    }

    fun submitAppeal(participantAlias: String, category: String, description: String) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            repository.submitAppeal(orgId, participantAlias, category, description, actorNameForRole(role), role.label)
            _statusBannerMessage.value = "Solicitud $category registrada (SLA 15 días)."
        }
    }

    fun advanceAppealStatus(appealId: String, nextStatus: String) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            repository.advanceAppealStatus(orgId, appealId, nextStatus, actorNameForRole(role), role.label)
            _statusBannerMessage.value = "Estado de apelación → $nextStatus"
        }
    }

    fun addCustomFormField(
        formName: String,
        label: String,
        fieldType: String,
        required: Boolean,
        minVal: Double?,
        maxVal: Double?,
        optionsCsv: String,
    ) {
        val orgId = activeOrgId.value ?: return
        val role = _activeRole.value
        if (!role.canManageForms) {
            _statusBannerMessage.value = "RBAC: ${role.label} no puede editar formularios."
            return
        }
        viewModelScope.launch {
            repository.addCustomFormField(
                orgId = orgId,
                formName = formName,
                label = label,
                fieldType = fieldType,
                required = required,
                minVal = minVal,
                maxVal = maxVal,
                optionsCsv = optionsCsv,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Campo '$label' añadido a '$formName'."
        }
    }

    fun deleteFormField(fieldId: String) {
        if (!_activeRole.value.canManageForms) {
            _statusBannerMessage.value = "RBAC: sin permisos."
            return
        }
        viewModelScope.launch { repository.deleteFormField(fieldId) }
    }

    fun registerDocument(title: String, docType: String, phase: String, sizeKb: Int, cachedOffline: Boolean) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            repository.registerDocument(
                orgId = orgId,
                projectId = activeProjectId.value ?: "general",
                title = title,
                docType = docType,
                phase = phase,
                sizeKb = sizeKb,
                cachedOffline = cachedOffline,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Documento '$title' registrado con SHA-256."
        }
    }

    fun createGrant(
        name: String,
        donor: String,
        eligibleCategoriesCsv: String,
        maxIndirectPct: Int,
        restrictionRule: String,
        totalAmount: Double,
        periodLabel: String,
    ) {
        val orgId = activeOrgId.value ?: return
        val role = _activeRole.value
        if (!role.canRegisterExpense && !role.canApproveFinance) {
            _statusBannerMessage.value = "RBAC: ${role.label} no puede crear subvenciones."
            return
        }
        viewModelScope.launch {
            repository.createGrant(
                orgId = orgId,
                projectId = activeProjectId.value ?: "general",
                name = name,
                donor = donor,
                eligibleCategoriesCsv = eligibleCategoriesCsv,
                maxIndirectPct = maxIndirectPct,
                restrictionRule = restrictionRule,
                totalAmount = totalAmount,
                periodLabel = periodLabel,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Subvención '$name' registrada."
        }
    }

    fun createBudgetAllocation(
        grantId: String,
        phase: String,
        costCategory: String,
        description: String,
        plannedAmount: Double,
    ) {
        val orgId = activeOrgId.value ?: return
        val role = _activeRole.value
        if (!role.canRegisterExpense && !role.canApproveFinance) {
            _statusBannerMessage.value = "RBAC: sin permisos para planificar presupuesto."
            return
        }
        viewModelScope.launch {
            repository.createBudgetAllocation(
                orgId = orgId,
                grantId = grantId,
                phase = phase,
                costCategory = costCategory,
                description = description,
                plannedAmount = plannedAmount,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Partida presupuestaria añadida ($phase · $costCategory)."
        }
    }

    fun recordExpense(
        grant: GrantEntity,
        phase: String,
        costCategory: String,
        financialState: FinancialState,
        description: String,
        amount: Double,
        receiptCode: String,
    ) {
        val orgId = activeOrgId.value ?: return
        val role = _activeRole.value
        if (!role.canRegisterExpense) {
            _statusBannerMessage.value = "RBAC (Separación de funciones): ${role.label} no registra gastos."
            return
        }
        val eligible = grant.eligibleCategoriesCsv.split(",").map { it.trim().uppercase() }
        if (costCategory.uppercase() !in eligible) {
            _statusBannerMessage.value = "Bloqueo subvención 6.4: '$costCategory' no es categoría elegible."
            return
        }
        viewModelScope.launch {
            repository.recordExpenseOfflineFirst(
                orgId = orgId,
                grantId = grant.id,
                phase = phase,
                costCategory = costCategory,
                financialState = financialState,
                description = description,
                amount = amount,
                receiptCode = receiptCode,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "${financialState.label} €${amount.toInt()} encolado en Outbox."
        }
    }

    fun advanceExpenseState(expense: ExpenseEntity, nextState: FinancialState) {
        val orgId = activeOrgId.value ?: return
        val role = _activeRole.value
        if (!role.canApproveFinance) {
            _statusBannerMessage.value = "RBAC: ${role.label} no tiene rol de aprobación financiera."
            return
        }
        if (expense.registeredByRole == role.label) {
            _statusBannerMessage.value = "Control 6.5 (Separación de funciones): quien registra (${expense.registeredByRole}) no puede aprobar."
            return
        }
        viewModelScope.launch {
            repository.transitionExpenseState(orgId, expense.id, nextState, actorNameForRole(role), role.label)
            _statusBannerMessage.value = "Movimiento pasado a ${nextState.label} por ${role.label}."
        }
    }

    fun simulateConflict() {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            val created = repository.markFirstPendingAsConflict(orgId, actorNameForRole(role), role.label)
            _statusBannerMessage.value = if (created) {
                "Conflicto optimista simulado en Outbox."
            } else {
                "Guarda primero un registro o gasto para generar un pendiente."
            }
        }
    }

    fun triggerSync(simulateFailure: Boolean = false, simulate4xx: Boolean = false) {
        val orgId = activeOrgId.value ?: return
        if (_isOfflineMode.value) {
            _statusBannerMessage.value = "Sin conectividad: desactiva 'Offline' arriba para sincronizar."
            return
        }
        if (_isSyncing.value) return

        viewModelScope.launch {
            _isSyncing.value = true
            val role = _activeRole.value
            val result = repository.runSyncCycle(
                orgId = orgId,
                syncMode = _syncMode.value,
                conflictPolicy = _conflictPolicy.value,
                simulateTransientFailure = simulateFailure,
                simulateValidation4xx = simulate4xx,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _isSyncing.value = false
            _statusBannerMessage.value = result
        }
    }

    fun clearSyncedOutbox() {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            repository.clearSyncedOutbox(orgId)
            _statusBannerMessage.value = "Registros sincronizados purgados."
        }
    }

    fun toggleDocumentCache(docId: String, currentCached: Boolean) {
        viewModelScope.launch {
            repository.toggleDocumentOfflineCache(docId, !currentCached)
        }
    }

    fun toggleSecurityControl(controlId: String, currentEnabled: Boolean) {
        val orgId = activeOrgId.value ?: "global"
        val role = _activeRole.value
        if (role != UserRole.COORDINATOR && role != UserRole.DIRECTOR) {
            _statusBannerMessage.value = "RBAC: solo Coordinación o Dirección modifican controles."
            return
        }
        viewModelScope.launch {
            repository.toggleSecurityControl(orgId, controlId, !currentEnabled, actorNameForRole(role), role.label)
        }
    }

    fun addCustomSecurityControl(
        standard: String,
        controlCode: String,
        title: String,
        detail: String,
        ownerRole: String,
        evidenceRef: String,
    ) {
        val orgId = activeOrgId.value ?: "global"
        val role = _activeRole.value
        viewModelScope.launch {
            repository.addCustomSecurityControl(
                orgId = orgId,
                standard = standard,
                controlCode = controlCode,
                title = title,
                detail = detail,
                ownerRole = ownerRole,
                evidenceRef = evidenceRef,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Control '$controlCode' añadido."
        }
    }

    fun maskBeneficiaryName(rawName: String): String {
        if (_mfaVerified.value && _activeRole.value.canViewPiiWithMfa) {
            return rawName
        }
        val parts = rawName.split(" ").filter { it.isNotBlank() }
        return parts.joinToString(" ") { part ->
            if (part.length <= 2) "${part.first()}*" else "${part.take(2)}***"
        }
    }

    fun importXlsxFieldRecords(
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
    ) {
        val orgId = activeOrgId.value ?: return
        val projectId = activeProjectId.value ?: "sin_proyecto"
        if (!consentVerified) {
            _statusBannerMessage.value = "Bloqueo GDPR: confirma el consentimiento para importar titulares."
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val role = _activeRole.value
            val formName = "Excel: $sheetName"
            val mappedCols = setOfNotNull(nameCol, communityCol, needCol, barrierCol, valueCol)
            val extraFields = if (createDynamicFields) {
                headers.mapIndexedNotNull { idx, h ->
                    if (idx in mappedCols) null
                    else DynamicFormFieldEntity(
                        id = "dff_${UUID.randomUUID().toString().take(8)}",
                        organizationId = orgId,
                        formName = formName,
                        formVersion = 1,
                        label = h,
                        fieldType = "TEXT",
                        required = false,
                        validationHint = "Columna importada desde Excel",
                        minVal = null,
                        maxVal = null,
                        optionsCsv = "",
                        sortOrder = idx,
                    )
                }
            } else {
                emptyList()
            }

            val records = rows.mapNotNull { r ->
                val rawName = r.getOrElse(nameCol) { "" }.trim()
                val rawCommunity = r.getOrElse(communityCol) { "" }.trim()
                if (rawName.isBlank()) return@mapNotNull null
                val need = needCol?.let { r.getOrElse(it) { "" }.toDoubleOrNull()?.toInt()?.coerceIn(0, 100) } ?: 0
                val barrier = barrierCol?.let { r.getOrElse(it) { "" }.toDoubleOrNull()?.toInt()?.coerceIn(0, 100) } ?: 0
                val metric = valueCol?.let {
                    r.getOrElse(it) { "" }.replace(",", ".").toDoubleOrNull()
                } ?: 1.0
                val extraNotes = headers.mapIndexedNotNull { idx, h ->
                    if (idx in mappedCols) null
                    else r.getOrElse(idx) { "" }.takeIf { it.isNotBlank() }?.let { "$h: $it" }
                }.joinToString(" | ")

                FieldRecordEntity(
                    id = UUID.randomUUID().toString(),
                    organizationId = orgId,
                    projectId = projectId,
                    formName = formName,
                    formVersion = 1,
                    beneficiaryName = rawName,
                    community = rawCommunity.ifBlank { "Sin zona" },
                    needScore = need,
                    barrierScore = barrier,
                    recordedValue = metric,
                    indicatorId = indicatorId,
                    notes = extraNotes,
                    gpsTag = "Excel (.xlsx)",
                    consentVerified = true,
                    isFromBeneficiaryPortal = false,
                    syncStatus = SyncStatus.PENDING,
                    eventTimestamp = now,
                    ingestedAt = now,
                )
            }

            val count = repository.importFieldRecordsBatch(
                orgId = orgId,
                projectId = projectId,
                sheetName = sheetName,
                rows = records,
                extraFormFields = extraFields,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = if (count > 0) {
                "Pestaña '$sheetName': $count registros guardados en Room SSOT + Outbox."
            } else {
                "No se encontraron filas con nombre válido en '$sheetName'."
            }
        }
    }

    fun importXlsxIndicators(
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
    ) {
        val orgId = activeOrgId.value ?: return
        val projectId = activeProjectId.value ?: "sin_proyecto"
        viewModelScope.launch {
            val role = _activeRole.value
            val entities = rows.mapIndexedNotNull { idx, r ->
                val name = r.getOrElse(nameCol) { "" }.trim()
                if (name.isBlank()) return@mapIndexedNotNull null
                val node = nodeCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty().ifBlank { "R-${idx + 1}" }
                val formula = formulaCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty()
                val target = targetCol?.let { r.getOrElse(it) { "" }.replace(",", ".").toDoubleOrNull() } ?: 100.0
                val baseline = baselineCol?.let { r.getOrElse(it) { "" }.replace(",", ".").toDoubleOrNull() } ?: 0.0
                val unit = unitCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty().ifBlank { "ud." }
                val owner = ownerCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty()
                val source = sourceCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty()
                val passesSmartGate = formula.isNotBlank() && source.isNotBlank() && owner.isNotBlank()

                IndicatorEntity(
                    id = "ind_${UUID.randomUUID().toString().take(8)}",
                    organizationId = orgId,
                    projectId = projectId,
                    logicalNodeCode = node.uppercase(),
                    name = name,
                    type = defaultType,
                    isOutcomeNotOutput = isOutcomeNotOutput,
                    formula = formula,
                    smartSummary = "Importado desde Excel ($sheetName)",
                    proxyNote = "",
                    verificationSource = source,
                    dataOwner = owner,
                    backupOwner = "",
                    frequency = "Mensual",
                    validationRule = "Importado desde .xlsx",
                    teamDecisionAction = if (passesSmartGate) "Revisión en tablero mensual" else "",
                    baselineValue = baseline,
                    baselineDate = "2026-01",
                    currentValue = baseline,
                    targetValue = target,
                    targetDate = "2026-12",
                    alertThreshold = target * 0.7,
                    criticalThreshold = target * 0.4,
                    unit = unit,
                    isActive = passesSmartGate,
                    lastMeasurementAt = null,
                )
            }

            val count = repository.importIndicatorsBatch(
                orgId = orgId,
                sheetName = sheetName,
                indicators = entities,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Pestaña '$sheetName': $count indicadores importados."
        }
    }

    fun importXlsxBudgetAllocations(
        sheetName: String,
        grantId: String,
        rows: List<List<String>>,
        descCol: Int,
        amountCol: Int,
        phaseCol: Int?,
        categoryCol: Int?,
        defaultPhase: String,
        defaultCategory: String,
    ) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            val items = rows.mapNotNull { r ->
                val desc = r.getOrElse(descCol) { "" }.trim()
                val amt = r.getOrElse(amountCol) { "" }.replace(",", ".").replace("€", "").replace("$", "").trim().toDoubleOrNull()
                if (desc.isBlank() || amt == null || amt <= 0.0) return@mapNotNull null
                val phase = phaseCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty().ifBlank { defaultPhase }
                val rawCat = categoryCol?.let { r.getOrElse(it) { "" }.trim().uppercase() }.orEmpty()
                val cat = when {
                    rawCat.contains("PERS") -> "PERSONAL"
                    rawCat.contains("IND") -> "INDIRECTOS"
                    rawCat.contains("MAT") -> "MATERIAL"
                    else -> defaultCategory
                }
                BudgetAllocationEntity(
                    id = "ba_${UUID.randomUUID().toString().take(8)}",
                    organizationId = orgId,
                    grantId = grantId,
                    phase = phase,
                    costCategory = cat,
                    description = desc,
                    plannedAmount = amt,
                )
            }
            val count = repository.importAllocationsBatch(
                orgId = orgId,
                sheetName = sheetName,
                allocations = items,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Pestaña '$sheetName': $count partidas presupuestarias importadas."
        }
    }

    fun importXlsxExpenses(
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
    ) {
        val orgId = activeOrgId.value ?: return
        val role = _activeRole.value
        if (!role.canRegisterExpense) {
            _statusBannerMessage.value = "RBAC (Separación de funciones): ${role.label} no registra gastos."
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val eligible = grant.eligibleCategoriesCsv.split(",").map { it.trim().uppercase() }
            val items = rows.mapIndexedNotNull { idx, r ->
                val desc = r.getOrElse(descCol) { "" }.trim()
                val amt = r.getOrElse(amountCol) { "" }.replace(",", ".").replace("€", "").replace("$", "").trim().toDoubleOrNull()
                if (desc.isBlank() || amt == null || amt <= 0.0) return@mapIndexedNotNull null
                val phase = phaseCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty().ifBlank { defaultPhase }
                val rawCat = categoryCol?.let { r.getOrElse(it) { "" }.trim().uppercase() }.orEmpty()
                val cat = when {
                    rawCat.contains("PERS") -> "PERSONAL"
                    rawCat.contains("IND") -> "INDIRECTOS"
                    rawCat.contains("MAT") -> "MATERIAL"
                    else -> defaultCategory
                }
                if (cat !in eligible) return@mapIndexedNotNull null
                val receipt = receiptCol?.let { r.getOrElse(it) { "" }.trim() }.orEmpty().ifBlank { "XLSX-${idx + 1}" }
                ExpenseEntity(
                    id = "exp_${UUID.randomUUID().toString().take(8)}",
                    organizationId = orgId,
                    grantId = grant.id,
                    phase = phase,
                    costCategory = cat,
                    financialState = initialState,
                    description = desc,
                    amount = amt,
                    receiptCode = receipt.uppercase(),
                    registeredByRole = role.label,
                    approvedByRole = null,
                    syncStatus = SyncStatus.PENDING,
                    createdAt = now + idx,
                )
            }
            val count = repository.importExpensesBatch(
                orgId = orgId,
                sheetName = sheetName,
                expenses = items,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = if (count > 0) {
                "Pestaña '$sheetName': $count movimientos (${initialState.label}) importados."
            } else {
                "Sin filas válidas o categorías no elegibles para '${grant.name}'."
            }
        }
    }

    fun registerImportedWorkbookDocument(
        fileName: String,
        phase: String,
        sizeKb: Int,
        sha256Short: String,
        sheetCount: Int,
    ) {
        val orgId = activeOrgId.value ?: return
        viewModelScope.launch {
            val role = _activeRole.value
            repository.registerWorkbookDocument(
                orgId = orgId,
                projectId = activeProjectId.value ?: "general",
                fileName = fileName,
                phase = phase,
                sizeKb = sizeKb,
                sha256Short = sha256Short,
                sheetCount = sheetCount,
                actor = actorNameForRole(role),
                roleLabel = role.label,
            )
            _statusBannerMessage.value = "Libro '$fileName' ($sheetCount pestañas) archivado en Documentos."
        }
    }

    fun updateAtlasWorkspace(transform: (AtlasWorkspaceState) -> AtlasWorkspaceState) {
        val orgId = activeOrgId.value ?: return
        val projectId = activeProjectId.value ?: return
        val current = activeAtlasState.value ?: return
        val updated = transform(current)
        viewModelScope.launch {
            repository.saveAtlasWorkspace(orgId, projectId, updated.toJsonString())
        }
    }

    fun resetAtlasWorkspace() {
        val orgId = activeOrgId.value ?: return
        val projectId = activeProjectId.value ?: return
        val role = _activeRole.value
        viewModelScope.launch {
            repository.resetAtlasWorkspace(orgId, projectId, actorNameForRole(role), role.label)
            _statusBannerMessage.value = "Guía Atlas del proyecto restablecida."
        }
    }

    fun syncAtlasToLogicalFramework() {
        val orgId = activeOrgId.value ?: return
        val projectId = activeProjectId.value ?: return
        val atlas = activeAtlasState.value ?: return
        val role = _activeRole.value
        val existingCodes = logicalNodes.value.map { it.code.uppercase() }.toSet()
        viewModelScope.launch {
            var created = 0
            if (atlas.finObjective.isNotBlank() && "FIN-01" !in existingCodes) {
                repository.createLogicalNode(
                    orgId = orgId,
                    projectId = projectId,
                    level = "META",
                    code = "FIN-01",
                    parentCode = null,
                    description = atlas.finObjective,
                    verificationMeans = "Estadística oficial / ex post",
                    assumptions = "Estabilidad de red territorial",
                    assumptionStatus = "VIGENTE",
                    actor = actorNameForRole(role),
                    roleLabel = role.label,
                )
                created++
            }
            if (atlas.smartObjective.isNotBlank() && "PROP-01" !in existingCodes) {
                repository.createLogicalNode(
                    orgId = orgId,
                    projectId = projectId,
                    level = "PROPOSITO",
                    code = "PROP-01",
                    parentCode = "FIN-01",
                    description = atlas.smartObjective,
                    verificationMeans = atlas.verificationMethod.ifBlank { "Censo y registros de proyecto" },
                    assumptions = atlas.baselineNote.ifBlank { "Adherencia de participantes" },
                    assumptionStatus = "VIGENTE",
                    actor = actorNameForRole(role),
                    roleLabel = role.label,
                )
                created++
            }
            atlas.components.forEachIndexed { idx, comp ->
                val code = "R-${idx + 1}"
                if (comp.isNotBlank() && code !in existingCodes) {
                    repository.createLogicalNode(
                        orgId = orgId,
                        projectId = projectId,
                        level = "RESULTADO",
                        code = code,
                        parentCode = "PROP-01",
                        description = comp,
                        verificationMeans = "Actas, listados y evaluación CCT",
                        assumptions = "Disponibilidad de espacios y equipo",
                        assumptionStatus = "VIGENTE",
                        actor = actorNameForRole(role),
                        roleLabel = role.label,
                    )
                    created++
                }
            }
            _statusBannerMessage.value = if (created > 0) {
                "$created nodo(s) sincronizados desde Atlas al Marco Lógico."
            } else {
                "Completa Fin, Propósito SMART o Componentes en Atlas (o ya existen en Marco Lógico)."
            }
        }
    }

    fun pullLogicalFrameworkIntoAtlas() {
        val nodes = logicalNodes.value
        val atlas = activeAtlasState.value ?: return
        if (nodes.isEmpty()) {
            _statusBannerMessage.value = "No hay nodos en el Marco Lógico del proyecto aún."
            return
        }
        val meta = nodes.firstOrNull { it.level == "META" }?.description
        val prop = nodes.firstOrNull { it.level == "PROPOSITO" }
        val results = nodes.filter { it.level == "RESULTADO" }.map { it.description }
        val acts = nodes.filter { it.level == "ACTIVIDAD" }.map { it.description }
        updateAtlasWorkspace { curr ->
            curr.copy(
                finObjective = meta ?: curr.finObjective,
                smartObjective = prop?.description ?: curr.smartObjective,
                verificationMethod = prop?.verificationMeans ?: curr.verificationMethod,
                components = if (results.isNotEmpty()) results else curr.components,
                activitiesSummary = if (acts.isNotEmpty()) acts else curr.activitiesSummary,
            )
        }
        _statusBannerMessage.value = "Marco Lógico del proyecto importado a la Guía Atlas."
    }

    fun syncAtlasActivitiesToFinance(grantId: String) {
        val orgId = activeOrgId.value ?: return
        val atlas = activeAtlasState.value ?: return
        val role = _activeRole.value
        if (!role.canRegisterExpense && !role.canApproveFinance) {
            _statusBannerMessage.value = "RBAC: ${role.label} no puede transferir partidas a Finanzas."
            return
        }
        if (atlas.activityItems.isEmpty()) {
            _statusBannerMessage.value = "Añade primero actividades presupuestadas en el Área 02."
            return
        }
        viewModelScope.launch {
            var added = 0
            atlas.activityItems.forEach { item ->
                if (item.totalCost > 0.0) {
                    repository.createBudgetAllocation(
                        orgId = orgId,
                        grantId = grantId,
                        phase = item.resultGroup,
                        costCategory = "MATERIAL",
                        description = "${item.activity} (${item.quantity} ${item.unit})",
                        plannedAmount = item.totalCost,
                        actor = actorNameForRole(role),
                        roleLabel = role.label,
                    )
                    added++
                }
            }
            _statusBannerMessage.value = "$added partida(s) transferida(s) desde Atlas a Finanzas."
        }
    }

    fun notifyBanner(message: String) {
        _statusBannerMessage.value = message
    }

    private fun actorNameForRole(role: UserRole): String = when (role) {
        UserRole.COORDINATOR -> "Coordinación"
        UserRole.FIELD_TECH -> "Promotor Campo"
        UserRole.FINANCE_ADMIN -> "Administración"
        UserRole.DIRECTOR -> "Dirección / Auditoría"
        UserRole.BENEFICIARY -> "Participante"
    }
}
