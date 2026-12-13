package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SoftTerracotta
import com.example.ui.theme.WarmTerracotta

private data class EasyReadChapter(
    val shortTitle: String,
    val numberLabel: String,
    val title: String,
    val whereToGo: String,
    val bullets: List<String>,
    val plainTip: String,
)

private val easyReadChapters = listOf(
    EasyReadChapter(
        shortTitle = "0. Inicio",
        numberLabel = "0",
        title = "¿Para qué sirve esta aplicación?",
        whereToGo = "Estás en la aplicación organizada por 4 departamentos",
        bullets = listOf(
            "Senda M&E te ayuda a diseñar, difundir, financiar y evaluar proyectos sociales.",
            "La aplicación empieza vacía a propósito, sin datos falsos de ejemplo.",
            "Todo lo que escribes se guarda en tu propio móvil, incluso sin internet.",
            "Abajo tienes 4 departamentos: Proyectos, Marketing, Finanzas e I+D+i.",
        ),
        plainTip = "Consejo: empieza en 'Proyectos' creando tu organización y tu primer proyecto; después podrás rellenar los demás departamentos.",
    ),
    EasyReadChapter(
        shortTitle = "1. Proyectos",
        numberLabel = "1",
        title = "Crea tu organización, proyecto y Guía Atlas",
        whereToGo = "Pestaña inferior 'Proyectos'",
        bullets = listOf(
            "Pulsa '+ Org' para registrar tu entidad y luego '+ Nuevo Proyecto' con tu territorio y necesidad.",
            "Abre la 'Guía Atlas (6 áreas)' para trabajar diagnóstico, causalidad, diseño técnico, cronograma y riesgos.",
            "En 'Marco y Causalidad' define Meta, Propósito, Resultados y Actividades de tu proyecto.",
            "En 'Ética y Política' elige el enfoque de reparto de ayuda y guarda una versión.",
        ),
        plainTip = "Qué significa: los datos de cada organización quedan separados para que nunca se mezclen entre entidades.",
    ),
    EasyReadChapter(
        shortTitle = "2. Marketing",
        numberLabel = "2",
        title = "Difusión, alianzas y captación de fondos",
        whereToGo = "Pestaña inferior 'Marketing'",
        bullets = listOf(
            "Organiza el mensaje público de tu proyecto: a quién ayudas, qué cambia y qué pruebas muestras.",
            "Planifica campañas de comunicación, alianzas con entidades y boletines o eventos.",
            "Haz seguimiento a convocatorias de donantes, empresas colaboradoras y donaciones recurrentes.",
            "Consulta la guía rápida de visibilidad y marca para contar tu impacto con rigor.",
        ),
        plainTip = "Consejo de difusión: cuenta historias reales cuidando siempre el anonimato y acompaña cada logro con un dato medible.",
    ),
    EasyReadChapter(
        shortTitle = "3. Finanzas",
        numberLabel = "3",
        title = "Controla subvenciones, presupuestos y gastos",
        whereToGo = "Pestaña inferior 'Finanzas'",
        bullets = listOf(
            "Pulsa '+ Subvención' para anotar la financiación de un donante y sus normas.",
            "Pulsa '+ Partida' para repartir el presupuesto en Material, Personal o Indirectos.",
            "Pulsa '+ Movimiento' para registrar una reserva (Comprometido) o un gasto (Devengado).",
            "Consulta los 5 saldos claros: Planeado, Comprometido, Devengado, Pagado y Disponible.",
        ),
        plainTip = "Regla anti-fraude: la persona que anota un gasto no puede aprobar su pago. Cambia de rol en Seguridad (arriba) para probarlo.",
    ),
    EasyReadChapter(
        shortTitle = "4. I+D+i y Eval.",
        numberLabel = "4",
        title = "Innovación social, evaluación e indicadores SMART",
        whereToGo = "Pestaña inferior 'I+D+i'",
        bullets = listOf(
            "Registra ideas o pilotos de innovación social y su grado de madurez o aprendizaje.",
            "Completa la evaluación del proyecto (pertinencia, eficacia, eficiencia, impacto y sostenibilidad).",
            "Pulsa '+ Indicador' para crear indicadores SMART con fórmula, fuente, responsable y meta.",
            "Pulsa 'Registrar Medición' para añadir resultados nuevos sin borrar nunca el historial.",
        ),
        plainTip = "Regla de confianza: las mediciones nunca se borran. Si hay un error, añades una nueva medición que corrige la anterior.",
    ),
    EasyReadChapter(
        shortTitle = "5. Excel y RBAC",
        numberLabel = "5",
        title = "Libro de 18 hojas, descarga .xlsx y Seguridad",
        whereToGo = "Botones superiores 'Libro' y 'RBAC / MFA'",
        bullets = listOf(
            "Toca 'Libro' arriba para consultar las 18 hojas de trabajo, descargar un Excel real (.xlsx) o cargar tu propio archivo.",
            "Toca 'RBAC' o 'MFA' arriba para cambiar entre los 5 roles (Coordinación, Promotor, Administración, Dirección, Participante).",
            "Si tienes permiso, verifica el código MFA de 6 números para desbloquear datos personales protegidos.",
            "Revisa la lista de controles de seguridad y el registro automático de auditoría.",
        ),
        plainTip = "Privacidad: tus datos no salen de este dispositivo salvo cuando tú decides exportar o compartir un archivo .xlsx.",
    ),
)

@Composable
fun EasyReadManualCard(
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var selectedChapterIdx by rememberSaveable { mutableIntStateOf(0) }
    var showAllChapters by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row (always visible on portada, >= 48dp touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("easy_read_manual_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Description,
                            contentDescription = "Manual de lectura fácil",
                            tint = EmeraldVerified,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        StatusBadge(
                            text = "GUÍA EN LECTURA FÁCIL",
                            backgroundColor = SoftTerracotta,
                            contentColor = WarmTerracotta,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Manual de instrucciones paso a paso",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (expanded) "Frases cortas y claras. Toca para ocultar." else "Toca aquí para leer cómo usar la aplicación.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Ocultar manual" else "Abrir manual",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                    // Chapter selector + View All option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        easyReadChapters.forEachIndexed { index, chapter ->
                            FilterChip(
                                selected = !showAllChapters && selectedChapterIdx == index,
                                onClick = {
                                    showAllChapters = false
                                    selectedChapterIdx = index
                                },
                                label = { Text(chapter.shortTitle) },
                                modifier = Modifier.testTag("manual_chapter_$index"),
                            )
                        }
                        FilterChip(
                            selected = showAllChapters,
                            onClick = { showAllChapters = !showAllChapters },
                            label = { Text("Ver todo") },
                            modifier = Modifier.testTag("manual_view_all"),
                        )
                    }

                    val chaptersToShow = if (showAllChapters) {
                        easyReadChapters
                    } else {
                        listOf(easyReadChapters[selectedChapterIdx])
                    }

                    chaptersToShow.forEach { chapter ->
                        EasyReadChapterBody(chapter = chapter)
                    }
                }
            }
        }
    }
}

@Composable
private fun EasyReadChapterBody(chapter: EasyReadChapter) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = chapter.numberLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = chapter.whereToGo,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chapter.bullets.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = EmeraldSoft,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = EmeraldVerified,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(top = 2.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = chapter.plainTip,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                        ),
                        color = EmeraldVerified,
                    )
                }
            }
        }
    }
}
