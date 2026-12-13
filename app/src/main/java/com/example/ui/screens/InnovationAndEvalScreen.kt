package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AlertEntity
import com.example.data.AtlasConnectedMetrics
import com.example.data.AtlasPillarId
import com.example.data.AtlasReferenceData
import com.example.data.AtlasWorkspaceState
import com.example.data.BudgetAllocationEntity
import com.example.data.ExpenseEntity
import com.example.data.FieldRecordEntity
import com.example.data.GrantEntity
import com.example.data.IndicatorEntity
import com.example.data.IndicatorType
import com.example.data.LogicalNodeEntity
import com.example.data.MeasurementEntity
import com.example.data.ProjectEntity
import com.example.data.SecurityControlEntity
import com.example.data.computeAtlasMetrics
import com.example.data.formatEuroInt
import com.example.ui.components.AtlasPillarKnowledgeModules
import com.example.ui.components.AtlasPillarToolbox
import com.example.ui.components.InnovationWorkshop
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft

@Composable
fun InnovationAndEvalScreen(
    hasActiveOrg: Boolean,
    project: ProjectEntity?,
    atlasState: AtlasWorkspaceState?,
    logicalNodes: List<LogicalNodeEntity>,
    indicators: List<IndicatorEntity>,
    measurements: List<MeasurementEntity>,
    alerts: List<AlertEntity>,
    selectedIndicatorFilter: IndicatorType?,
    grants: List<GrantEntity>,
    budgetAllocations: List<BudgetAllocationEntity>,
    expenses: List<ExpenseEntity>,
    fieldRecords: List<FieldRecordEntity>,
    securityControls: List<SecurityControlEntity>,
    onUpdateAtlas: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onSelectIndicatorFilter: (IndicatorType?) -> Unit,
    onCreateIndicator: (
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
    ) -> Unit,
    onRecordMeasurement: (IndicatorEntity, Double, String, String?) -> Unit,
    onResolveAlert: (String, String) -> Unit,
    onOpenXlsxPicker: () -> Unit,
    onNotify: (String) -> Unit,
) {
    var tabIdx by rememberSaveable { mutableIntStateOf(0) } // 0=I+D+i, 1=Evaluación, 2=Guía y Kits

    val effectiveState = remember(project, atlasState) {
        atlasState ?: project?.let { AtlasWorkspaceState.emptyForProject(it) }
            ?: AtlasWorkspaceState(projectId = "guide", projectName = "I+D+i y Evaluación")
    }

    val projectIndicators = remember(indicators, project) {
        if (project == null) indicators else indicators.filter { it.projectId == project.id }
    }

    val metrics = remember(
        effectiveState, project, logicalNodes, projectIndicators, grants, budgetAllocations, expenses, fieldRecords, securityControls
    ) {
        computeAtlasMetrics(
            state = effectiveState,
            project = project,
            logicalNodes = logicalNodes,
            indicators = projectIndicators,
            grants = grants,
            allocations = budgetAllocations,
            expenses = expenses,
            fieldRecords = fieldRecords,
            securityControls = securityControls,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionHeader(
                eyebrow = "Innovación Social y Medición",
                title = if (project != null) "I+D+i y Evaluación · ${project.code}" else "I+D+i y Evaluación",
                subtitle = "Pilotos experimentales, madurez Oslo (1–5), matriz de evaluación del proyecto e indicadores SMART.",
            )
        }

        if (project == null) {
            item {
                SendaCard(containerColor = AmberSoft) {
                    Text(
                        text = "Crea o selecciona un proyecto en 'Proyectos' para guardar pilotos de I+D+i y evaluaciones vinculados a ese proyecto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberAlert,
                    )
                }
            }
        }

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
                    listOf("I+D+i Social", "Evaluación", "Guía y Kits").forEachIndexed { idx, label ->
                        val selected = tabIdx == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { tabIdx = idx }
                                .testTag("idi_tab_$idx"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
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

        item {
            when (tabIdx) {
                0 -> InnovationWorkshop(
                    state = effectiveState,
                    metrics = metrics,
                    onUpdate = onUpdateAtlas,
                )

                1 -> ProjectEvaluationSection(
                    hasActiveOrg = hasActiveOrg,
                    state = effectiveState,
                    metrics = metrics,
                    indicators = indicators,
                    measurements = measurements,
                    alerts = alerts,
                    selectedIndicatorFilter = selectedIndicatorFilter,
                    onUpdateAtlas = onUpdateAtlas,
                    onSelectIndicatorFilter = onSelectIndicatorFilter,
                    onCreateIndicator = onCreateIndicator,
                    onRecordMeasurement = onRecordMeasurement,
                    onResolveAlert = onResolveAlert,
                    onOpenXlsxPicker = onOpenXlsxPicker,
                )

                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AtlasPillarKnowledgeModules(pillarId = AtlasPillarId.INNOVACION)
                    AtlasPillarToolbox(
                        pillarId = AtlasPillarId.INNOVACION,
                        state = effectiveState,
                        metrics = metrics,
                        onNotify = onNotify,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectEvaluationSection(
    hasActiveOrg: Boolean,
    state: AtlasWorkspaceState,
    metrics: AtlasConnectedMetrics,
    indicators: List<IndicatorEntity>,
    measurements: List<MeasurementEntity>,
    alerts: List<AlertEntity>,
    selectedIndicatorFilter: IndicatorType?,
    onUpdateAtlas: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onSelectIndicatorFilter: (IndicatorType?) -> Unit,
    onCreateIndicator: (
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
    ) -> Unit,
    onRecordMeasurement: (IndicatorEntity, Double, String, String?) -> Unit,
    onResolveAlert: (String, String) -> Unit,
    onOpenXlsxPicker: () -> Unit,
) {
    var activePhaseIdx by rememberSaveable { mutableIntStateOf(3) } // Default Fase 4: Evaluación

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Modalidad y Matriz de Evaluación de 4 Niveles
        SendaCard {
            Text(
                text = "Evaluación del Proyecto (Modalidad y Triangulación)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AtlasReferenceData.EVALUATOR_MODES.forEach { (id, label, _) ->
                    FilterChip(
                        selected = state.evaluatorType == id,
                        onClick = { onUpdateAtlas { it.copy(evaluatorType = id) } },
                        label = { Text(label) },
                    )
                }
            }
            AtlasReferenceData.EVALUATOR_MODES.firstOrNull { it.first == state.evaluatorType }?.let { activeEval ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(activeEval.third, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = state.baselineNote,
                onValueChange = { v -> onUpdateAtlas { it.copy(baselineNote = v) } },
                label = { Text("Línea de base de evaluación") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state.verificationMethod,
                onValueChange = { v -> onUpdateAtlas { it.copy(verificationMethod = v) } },
                label = { Text("Fuentes y técnicas de verificación") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Matriz de Evaluación (4 niveles)", style = MaterialTheme.typography.titleSmall)
            listOf(
                Triple("Fin / Impacto ex post", state.finObjective.ifBlank { "Por definir en Marco Lógico" }, "Estadística pública + grupos de discusión"),
                Triple("Propósito SMART (Eficacia)", "${state.cctQuantity.ifBlank { "Cant." }} · ${state.cctQuality.ifBlank { "Cal." }} · ${state.cctTime.ifBlank { "Plazo" }}", state.verificationMethod.ifBlank { "Censo / escala + entrevistas" }),
                Triple("Componentes (Producto)", "${state.components.size} componente(s) entregados", "Actas, listados de asistencia y observación"),
                Triple("Actividades (Eficiencia)", "${state.activityItems.size} tareas · ${formatEuroInt(metrics.totalActivitiesCost)}", "Contabilidad analítica y coste por participante"),
            ).forEach { (lvl, ind, tech) ->
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                Text(lvl, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(ind, style = MaterialTheme.typography.bodySmall)
                Text("Técnica: $tech", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // 2. Ciclo de 4 Fases
        SendaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)) {
            Text("Ciclo de Vida y Seguimiento (4 fases)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AtlasReferenceData.CYCLE_PHASES.forEachIndexed { idx, ph ->
                    FilterChip(
                        selected = activePhaseIdx == idx,
                        onClick = { activePhaseIdx = idx },
                        label = { Text("${ph.step}: ${ph.name}") },
                    )
                }
            }
            val phase = AtlasReferenceData.CYCLE_PHASES[activePhaseIdx]
            Spacer(modifier = Modifier.height(8.dp))
            Text("${phase.step} · ${phase.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(phase.focus, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(phase.deliverables, style = MaterialTheme.typography.bodySmall)
        }

        // 3. Tablero en vivo de Indicadores SMART, Mediciones y Alertas
        IndicatorsBoardSection(
            hasActiveOrg = hasActiveOrg,
            indicators = indicators,
            measurements = measurements,
            alerts = alerts,
            selectedFilter = selectedIndicatorFilter,
            onSelectFilter = onSelectIndicatorFilter,
            onCreateIndicator = onCreateIndicator,
            onRecordMeasurement = onRecordMeasurement,
            onResolveAlert = onResolveAlert,
            onOpenXlsxPicker = onOpenXlsxPicker,
        )
    }
}
