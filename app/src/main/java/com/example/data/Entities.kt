package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EthicsFramework(val label: String, val shortTag: String) {
    RECOMMENDED("Postura Recomendada", "Piso + Derechos + Eficiencia"),
    UTILITARIAN("Utilitario", "Máx. impacto/€"),
    EGALITARIAN("Igualitario (Rawls)", "Prioridad peor situado"),
    LIBERTARIAN("Libertario", "Derechos y autonomía"),
}

enum class IndicatorType(val label: String) {
    INSUMO("Insumo"),
    PROCESO("Proceso"),
    PRODUCTO("Producto"),
    RESULTADO("Resultado"),
    IMPACTO("Impacto"),
    SOSTENIBILIDAD("Sostenibilidad"),
}

enum class SyncStatus(val label: String) {
    PENDING("Pendiente"),
    SYNCING("Sincronizando"),
    SYNCED("Sincronizado"),
    CONFLICT("En conflicto"),
    FAILED("Backoff 5xx"),
    REJECTED("Rechazado 4xx"),
}

enum class SyncMode(val label: String) {
    HYBRID("Híbrida (Push + Pull)"),
    PUSH_ONLY("Push (Lotes Outbox)"),
    PULL_ONLY("Pull (Cursor Delta)"),
}

enum class ConflictPolicy(val label: String) {
    BY_DATA_TYPE("Matriz por Tipo (Espec. 8.4)"),
    LAST_WRITE_WINS("LWW por campo"),
    SERVER_WINS("Servidor prevalece"),
    MANUAL_MERGE("Revisión manual"),
}

enum class FinancialState(val label: String) {
    COMPROMETIDO("Comprometido"),
    DEVENGADO("Devengado"),
    PAGADO("Pagado"),
    ANULADO("Anulado"),
}

enum class UserRole(
    val label: String,
    val canEditIndicators: Boolean,
    val canRegisterExpense: Boolean,
    val canApproveFinance: Boolean,
    val canViewPiiWithMfa: Boolean,
    val canManageForms: Boolean,
) {
    COORDINATOR("Coordinación", true, true, true, true, true),
    FIELD_TECH("Campo", false, false, false, true, false),
    FINANCE_ADMIN("Administración", false, true, false, false, false),
    DIRECTOR("Dirección / Auditoría", true, false, true, true, false),
    BENEFICIARY("Participante (Portal)", false, false, false, false, false),
}

@Entity(tableName = "organizations")
data class OrganizationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val taxId: String,
    val sector: String,
    val createdAt: Long,
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val code: String,
    val name: String,
    val region: String,
    val sector: String,
    val currentPhase: String,
    val reachDifficulty: String,
    val beneficiaryCount: Int,
    val needScore: Int, // 0-100 (eje necesidad)
    val barrierScore: Int, // 0-100 (eje barreras)
    val costPerBeneficiary: Double,
    val coverageFloorPct: Int,
    val currentCoveragePct: Int,
    val marginalCostCap: Double,
)

@Entity(tableName = "policy_versions")
data class PolicyVersionEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val versionNumber: Int,
    val framework: EthicsFramework,
    val needWeight: Float,
    val barrierWeight: Float,
    val coverageFloorPct: Int,
    val marginalCostCap: Double,
    val reason: String,
    val approvedBy: String,
    val createdAt: Long,
)

@Entity(tableName = "logical_nodes")
data class LogicalNodeEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val projectId: String,
    val level: String, // META, PROPOSITO, RESULTADO, ACTIVIDAD
    val code: String,
    val parentCode: String?,
    val description: String,
    val verificationMeans: String,
    val assumptions: String,
    val assumptionStatus: String, // VIGENTE, EN_RIESGO, INCUMPLIDO
    val version: Int,
)

@Entity(tableName = "indicators")
data class IndicatorEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val projectId: String,
    val logicalNodeCode: String,
    val name: String,
    val type: IndicatorType,
    val isOutcomeNotOutput: Boolean,
    val formula: String,
    val smartSummary: String,
    val proxyNote: String,
    val verificationSource: String,
    val dataOwner: String,
    val backupOwner: String,
    val frequency: String,
    val validationRule: String,
    val teamDecisionAction: String,
    val baselineValue: Double,
    val baselineDate: String,
    val currentValue: Double,
    val targetValue: Double,
    val targetDate: String,
    val alertThreshold: Double,
    val criticalThreshold: Double,
    val unit: String,
    val isActive: Boolean,
    val lastMeasurementAt: Long?,
)

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val indicatorId: String,
    val verificationSource: String,
    val value: Double,
    val eventTimestamp: Long,
    val ingestedTimestamp: Long,
    val voidsMeasurementId: String?,
    val collector: String,
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val indicatorId: String,
    val indicatorName: String,
    val severity: String, // ALERTA, CRITICA
    val message: String,
    val isResolved: Boolean,
    val decisionNote: String,
    val createdAt: Long,
)

