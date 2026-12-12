package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppealEntity
import com.example.data.ConflictPolicy
import com.example.data.ConsentEntity
import com.example.data.FieldRecordEntity
import com.example.data.SyncMode
import com.example.data.SyncOutboxEntity
import com.example.data.SyncStatus
import com.example.ui.components.KeyMetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.SyncStatusChip
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified

@Composable
internal fun SyncEngineSection(
    hasActiveOrg: Boolean,
    isOfflineMode: Boolean,
    isSyncing: Boolean,
    syncMode: SyncMode,
    conflictPolicy: ConflictPolicy,
    outboxItems: List<SyncOutboxEntity>,
    onSetSyncMode: (SyncMode) -> Unit,
    onSetConflictPolicy: (ConflictPolicy) -> Unit,
    onTriggerSync: (Boolean, Boolean) -> Unit,
    onSimulateConflict: () -> Unit,
    onClearSynced: () -> Unit,
) {
    val pendingItems = remember(outboxItems) { outboxItems.filter { it.status != SyncStatus.SYNCED } }
    val oldestPending = remember(pendingItems) { pendingItems.minByOrNull { it.clientTimestamp } }
    val oldestAgeLabel = remember(oldestPending) {
        if (oldestPending == null) {
            "Sin pendientes"
        } else {
            val sec = ((System.currentTimeMillis() - oldestPending.clientTimestamp) / 1000L).coerceAtLeast(0L)
            if (sec < 60L) "${sec}s" else "${sec / 60L}m ${sec % 60L}s"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Arquitectura Offline-First (#7 y #8)",
            title = "Motor de Sincronización e Idempotencia",
            subtitle = "Room SSOT, Outbox transaccional con UUIDv4, backoff exponencial 5xx, rechazo 4xx y resolución por tipo de dato (8.4).",
        )

        SendaCard {
            Image(
                painter = painterResource(id = R.drawable.img_offline_sync),
                contentDescription = "Arquitectura offline-first",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(MaterialTheme.shapes.small),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KeyMetricPill(
                    label = "Operaciones pendientes",
                    value = pendingItems.size.toString(),
                    modifier = Modifier.weight(1f),
                )
                KeyMetricPill(
                    label = "Antigüedad op. más vieja",
                    value = oldestAgeLabel,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Estrategia de Sincronización", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SyncMode.entries.forEach { mode ->
                    FilterChip(
                        selected = syncMode == mode,
                        onClick = { onSetSyncMode(mode) },
                        label = { Text(mode.label) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Política de Resolución de Conflictos", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ConflictPolicy.entries.forEach { pol ->
                    FilterChip(
                        selected = conflictPolicy == pol,
                        onClick = { onSetConflictPolicy(pol) },
                        label = { Text(pol.label) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onTriggerSync(false, false) },
                enabled = hasActiveOrg && !isSyncing,
                modifier = Modifier.fillMaxWidth().testTag("sync_now_btn"),
            ) {
                Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSyncing) "Sincronizando..." else if (isOfflineMode) "Offline (Activa Online arriba)" else "Sincronizar Ahora")
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onTriggerSync(true, false) },
                    enabled = hasActiveOrg && !isSyncing,
                    modifier = Modifier.weight(1f).testTag("simulate_backoff_btn"),
                ) {
                    Text("Fallo 5xx")
                }
                OutlinedButton(
                    onClick = { onTriggerSync(false, true) },
                    enabled = hasActiveOrg && !isSyncing,
                    modifier = Modifier.weight(1f).testTag("simulate_4xx_btn"),
                ) {
                    Text("Error 4xx")
                }
                OutlinedButton(
                    onClick = onSimulateConflict,
                    enabled = hasActiveOrg && !isSyncing,
                    modifier = Modifier.weight(1f).testTag("simulate_conflict_btn"),
                ) {
                    Text("Conflicto")
                }
            }
            TextButton(onClick = onClearSynced, modifier = Modifier.align(Alignment.End)) {
                Text("Limpiar ya sincronizados")
            }
        }
    }
}

@Composable
internal fun OutboxItemCard(item: SyncOutboxEntity) {
    SendaCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${item.entityType} · ${item.dataTypePolicyKey} · v${item.version}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            SyncStatusChip(status = item.status)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = item.summary, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = item.resolutionNote, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "UUID: ${item.idempotencyKey} · Reintentos: ${item.retryCount} · Backoff: ${item.nextRetryDelaySec}s",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun BeneficiaryPortalSection(
    hasActiveOrg: Boolean,
    records: List<FieldRecordEntity>,
    consents: List<ConsentEntity>,
    appeals: List<AppealEntity>,
    maskName: (String) -> String,
    onRecordConsent: (participantAlias: String, purpose: String, isGranted: Boolean) -> Unit,
    onSubmitAppeal: (participantAlias: String, category: String, description: String) -> Unit,
    onAdvanceAppealStatus: (appealId: String, nextStatus: String) -> Unit,
    onSubmitPortalRequest: (String, String, String) -> Unit,
) {
    var consentAlias by remember { mutableStateOf("") }
    var consentPurpose by remember { mutableStateOf("") }

    var appealAlias by remember { mutableStateOf("") }
    var appealCategory by remember { mutableStateOf("APELACION") }
    var appealDesc by remember { mutableStateOf("") }

    var citizenName by remember { mutableStateOf("") }
    var community by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Portal de Autogestión y Derechos (#5, #9)",
            title = "Consentimientos, Apelaciones y Autogestión",
            subtitle = "Consentimiento granular revocable, canal de apelaciones/ARCO (SLA 15 días) y envíos directos del participante.",
        )

        // 1. Consent Management
        SendaCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Consentimientos Granulares (GDPR / Derechos)", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = consentAlias,
                onValueChange = { consentAlias = it },
                label = { Text("Alias o código participante *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("consent_alias_input"),
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = consentPurpose,
                onValueChange = { consentPurpose = it },
                label = { Text("Finalidad específica (ej. Seguimiento social) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("consent_purpose_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (consentAlias.isNotBlank() && consentPurpose.isNotBlank()) {
                            onRecordConsent(consentAlias, consentPurpose, true)
                            consentAlias = ""
                            consentPurpose = ""
                        }
                    },
                    enabled = hasActiveOrg,
                    modifier = Modifier.weight(1f).testTag("grant_consent_btn"),
                ) {
                    Text("Otorgar")
                }
                OutlinedButton(
                    onClick = {
                        if (consentAlias.isNotBlank() && consentPurpose.isNotBlank()) {
                            onRecordConsent(consentAlias, consentPurpose, false)
                            consentAlias = ""
                            consentPurpose = ""
                        }
                    },
                    enabled = hasActiveOrg,
                    modifier = Modifier.weight(1f).testTag("revoke_consent_btn"),
                ) {
                    Text("Revocar")
                }
            }
            if (consents.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                consents.forEach { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "${maskName(c.participantAlias)} · ${c.purpose}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Versión aviso: ${c.policyVersion}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(
                                text = if (c.isGranted) "Otorgado" else "Revocado",
                                backgroundColor = if (c.isGranted) EmeraldSoft else CrimsonSoft,
                                contentColor = if (c.isGranted) EmeraldVerified else CrimsonError,
                            )
                            TextButton(onClick = { onRecordConsent(c.participantAlias, c.purpose, !c.isGranted) }) {
                                Text(if (c.isGranted) "Revocar" else "Reactivar")
                            }
                        }
                    }
                }
            }
        }

        // 2. Appeals & ARCO Rights
        SendaCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Apelaciones, Quejas y Derechos ARCO", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("APELACION", "QUEJA", "DERECHOS_ARCO").forEach { cat ->
                    FilterChip(
                        selected = appealCategory == cat,
                        onClick = { appealCategory = cat },
                        label = { Text(cat) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = appealAlias,
                onValueChange = { appealAlias = it },
                label = { Text("Alias o código participante *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("appeal_alias_input"),
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = appealDesc,
                onValueChange = { appealDesc = it },
                label = { Text("Detalle de la solicitud o apelación *") },
                modifier = Modifier.fillMaxWidth().testTag("appeal_desc_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (appealAlias.isNotBlank() && appealDesc.isNotBlank()) {
                        onSubmitAppeal(appealAlias, appealCategory, appealDesc)
                        appealAlias = ""
                        appealDesc = ""
                    }
                },
                enabled = hasActiveOrg,
                modifier = Modifier.fillMaxWidth().testTag("submit_appeal_btn"),
            ) {
                Text("Registrar Solicitud (SLA 15 días)")
            }
            if (appeals.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                appeals.forEach { ap ->
                    val nextStatus = when (ap.status) {
                        "ABIERTA" -> "EN_REVISION"
                        "EN_REVISION" -> "RESUELTA"
                        else -> null
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "${ap.category} · ${maskName(ap.participantAlias)}", style = MaterialTheme.typography.titleSmall)
                            Text(text = ap.description, style = MaterialTheme.typography.bodySmall)
                            Text(text = "SLA: ${ap.slaDeadlineDays} días", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusBadge(
                                text = ap.status,
                                backgroundColor = if (ap.status == "RESUELTA") EmeraldSoft else AmberSoft,
                                contentColor = if (ap.status == "RESUELTA") EmeraldVerified else AmberAlert,
                            )
                            if (nextStatus != null) {
                                TextButton(onClick = { onAdvanceAppealStatus(ap.id, nextStatus) }) {
                                    Text("Pasar a $nextStatus")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Direct Self-Service Submissions
        SendaCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Autogestión Directa del Participante", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = citizenName,
                onValueChange = { citizenName = it },
                label = { Text("Nombre o código de hogar *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("portal_name_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = community,
                onValueChange = { community = it },
                label = { Text("Comunidad *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Reporte, cambio de contacto o consulta *") },
                modifier = Modifier.fillMaxWidth().testTag("portal_message_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (citizenName.trim().length >= 3 && community.isNotBlank() && message.trim().length >= 3) {
                        onSubmitPortalRequest(citizenName, community, message)
                        citizenName = ""
                        community = ""
                        message = ""
                    }
                },
                enabled = hasActiveOrg,
                modifier = Modifier.fillMaxWidth().testTag("portal_submit_btn"),
            ) {
                Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Registrar en Portal Local")
            }
        }

        records.forEach { rec ->
            FieldRecordCard(rec = rec, maskName = maskName)
        }
    }
}

@Composable
internal fun AddDynamicFieldDialog(
    existingFormNames: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Boolean, Double?, Double?, String) -> Unit,
) {
    var formName by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("TEXT") }
    var required by remember { mutableStateOf(true) }
    var minText by remember { mutableStateOf("") }
    var maxText by remember { mutableStateOf("") }
    var optionsCsv by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Diseñar Campo Dinámico") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (existingFormNames.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        existingFormNames.forEach { fn ->
                            FilterChip(selected = formName == fn, onClick = { formName = fn }, label = { Text(fn) })
                        }
                    }
                }
                OutlinedTextField(
                    value = formName,
                    onValueChange = { formName = it },
                    label = { Text("Nombre del formulario *") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Etiqueta del campo *") },
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("TEXT", "NUMBER", "SELECT", "BOOLEAN").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                if (type == "NUMBER") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minText,
                            onValueChange = { minText = it },
                            label = { Text("Mín") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = maxText,
                            onValueChange = { maxText = it },
                            label = { Text("Máx") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (type == "SELECT") {
                    OutlinedTextField(
                        value = optionsCsv,
                        onValueChange = { optionsCsv = it },
                        label = { Text("Opciones separadas por coma *") },
                        singleLine = true,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = required, onCheckedChange = { required = it })
                    Text("Obligatorio en entrada")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (formName.isNotBlank() && label.isNotBlank()) {
                        onConfirm(
                            formName,
                            label,
                            type,
                            required,
                            if (type == "NUMBER") minText.toDoubleOrNull() else null,
                            if (type == "NUMBER") maxText.toDoubleOrNull() else null,
                            optionsCsv,
                        )
                    }
                },
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

@Composable
internal fun AddDocumentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int, Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var docType by remember { mutableStateOf("") }
    var phase by remember { mutableStateOf("Fase 1: Diagnóstico") }
    var sizeText by remember { mutableStateOf("") }
    var cachedOffline by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Documento") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del documento *") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = docType,
                    onValueChange = { docType = it },
                    label = { Text("Tipo (Acta, Certificado, Manual) *") },
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("Fase 1: Diagnóstico", "Fase 2: Despliegue", "Fase 3: Consolidación").forEach { ph ->
                        FilterChip(
                            selected = phase == ph,
                            onClick = { phase = ph },
                            label = { Text(ph.substringBefore(":")) },
                        )
                    }
                }
                OutlinedTextField(
                    value = sizeText,
                    onValueChange = { sizeText = it },
                    label = { Text("Tamaño estimado (KB) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = cachedOffline, onCheckedChange = { cachedOffline = it })
                    Text("Fijar en almacenamiento offline")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kb = sizeText.toIntOrNull()
                    if (title.isNotBlank() && docType.isNotBlank() && kb != null && kb > 0) {
                        onConfirm(title, docType, phase, kb, cachedOffline)
                    }
                },
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
