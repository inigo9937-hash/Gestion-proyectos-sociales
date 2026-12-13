package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

class SendaRepository(private val dao: SendaDao) {

    val organizations: Flow<List<OrganizationEntity>> = dao.observeOrganizations()
    val securityControls: Flow<List<SecurityControlEntity>> = dao.observeSecurityControls()

    fun projects(orgId: String): Flow<List<ProjectEntity>> = dao.observeProjects(orgId)
    fun policyVersions(orgId: String): Flow<List<PolicyVersionEntity>> = dao.observePolicyVersions(orgId)
    fun logicalNodes(orgId: String, projectId: String): Flow<List<LogicalNodeEntity>> =
        dao.observeLogicalNodes(orgId, projectId)
    fun indicators(orgId: String): Flow<List<IndicatorEntity>> = dao.observeIndicators(orgId)
    fun measurements(orgId: String): Flow<List<MeasurementEntity>> = dao.observeMeasurements(orgId)
    fun alerts(orgId: String): Flow<List<AlertEntity>> = dao.observeAlerts(orgId)
    fun formFields(orgId: String): Flow<List<DynamicFormFieldEntity>> = dao.observeFormFields(orgId)
    fun fieldRecords(orgId: String): Flow<List<FieldRecordEntity>> = dao.observeFieldRecords(orgId)
    fun consents(orgId: String): Flow<List<ConsentEntity>> = dao.observeConsents(orgId)
    fun appeals(orgId: String): Flow<List<AppealEntity>> = dao.observeAppeals(orgId)
    fun documents(orgId: String): Flow<List<DocumentEvidenceEntity>> = dao.observeDocuments(orgId)
    fun grants(orgId: String): Flow<List<GrantEntity>> = dao.observeGrants(orgId)
    fun budgetAllocations(orgId: String): Flow<List<BudgetAllocationEntity>> = dao.observeBudgetAllocations(orgId)
    fun expenses(orgId: String): Flow<List<ExpenseEntity>> = dao.observeExpenses(orgId)
    fun syncOutbox(orgId: String): Flow<List<SyncOutboxEntity>> = dao.observeSyncOutbox(orgId)
    fun auditLogs(orgId: String): Flow<List<AuditLogEntity>> = dao.observeAuditLogs(orgId)
    fun observeAtlasWorkspace(projectId: String): Flow<AtlasWorkspaceEntity?> =
        dao.observeAtlasWorkspace(projectId)

