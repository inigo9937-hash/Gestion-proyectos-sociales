package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppealEntity
import com.example.data.ConflictPolicy
import com.example.data.ConsentEntity
import com.example.data.DocumentEvidenceEntity
import com.example.data.DynamicFormFieldEntity
import com.example.data.FieldRecordEntity
import com.example.data.IndicatorEntity
import com.example.data.SyncMode
import com.example.data.SyncOutboxEntity
import com.example.ui.FieldSubSection
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.SyncStatusChip
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.SoftTerracotta
import com.example.ui.theme.WarmTerracotta

@Composable
fun FieldScreen(
    hasActiveOrg: Boolean,
    isOfflineMode: Boolean,
    isSyncing: Boolean,
    syncMode: SyncMode,
    conflictPolicy: ConflictPolicy,
    indicators: List<IndicatorEntity>,
    formFields: List<DynamicFormFieldEntity>,
    fieldRecords: List<FieldRecordEntity>,
    consents: List<ConsentEntity>,
    appeals: List<AppealEntity>,
    outboxItems: List<SyncOutboxEntity>,
    documents: List<DocumentEvidenceEntity>,
    maskName: (String) -> String,
    onSubmitRecord: (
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
    ) -> Unit,
    onAddFormField: (
        formName: String,
        label: String,
        fieldType: String,
        required: Boolean,
        minVal: Double?,
        maxVal: Double?,
        optionsCsv: String,
    ) -> Unit,
    onDeleteFormField: (String) -> Unit,
    onRecordConsent: (participantAlias: String, purpose: String, isGranted: Boolean) -> Unit,
    onSubmitAppeal: (participantAlias: String, category: String, description: String) -> Unit,
    onAdvanceAppealStatus: (appealId: String, nextStatus: String) -> Unit,
    onRegisterDocument: (
        title: String,
        docType: String,
        phase: String,
        sizeKb: Int,
        cachedOffline: Boolean,
    ) -> Unit,
    onSetSyncMode: (SyncMode) -> Unit,
    onSetConflictPolicy: (ConflictPolicy) -> Unit,
    onTriggerSync: (Boolean, Boolean) -> Unit,
    onSimulateConflict: () -> Unit,
    onClearSyncedOutbox: () -> Unit,
    onToggleDocCache: (String, Boolean) -> Unit,
    onOpenXlsxPicker: () -> Unit,
) {
    var activeSubSection by remember { mutableStateOf(FieldSubSection.CAPTURA) }
    var showAddFieldDialog by remember { mutableStateOf(false) }
    var showAddDocDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!hasActiveOrg) {
            item {
                SendaCard(containerColor = AmberSoft) {
                    Text(
                        text = "Primero crea una Organización en la pestaña 'Impacto' para habilitar formularios, portal, documentos y cola Outbox aislados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberAlert,
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FieldSubSection.entries.forEach { sub ->
                    val selected = sub == activeSubSection
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeSubSection = sub }
                            .testTag("field_sub_${sub.name.lowercase()}"),
                    ) {
                        Text(
                            text = sub.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        when (activeSubSection) {
            FieldSubSection.CAPTURA -> {
                item {
                    DynamicCaptureSection(
                        hasActiveOrg = hasActiveOrg,
                        isOfflineMode = isOfflineMode,
                        indicators = indicators,
                        formFields = formFields,
                        onOpenAddField = { showAddFieldDialog = true },
                        onOpenXlsxPicker = onOpenXlsxPicker,
                        onDeleteField = onDeleteFormField,
                        onSubmit = onSubmitRecord,
                    )
                }
                item {
                    Text(
                        text = "Registros en SSOT Local (${fieldRecords.size})",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (fieldRecords.isEmpty()) {
                    item {
                        SendaCard {
                            Text(
                                text = "Aún no hay registros capturados. Completa un formulario para escribir en Room SSOT y encolar en Outbox.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(fieldRecords, key = { it.id }) { rec ->
                        FieldRecordCard(rec = rec, maskName = maskName)
                    }
                }
            }

            FieldSubSection.OUTBOX -> {
                item {
                    SyncEngineSection(
                        hasActiveOrg = hasActiveOrg,
                        isOfflineMode = isOfflineMode,
                        isSyncing = isSyncing,
                        syncMode = syncMode,
                        conflictPolicy = conflictPolicy,
                        outboxItems = outboxItems,
                        onSetSyncMode = onSetSyncMode,
                        onSetConflictPolicy = onSetConflictPolicy,
                        onTriggerSync = onTriggerSync,
                        onSimulateConflict = onSimulateConflict,
                        onClearSynced = onClearSyncedOutbox,
                    )
                }
                if (outboxItems.isEmpty()) {
                    item {
                        SendaCard {
                            Text(
                                text = "Cola Outbox vacía. Cada captura offline o gasto registrado crea una operación con ID único (UUIDv4).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(outboxItems, key = { it.idempotencyKey }) { item ->
                        OutboxItemCard(item = item)
                    }
                }
            }

            FieldSubSection.PORTAL -> {
                item {
                    BeneficiaryPortalSection(
                        hasActiveOrg = hasActiveOrg,
                        records = fieldRecords.filter { it.isFromBeneficiaryPortal },
                        consents = consents,
                        appeals = appeals,
                        maskName = maskName,
                        onRecordConsent = onRecordConsent,
                        onSubmitAppeal = onSubmitAppeal,
                        onAdvanceAppealStatus = onAdvanceAppealStatus,
                        onSubmitPortalRequest = { name, community, notes ->
                            onSubmitRecord(
                                "Portal Autogestión Beneficiario",
                                name,
                                community,
                                0,
                                0,
                                1.0,
                                null,
                                notes,
                                true,
                                true,
                            )
                        },
                    )
                }
            }

            FieldSubSection.DOCUMENTOS -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionHeader(
                                eyebrow = "Repositorio Centralizado (#5)",
                                title = "Evidencias y Actas",
                                subtitle = "Registro documental con SHA-256 y fijación offline.",
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = onOpenXlsxPicker,
                                modifier = Modifier.testTag("open_xlsx_docs_btn"),
                            ) {
                                Icon(Icons.Filled.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(".xlsx")
                            }
                            Button(
                                onClick = { showAddDocDialog = true },
                                enabled = hasActiveOrg,
                                modifier = Modifier.testTag("open_add_doc_btn"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Doc")
                            }
                        }
                    }
                }
                if (documents.isEmpty()) {
                    item {
                        SendaCard {
                            Text(
                                text = "Sin documentos registrados. Pulsa '+ Doc' para anexar un acta, certificado o manual al repositorio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(documents, key = { it.id }) { doc ->
                        SendaCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(text = doc.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${doc.docType} · ${doc.sizeKb} KB · ${doc.phase}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = doc.sha256Short,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onToggleDocCache(doc.id, doc.cachedOffline) },
                                    modifier = Modifier.testTag("toggle_doc_${doc.id}"),
                                ) {
                                    Icon(
                                        imageVector = if (doc.cachedOffline) Icons.Filled.OfflinePin else Icons.Filled.CloudDownload,
                                        contentDescription = "Caché offline",
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (doc.cachedOffline) "Offline" else "Fijar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddFieldDialog) {
        AddDynamicFieldDialog(
            existingFormNames = formFields.map { it.formName }.distinct(),
            onDismiss = { showAddFieldDialog = false },
            onConfirm = { formName, label, type, required, minV, maxV, optionsCsv ->
                onAddFormField(formName, label, type, required, minV, maxV, optionsCsv)
                showAddFieldDialog = false
            },
        )
    }

    if (showAddDocDialog) {
        AddDocumentDialog(
            onDismiss = { showAddDocDialog = false },
            onConfirm = { title, docType, phase, sizeKb, cached ->
                onRegisterDocument(title, docType, phase, sizeKb, cached)
                showAddDocDialog = false
            },
        )
    }
}

@Composable
private fun DynamicCaptureSection(
    hasActiveOrg: Boolean,
    isOfflineMode: Boolean,
    indicators: List<IndicatorEntity>,
    formFields: List<DynamicFormFieldEntity>,
    onOpenAddField: () -> Unit,
    onOpenXlsxPicker: () -> Unit,
    onDeleteField: (String) -> Unit,
    onSubmit: (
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
    ) -> Unit,
) {
    val formNames = remember(formFields) { formFields.map { it.formName }.distinct() }
    var selectedForm by remember(formNames) { mutableStateOf(formNames.firstOrNull() ?: "") }
    if (selectedForm !in formNames && formNames.isNotEmpty()) {
        selectedForm = formNames.first()
    }

    var beneficiaryName by remember { mutableStateOf("") }
    var community by remember { mutableStateOf("") }
    var needText by remember { mutableStateOf("") }
    var barrierText by remember { mutableStateOf("") }
    var numericMetricText by remember { mutableStateOf("") }
    var selectedIndicatorId by remember { mutableStateOf<String?>(null) }
    var consentChecked by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val dynamicAnswers = remember { mutableStateMapOf<String, String>() }
    val activeSchemaFields = formFields.filter { it.formName == selectedForm }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(
                    eyebrow = "Captura Offline-First (#5, #7, #10)",
                    title = "Formularios Dinámicos",
                    subtitle = if (isOfflineMode) {
                        "Sin cobertura: las capturas se guardan en Room SSOT y entran en cola Outbox."
                    } else {
                        "Conectado: escrituras locales listas para Push idempotente."
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onOpenXlsxPicker,
                    modifier = Modifier.testTag("open_xlsx_capture_btn"),
                ) {
                    Icon(Icons.Filled.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(".xlsx")
                }
                Button(
                    onClick = onOpenAddField,
                    enabled = hasActiveOrg,
                    modifier = Modifier.testTag("add_custom_field_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Campo")
                }
            }
        }

        if (formNames.isEmpty()) {
            SendaCard {
                Text(
                    text = "No has diseñado formularios aún. Pulsa '+ Campo' para crear tu primer formulario personalizado (nombre de formulario, tipo de campo y reglas min/max).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                formNames.forEach { formName ->
                    FilterChip(
                        selected = selectedForm == formName,
                        onClick = { selectedForm = formName; validationError = null },
                        label = { Text(formName) },
                    )
                }
            }

            SendaCard {
                Text(
                    text = "Formulario: $selectedForm (${activeSchemaFields.size} campos)",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = beneficiaryName,
                    onValueChange = { beneficiaryName = it; validationError = null },
                    label = { Text("Titular / Participante *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("field_beneficiary_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = community,
                    onValueChange = { community = it; validationError = null },
                    label = { Text("Comunidad / Zona *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("field_community_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = needText,
                        onValueChange = { needText = it; validationError = null },
                        label = { Text("Necesidad (0-100) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("field_need_input"),
                    )
                    OutlinedTextField(
                        value = barrierText,
                        onValueChange = { barrierText = it; validationError = null },
                        label = { Text("Barreras (0-100) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("field_barrier_input"),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = numericMetricText,
                    onValueChange = { numericMetricText = it; validationError = null },
                    label = { Text("Valor métrica cuantitativa *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("field_value_input"),
                )

                if (indicators.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Vincular a indicador (opcional):", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        indicators.forEach { ind ->
                            FilterChip(
                                selected = selectedIndicatorId == ind.id,
                                onClick = {
                                    selectedIndicatorId = if (selectedIndicatorId == ind.id) null else ind.id
                                },
                                label = { Text(ind.name.take(22)) },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                activeSchemaFields.forEach { field ->
                    val currentAns = dynamicAnswers[field.id] ?: ""
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            when (field.fieldType) {
                                "SELECT" -> {
                                    val opts = field.optionsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                    Text(
                                        text = "${field.label}${if (field.required) " *" else ""}",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        opts.forEach { opt ->
                                            FilterChip(
                                                selected = currentAns == opt,
                                                onClick = { dynamicAnswers[field.id] = opt; validationError = null },
                                                label = { Text(opt) },
                                            )
                                        }
                                    }
                                }
                                "BOOLEAN" -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = currentAns == "Sí",
                                            onCheckedChange = {
                                                dynamicAnswers[field.id] = if (it) "Sí" else "No"
                                            },
                                        )
                                        Text("${field.label}${if (field.required) " *" else ""}")
                                    }
                                }
                                else -> {
                                    OutlinedTextField(
                                        value = currentAns,
                                        onValueChange = { dynamicAnswers[field.id] = it; validationError = null },
                                        label = { Text("${field.label}${if (field.required) " *" else ""}") },
                                        supportingText = { Text(field.validationHint) },
                                        keyboardOptions = if (field.fieldType == "NUMBER") {
                                            KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                        } else {
                                            KeyboardOptions.Default
                                        },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteField(field.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Eliminar campo",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = consentChecked,
                        onCheckedChange = { consentChecked = it; validationError = null },
                        modifier = Modifier.testTag("field_consent_checkbox"),
                    )
                    Text(
                        text = "Consentimiento informado verificado (GDPR Art. 6)",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                if (validationError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusBadge(
                        text = validationError!!,
                        backgroundColor = SoftTerracotta,
                        contentColor = WarmTerracotta,
                        icon = Icons.Filled.WarningAmber,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val need = needText.toIntOrNull()
                        val barrier = barrierText.toIntOrNull()
                        val metric = numericMetricText.toDoubleOrNull()
                        var dynamicErr: String? = null
                        for (f in activeSchemaFields) {
                            val ans = dynamicAnswers[f.id]?.trim().orEmpty()
                            if (f.required && ans.isEmpty()) {
                                dynamicErr = "Campo obligatorio vacío: ${f.label}"
                                break
                            }
                            if (f.fieldType == "NUMBER" && ans.isNotEmpty()) {
                                val v = ans.toDoubleOrNull()
                                if (v == null) {
                                    dynamicErr = "'${f.label}' debe ser numérico."
                                    break
                                }
                                if (f.minVal != null && v < f.minVal) {
                                    dynamicErr = "'${f.label}' mínimo permitido: ${f.minVal}"
                                    break
                                }
                                if (f.maxVal != null && v > f.maxVal) {
                                    dynamicErr = "'${f.label}' máximo permitido: ${f.maxVal}"
                                    break
                                }
                            }
                        }

                        when {
                            beneficiaryName.trim().length < 3 ->
                                validationError = "Nombre obligatorio (mín. 3 caracteres)."
                            community.isBlank() ->
                                validationError = "Comunidad / zona obligatoria."
                            need == null || need !in 0..100 ->
                                validationError = "Necesidad debe estar entre 0 y 100."
                            barrier == null || barrier !in 0..100 ->
                                validationError = "Barreras debe estar entre 0 y 100."
                            metric == null ->
                                validationError = "Ingresa un valor numérico válido."
                            !consentChecked ->
                                validationError = "Bloqueo GDPR: requiere consentimiento informado."
                            dynamicErr != null ->
                                validationError = dynamicErr
                            else -> {
                                val summaryNotes = activeSchemaFields.joinToString(" | ") { f ->
                                    "${f.label}: ${dynamicAnswers[f.id].orEmpty().ifBlank { "-" }}"
                                }
                                onSubmit(
                                    selectedForm,
                                    beneficiaryName,
                                    community,
                                    need,
                                    barrier,
                                    metric,
                                    selectedIndicatorId,
                                    summaryNotes,
                                    true,
                                    false,
                                )
                                beneficiaryName = ""
                                community = ""
                                needText = ""
                                barrierText = ""
                                numericMetricText = ""
                                consentChecked = false
                                dynamicAnswers.clear()
                            }
                        }
                    },
                    enabled = hasActiveOrg,
                    modifier = Modifier.fillMaxWidth().testTag("submit_field_record_btn"),
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar en Room SSOT + Encolar Outbox")
                }
            }
        }
    }
}

@Composable
internal fun FieldRecordCard(
    rec: FieldRecordEntity,
    maskName: (String) -> String,
) {
    SendaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = maskName(rec.beneficiaryName), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${rec.community} · ${rec.formName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SyncStatusChip(status = rec.syncStatus)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Valor: ${rec.recordedValue} · Necesidad: ${rec.needScore}/100 · Barreras: ${rec.barrierScore}/100",
            style = MaterialTheme.typography.bodySmall,
        )
        if (rec.notes.isNotBlank()) {
            Text(text = rec.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            text = "Idempotency UUID: ${rec.id}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
