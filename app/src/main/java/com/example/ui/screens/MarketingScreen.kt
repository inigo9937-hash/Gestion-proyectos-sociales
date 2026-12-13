package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import com.example.data.AtlasPillarId
import com.example.data.AtlasWorkspaceState
import com.example.data.BudgetAllocationEntity
import com.example.data.ExpenseEntity
import com.example.data.FieldRecordEntity
import com.example.data.GrantEntity
import com.example.data.IndicatorEntity
import com.example.data.LogicalNodeEntity
import com.example.data.ProjectEntity
import com.example.data.SecurityControlEntity
import com.example.data.computeAtlasMetrics
import com.example.ui.components.AtlasPillarKnowledgeModules
import com.example.ui.components.AtlasPillarToolbox
import com.example.ui.components.MarketingFundraisingWorkshop
import com.example.ui.components.SectionHeader
import com.example.ui.components.SendaCard
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberSoft

@Composable
fun MarketingScreen(
    project: ProjectEntity?,
    atlasState: AtlasWorkspaceState?,
    logicalNodes: List<LogicalNodeEntity>,
    indicators: List<IndicatorEntity>,
    grants: List<GrantEntity>,
    budgetAllocations: List<BudgetAllocationEntity>,
    expenses: List<ExpenseEntity>,
    fieldRecords: List<FieldRecordEntity>,
    securityControls: List<SecurityControlEntity>,
    onUpdateAtlas: ((AtlasWorkspaceState) -> AtlasWorkspaceState) -> Unit,
    onNotify: (String) -> Unit,
) {
    var tabIdx by rememberSaveable { mutableIntStateOf(0) } // 0=Taller, 1=Guía, 2=Herramientas

    val effectiveState = remember(project, atlasState) {
        atlasState ?: project?.let { AtlasWorkspaceState.emptyForProject(it) }
            ?: AtlasWorkspaceState(projectId = "guide", projectName = "Guía Marketing y Fundraising")
    }

    val metrics = remember(
        effectiveState, project, logicalNodes, indicators, grants, budgetAllocations, expenses, fieldRecords, securityControls
    ) {
        computeAtlasMetrics(
            state = effectiveState,
            project = project,
            logicalNodes = logicalNodes,
            indicators = indicators,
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
                eyebrow = "Marketing Social y Fundraising",
                title = if (project != null) "Marketing · ${project.code}" else "Marketing y Captación",
                subtitle = "Difusión dual, auditoría de visibilidad en 3 criterios, base de socios y alianzas RSC.",
            )
        }

        if (project == null) {
            item {
                SendaCard(containerColor = AmberSoft) {
                    Text(
                        text = "Crea o selecciona un proyecto en 'Proyectos' para guardar la estrategia de Marketing asociada a ese proyecto.",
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
                    listOf("Taller", "Guía", "Kits y Enlaces").forEachIndexed { idx, label ->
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
                                .testTag("marketing_tab_$idx"),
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
                0 -> MarketingFundraisingWorkshop(
                    state = effectiveState,
                    metrics = metrics,
                    onUpdate = onUpdateAtlas,
                )

                1 -> AtlasPillarKnowledgeModules(pillarId = AtlasPillarId.MARKETING)

                else -> AtlasPillarToolbox(
                    pillarId = AtlasPillarId.MARKETING,
                    state = effectiveState,
                    metrics = metrics,
                    onNotify = onNotify,
                )
            }
        }
    }
}