    suspend fun saveAtlasWorkspace(orgId: String, projectId: String, payloadJson: String) {
        dao.upsertAtlasWorkspace(
            AtlasWorkspaceEntity(
                projectId = projectId,
                organizationId = orgId,
                payloadJson = payloadJson,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun resetAtlasWorkspace(
        orgId: String,
        projectId: String,
        actor: String,
        roleLabel: String,
    ) {
        dao.deleteAtlasWorkspace(projectId)
        logAuditEvent(orgId, actor, roleLabel, "ATLAS_REINICIADO", "Guía Atlas del proyecto $projectId")
    }

    suspend fun ensureChecklistInitialized() {
        if (dao.countSecurityControls() == 0) {
            dao.insertSecurityControls(SeedData.securityControls())
        }
    }

    suspend fun createOrganization(
        name: String,
        taxId: String,
        sector: String,
        actor: String,
        roleLabel: String,
    ): String {
        val now = System.currentTimeMillis()
        val id = "org_${UUID.randomUUID().toString().take(8)}"
        dao.insertOrganization(
            OrganizationEntity(
                id = id,
                name = name.trim(),
                taxId = taxId.trim(),
                sector = sector.trim(),
                createdAt = now,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = id,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "ORGANIZACION_CREADA",
                target = "${name.trim()} (${taxId.trim()})",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
        return id
    }

    suspend fun createProject(
        orgId: String,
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
        actor: String,
        roleLabel: String,
    ): String {
        val now = System.currentTimeMillis()
        val id = "proj_${UUID.randomUUID().toString().take(8)}"
        dao.insertProject(
            ProjectEntity(
                id = id,
                organizationId = orgId,
                code = code.trim().uppercase(),
                name = name.trim(),
                region = region.trim(),
                sector = sector.trim(),
                currentPhase = currentPhase,
                reachDifficulty = reachDifficulty,
                beneficiaryCount = beneficiaryCount,
                needScore = needScore.coerceIn(0, 100),
                barrierScore = barrierScore.coerceIn(0, 100),
                costPerBeneficiary = costPerBeneficiary.coerceAtLeast(1.0),
                coverageFloorPct = coverageFloorPct.coerceIn(0, 100),
                currentCoveragePct = currentCoveragePct.coerceIn(0, 100),
                marginalCostCap = marginalCostCap.coerceAtLeast(1.0),
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "PROYECTO_CREADO",
                target = "${code.trim().uppercase()} · ${name.trim()} (Nec:$needScore, Bar:$barrierScore)",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
        return id
    }

    suspend fun savePolicyVersion(
        orgId: String,
        nextVersionNumber: Int,
        framework: EthicsFramework,
        needWeight: Float,
        barrierWeight: Float,
        coverageFloorPct: Int,
        marginalCostCap: Double,
        reason: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "pol_${UUID.randomUUID().toString().take(8)}"
        dao.insertPolicyVersion(
            PolicyVersionEntity(
                id = id,
                organizationId = orgId,
                versionNumber = nextVersionNumber,
                framework = framework,
                needWeight = needWeight,
                barrierWeight = barrierWeight,
                coverageFloorPct = coverageFloorPct,
                marginalCostCap = marginalCostCap,
                reason = reason.trim(),
                approvedBy = "$actor ($roleLabel)",
                createdAt = now,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "POLITICA_PRIORIZACION_V$nextVersionNumber",
                target = "${framework.label} · Piso ${coverageFloorPct}% · Tope €${marginalCostCap.toInt()}",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun createLogicalNode(
        orgId: String,
        projectId: String,
        level: String,
        code: String,
        parentCode: String?,
        description: String,
        verificationMeans: String,
        assumptions: String,
        assumptionStatus: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "ln_${UUID.randomUUID().toString().take(8)}"
        dao.insertLogicalNode(
            LogicalNodeEntity(
                id = id,
                organizationId = orgId,
                projectId = projectId,
                level = level,
                code = code.trim().uppercase(),
                parentCode = parentCode?.trim()?.uppercase()?.takeIf { it.isNotBlank() },
                description = description.trim(),
                verificationMeans = verificationMeans.trim(),
                assumptions = assumptions.trim(),
                assumptionStatus = assumptionStatus,
                version = 1,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "NODO_MARCO_LOGICO",
                target = "$level ${code.trim().uppercase()}",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun createIndicator(
        orgId: String,
        projectId: String,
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
        actor: String,
        roleLabel: String,
    ): Boolean {
        val now = System.currentTimeMillis()
        val id = "ind_${UUID.randomUUID().toString().take(8)}"
        // Section 3.4 SMART active gate: only active if all required SMART & governance fields exist
        val passesSmartGate = formula.isNotBlank() &&
            verificationSource.isNotBlank() &&
            dataOwner.isNotBlank() &&
            teamDecisionAction.isNotBlank() &&
            baselineDate.isNotBlank() &&
            targetDate.isNotBlank()

        dao.insertIndicator(
            IndicatorEntity(
                id = id,
                organizationId = orgId,
                projectId = projectId,
                logicalNodeCode = logicalNodeCode.trim().uppercase(),
                name = name.trim(),
                type = type,
                isOutcomeNotOutput = isOutcomeNotOutput,
                formula = formula.trim(),
                smartSummary = smartSummary.trim(),
                proxyNote = proxyNote.trim(),
                verificationSource = verificationSource.trim(),
                dataOwner = dataOwner.trim(),
                backupOwner = backupOwner.trim(),
                frequency = frequency.trim(),
                validationRule = validationRule.trim(),
                teamDecisionAction = teamDecisionAction.trim(),
                baselineValue = baselineValue,
                baselineDate = baselineDate.trim(),
                currentValue = baselineValue,
                targetValue = targetValue.coerceAtLeast(1.0),
                targetDate = targetDate.trim(),
                alertThreshold = alertThreshold,
                criticalThreshold = criticalThreshold,
                unit = unit.trim(),
                isActive = passesSmartGate,
                lastMeasurementAt = null,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = if (passesSmartGate) "INDICADOR_ACTIVO" else "INDICADOR_BORRADOR",
                target = "${type.label} · ${name.trim()}",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
        return passesSmartGate
    }

    /**
     * Append-only measurement (Section 3.5): dual timestamps (event + ingest), source required,
     * optional voiding of a previous measurement, and automatic threshold Alert generation.
     */
    suspend fun recordMeasurement(
        orgId: String,
        indicator: IndicatorEntity,
        value: Double,
        verificationSource: String,
        voidsMeasurementId: String?,
        actor: String,
        roleLabel: String,
    ): String? {
        val now = System.currentTimeMillis()
        val id = "med_${UUID.randomUUID().toString().take(8)}"
        dao.insertMeasurement(
            MeasurementEntity(
                id = id,
                organizationId = orgId,
                indicatorId = indicator.id,
                verificationSource = verificationSource.trim(),
                value = value,
                eventTimestamp = now,
                ingestedTimestamp = now,
                voidsMeasurementId = voidsMeasurementId,
                collector = "$actor ($roleLabel)",
            )
        )
        dao.updateIndicatorMeasurement(indicator.id, value, now)

        var alertMessage: String? = null
        if (value <= indicator.criticalThreshold) {
            alertMessage = "CRÍTICA: ${indicator.name} = $value ${indicator.unit} (≤ ${indicator.criticalThreshold})"
            dao.insertAlert(
                AlertEntity(
                    id = "al_${UUID.randomUUID().toString().take(8)}",
                    organizationId = orgId,
                    indicatorId = indicator.id,
                    indicatorName = indicator.name,
                    severity = "CRITICA",
                    message = "$alertMessage → Acción: ${indicator.teamDecisionAction}",
                    isResolved = false,
                    decisionNote = "",
                    createdAt = now,
                )
            )
        } else if (value <= indicator.alertThreshold) {
            alertMessage = "ALERTA: ${indicator.name} = $value ${indicator.unit} (≤ ${indicator.alertThreshold})"
            dao.insertAlert(
                AlertEntity(
                    id = "al_${UUID.randomUUID().toString().take(8)}",
                    organizationId = orgId,
                    indicatorId = indicator.id,
                    indicatorName = indicator.name,
                    severity = "ALERTA",
                    message = "$alertMessage → Acción: ${indicator.teamDecisionAction}",
                    isResolved = false,
                    decisionNote = "",
                    createdAt = now,
                )
            )
        }

        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = if (voidsMeasurementId != null) "MEDICION_ANULACION" else "MEDICION_REGISTRADA",
                target = "${indicator.name}: $value ${indicator.unit} (${verificationSource.trim()})",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
        return alertMessage
    }

    suspend fun resolveAlert(
        orgId: String,
        alertId: String,
        decisionNote: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        dao.resolveAlert(alertId, decisionNote.trim())
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "ALERTA_ATENDIDA_DECISION",
                target = "$alertId → ${decisionNote.trim()}",
                integrityHash = generateIntegrityHash(alertId + now),
            )
        )
    }

    suspend fun submitFieldRecordOfflineFirst(
        orgId: String,
        projectId: String,
        formName: String,
        formVersion: Int,
        beneficiaryName: String,
        community: String,
        needScore: Int,
        barrierScore: Int,
        recordedValue: Double,
        indicatorId: String?,
        notes: String,
        consentVerified: Boolean,
        fromBeneficiaryPortal: Boolean,
        actor: String,
        roleLabel: String,
    ): String {
        val now = System.currentTimeMillis()
        val idempotencyKey = UUID.randomUUID().toString()
        val record = FieldRecordEntity(
            id = idempotencyKey,
            organizationId = orgId,
            projectId = projectId,
            formName = formName,
            formVersion = formVersion,
            beneficiaryName = beneficiaryName.trim(),
            community = community.trim(),
            needScore = needScore,
            barrierScore = barrierScore,
            recordedValue = recordedValue,
            indicatorId = indicatorId,
            notes = notes.trim(),
            gpsTag = if (fromBeneficiaryPortal) "Portal Participante" else "Captura Campo Local",
            consentVerified = consentVerified,
            isFromBeneficiaryPortal = fromBeneficiaryPortal,
            syncStatus = SyncStatus.PENDING,
            eventTimestamp = now,
            ingestedAt = now,
        )
        val outbox = SyncOutboxEntity(
            idempotencyKey = idempotencyKey,
            organizationId = orgId,
            entityType = "FIELD_RECORD",
            entityId = idempotencyKey,
            dataTypePolicyKey = if (fromBeneficiaryPortal) "SENSIBLE_MANUAL" else "EVENTO_AGREGADO",
            summary = "$formName (v$formVersion) · ${beneficiaryName.take(16)} ($recordedValue)",
            clientTimestamp = now,
            version = 1,
            retryCount = 0,
            nextRetryDelaySec = 2,
            status = SyncStatus.PENDING,
            resolutionNote = "En cola SSOT local. Idempotency-Key lista.",
        )
        val audit = AuditLogEntity(
            organizationId = orgId,
            timestamp = now,
            actor = actor,
            role = roleLabel,
            action = if (fromBeneficiaryPortal) "AUTOGESTION_PARTICIPANTE" else "CAPTURA_OFFLINE",
            target = "UUID ${idempotencyKey.take(8)}... ($community)",
            integrityHash = generateIntegrityHash(idempotencyKey + now),
        )
        dao.saveFieldRecordWithOutbox(record, outbox, audit)
        return idempotencyKey
    }

    suspend fun recordConsent(
        orgId: String,
        participantAlias: String,
        purpose: String,
        isGranted: Boolean,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "con_${UUID.randomUUID().toString().take(8)}"
        dao.insertConsent(
            ConsentEntity(
                id = id,
                organizationId = orgId,
                participantAlias = participantAlias.trim(),
                purpose = purpose.trim(),
                isGranted = isGranted,
                policyVersion = "v1.0",
                updatedAt = now,
            )
        )
        dao.upsertOutboxItem(
            SyncOutboxEntity(
                idempotencyKey = UUID.randomUUID().toString(),
                organizationId = orgId,
                entityType = "CONSENT",
                entityId = id,
                dataTypePolicyKey = "CONSENTIMIENTO",
                summary = "${if (isGranted) "Otorgado" else "Retirado"} · ${participantAlias.trim()}",
                clientTimestamp = now,
                version = 1,
                retryCount = 0,
                nextRetryDelaySec = 2,
                status = SyncStatus.PENDING,
                resolutionNote = "Regla 8.4: ante conflicto prevalece opción más restrictiva.",
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = if (isGranted) "CONSENTIMIENTO_OTORGADO" else "CONSENTIMIENTO_RETIRADO",
                target = "${participantAlias.trim()} → ${purpose.trim()}",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun submitAppeal(
        orgId: String,
        participantAlias: String,
        category: String,
        description: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "app_${UUID.randomUUID().toString().take(8)}"
        dao.insertAppeal(
            AppealEntity(
                id = id,
                organizationId = orgId,
                participantAlias = participantAlias.trim(),
                category = category,
                description = description.trim(),
                status = "ABIERTA",
                slaDeadlineDays = 15,
                createdAt = now,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "SOLICITUD_$category",
                target = "${participantAlias.trim()} (SLA 15d)",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun advanceAppealStatus(
        orgId: String,
        appealId: String,
        nextStatus: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        dao.updateAppealStatus(appealId, nextStatus)
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "APELACION_$nextStatus",
                target = appealId,
                integrityHash = generateIntegrityHash(appealId + now),
            )
        )
    }

    suspend fun addCustomFormField(
        orgId: String,
        formName: String,
        label: String,
        fieldType: String,
        required: Boolean,
        minVal: Double?,
        maxVal: Double?,
        optionsCsv: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "ff_${UUID.randomUUID().toString().take(8)}"
        dao.insertFormField(
            DynamicFormFieldEntity(
                id = id,
                organizationId = orgId,
                formName = formName.trim(),
                formVersion = 1,
                label = label.trim(),
                fieldType = fieldType,
                required = required,
                validationHint = when {
                    minVal != null && maxVal != null -> "Rango $minVal – $maxVal"
                    required -> "Obligatorio en entrada"
                    else -> "Opcional"
                },
                minVal = minVal,
                maxVal = maxVal,
                optionsCsv = optionsCsv.trim(),
                sortOrder = (now % 10000).toInt(),
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "ESQUEMA_FORM_EDITADO",
                target = "${formName.trim()} → ${label.trim()} ($fieldType)",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun deleteFormField(fieldId: String) {
        dao.deleteFormFieldById(fieldId)
    }

    suspend fun registerDocument(
        orgId: String,
        projectId: String,
        title: String,
        docType: String,
        phase: String,
        sizeKb: Int,
        cachedOffline: Boolean,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "doc_${UUID.randomUUID().toString().take(8)}"
        val hex = "$title|$docType|$phase|$now".hashCode().toUInt().toString(16).padStart(8, '0')
        dao.insertDocument(
            DocumentEvidenceEntity(
                id = id,
                organizationId = orgId,
                projectId = projectId,
                title = title.trim(),
                docType = docType.trim(),
                phase = phase,
                sha256Short = "sha256:${hex.take(4)}...${hex.takeLast(4)}",
                sizeKb = sizeKb.coerceAtLeast(1),
                cachedOffline = cachedOffline,
                uploadedBy = actor,
                createdAt = now,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "DOCUMENTO_REGISTRADO",
                target = "${title.trim()} ($docType)",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun createGrant(
        orgId: String,
        projectId: String,
        name: String,
        donor: String,
        eligibleCategoriesCsv: String,
        maxIndirectPct: Int,
        restrictionRule: String,
        totalAmount: Double,
        periodLabel: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "grant_${UUID.randomUUID().toString().take(8)}"
        dao.insertGrant(
            GrantEntity(
                id = id,
                organizationId = orgId,
                projectId = projectId,
                name = name.trim(),
                donor = donor.trim(),
                eligibleCategoriesCsv = eligibleCategoriesCsv,
                maxIndirectPct = maxIndirectPct.coerceIn(0, 100),
                restrictionRule = restrictionRule.trim(),
                totalAmount = totalAmount.coerceAtLeast(1.0),
                periodLabel = periodLabel.trim(),
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "SUBVENCION_CREADA",
                target = "${name.trim()} (€${totalAmount.toInt()}, tope indirectos $maxIndirectPct%)",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun createBudgetAllocation(
        orgId: String,
        grantId: String,
        phase: String,
        costCategory: String,
        description: String,
        plannedAmount: Double,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "ba_${UUID.randomUUID().toString().take(8)}"
        dao.insertBudgetAllocation(
            BudgetAllocationEntity(
                id = id,
                organizationId = orgId,
                grantId = grantId,
                phase = phase,
                costCategory = costCategory,
                description = description.trim(),
                plannedAmount = plannedAmount.coerceAtLeast(1.0),
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "PRESUPUESTO_PLANIFICADO",
                target = "$phase · $costCategory (€${plannedAmount.toInt()})",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun recordExpenseOfflineFirst(
        orgId: String,
        grantId: String,
        phase: String,
        costCategory: String,
        financialState: FinancialState,
        description: String,
        amount: Double,
        receiptCode: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "exp_${UUID.randomUUID().toString().take(8)}"
        val expense = ExpenseEntity(
            id = id,
            organizationId = orgId,
            grantId = grantId,
            phase = phase,
            costCategory = costCategory,
            financialState = financialState,
            description = description.trim(),
            amount = amount,
            receiptCode = receiptCode.trim().uppercase(),
            registeredByRole = roleLabel,
            approvedByRole = null,
            syncStatus = SyncStatus.PENDING,
            createdAt = now,
        )
        val outbox = SyncOutboxEntity(
            idempotencyKey = UUID.randomUUID().toString(),
            organizationId = orgId,
            entityType = "EXPENSE",
            entityId = id,
            dataTypePolicyKey = "SENSIBLE_MANUAL",
            summary = "${financialState.label} $costCategory · €${amount.toInt()} ($phase)",
            clientTimestamp = now,
            version = 1,
            retryCount = 0,
            nextRetryDelaySec = 2,
            status = SyncStatus.PENDING,
            resolutionNote = "Pendiente de conciliación financiera y aprobación segregada.",
        )
        val audit = AuditLogEntity(
            organizationId = orgId,
            timestamp = now,
            actor = actor,
            role = roleLabel,
            action = "GASTO_${financialState.name}",
            target = "$receiptCode (€${amount.toInt()} · $costCategory)",
            integrityHash = generateIntegrityHash(id + now),
        )
        dao.saveExpenseWithOutbox(expense, outbox, audit)
    }

    suspend fun transitionExpenseState(
        orgId: String,
        expenseId: String,
        nextState: FinancialState,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        dao.updateExpenseFinancialState(expenseId, nextState, roleLabel)
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "APROBACION_${nextState.name}",
                target = "$expenseId aprobado por $roleLabel",
                integrityHash = generateIntegrityHash(expenseId + now),
            )
        )
    }

    suspend fun toggleDocumentOfflineCache(docId: String, cached: Boolean) {
        dao.updateDocumentOfflineCache(docId, cached)
    }

    suspend fun toggleSecurityControl(
        orgId: String,
        controlId: String,
        enabled: Boolean,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        dao.toggleSecurityControl(controlId, enabled)
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "CONTROL_SEGURIDAD_${if (enabled) "ACTIVO" else "INACTIVO"}",
                target = controlId,
                integrityHash = generateIntegrityHash(controlId + now),
            )
        )
    }

    suspend fun addCustomSecurityControl(
        orgId: String,
        standard: String,
        controlCode: String,
        title: String,
        detail: String,
        ownerRole: String,
        evidenceRef: String,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "sec_${UUID.randomUUID().toString().take(8)}"
        dao.insertSecurityControl(
            SecurityControlEntity(
                id = id,
                standard = standard.trim(),
                controlCode = controlCode.trim(),
                title = title.trim(),
                detail = detail.trim(),
                ownerRole = ownerRole.trim(),
                evidenceRef = evidenceRef.trim(),
                isEnabled = false,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "CONTROL_PERSONALIZADO_CREADO",
                target = "$standard $controlCode · $title",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    suspend fun logAuditEvent(orgId: String, actor: String, roleLabel: String, action: String, target: String) {
        val now = System.currentTimeMillis()
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = action,
                target = target,
                integrityHash = generateIntegrityHash(action + target + now),
            )
        )
    }

    suspend fun markFirstPendingAsConflict(orgId: String, actor: String, roleLabel: String): Boolean {
        val pending = dao.getPendingOutboxItems(orgId).firstOrNull { it.status == SyncStatus.PENDING }
            ?: return false
        dao.updateOutboxItem(
            pending.copy(
                version = pending.version + 1,
                status = SyncStatus.CONFLICT,
                resolutionNote = "Conflicto concurrencia optimista (base_version v${pending.version} vs servidor).",
            )
        )
        if (pending.entityType == "FIELD_RECORD") {
            dao.updateFieldRecordSyncStatus(pending.entityId, SyncStatus.CONFLICT)
        } else if (pending.entityType == "EXPENSE") {
            dao.updateExpenseSyncStatus(pending.entityId, SyncStatus.CONFLICT)
        }
        logAuditEvent(orgId, actor, roleLabel, "CONFLICTO_SIMULADO", pending.idempotencyKey.take(8))
        return true
    }

    suspend fun runSyncCycle(
        orgId: String,
        syncMode: SyncMode,
        conflictPolicy: ConflictPolicy,
        simulateTransientFailure: Boolean,
        simulateValidation4xx: Boolean,
        actor: String,
        roleLabel: String,
    ): String {
        val pending = dao.getPendingOutboxItems(orgId)
        if (pending.isEmpty()) {
            return if (syncMode == SyncMode.PULL_ONLY) {
                "Pull completado: cursor al día."
            } else {
                "Cola Outbox vacía."
            }
        }

        var syncedCount = 0
        var backoffCount = 0
        var rejectedCount = 0
        var resolvedConflicts = 0

        for (item in pending) {
            if (syncMode == SyncMode.PULL_ONLY) continue

            dao.updateOutboxItem(item.copy(status = SyncStatus.SYNCING))
            delay(150L)

            if (simulateValidation4xx && item.status == SyncStatus.PENDING) {
                dao.updateOutboxItem(
                    item.copy(
                        status = SyncStatus.REJECTED,
                        resolutionNote = "Error 4xx (regla servidor): no se reintenta a ciegas; requiere corrección.",
                    )
                )
                if (item.entityType == "FIELD_RECORD") {
                    dao.updateFieldRecordSyncStatus(item.entityId, SyncStatus.REJECTED)
                } else if (item.entityType == "EXPENSE") {
                    dao.updateExpenseSyncStatus(item.entityId, SyncStatus.REJECTED)
                }
                rejectedCount++
                continue
            }

            if (simulateTransientFailure && item.status == SyncStatus.PENDING) {
                val nextRetry = item.retryCount + 1
                val delaySec = min(300, (1 * 2.0.pow(nextRetry.toDouble()).toInt()) + Random.nextInt(1, 4))
                dao.updateOutboxItem(
                    item.copy(
                        retryCount = nextRetry,
                        nextRetryDelaySec = delaySec,
                        status = SyncStatus.FAILED,
                        resolutionNote = "Error transitorio 5xx/429. Backoff mín(300s, 1×2^$nextRetry + jitter) = ${delaySec}s.",
                    )
                )
                if (item.entityType == "FIELD_RECORD") {
                    dao.updateFieldRecordSyncStatus(item.entityId, SyncStatus.FAILED)
                } else if (item.entityType == "EXPENSE") {
                    dao.updateExpenseSyncStatus(item.entityId, SyncStatus.FAILED)
                }
                backoffCount++
                continue
            }

            val note = when (item.status) {
                SyncStatus.CONFLICT -> {
                    resolvedConflicts++
                    when (conflictPolicy) {
                        ConflictPolicy.BY_DATA_TYPE -> when (item.dataTypePolicyKey) {
                            "CONSENTIMIENTO" -> "Regla 8.4 Consentimiento: prevalece la opción más restrictiva (retiro)."
                            "EVENTO_AGREGADO" -> "Regla 8.4 Evento: solo agregado, se conservan todas las entradas."
                            "SENSIBLE_MANUAL" -> "Regla 8.4 Datos sensibles/montos: resolución humana aprobada por $roleLabel."
                            "SALDO_SERVIDOR" -> "Regla 8.4 Saldo calculado: prevalece autoridad del servidor."
                            else -> "Regla 8.4 Escalar: LWW por campo con reloj lógico híbrido."
                        }
                        ConflictPolicy.LAST_WRITE_WINS -> "Resuelto por LWW por campo (reloj lógico híbrido)."
                        ConflictPolicy.SERVER_WINS -> "Resuelto: prevalece versión del servidor."
                        ConflictPolicy.MANUAL_MERGE -> "Fusión manual aprobada por $roleLabel."
                    }
                }
                else -> "Push idempotente OK (Key ${item.idempotencyKey.take(8)})."
            }

            dao.updateOutboxItem(item.copy(status = SyncStatus.SYNCED, resolutionNote = note))
            if (item.entityType == "FIELD_RECORD") {
                dao.updateFieldRecordSyncStatus(item.entityId, SyncStatus.SYNCED)
            } else if (item.entityType == "EXPENSE") {
                dao.updateExpenseSyncStatus(item.entityId, SyncStatus.SYNCED)
            }
            syncedCount++
        }

        val now = System.currentTimeMillis()
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "CICLO_SYNC_${syncMode.name}",
                target = "OK:$syncedCount · Conflictos:$resolvedConflicts · Backoff:$backoffCount · 4xx:$rejectedCount",
                integrityHash = generateIntegrityHash("sync$now$syncedCount"),
            )
        )

        return buildString {
            append("Sincronizados: $syncedCount")
            if (resolvedConflicts > 0) append(" · Conflictos: $resolvedConflicts")
            if (backoffCount > 0) append(" · Backoff 5xx: $backoffCount")
            if (rejectedCount > 0) append(" · Rechazados 4xx: $rejectedCount")
            if (syncMode == SyncMode.HYBRID || syncMode == SyncMode.PULL_ONLY) {
                append(" · Cursor Pull al día")
            }
        }
    }

    suspend fun clearSyncedOutbox(orgId: String) {
        dao.clearSyncedOutbox(orgId)
    }

    suspend fun importFieldRecordsBatch(
        orgId: String,
        projectId: String,
        sheetName: String,
        rows: List<FieldRecordEntity>,
        extraFormFields: List<DynamicFormFieldEntity>,
        actor: String,
        roleLabel: String,
    ): Int {
        if (rows.isEmpty()) return 0
        val now = System.currentTimeMillis()
        val outboxItems = rows.map { rec ->
            SyncOutboxEntity(
                idempotencyKey = rec.id,
                organizationId = orgId,
                entityType = "FIELD_RECORD",
                entityId = rec.id,
                dataTypePolicyKey = "ESCALAR",
                summary = "Excel ($sheetName) · ${rec.beneficiaryName} (${rec.community})",
                clientTimestamp = now,
                version = 1,
                retryCount = 0,
                nextRetryDelaySec = 2,
                status = SyncStatus.PENDING,
                resolutionNote = "Importado desde .xlsx ($sheetName) en SSOT local; pendiente de Push.",
            )
        }
        val audit = AuditLogEntity(
            organizationId = orgId,
            timestamp = now,
            actor = actor,
            role = roleLabel,
            action = "IMPORT_XLSX_CAMPO",
            target = "Pestaña '$sheetName': ${rows.size} registros importados",
            integrityHash = generateIntegrityHash("xlsx_field_${sheetName}_$now"),
        )
        dao.saveFieldRecordsBatchWithOutbox(rows, outboxItems, extraFormFields, audit)
        return rows.size
    }

    suspend fun importIndicatorsBatch(
        orgId: String,
        sheetName: String,
        indicators: List<IndicatorEntity>,
        actor: String,
        roleLabel: String,
    ): Int {
        if (indicators.isEmpty()) return 0
        val now = System.currentTimeMillis()
        dao.insertIndicators(indicators)
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "IMPORT_XLSX_INDICADORES",
                target = "Pestaña '$sheetName': ${indicators.size} indicadores (${indicators.count { it.isActive }} activos)",
                integrityHash = generateIntegrityHash("xlsx_ind_${sheetName}_$now"),
            )
        )
        return indicators.size
    }

    suspend fun importAllocationsBatch(
        orgId: String,
        sheetName: String,
        allocations: List<BudgetAllocationEntity>,
        actor: String,
        roleLabel: String,
    ): Int {
        if (allocations.isEmpty()) return 0
        val now = System.currentTimeMillis()
        dao.insertBudgetAllocations(allocations)
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "IMPORT_XLSX_PARTIDAS",
                target = "Pestaña '$sheetName': ${allocations.size} partidas presupuestarias",
                integrityHash = generateIntegrityHash("xlsx_alloc_${sheetName}_$now"),
            )
        )
        return allocations.size
    }

    suspend fun importExpensesBatch(
        orgId: String,
        sheetName: String,
        expenses: List<ExpenseEntity>,
        actor: String,
        roleLabel: String,
    ): Int {
        if (expenses.isEmpty()) return 0
        val now = System.currentTimeMillis()
        val outboxItems = expenses.map { exp ->
            SyncOutboxEntity(
                idempotencyKey = UUID.randomUUID().toString(),
                organizationId = orgId,
                entityType = "EXPENSE",
                entityId = exp.id,
                dataTypePolicyKey = "SENSIBLE_MANUAL",
                summary = "Excel ($sheetName) · ${exp.financialState.label} €${exp.amount.toInt()}",
                clientTimestamp = now,
                version = 1,
                retryCount = 0,
                nextRetryDelaySec = 2,
                status = SyncStatus.PENDING,
                resolutionNote = "Importado desde .xlsx ($sheetName); pendiente de conciliación.",
            )
        }
        val audit = AuditLogEntity(
            organizationId = orgId,
            timestamp = now,
            actor = actor,
            role = roleLabel,
            action = "IMPORT_XLSX_GASTOS",
            target = "Pestaña '$sheetName': ${expenses.size} movimientos importados",
            integrityHash = generateIntegrityHash("xlsx_exp_${sheetName}_$now"),
        )
        dao.saveExpensesBatchWithOutbox(expenses, outboxItems, audit)
        return expenses.size
    }

    suspend fun registerWorkbookDocument(
        orgId: String,
        projectId: String,
        fileName: String,
        phase: String,
        sizeKb: Int,
        sha256Short: String,
        sheetCount: Int,
        actor: String,
        roleLabel: String,
    ) {
        val now = System.currentTimeMillis()
        val id = "doc_${UUID.randomUUID().toString().take(8)}"
        dao.insertDocument(
            DocumentEvidenceEntity(
                id = id,
                organizationId = orgId,
                projectId = projectId,
                title = fileName,
                docType = "Excel (.xlsx · $sheetCount pestañas)",
                phase = phase,
                sha256Short = sha256Short,
                sizeKb = sizeKb,
                cachedOffline = true,
                uploadedBy = actor,
                createdAt = now,
            )
        )
        dao.insertAuditLog(
            AuditLogEntity(
                organizationId = orgId,
                timestamp = now,
                actor = actor,
                role = roleLabel,
                action = "LIBRO_XLSX_REGISTRADO",
                target = "$fileName ($sheetCount pestañas, $sizeKb KB)",
                integrityHash = generateIntegrityHash(id + now),
            )
        )
    }

    private fun generateIntegrityHash(seed: String): String {
        val code = seed.hashCode().toUInt().toString(16).padStart(8, '0')
        return "0x${code.take(4)}...${code.takeLast(4)}"
    }
}
