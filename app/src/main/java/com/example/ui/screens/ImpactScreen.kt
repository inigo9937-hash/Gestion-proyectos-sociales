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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AtlasWorkspaceState
import com.example.data.BudgetAllocationEntity
import com.example.data.EthicsFramework
import com.example.data.ExpenseEntity
import com.example.data.FieldRecordEntity
import com.example.data.GrantEntity
import com.example.data.IndicatorEntity
import com.example.data.IndicatorType
import com.example.data.LogicalNodeEntity
import com.example.data.OrganizationEntity
import com.example.data.ParsedWorkbook
import com.example.data.PolicyVersionEntity
import com.example.data.ProjectEntity
import com.example.data.SecurityControlEntity
import com.example.ui.ImpactSubSection
import com.example.ui.components.AtlasGuideSection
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
    fieldRecords: List<FieldRecordEntity>,
    outboxCount: Int,
    grants: List<GrantEntity>,
    budgetAllocations: List<BudgetAllocationEntity>,
    expenses: List<ExpenseEntity>,
    securityControls: List<SecurityControlEntity>,
    atlasState: AtlasWorkspaceState?,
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
    onUpdateAtlas: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onResetAtlas: () -> Unit,
    onSyncAtlasToLogicalFramework: () -> Unit,
    onPullLogicalFrameworkIntoAtlas: () -> Unit,
    onSyncAtlasActivitiesToFinance: (String) -> Unit,
    onOpenWorkbookInViewer: (ParsedWorkbook) -> Unit,
    onOpenLibrary: () -> Unit,
    onNotify: (String) -> Unit,
) {
    var activeSubSection by rememberSaveable { mutableStateOf(ImpactSubSection.ATLAS) }
    var marcoMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Marco Lógico, 1 = Cadena Causal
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
        // Compact Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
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
                            text = if (activeOrg == null) "ESPACIO DE TRABAJO" else "ORG: ${activeOrg.name.uppercase()}",
                            backgroundColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = selectedProject?.name ?: if (activeOrg == null) "Senda M&E · Proyectos Sociales" else "Añade tu primer proyecto",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (selectedProject != null) {
                                "${selectedProject.code} · ${selectedProject.region} · Cobertura ${selectedProject.currentCoveragePct}%"
                            } else {
                                "Guía Atlas de 6 áreas conectada a tus proyectos y Excel"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Unified Organization & Project Context Card
        item {
            SendaCard {
                if (activeOrg == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Apartment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Empieza creando tu organización", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Cada organización mantiene separados sus proyectos, su Guía Atlas y sus finanzas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showCreateOrgDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("open_create_org_btn"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Crear Organización")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onOpenLibrary,
                        modifier = Modifier.fillMaxWidth().testTag("open_library_welcome_btn"),
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver manual en lectura fácil o libro Excel (18 hojas)")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Organización", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(
                            onClick = { showCreateOrgDialog = true },
                            modifier = Modifier.testTag("open_create_org_btn"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nueva Org")
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        organizations.forEach { org ->
                            FilterChip(
                                selected = org.id == activeOrg.id,
                                onClick = { onSelectOrg(org.id) },
                                label = { Text("${org.name} (${org.sector})") },
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Proyectos (${projects.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(
                            onClick = { showCreateProjectDialog = true },
                            modifier = Modifier.testTag("open_create_project_btn"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nuevo Proyecto")
                        }
                    }
                    if (projects.isEmpty()) {
                        Text(
                            text = "Aún no hay proyectos. Añade uno para activar su Guía Atlas personalizada.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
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

        // Clean 3-tab selector (fits cleanly across phone screen)
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ImpactSubSection.entries.forEach { sub ->
                        val selected = sub == activeSubSection
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeSubSection = sub }
                                .testTag("impact_sub_${sub.name.lowercase()}"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = sub.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        when (activeSubSection) {
            ImpactSubSection.ATLAS -> {
                item {
                    AtlasGuideSection(
                        project = selectedProject,
                        atlasState = atlasState,
                        logicalNodes = logicalNodes,
                        indicators = projectIndicators,
                        grants = grants,
                        budgetAllocations = budgetAllocations,
                        expenses = expenses,
                        fieldRecords = fieldRecords,
                        securityControls = securityControls,
                        onRequestCreateProject = {
                            if (activeOrg == null) showCreateOrgDialog = true else showCreateProjectDialog = true
                        },
                        onUpdateAtlas = onUpdateAtlas,
                        onResetAtlas = onResetAtlas,
                        onSyncToLogicalFramework = onSyncAtlasToLogicalFramework,
                        onPullFromLogicalFramework = onPullLogicalFrameworkIntoAtlas,
                        onSyncActivitiesToFinance = onSyncAtlasActivitiesToFinance,
                        onOpenWorkbookInViewer = onOpenWorkbookInViewer,
                        onNotify = onNotify,
                    )
                }
            }

            ImpactSubSection.MARCO_CAUSALIDAD -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterChip(
                            selected = marcoMode == 0,
                            onClick = { marcoMode = 0 },
                            label = { Text("Marco (${logicalNodes.size})") },
                        )
                        FilterChip(
                            selected = marcoMode == 1,
                            onClick = { marcoMode = 1 },
                            label = { Text("Causalidad") },
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (marcoMode == 0) {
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
                }

                if (marcoMode == 0) {
                    if (logicalNodes.isEmpty()) {
                        item {
                            SendaCard {
                                Text(
                                    text = if (selectedProject == null) {
                                        "Crea una organización y un proyecto para definir su Marco Lógico."
                                    } else {
                                        "Sin nodos en '${selectedProject.name}'. Usa '+ Nodo' o sincroniza desde la Guía Atlas."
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
                            recordCount = fieldRecords.size,
                            outboxCount = outboxCount,
                            grantCount = grants.size,
                        )
                    }
                } else {
                    item {
                        CausalChainSection(
                            project = selectedProject,
                            logicalNodes = logicalNodes,
                            indicators = projectIndicators,
                        )
                    }
                }
            }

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
