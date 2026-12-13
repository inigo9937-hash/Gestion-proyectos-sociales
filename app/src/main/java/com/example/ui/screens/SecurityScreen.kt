package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AuditLogEntity
import com.example.data.SecurityControlEntity
import com.example.data.UserRole
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SoftTerracotta
import com.example.ui.theme.WarmTerracotta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SecuritySheetDialog(
    activeRole: UserRole,
    mfaVerified: Boolean,
    controls: List<SecurityControlEntity>,
    auditLogs: List<AuditLogEntity>,
    onSelectRole: (UserRole) -> Unit,
    onVerifyMfa: (String) -> Boolean,
    onLockMfa: () -> Unit,
    onToggleControl: (String, Boolean) -> Unit,
    onAddCustomControl: (
        standard: String,
        controlCode: String,
        title: String,
        detail: String,
        ownerRole: String,
        evidenceRef: String,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Seguridad, Roles RBAC y MFA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${activeRole.label} · ${if (mfaVerified) "MFA activo" else "PII enmascarada"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_security_dialog_btn")) {
                            Icon(Icons.Filled.Close, contentDescription = "Cerrar seguridad")
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                SecurityScreen(
                    activeRole = activeRole,
                    mfaVerified = mfaVerified,
                    controls = controls,
                    auditLogs = auditLogs,
                    onSelectRole = onSelectRole,
                    onVerifyMfa = onVerifyMfa,
                    onLockMfa = onLockMfa,
                    onToggleControl = onToggleControl,
                    onAddCustomControl = onAddCustomControl,
                )
            }
        }
    }
}