@Entity(tableName = "dynamic_form_fields")
data class DynamicFormFieldEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val formName: String,
    val formVersion: Int,
    val label: String,
    val fieldType: String, // TEXT, NUMBER, SELECT, BOOLEAN
    val required: Boolean,
    val validationHint: String,
    val minVal: Double?,
    val maxVal: Double?,
    val optionsCsv: String,
    val sortOrder: Int,
)

@Entity(tableName = "field_records")
data class FieldRecordEntity(
    @PrimaryKey val id: String, // UUID idempotency key
    val organizationId: String,
    val projectId: String,
    val formName: String,
    val formVersion: Int,
    val beneficiaryName: String,
    val community: String,
    val needScore: Int,
    val barrierScore: Int,
    val recordedValue: Double,
    val indicatorId: String?,
    val notes: String,
    val gpsTag: String,
    val consentVerified: Boolean,
    val isFromBeneficiaryPortal: Boolean,
    val syncStatus: SyncStatus,
    val eventTimestamp: Long,
    val ingestedAt: Long,
)

@Entity(tableName = "consents")
data class ConsentEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val participantAlias: String,
    val purpose: String,
    val isGranted: Boolean,
    val policyVersion: String,
    val updatedAt: Long,
)

@Entity(tableName = "appeals")
data class AppealEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val participantAlias: String,
    val category: String, // APELACION, QUEJA, DERECHOS_ARCO
    val description: String,
    val status: String, // ABIERTA, EN_REVISION, RESUELTA
    val slaDeadlineDays: Int,
    val createdAt: Long,
)

@Entity(tableName = "document_evidence")
data class DocumentEvidenceEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val projectId: String,
    val title: String,
    val docType: String,
    val phase: String,
    val sha256Short: String,
    val sizeKb: Int,
    val cachedOffline: Boolean,
    val uploadedBy: String,
    val createdAt: Long,
)

@Entity(tableName = "grants")
data class GrantEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val projectId: String,
    val name: String,
    val donor: String,
    val eligibleCategoriesCsv: String,
    val maxIndirectPct: Int,
    val restrictionRule: String,
    val totalAmount: Double,
    val periodLabel: String,
)

@Entity(tableName = "budget_allocations")
data class BudgetAllocationEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val grantId: String,
    val phase: String,
    val costCategory: String, // MATERIAL, PERSONAL, INDIRECTOS
    val description: String,
    val plannedAmount: Double,
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val grantId: String,
    val phase: String,
    val costCategory: String, // MATERIAL, PERSONAL, INDIRECTOS
    val financialState: FinancialState,
    val description: String,
    val amount: Double,
    val receiptCode: String,
    val registeredByRole: String,
    val approvedByRole: String?,
    val syncStatus: SyncStatus,
    val createdAt: Long,
)

@Entity(tableName = "sync_outbox")
data class SyncOutboxEntity(
    @PrimaryKey val idempotencyKey: String,
    val organizationId: String,
    val entityType: String,
    val entityId: String,
    val dataTypePolicyKey: String, // ESCALAR, SALDO_SERVIDOR, EVENTO_AGREGADO, SENSIBLE_MANUAL, CONSENTIMIENTO
    val summary: String,
    val clientTimestamp: Long,
    val version: Int,
    val retryCount: Int,
    val nextRetryDelaySec: Int,
    val status: SyncStatus,
    val resolutionNote: String,
)

@Entity(tableName = "security_controls")
data class SecurityControlEntity(
    @PrimaryKey val id: String,
    val standard: String,
    val controlCode: String,
    val title: String,
    val detail: String,
    val ownerRole: String,
    val evidenceRef: String,
    val isEnabled: Boolean,
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val organizationId: String,
    val timestamp: Long,
    val actor: String,
    val role: String,
    val action: String,
    val target: String,
    val integrityHash: String,
)

@Entity(tableName = "atlas_workspaces")
data class AtlasWorkspaceEntity(
    @PrimaryKey val projectId: String,
    val organizationId: String,
    val payloadJson: String,
    val updatedAt: Long,
)

