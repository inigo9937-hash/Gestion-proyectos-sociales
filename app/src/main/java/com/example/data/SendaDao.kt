package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SendaDao {
    @Query("SELECT * FROM organizations ORDER BY createdAt ASC")
    fun observeOrganizations(): Flow<List<OrganizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrganization(org: OrganizationEntity)

    @Query("SELECT * FROM projects WHERE organizationId = :orgId ORDER BY (needScore + barrierScore) DESC")
    fun observeProjects(orgId: String): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(item: ProjectEntity)

    @Query("SELECT * FROM policy_versions WHERE organizationId = :orgId ORDER BY versionNumber DESC")
    fun observePolicyVersions(orgId: String): Flow<List<PolicyVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicyVersion(item: PolicyVersionEntity)

    @Query("SELECT * FROM logical_nodes WHERE organizationId = :orgId AND projectId = :projectId ORDER BY code ASC")
    fun observeLogicalNodes(orgId: String, projectId: String): Flow<List<LogicalNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogicalNode(item: LogicalNodeEntity)

    @Query("SELECT * FROM indicators WHERE organizationId = :orgId ORDER BY logicalNodeCode ASC")
    fun observeIndicators(orgId: String): Flow<List<IndicatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndicator(item: IndicatorEntity)

    @Query("UPDATE indicators SET currentValue = :newValue, lastMeasurementAt = :timestamp WHERE id = :indicatorId")
    suspend fun updateIndicatorMeasurement(indicatorId: String, newValue: Double, timestamp: Long)

    @Query("SELECT * FROM measurements WHERE organizationId = :orgId ORDER BY ingestedTimestamp DESC")
    fun observeMeasurements(orgId: String): Flow<List<MeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(item: MeasurementEntity)

    @Query("SELECT * FROM alerts WHERE organizationId = :orgId ORDER BY createdAt DESC")
    fun observeAlerts(orgId: String): Flow<List<AlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(item: AlertEntity)

    @Query("UPDATE alerts SET isResolved = 1, decisionNote = :decisionNote WHERE id = :alertId")
    suspend fun resolveAlert(alertId: String, decisionNote: String)

    @Query("SELECT * FROM dynamic_form_fields WHERE organizationId = :orgId ORDER BY formName ASC, sortOrder ASC")
    fun observeFormFields(orgId: String): Flow<List<DynamicFormFieldEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormField(item: DynamicFormFieldEntity)

    @Query("DELETE FROM dynamic_form_fields WHERE id = :fieldId")
    suspend fun deleteFormFieldById(fieldId: String)

    @Query("SELECT * FROM field_records WHERE organizationId = :orgId ORDER BY ingestedAt DESC")
    fun observeFieldRecords(orgId: String): Flow<List<FieldRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFieldRecord(item: FieldRecordEntity)

    @Query("UPDATE field_records SET syncStatus = :status WHERE id = :recordId")
    suspend fun updateFieldRecordSyncStatus(recordId: String, status: SyncStatus)

    @Query("SELECT * FROM consents WHERE organizationId = :orgId ORDER BY updatedAt DESC")
    fun observeConsents(orgId: String): Flow<List<ConsentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsent(item: ConsentEntity)

    @Query("SELECT * FROM appeals WHERE organizationId = :orgId ORDER BY createdAt DESC")
    fun observeAppeals(orgId: String): Flow<List<AppealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppeal(item: AppealEntity)

    @Query("UPDATE appeals SET status = :status WHERE id = :appealId")
    suspend fun updateAppealStatus(appealId: String, status: String)

    @Query("SELECT * FROM document_evidence WHERE organizationId = :orgId ORDER BY createdAt DESC")
    fun observeDocuments(orgId: String): Flow<List<DocumentEvidenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(item: DocumentEvidenceEntity)

    @Query("UPDATE document_evidence SET cachedOffline = :cached WHERE id = :docId")
    suspend fun updateDocumentOfflineCache(docId: String, cached: Boolean)

    @Query("SELECT * FROM grants WHERE organizationId = :orgId ORDER BY totalAmount DESC")
    fun observeGrants(orgId: String): Flow<List<GrantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrant(item: GrantEntity)

    @Query("SELECT * FROM budget_allocations WHERE organizationId = :orgId ORDER BY phase ASC")
    fun observeBudgetAllocations(orgId: String): Flow<List<BudgetAllocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgetAllocation(item: BudgetAllocationEntity)

    @Query("SELECT * FROM expenses WHERE organizationId = :orgId ORDER BY createdAt DESC")
    fun observeExpenses(orgId: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(item: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndicators(items: List<IndicatorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormFields(items: List<DynamicFormFieldEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFieldRecords(items: List<FieldRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgetAllocations(items: List<BudgetAllocationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(items: List<ExpenseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutboxItems(items: List<SyncOutboxEntity>)

    @Query("UPDATE expenses SET financialState = :state, approvedByRole = :approverRole WHERE id = :expenseId")
    suspend fun updateExpenseFinancialState(expenseId: String, state: FinancialState, approverRole: String?)

    @Query("UPDATE expenses SET syncStatus = :status WHERE id = :expenseId")
    suspend fun updateExpenseSyncStatus(expenseId: String, status: SyncStatus)

    @Query("SELECT * FROM sync_outbox WHERE organizationId = :orgId ORDER BY clientTimestamp DESC")
    fun observeSyncOutbox(orgId: String): Flow<List<SyncOutboxEntity>>

    @Query("SELECT * FROM sync_outbox WHERE organizationId = :orgId AND status IN ('PENDING', 'FAILED', 'CONFLICT') ORDER BY clientTimestamp ASC")
    suspend fun getPendingOutboxItems(orgId: String): List<SyncOutboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOutboxItem(item: SyncOutboxEntity)

    @Update
    suspend fun updateOutboxItem(item: SyncOutboxEntity)

    @Query("DELETE FROM sync_outbox WHERE organizationId = :orgId AND status = 'SYNCED'")
    suspend fun clearSyncedOutbox(orgId: String)

    @Query("SELECT COUNT(*) FROM security_controls")
    suspend fun countSecurityControls(): Int

    @Query("SELECT * FROM security_controls ORDER BY standard ASC, controlCode ASC")
    fun observeSecurityControls(): Flow<List<SecurityControlEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecurityControls(items: List<SecurityControlEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecurityControl(item: SecurityControlEntity)

    @Query("UPDATE security_controls SET isEnabled = :enabled WHERE id = :controlId")
    suspend fun toggleSecurityControl(controlId: String, enabled: Boolean)

    @Query("SELECT * FROM audit_logs WHERE organizationId = :orgId ORDER BY timestamp DESC LIMIT 120")
    fun observeAuditLogs(orgId: String): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Query("SELECT * FROM atlas_workspaces WHERE projectId = :projectId LIMIT 1")
    fun observeAtlasWorkspace(projectId: String): Flow<AtlasWorkspaceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAtlasWorkspace(entity: AtlasWorkspaceEntity)

    @Query("DELETE FROM atlas_workspaces WHERE projectId = :projectId")
    suspend fun deleteAtlasWorkspace(projectId: String)

    @Transaction
    suspend fun saveFieldRecordWithOutbox(
        record: FieldRecordEntity,
        outbox: SyncOutboxEntity,
        auditLog: AuditLogEntity,
    ) {
        insertFieldRecord(record)
        upsertOutboxItem(outbox)
        insertAuditLog(auditLog)
    }

    @Transaction
    suspend fun saveExpenseWithOutbox(
        expense: ExpenseEntity,
        outbox: SyncOutboxEntity,
        auditLog: AuditLogEntity,
    ) {
        insertExpense(expense)
        upsertOutboxItem(outbox)
        insertAuditLog(auditLog)
    }

    @Transaction
    suspend fun saveFieldRecordsBatchWithOutbox(
        records: List<FieldRecordEntity>,
        outboxItems: List<SyncOutboxEntity>,
        formFields: List<DynamicFormFieldEntity>,
        auditLog: AuditLogEntity,
    ) {
        if (formFields.isNotEmpty()) insertFormFields(formFields)
        insertFieldRecords(records)
        insertOutboxItems(outboxItems)
        insertAuditLog(auditLog)
    }

    @Transaction
    suspend fun saveExpensesBatchWithOutbox(
        expenses: List<ExpenseEntity>,
        outboxItems: List<SyncOutboxEntity>,
        auditLog: AuditLogEntity,
    ) {
        insertExpenses(expenses)
        insertOutboxItems(outboxItems)
        insertAuditLog(auditLog)
    }
}