@Composable
fun SecurityScreen(
    activeRole: UserRole,
    mfaVerified: Boolean,
    controls: List<SecurityControlEntity>,
    auditLogs: List<AuditLogEntity>,
    onSelectRole: (UserRole) -> Unit,
    onVerifyMfa: (String) -> Boolean,
    onLockMfa: () -> Unit,
    onToggleControl: (String, Boolean) -> Unit,
    onAddCustomControl: (
        standard: String,
        controlCode: String,
        title: String,
        detail: String,
        ownerRole: String,
        evidenceRef: String,
    ) -> Unit,
) {
    var showMfaDialog by remember { mutableStateOf(false) }
    var showAddControlDialog by remember { mutableStateOf(false) }
    var onPremiseDeployment by remember { mutableStateOf(false) }

    val implementedCount = controls.count { it.isEnabled }
    val readiness = if (controls.isNotEmpty()) implementedCount.toFloat() / controls.size else 0f
    val readinessPct = (readiness * 100).roundToInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionHeader(
                eyebrow = "Seguridad, Privacidad y Cumplimiento (#9)",
                title = "Gobernanza, RBAC y Cifrado E2E",
                subtitle = "Evalúa la lista técnica de verificación (9.1–9.7), simula los 5 roles RBAC y desbloquea PII mediante MFA.",
            )
        }

        // RBAC & MFA Card
        item {
            SendaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Control de Acceso RBAC en Vivo", style = MaterialTheme.typography.titleMedium)
                    }
                    StatusBadge(
                        text = if (mfaVerified) "MFA Verificado" else "PII Enmascarada",
                        backgroundColor = if (mfaVerified) EmeraldSoft else AmberSoft,
                        contentColor = if (mfaVerified) EmeraldVerified else AmberAlert,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UserRole.entries.forEach { role ->
                        FilterChip(
                            selected = activeRole == role,
                            onClick = { onSelectRole(role) },
                            label = { Text(role.label) },
                            modifier = Modifier.testTag("rbac_role_${role.name.lowercase()}"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Permisos → Indicadores: ${if (activeRole.canEditIndicators) "Sí" else "Lectura"} · " +
                        "Registrar gasto: ${if (activeRole.canRegisterExpense) "Sí" else "No"} · " +
                        "Aprobar finanzas: ${if (activeRole.canApproveFinance) "Sí" else "No"} · " +
                        "PII con MFA: ${if (activeRole.canViewPiiWithMfa) "Sí" else "No"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { if (mfaVerified) onLockMfa() else showMfaDialog = true },
                    enabled = activeRole.canViewPiiWithMfa,
                    modifier = Modifier.fillMaxWidth().testTag("mfa_action_btn"),
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (mfaVerified) "Bloquear PII" else "Verificar MFA (6 dígitos)")
                }
            }
        }

        // E2E Encryption + Local vs Cloud Deployment Selector
        item {
            SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EnhancedEncryption, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Topología de Despliegue (Local vs. Nube)", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !onPremiseDeployment,
                        onClick = { onPremiseDeployment = false },
                        leadingIcon = { Icon(Icons.Filled.CloudQueue, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Nube Soberana") },
                    )
                    FilterChip(
                        selected = onPremiseDeployment,
                        onClick = { onPremiseDeployment = true },
                        leadingIcon = { Icon(Icons.Filled.Dns, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Servidor Local") },
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (onPremiseDeployment) {
                        "Despliegue Local (On-Premise): base cifrada en servidor físico de la ONG + VPN WireGuard/mTLS + copias air-gapped."
                    } else {
                        "Nube Soberana: alta disponibilidad, claves CMEK/HSM, TLS 1.3 y controles SOC 2 Type II / ISO 27001 / GDPR / HIPAA."
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        // Compliance Checklist Readiness
        item {
            SendaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Lista Técnica de Verificación", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(
                            text = "$readinessPct% ($implementedCount/${controls.size})",
                            backgroundColor = if (readinessPct == 100) EmeraldSoft else SoftTerracotta,
                            contentColor = if (readinessPct == 100) EmeraldVerified else WarmTerracotta,
                        )
                        OutlinedButton(
                            onClick = { showAddControlDialog = true },
                            modifier = Modifier.testTag("add_security_control_btn"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Añadir control", modifier = Modifier.size(15.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { readiness }, modifier = Modifier.fillMaxWidth().height(8.dp))
            }
        }

        items(controls, key = { it.id }) { ctrl ->
            SendaCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Checkbox(
                        checked = ctrl.isEnabled,
                        onCheckedChange = { onToggleControl(ctrl.id, ctrl.isEnabled) },
                        modifier = Modifier.testTag("sec_check_${ctrl.id}"),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(
                                text = ctrl.standard,
                                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = ctrl.controlCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = ctrl.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = ctrl.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Responsable: ${ctrl.ownerRole} · Evidencia: ${ctrl.evidenceRef}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        // Immutable Audit Trail
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Registro de Auditoría Inmutable (${auditLogs.size})", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (auditLogs.isEmpty()) {
            item {
                SendaCard {
                    Text(
                        text = "Sin eventos aún. Cada acción en la organización activa quedará registrada aquí de forma inmutable.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(auditLogs, key = { it.id }) { log ->
                val fmt = remember { SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()) }
                SendaCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = log.action,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = fmt.format(Date(log.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "${log.actor} (${log.role})", style = MaterialTheme.typography.bodySmall)
                    Text(text = log.target, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Hash integridad: ${log.integrityHash}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
    }

    if (showMfaDialog) {
        MfaVerificationDialog(
            onDismiss = { showMfaDialog = false },
            onVerify = { code ->
                if (onVerifyMfa(code)) {
                    showMfaDialog = false
                    true
                } else {
                    false
                }
            },
        )
    }

    if (showAddControlDialog) {
        AddSecurityControlDialog(
            onDismiss = { showAddControlDialog = false },
            onConfirm = { std, code, title, detail, ownerRole, evidenceRef ->
                onAddCustomControl(std, code, title, detail, ownerRole, evidenceRef)
                showAddControlDialog = false
            },
        )
    }
}

@Composable
private fun MfaVerificationDialog(
    onDismiss: () -> Unit,
    onVerify: (String) -> Boolean,
) {
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Autenticación Multifactor (MFA)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ingresa un código TOTP de 6 dígitos para simular la verificación MFA y desbloquear PII.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { if (it.length <= 6) code = it; error = false },
                    label = { Text("Código de 6 dígitos") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = error,
                    singleLine = true,
                    modifier = Modifier.testTag("mfa_code_input"),
                )
                if (error) {
                    Text(
                        text = "Debe contener exactamente 6 dígitos numéricos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (!onVerify(code)) error = true },
                modifier = Modifier.testTag("mfa_confirm_btn"),
            ) {
                Text("Desbloquear PII")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

@Composable
private fun AddSecurityControlDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String) -> Unit,
) {
    var standard by remember { mutableStateOf("GDPR") }
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var ownerRole by remember { mutableStateOf("") }
    var evidenceRef by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir Control de Cumplimiento") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("GDPR", "HIPAA", "SOC 2 Type II", "ISO 27001").forEach { std ->
                        FilterChip(selected = standard == std, onClick = { standard = std }, label = { Text(std) })
                    }
                }
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Artículo / Código *") }, singleLine = true)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nombre del control *") }, singleLine = true)
                OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Detalle técnico *") })
                OutlinedTextField(value = ownerRole, onValueChange = { ownerRole = it }, label = { Text("Rol responsable *") }, singleLine = true)
                OutlinedTextField(value = evidenceRef, onValueChange = { evidenceRef = it }, label = { Text("Evidencia requerida *") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank() && title.isNotBlank() && detail.isNotBlank() &&
                        ownerRole.isNotBlank() && evidenceRef.isNotBlank()
                    ) {
                        onConfirm(standard, code, title, detail, ownerRole, evidenceRef)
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
