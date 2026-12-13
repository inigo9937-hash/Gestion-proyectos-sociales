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
        shortTitle = "Inicio",
        numberLabel = "0",
        title = "¿Para qué sirve esta aplicación?",
        whereToGo = "Estás en la portada (pestaña Impacto)",
        bullets = listOf(
            "Senda M&E te ayuda a organizar y medir un proyecto social.",
            "La aplicación empieza vacía a propósito. No tiene datos de ejemplo.",
            "Tú escribes tus propios datos para probar y simular tu proyecto real.",
            "Funciona aunque no tengas internet en el móvil.",
        ),
        plainTip = "Consejo: sigue los pasos del 1 al 5 en orden. Cada botón se activa cuando completas el paso anterior.",
    ),
    EasyReadChapter(
        shortTitle = "1. Organización",
        numberLabel = "1",
        title = "Crea tu organización y tu proyecto",
        whereToGo = "Pestaña Impacto → botones '+ Org' y '+ Nuevo Proyecto'",
        bullets = listOf(
            "Primero pulsa '+ Org' y escribe el nombre de tu entidad.",
            "Después pulsa '+ Nuevo Proyecto' y rellena los datos de tu zona.",
            "Anota la Necesidad (qué problema hay) y las Barreras (qué cuesta llegar allí).",
            "Elige cómo repartir la ayuda en 'Ética y Política' y guarda una versión.",
        ),
        plainTip = "Qué significa: los datos de cada organización quedan separados para no mezclarse con otras entidades.",
    ),
    EasyReadChapter(
        shortTitle = "2. Plan y Metas",
        numberLabel = "2",
        title = "Dibuja tu plan y mide resultados",
        whereToGo = "Impacto ('Marco y E-R') y pestaña Indicadores",
        bullets = listOf(
            "En 'Marco y E-R', añade pasos del plan: Meta, Propósito, Resultados y Actividades.",
            "Luego ve a la pestaña 'Indicadores' y pulsa '+ Indicador'.",
            "Para que un indicador esté ACTIVO debe tener fórmula, fuente, responsable y meta.",
            "Cuando tengas datos reales, pulsa 'Registrar Medición' para sumar un dato nuevo.",
        ),
        plainTip = "Regla de confianza: las mediciones nunca se borran. Si te equivocas, añades una nueva que anula la anterior.",
    ),
    EasyReadChapter(
        shortTitle = "3. Campo y Sync",
        numberLabel = "3",
        title = "Recoge datos sin internet y sincroniza",
        whereToGo = "Pestaña Campo → Formulario, Sincronización, Portal y Documentos",
        bullets = listOf(
            "Arriba verás un botón que dice 'Offline' u 'Online'. Tócalo para simular cobertura.",
            "En 'Formulario', pulsa '+ Campo' para crear tus preguntas y luego guarda respuestas.",
            "Si ya tienes un libro de Excel (.xlsx) con varias pestañas, pulsa 'Importar Excel (.xlsx)' en la portada o '.xlsx' en Campo, Indicadores o Finanzas.",
            "Puedes elegir el archivo .xlsx del dispositivo o copiar y pegar las celdas directamente desde Excel.",
            "Luego selecciona cada pestaña del libro y decide dónde guardarla.",
            "Cada dato guardado queda seguro en el móvil y espera en la cola de envío (Outbox).",
            "En 'Sincronización', activa 'Online' y pulsa 'Sincronizar Ahora' para enviar los datos.",
            "En 'Portal y Derechos', registra si la persona da su permiso o presenta una queja.",
        ),
        plainTip = "Qué es el Outbox: es una bandeja de salida. Guarda cada envío con un código único para no repetirlo si falla la red.",
    ),
    EasyReadChapter(
        shortTitle = "4. Dinero",
        numberLabel = "4",
        title = "Controla subvenciones y gastos",
        whereToGo = "Pestaña Finanzas",
        bullets = listOf(
            "Pulsa '+ Subvención' para anotar el dinero que da un donante y sus reglas.",
            "Pulsa '+ Partida' para repartir el presupuesto en Material, Personal o Indirectos.",
            "Pulsa '+ Movimiento' para anotar una reserva (Comprometido) o un gasto (Devengado).",
            "Verás 5 cuentas claras: Planeado, Comprometido, Devengado, Pagado y Disponible.",
        ),
        plainTip = "Regla anti-fraude: la persona que anota un gasto no puede aprobar su pago. Cambia de rol en Seguridad para probarlo.",
    ),
    EasyReadChapter(
        shortTitle = "5. Seguridad",
        numberLabel = "5",
        title = "Protege datos y cambia de rol",
        whereToGo = "Pestaña Seguridad (o botón RBAC/MFA arriba)",
        bullets = listOf(
            "Los nombres de participantes aparecen ocultos con asteriscos para protegerlos.",
            "Si tienes permiso, pulsa 'Verificar MFA' y escribe 6 números para ver los nombres reales.",
            "Cambia entre los 5 roles (Coordinación, Campo, Administración, Dirección, Participante).",
            "Marca las casillas de seguridad que ya cumpla tu organización y revisa la auditoría.",
        ),
        plainTip = "Auditoría: la aplicación anota automáticamente quién hizo cada cambio y a qué hora.",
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
