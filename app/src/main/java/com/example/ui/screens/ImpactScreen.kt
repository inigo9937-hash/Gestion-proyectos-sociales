package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EthicsFramework
import com.example.data.IndicatorEntity
import com.example.data.IndicatorType
import com.example.data.LogicalNodeEntity
import com.example.data.OrganizationEntity
import com.example.data.PolicyVersionEntity
import com.example.data.ProjectEntity
import com.example.ui.ImpactSubSection
import com.example.ui.components.EasyReadManualCard
import com.example.ui.components.KeyMetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SoftTerracotta
import com.example.ui.theme.WarmTerracotta
import kotlin.math.roundToInt

@Composable
fun ImpactScreen(
    organizations: List<OrganizationEntity>,
    activeOrgId: String?,
    projects: List<ProjectEntity>,
    selectedProjectId: String?,
    policyVersions: List<PolicyVersionEntity>,
    logicalNodes: List<LogicalNodeEntity>,
    indicators: List<IndicatorEntity>,
    fieldRecordCount: Int,
    outboxCount: Int,
    grantCount: Int,
    ethicsFramework: EthicsFramework,
    needWeight: Float,
    barrierWeight: Float,
    onSelectOrg: (String) -> Unit,
    onCreateOrg: (String, String, String) -> Unit,
    onSelectProject: (String) -> Unit,
    onCreateProject: (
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
    ) -> Unit,
    onCreateLogicalNode: (String, String, String?, String, String, String, String) -> Unit,
    onSelectEthics: (EthicsFramework) -> Unit,
    onWeightsChange: (Float, Float) -> Unit,
    onSavePolicyVersion: (Int, Double, String) -> Unit,
    onOpenXlsxPicker: () -> Unit,
    onOpenBundledWorkbook: () -> Unit,
) {
    var activeSubSection by remember { mutableStateOf(ImpactSubSection.ETICA) }
    var showCreateOrgDialog by remember { mutableStateOf(false) }
    var showCreateProjectDialog by remember { mutableStateOf(false) }
    var showCreateNodeDialog by remember { mutableStateOf(false) }

    val activeOrg = organizations.firstOrNull { it.id == activeOrgId } ?: organizations.firstOrNull()
    val selectedProject = projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()
    val projectIndicators = remember(indicators, selectedProject) {
        if (selectedProject == null) emptyList() else indicators.filter { it.projectId == selectedProject.id }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(MaterialTheme.shapes.large),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_field_hero),
                    contentDescription = "Ilustración plataforma social",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.15f), Color(0xFF082723).copy(alpha = 0.90f))
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Column {
                        StatusBadge(
                            text = if (activeOrg == null) "MULTI-ORGANIZACIÓN · SIN DATOS" else "ORG: ${activeOrg.name.uppercase()}",
                            backgroundColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = selectedProject?.name ?: if (activeOrg == null) "Crea una organización para comenzar" else "Crea un proyecto en ${activeOrg.name}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            text = if (selectedProject != null) {
                                "${selectedProject.code} · ${selectedProject.region} · Cobertura ${selectedProject.currentCoveragePct}% (piso ${selectedProject.coverageFloorPct}%)"
                            } else {
                                "Aislamiento multi-organización · Necesidad y barreras separadas"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                }
            }
        }

        // Libro de 18 hojas y carga Excel — visible arriba en portada
        item {
            SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Libro de Especificación (18 hojas)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Consulta todas las pestañas en tarjetas adaptadas al móvil o importa tus datos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onOpenBundledWorkbook,
                    modifier = Modifier.fillMaxWidth().testTag("open_bundled_portada_btn"),
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ver libro de 18 hojas en móvil")
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onOpenXlsxPicker,
                    modifier = Modifier.fillMaxWidth().testTag("open_xlsx_portada_btn"),
                ) {
                    Icon(Icons.Filled.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cargar otro Excel (.xlsx / .csv) o Pegar")
                }
            }
        }

        // Manual de instrucciones en Lectura Fácil en la portada
        item {
            EasyReadManualCard()
        }

        // Organization Selector & Creation (Spec 3.6)
        item {
            SendaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Apartment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Organización (${organizations.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedButton(
                        onClick = { showCreateOrgDialog = true },
                        modifier = Modifier.testTag("open_create_org_btn"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Org")
                    }
                }
                if (organizations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        organizations.forEach { org ->
                            FilterChip(
                                selected = org.id == activeOrg?.id,
                                onClick = { onSelectOrg(org.id) },
                                label = { Text("${org.name} (${org.sector})") },
                            )
                        }
                    }
                }
            }
        }

        // Project Portfolio Selector
        if (activeOrg != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Cartera de Proyectos (${projects.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { showCreateProjectDialog = true },
                            modifier = Modifier.testTag("open_create_project_btn"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nuevo Proyecto")
                        }
                    }
                    if (projects.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            projects.forEach { project ->
                                val isSelected = project.id == selectedProject?.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectProject(project.id) },
                                    label = { Text("${project.code} · ${project.name}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sub-section selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ImpactSubSection.entries.forEach { sub ->
                    val selected = sub == activeSubSection
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeSubSection = sub }
                            .testTag("impact_sub_${sub.name.lowercase()}"),
                    ) {
                        Text(
                            text = sub.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        when (activeSubSection) {
            ImpactSubSection.ETICA -> {
                item {
                    EthicsAndPolicySection(
                        hasOrg = activeOrg != null,
                        projects = projects,
                        policyVersions = policyVersions,
                        selectedFramework = ethicsFramework,
                        needWeight = needWeight,
                        barrierWeight = barrierWeight,
                        onSelectFramework = onSelectEthics,
                        onWeightsChange = onWeightsChange,
                        onSavePolicyVersion = onSavePolicyVersion,
                        onRequestCreateProject = { showCreateProjectDialog = true },
                    )
                }
            }

            ImpactSubSection.CAUSALIDAD -> {
                item {
                    CausalChainSection(
                        project = selectedProject,
                        logicalNodes = logicalNodes,
                        indicators = projectIndicators,
                    )
                }
            }

            ImpactSubSection.MARCO_LOGICO -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            SectionHeader(
                                eyebrow = "Modelo de Datos (#3)",
                                title = "Marco Lógico y Esquema E-R",
                                subtitle = "Jerarquía Meta → Propósito → Resultado → Actividad y supuestos.",
                            )
                        }
                        OutlinedButton(
                            onClick = { showCreateNodeDialog = true },
                            enabled = selectedProject != null,
                            modifier = Modifier.testTag("open_create_node_btn"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nodo")
                        }
                    }
                }
                if (logicalNodes.isEmpty()) {
                    item {
                        SendaCard {
                            Text(
                                text = if (selectedProject == null) {
                                    "Crea una organización y un proyecto para definir su Marco Lógico."
                                } else {
                                    "Sin nodos en '${selectedProject.name}'. Usa '+ Nodo' para añadir Meta, Propósito, Resultados, Actividades y Supuestos."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(logicalNodes, key = { it.id }) { node ->
                        LogicalNodeCard(node = node)
                    }
                }
                item {
                    EntityRelationshipSchemaCard(
                        orgCount = organizations.size,
                        projectCount = projects.size,
                        nodeCount = logicalNodes.size,
                        indicatorCount = indicators.size,
                        recordCount = fieldRecordCount,
                        outboxCount = outboxCount,
                        grantCount = grantCount,
                    )
                }
            }

            ImpactSubSection.REQUISITOS -> {
                item {
                    FunctionalCoverageSection(
                        orgCount = organizations.size,
                        projectCount = projects.size,
                        indicatorCount = indicators.size,
                        recordCount = fieldRecordCount,
                        grantCount = grantCount,
                    )
                }
            }
        }
    }

    if (showCreateOrgDialog) {
        CreateOrganizationDialog(
            onDismiss = { showCreateOrgDialog = false },
            onConfirm = { name, taxId, sector ->
                onCreateOrg(name, taxId, sector)
                showCreateOrgDialog = false
            },
        )
    }

    if (showCreateProjectDialog) {
        CreateProjectDialog(
            onDismiss = { showCreateProjectDialog = false },
            onConfirm = { code, name, region, sector, phase, diff, benef, need, barrier, cost, floor, cov, cap ->
                onCreateProject(code, name, region, sector, phase, diff, benef, need, barrier, cost, floor, cov, cap)
                showCreateProjectDialog = false
            },
        )
    }

    if (showCreateNodeDialog) {
        CreateLogicalNodeDialog(
            onDismiss = { showCreateNodeDialog = false },
            onConfirm = { level, code, parentCode, desc, verif, assum, status ->
                onCreateLogicalNode(level, code, parentCode, desc, verif, assum, status)
                showCreateNodeDialog = false
            },
        )
    }
}

@Composable
private fun EthicsAndPolicySection(
    hasOrg: Boolean,
    projects: List<ProjectEntity>,
    policyVersions: List<PolicyVersionEntity>,
    selectedFramework: EthicsFramework,
    needWeight: Float,
    barrierWeight: Float,
    onSelectFramework: (EthicsFramework) -> Unit,
    onWeightsChange: (Float, Float) -> Unit,
    onSavePolicyVersion: (Int, Double, String) -> Unit,
    onRequestCreateProject: () -> Unit,
) {
    var floorSlider by remember { mutableFloatStateOf(75f) }
    var capText by remember { mutableStateOf("250") }
    var policyReason by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Postura Ética y Priorización (#1)",
            title = "Política Explícita, Versionada y Auditable",
            subtitle = "Mide Necesidad y Barreras por separado con pisos de derechos no negociables.",
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EthicsFramework.entries.forEach { fw ->
                FilterChip(
                    selected = fw == selectedFramework,
                    onClick = { onSelectFramework(fw) },
                    label = { Text(fw.label) },
                    leadingIcon = { Icon(Icons.Filled.Balance, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }
        }

        SendaCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
            StatusBadge(
                text = "PISOS NO NEGOCIABLES: CONSENTIMIENTO · MINIMIZACIÓN · SALIDA · APELACIÓN",
                backgroundColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when (selectedFramework) {
                    EthicsFramework.RECOMMENDED ->
                        "Postura Recomendada: prioriza a los más difíciles en proporción a sus barreras, sujeto a piso de cobertura y revisión de comité si se supera el tope de costo marginal."
                    EthicsFramework.UTILITARIAN ->
                        "Utilitario: maximiza beneficio total por euro invertido (útil en pilotos acotados con plan explícito para los márgenes)."
                    EthicsFramework.EGALITARIAN ->
                        "Igualitario (Rawls): prioridad estricta al grupo peor situado para cerrar la brecha de cobertura."
                    EthicsFramework.LIBERTARIAN ->
                        "Libertario: autonomía de participantes/comunidades, consentimiento estricto y autogestión sin coerción."
                },
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Peso Necesidad (${(needWeight * 100).roundToInt()}%) vs. Barreras (${(barrierWeight * 100).roundToInt()}%)",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = barrierWeight,
                onValueChange = { b -> onWeightsChange((1f - b).coerceIn(0f, 1f), b) },
                valueRange = 0.1f..0.9f,
            )
            Text(
                text = "Piso mínimo de cobertura por grupo: ${floorSlider.roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = floorSlider,
                onValueChange = { floorSlider = it },
                valueRange = 20f..100f,
            )
            if (hasOrg) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = capText,
                        onValueChange = { capText = it },
                        label = { Text("Tope costo marginal (€)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = policyReason,
                        onValueChange = { policyReason = it },
                        label = { Text("Motivo del cambio *") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val cap = capText.toDoubleOrNull() ?: 250.0
                        if (policyReason.isNotBlank()) {
                            onSavePolicyVersion(floorSlider.roundToInt(), cap, policyReason)
                            policyReason = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_policy_version_btn"),
                ) {
                    Text("Versionar Política en Bitácora Ética")
                }
            }
        }

        if (!hasOrg) {
            SendaCard {
                Text(
                    text = "Crea primero una organización arriba para simular proyectos y versionar su política de priorización.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (projects.isEmpty()) {
            SendaCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sin proyectos aún. Añade proyectos con distintos puntajes de Necesidad y Barreras para ejecutar el simulador de impacto.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onRequestCreateProject, modifier = Modifier.fillMaxWidth()) {
                    Text("Crear Proyecto")
                }
            }
        } else {
            val activeCap = capText.toDoubleOrNull() ?: 250.0
            val floor = floorSlider.roundToInt()
            val maxCost = projects.maxOf { it.costPerBeneficiary }.coerceAtLeast(1.0)

            val ranked = projects.map { p ->
                val eff = ((1.0 - (p.costPerBeneficiary / (maxCost * 1.25))) * 100.0).coerceIn(5.0, 100.0)
                val gapBonus = (floor - p.currentCoveragePct).coerceAtLeast(0) * 0.5
                val score = when (selectedFramework) {
                    EthicsFramework.RECOMMENDED -> p.needScore * needWeight + p.barrierScore * barrierWeight + gapBonus
                    EthicsFramework.UTILITARIAN -> eff * 0.75 + p.needScore * 0.25
                    EthicsFramework.EGALITARIAN -> (p.needScore * 0.5 + p.barrierScore * 0.5) + gapBonus
                    EthicsFramework.LIBERTARIAN -> p.barrierScore * 0.6 + p.needScore * 0.4
                }
                p to score.roundToInt()
            }.sortedByDescending { it.second }

            Text(text = "Simulador de Priorización y Alertas de Piso", style = MaterialTheme.typography.titleMedium)
            ranked.forEachIndexed { idx, (p, pts) ->
                val belowFloor = p.currentCoveragePct < floor
                val overCap = p.costPerBeneficiary > activeCap
                SendaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "#${idx + 1} · ${p.code} ${p.name}", style = MaterialTheme.typography.titleMedium)
                            Text(text = "${p.region} · ${p.reachDifficulty}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusBadge("$pts pts", if (idx == 0) SoftTerracotta else EmeraldSoft, if (idx == 0) WarmTerracotta else EmeraldVerified)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        KeyMetricPill("Necesidad", "${p.needScore}/100", Modifier.weight(1f))
                        KeyMetricPill("Barreras", "${p.barrierScore}/100", Modifier.weight(1f))
                        KeyMetricPill("Cobertura", "${p.currentCoveragePct}%", Modifier.weight(1f))
                    }
                    if (belowFloor || overCap) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (belowFloor) {
                                StatusBadge("Bajo piso ($floor%)", CrimsonSoft, CrimsonError)
                            }
                            if (overCap) {
                                StatusBadge("Revisión comité (>€${activeCap.toInt()})", AmberSoft, AmberAlert)
                            }
                        }
                    }
                }
            }
        }

        if (policyVersions.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Bitácora de Decisiones Éticas (${policyVersions.size})", style = MaterialTheme.typography.titleMedium)
            }
            policyVersions.forEach { pv ->
                SendaCard {
                    Text(
                        text = "v${pv.versionNumber} · ${pv.framework.label} · Piso ${pv.coverageFloorPct}% · Tope €${pv.marginalCostCap.toInt()}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(text = "Motivo: ${pv.reason}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Aprobado por: ${pv.approvedBy}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun CausalChainSection(
    project: ProjectEntity?,
    logicalNodes: List<LogicalNodeEntity>,
    indicators: List<IndicatorEntity>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Teoría del Cambio (#2)",
            title = "Cadena de Causalidad y Proxies",
            subtitle = "Distingue Productos (entregados) de Resultados (cambio real) y compara proyectos en términos relativos.",
        )

        val stages = listOf(
            Triple("1. INSUMOS", "Recursos disponibles", indicators.filter { it.type == IndicatorType.INSUMO }),
            Triple("2. ACTIVIDADES", "Procesos ejecutados", indicators.filter { it.type == IndicatorType.PROCESO }),
            Triple("3. PRODUCTOS (Outputs)", "Control alto del proyecto", indicators.filter { it.type == IndicatorType.PRODUCTO }),
            Triple("4. RESULTADOS (Outcomes)", "Cambio en personas/sistemas", indicators.filter { it.type == IndicatorType.RESULTADO }),
            Triple("5. IMPACTO Y PROXIES", "Cambio durable 6–24m+", indicators.filter { it.type == IndicatorType.IMPACTO || it.type == IndicatorType.SOSTENIBILIDAD }),
        )

        stages.forEachIndexed { idx, (stage, sub, list) ->
            val isOutcome = idx >= 3
            SendaCard(
                containerColor = if (isOutcome) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = stage, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    StatusBadge("$sub (${list.size})", if (isOutcome) EmeraldSoft else MaterialTheme.colorScheme.surfaceVariant, if (isOutcome) EmeraldVerified else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (list.isEmpty()) {
                    Text(
                        text = if (project == null) "Selecciona o crea un proyecto." else "Sin indicadores registrados en este nivel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    list.forEach { ind ->
                        Text(
                            text = "• ${ind.name}: ${ind.currentValue.toInt()} / ${ind.targetValue.toInt()} ${ind.unit} (${if (ind.isActive) "Activo" else "Borrador"})",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (ind.proxyNote.isNotBlank()) {
                            Text(text = "  Proxy declarado: ${ind.proxyNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogicalNodeCard(node: LogicalNodeEntity) {
    var expanded by remember { mutableStateOf(true) }
    SendaCard(modifier = Modifier.clickable { expanded = !expanded }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge("${node.level} · ${node.code}", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                if (node.parentCode != null) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                    Text(text = "Padre: ${node.parentCode}", style = MaterialTheme.typography.labelMedium)
                }
            }
            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = "Expandir")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = node.description, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Verificación: ${node.verificationMeans}", style = MaterialTheme.typography.bodySmall)
                Text(text = "Supuesto (${node.assumptionStatus}): ${node.assumptions}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}

@Composable
private fun EntityRelationshipSchemaCard(
    orgCount: Int,
    projectCount: Int,
    nodeCount: Int,
    indicatorCount: Int,
    recordCount: Int,
    outboxCount: Int,
    grantCount: Int,
) {
    SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Schema, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Esquema E–R Multi-Organización (Room)", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(8.dp))
        listOf(
            "Organizacion [$orgCount] 1 ──< N Proyecto [$projectCount]",
            "Proyecto 1 ──< N NodoLogico [$nodeCount] (parent_id estricto)",
            "NodoLogico 1 ──< N Indicador [$indicatorCount] 1 ──< N Medicion / Alerta",
            "Indicador 1 ──< N RegistroOperativo [$recordCount] ── 1 Outbox [$outboxCount]",
            "Proyecto 1 ──< N Subvencion [$grantCount] 1 ──< N LineaPresupuesto / Gasto",
        ).forEach { rel ->
            Text(text = rel, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(vertical = 2.dp))
        }
    }
}

@Composable
private fun FunctionalCoverageSection(
    orgCount: Int,
    projectCount: Int,
    indicatorCount: Int,
    recordCount: Int,
    grantCount: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            eyebrow = "Especificación Funcional (#5)",
            title = "Estado de Tu Plataforma",
            subtitle = "Conteo en vivo de entidades en Room para la organización activa.",
        )
        listOf(
            "CAR · Cartera Multi-Org" to "$orgCount org(s), $projectCount proyecto(s)",
            "FOR · Formularios Dinámicos" to "$recordCount captura(s) en SSOT local",
            "TAB · Tableros e Indicadores" to "$indicatorCount indicador(es) configurados",
            "FIN · Finanzas ONG" to "$grantCount subvención(es) con 5 saldos",
        ).forEach { (k, v) ->
            SendaCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = k, style = MaterialTheme.typography.titleSmall)
                    Text(text = v, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun CreateOrganizationDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var taxId by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Organización") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre organización *") }, singleLine = true)
                OutlinedTextField(value = taxId, onValueChange = { taxId = it }, label = { Text("Identificador fiscal / registro *") }, singleLine = true)
                OutlinedTextField(value = sector, onValueChange = { sector = it }, label = { Text("Sector (Agua, Salud, Educación...)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && taxId.isNotBlank()) {
                        onConfirm(name, taxId, sector.ifBlank { "Social" })
                    }
                },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, Int, Int, Int, Double, Int, Int, Double) -> Unit,
) {
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("") }
    var phase by remember { mutableStateOf("Fase 1: Diagnóstico") }
    var reachDifficulty by remember { mutableStateOf("Difícil acceso (sin red)") }
    var benefText by remember { mutableStateOf("") }
    var needText by remember { mutableStateOf("") }
    var barrierText by remember { mutableStateOf("") }
    var costText by remember { mutableStateOf("") }
    var floorText by remember { mutableStateOf("") }
    var covText by remember { mutableStateOf("") }
    var capText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Proyecto Social") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Código *") }, singleLine = true, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre *") }, singleLine = true, modifier = Modifier.weight(1.3f))
                    }
                }
                item {
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Territorio / Zona *") }, singleLine = true)
                }
                item {
                    OutlinedTextField(value = sector, onValueChange = { sector = it }, label = { Text("Sector") }, singleLine = true)
                }
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Difícil acceso (sin red)", "Acceso medio", "Fácil acceso (4G)").forEach { diff ->
                            FilterChip(selected = reachDifficulty == diff, onClick = { reachDifficulty = diff }, label = { Text(diff) })
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = needText, onValueChange = { needText = it }, label = { Text("Necesidad 0-100 *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = barrierText, onValueChange = { barrierText = it }, label = { Text("Barreras 0-100 *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = benefText, onValueChange = { benefText = it }, label = { Text("Pob. obj. *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = costText, onValueChange = { costText = it }, label = { Text("€/benef. *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = covText, onValueChange = { covText = it }, label = { Text("Cob. % *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = floorText, onValueChange = { floorText = it }, label = { Text("Piso % *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = capText, onValueChange = { capText = it }, label = { Text("Tope € *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                }
                if (errorMsg != null) {
                    item { Text(text = errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val benef = benefText.toIntOrNull()
                    val need = needText.toIntOrNull()
                    val barrier = barrierText.toIntOrNull()
                    val cost = costText.toDoubleOrNull()
                    val cov = covText.toIntOrNull()
                    val floor = floorText.toIntOrNull()
                    val cap = capText.toDoubleOrNull()
                    when {
                        code.isBlank() || name.isBlank() || region.isBlank() -> errorMsg = "Código, nombre y territorio son obligatorios."
                        benef == null || benef <= 0 -> errorMsg = "Población objetivo inválida."
                        need == null || need !in 0..100 || barrier == null || barrier !in 0..100 -> errorMsg = "Necesidad y barreras entre 0 y 100."
                        cost == null || cost <= 0.0 || cap == null || cap <= 0.0 -> errorMsg = "Costos inválidos."
                        cov == null || floor == null || cov !in 0..100 || floor !in 0..100 -> errorMsg = "Cobertura y piso entre 0 y 100."
                        else -> onConfirm(code, name, region, sector.ifBlank { "Social" }, phase, reachDifficulty, benef, need, barrier, cost, floor, cov, cap)
                    }
                },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun CreateLogicalNodeDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String?, String, String, String, String) -> Unit,
) {
    var level by remember { mutableStateOf("META") }
    var code by remember { mutableStateOf("") }
    var parentCode by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var verification by remember { mutableStateOf("") }
    var assumptions by remember { mutableStateOf("") }
    var assumptionStatus by remember { mutableStateOf("VIGENTE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir Nodo al Marco Lógico") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("META", "PROPOSITO", "RESULTADO", "ACTIVIDAD").forEach { lvl ->
                        FilterChip(selected = level == lvl, onClick = { level = lvl }, label = { Text(lvl) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Código *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = parentCode, onValueChange = { parentCode = it }, label = { Text(if (level == "META") "Sin padre" else "Padre *") }, enabled = level != "META", singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Resumen narrativo *") })
                OutlinedTextField(value = verification, onValueChange = { verification = it }, label = { Text("Medios de verificación *") })
                OutlinedTextField(value = assumptions, onValueChange = { assumptions = it }, label = { Text("Supuesto crítico *") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("VIGENTE", "EN_RIESGO", "INCUMPLIDO").forEach { st ->
                        FilterChip(selected = assumptionStatus == st, onClick = { assumptionStatus = st }, label = { Text(st) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parentValid = level == "META" || parentCode.isNotBlank()
                    if (code.isNotBlank() && description.isNotBlank() && parentValid) {
                        onConfirm(
                            level,
                            code,
                            if (level == "META") null else parentCode,
                            description,
                            verification.ifBlank { "Por definir" },
                            assumptions.ifBlank { "Sin supuestos" },
                            assumptionStatus,
                        )
                    }
                },
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
