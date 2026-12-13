package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.roundToInt

/**
 * Pure-Kotlin OOXML (.xlsx) writer using standard ZipOutputStream.
 * Exports both any ParsedWorkbook (including the 18-sheet specification workbook)
 * and a project's live Atlas Social + Room M&E workbook into real multi-sheet .xlsx files.
 */
object XlsxWorkbookExporter {

    const val XLSX_MIME_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

    fun writeParsedWorkbookAsXlsx(workbook: ParsedWorkbook, outputStream: OutputStream) {
        val sheetsData = workbook.sheets.ifEmpty {
            listOf(ParsedSheet(name = "Hoja1", headers = listOf("Sin datos"), rows = emptyList()))
        }.mapIndexed { idx, sheet ->
            sanitizeSheetName(sheet.name, idx) to flattenParsedSheetRows(sheet)
        }
        writeSheetsToXlsxStream(sheetsData, outputStream)
    }

    fun writeSheetsToXlsxStream(
        sheets: List<Pair<String, List<List<String>>>>,
        outputStream: OutputStream,
    ) {
        val uniqueNames = deduplicateSheetNames(sheets.map { it.first })
        val resolvedSheets = uniqueNames.zip(sheets.map { it.second })

        ZipOutputStream(outputStream).use { zip ->
            // 1. [Content_Types].xml
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            val contentTypes = buildString {
                append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
                append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
                append("""<Default Extension="xml" ContentType="application/xml"/>""")
                append("""<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""")
                append("""<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""")
                for (i in 1..resolvedSheets.size) {
                    append("""<Override PartName="/xl/worksheets/sheet$i.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""")
                }
                append("</Types>")
            }
            zip.write(contentTypes.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // 2. _rels/.rels
            zip.putNextEntry(ZipEntry("_rels/.rels"))
            val rootRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            zip.write(rootRels.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // 3. xl/workbook.xml
            zip.putNextEntry(ZipEntry("xl/workbook.xml"))
            val workbookXml = buildString {
                append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                append("""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")
                append("<sheets>")
                resolvedSheets.forEachIndexed { idx, (name, _) ->
                    val sheetId = idx + 1
                    append("""<sheet name="${escapeXmlAttr(name)}" sheetId="$sheetId" r:id="rId$sheetId"/>""")
                }
                append("</sheets></workbook>")
            }
            zip.write(workbookXml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // 4. xl/_rels/workbook.xml.rels
            zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            val wbRels = buildString {
                append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
                resolvedSheets.forEachIndexed { idx, _ ->
                    val id = idx + 1
                    append("""<Relationship Id="rId$id" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet$id.xml"/>""")
                }
                val stylesRelId = resolvedSheets.size + 1
                append("""<Relationship Id="rId$stylesRelId" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""")
                append("</Relationships>")
            }
            zip.write(wbRels.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // 5. xl/styles.xml (minimal header bold style s=1 + normal style s=0)
            zip.putNextEntry(ZipEntry("xl/styles.xml"))
            val stylesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FF0F4C45"/><name val="Calibri"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFE8F2EF"/></patternFill></fill>
  </fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
  </cellXfs>
</styleSheet>"""
            zip.write(stylesXml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // 6. xl/worksheets/sheet{i}.xml
            resolvedSheets.forEachIndexed { idx, (_, rows) ->
                val sheetId = idx + 1
                zip.putNextEntry(ZipEntry("xl/worksheets/sheet$sheetId.xml"))
                zip.write(buildWorksheetXml(rows).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }

    fun shareWorkbookViaIntent(context: Context, workbook: ParsedWorkbook, suggestedFileName: String) {
        val safeName = suggestedFileName.ifBlank { "libro_senda.xlsx" }.let {
            if (it.endsWith(".xlsx", ignoreCase = true)) it else "${it.substringBeforeLast('.')}.xlsx"
        }
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val targetFile = File(exportsDir, safeName)
        targetFile.outputStream().use { out ->
            writeParsedWorkbookAsXlsx(workbook, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = XLSX_MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, safeName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir o abrir Excel (.xlsx)"))
    }

    fun buildAtlasProjectWorkbook(
        project: ProjectEntity?,
        state: AtlasWorkspaceState,
        metrics: AtlasConnectedMetrics,
        logicalNodes: List<LogicalNodeEntity>,
        indicators: List<IndicatorEntity>,
        grants: List<GrantEntity>,
        expenses: List<ExpenseEntity>,
    ): ParsedWorkbook {
        val sheets = mutableListOf<ParsedSheet>()
        val projTitle = project?.name ?: state.projectName
        val projCode = project?.code ?: "ATLAS"

        // Sheet 1: Resumen Ejecutivo
        sheets.add(
            ParsedSheet(
                name = "0_Resumen_Atlas",
                introLines = listOf(
                    "Atlas Social · Ficha Ejecutiva Conectada ($projCode)",
                    "Proyecto: $projTitle | Territorio: ${state.physicalLocation} | Madurez Atlas: ${metrics.overallReadinessPct}%",
                ),
                headers = listOf("Bloque", "Indicador Clave", "Valor Atlas", "Conexión Senda M&E (Room)"),
                rows = listOf(
                    listOf("00 Sensibilización", "Espacios / Sesiones / Voluntariado", "${state.awarenessTargets.size} espacios · ${state.awarenessSessionsCount} sesiones · ${metrics.totalVolunteersCount} vol. (${metrics.totalPlannedVolunteerHours} h)", "${metrics.roomFieldRecordsCount} registros campo"),
                    listOf("01 Intervención", "Problema Central y Propósito SMART", state.centralProblem.ifBlank { "Pendiente" }, "${metrics.roomLogicalNodesCount} nodos EML · ${metrics.roomActiveIndicatorsCount}/${metrics.roomIndicatorsCount} ind. activos"),
                    listOf("02 Recursos y Finanzas", "Presupuesto Total Planificado", formatEuroInt(metrics.grandTotalBudget), "Subvenciones: ${formatEuroInt(metrics.roomGrantsTotalAmount)} · Ejecutado: ${formatEuroInt(metrics.roomExecutedExpensesTotal)}"),
                    listOf("03 Marketing y Fundraising", "Canales / Captación Bruta / Neta", "${state.marketingChannels.size} canales · ${formatEuroInt(metrics.grossFundraising)} / ${formatEuroInt(metrics.netFundraising)}", "ROI ${String.format("%.1f", metrics.roiRatio)}x · Visibilidad ${metrics.visibilityScore}/3"),
                    listOf("04 Dirección y Gobernanza", "Controles Gobernanza y Requisitos España", "${metrics.governanceScore}/${AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.size} controles · ${metrics.filingScore}/${AtlasReferenceData.SPANISH_FILING_CHECKLIST.size} trámites", "Seguridad RBAC/ISO: ${metrics.roomSecurityEnabledCount}/${metrics.roomSecurityTotalCount}"),
                    listOf("05 I+D+i Social", "Tipología Oslo / Madurez / Pilotos", "${state.innovationType} (${state.innovationReadiness}/5) · ${formatEuroInt(metrics.totalInnovationCost)}", "${metrics.validatedPilotsCount}/${state.innovationPilots.size} pilotos validados"),
                ),
            )
        )

        // Sheet 2: Sensibilización y Voluntariado
        sheets.add(
            ParsedSheet(
                name = "00_Voluntariado",
                introLines = listOf(
                    "Mensaje sin estigma: ${state.awarenessMessage.ifBlank { "(Sin definir)" }}",
                    "Espacios activos: ${state.awarenessTargets.joinToString("; ").ifBlank { "Ninguno" }} | Presupuesto previo: ${formatEuroInt(metrics.awarenessBudget)}",
                ),
                headers = listOf("Rol Voluntariado", "Personas", "Horas/Año c/u", "Total Horas", "Formación Inicial", "Seguro Ley 45/2015"),
                rows = state.volunteerRoles.map {
                    listOf(
                        it.role,
                        it.volunteersCount.toString(),
                        it.hoursPerVolunteerYear.toString(),
                        (it.volunteersCount * it.hoursPerVolunteerYear).toString(),
                        it.initialTraining,
                        if (it.insured) "Sí" else "No",
                    )
                },
            )
        )

        // Sheet 3: Intervención EML & Room
        val emlRows = mutableListOf<List<String>>()
        emlRows.add(listOf("FIN (Objetivo General)", state.finObjective.ifBlank { "-" }, "Estadística externa / ex post", "Atlas"))
        emlRows.add(listOf("PROPÓSITO (SMART ${metrics.smartValidCount}/5)", state.smartObjective.ifBlank { "-" }, "${state.cctQuantity} · ${state.cctQuality} · ${state.cctTime}", "Atlas"))
        state.components.forEachIndexed { i, c -> emlRows.add(listOf("COMPONENTE ${i + 1}", c, state.verificationMethod, "Atlas")) }
        logicalNodes.forEach { n -> emlRows.add(listOf("${n.level} (${n.code})", n.description, n.verificationMeans, "Room (${n.assumptionStatus})")) }
        indicators.filter { project == null || it.projectId == project.id }.forEach { ind ->
            emlRows.add(listOf("INDICADOR ${ind.logicalNodeCode}", "${ind.name} (${ind.currentValue}/${ind.targetValue} ${ind.unit})", ind.verificationSource, if (ind.isActive) "Activo SMART" else "Borrador"))
        }
        sheets.add(
            ParsedSheet(
                name = "01_Intervencion_EML",
                introLines = listOf("Problema Central: ${state.centralProblem.ifBlank { "(Sin definir)" }}"),
                headers = listOf("Nivel / Código", "Descripción / Objetivo", "Verificación / CCT", "Origen / Estado"),
                rows = emlRows,
            )
        )

        // Sheet 4: Presupuesto por Actividades + RRHH
        val actRows = mutableListOf<List<String>>()
        state.activityItems.forEach {
            actRows.add(listOf(it.resultGroup, it.activity, it.unit, it.quantity.toString(), it.unitCost.roundToInt().toString(), it.totalCost.roundToInt().toString()))
        }
        state.staff.forEach {
            actRows.add(listOf("RR.HH. (${it.contractType})", it.role, "${it.hoursPerWeek}h/sem × ${it.months}m", "1", it.annualTotalCost().roundToInt().toString(), it.annualTotalCost().roundToInt().toString()))
        }
        sheets.add(
            ParsedSheet(
                name = "02_Presupuesto_Act",
                headers = listOf("Resultado / Partida", "Actividad / Puesto", "Unidad", "Cantidad", "Coste Unitario EUR", "Total EUR"),
                rows = actRows,
                footnotes = listOf("Indirectos: ${state.indirectRatePct}% (${formatEuroInt(metrics.indirectCosts)}) | Imprevistos: ${state.contingencyRatePct}% (${formatEuroInt(metrics.contingencyCosts)}) | TOTAL: ${formatEuroInt(metrics.grandTotalBudget)}"),
            )
        )

        // Sheet 5: Doble Entrada Cofinanciación
        val mix = state.fundingMix
        val matrixItems = listOf(
            "1. Recursos humanos" to metrics.totalStaffCost,
            "2. Materiales y servicios" to metrics.nonAidMaterialsCost,
            "3. Ayudas directas" to metrics.directAidCost,
            "4. Evaluación y línea base" to metrics.evaluationCost,
            "5. Sensibilización previa" to metrics.awarenessBudget,
            "6. Pilotos I+D+i" to metrics.totalInnovationCost,
            "7. Indirectos (${state.indirectRatePct}%)" to metrics.indirectCosts,
            "8. Imprevistos (${state.contingencyRatePct}%)" to metrics.contingencyCosts,
        )
        sheets.add(
            ParsedSheet(
                name = "02_Doble_Entrada",
                headers = listOf("Partida", "Propia (${mix.ownContributionPct}%)", "Especie/Benef. (${mix.beneficiaryValuedPct}%)", "Actividades (${mix.privateFundraisingPct}%)", "Subvención (${mix.publicGrantPct}%)", "Total EUR"),
                rows = matrixItems.map { (label, total) ->
                    listOf(
                        label,
                        (total * mix.ownContributionPct / 100.0).roundToInt().toString(),
                        (total * mix.beneficiaryValuedPct / 100.0).roundToInt().toString(),
                        (total * mix.privateFundraisingPct / 100.0).roundToInt().toString(),
                        (total * mix.publicGrantPct / 100.0).roundToInt().toString(),
                        total.roundToInt().toString(),
                    )
                },
            )
        )

        // Sheet 6: Marketing, Gobernanza, I+D+i y Room Finanzas
        val extraRows = mutableListOf<List<String>>()
        state.marketingChannels.forEach { ch -> extraRows.add(listOf("Marketing", "Canal activo", ch, "Visibilidad ${metrics.visibilityScore}/3")) }
        state.innovationPilots.forEach { p -> extraRows.add(listOf("I+D+i (${p.status})", p.title, p.validationMetric, "${p.pilotCost.roundToInt()} EUR")) }
        grants.filter { project == null || it.projectId == project.id }.forEach { g ->
            extraRows.add(listOf("Subvención Room", g.name, g.donor, "${g.totalAmount.roundToInt()} EUR (máx ind. ${g.maxIndirectPct}%)"))
        }
        expenses.filter { project == null || grants.any { g -> g.projectId == project.id && g.id == it.grantId } }.forEach { e ->
            extraRows.add(listOf("Gasto Room (${e.financialState.label})", e.description, "${e.phase} · ${e.costCategory}", "${e.amount.roundToInt()} EUR"))
        }
        sheets.add(
            ParsedSheet(
                name = "03_05_Operacion_IDi",
                headers = listOf("Área", "Elemento", "Detalle / Métrica", "Importe / Estado"),
                rows = extraRows,
            )
        )

        return ParsedWorkbook(
            fileName = "atlas_${projCode.lowercase()}.xlsx",
            sizeKb = 24,
            sha256Short = "atlas-live",
            sheets = sheets,
        )
    }

    private fun flattenParsedSheetRows(sheet: ParsedSheet): List<List<String>> {
        val out = mutableListOf<List<String>>()
        sheet.introLines.forEach { line -> out.add(listOf(line)) }
        if (sheet.introLines.isNotEmpty()) out.add(emptyList())

        val blocks = sheet.sections.ifEmpty {
            listOf(SheetBlock(sheet.name, sheet.headers, sheet.rows))
        }
        blocks.forEachIndexed { idx, block ->
            if (idx > 0) out.add(emptyList())
            if (blocks.size > 1 && block.title.isNotBlank()) {
                out.add(listOf(block.title))
            }
            if (block.headers.isNotEmpty()) out.add(block.headers)
            out.addAll(block.rows)
        }
        if (sheet.footnotes.isNotEmpty()) {
            out.add(emptyList())
            sheet.footnotes.forEach { note -> out.add(listOf(note)) }
        }
        return out
    }

    private fun buildWorksheetXml(rows: List<List<String>>): String {
        return buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
            rows.forEachIndexed { rowIdx, row ->
                if (row.isEmpty()) return@forEachIndexed
                val rowNum = rowIdx + 1
                val isHeaderLike = rowIdx == 0 || (row.size > 1 && rows.getOrNull(rowIdx - 1)?.isEmpty() == true)
                append("""<row r="$rowNum">""")
                row.forEachIndexed { colIdx, raw ->
                    val cellRef = "${colLetters(colIdx)}$rowNum"
                    val trimmed = raw.trim()
                    val numVal = trimmed.toDoubleOrNull()
                    val isNumericCell = numVal != null && numVal.isFinite() && (
                        !trimmed.startsWith("0") || trimmed == "0" || trimmed.startsWith("0.")
                    )
                    val styleAttr = if (isHeaderLike) """ s="1"""" else ""
                    if (isNumericCell) {
                        append("""<c r="$cellRef"$styleAttr><v>$trimmed</v></c>""")
                    } else {
                        append("""<c r="$cellRef" t="inlineStr"$styleAttr><is><t xml:space="preserve">${escapeXmlText(raw)}</t></is></c>""")
                    }
                }
                append("</row>")
            }
            append("</sheetData></worksheet>")
        }
    }

    private fun colLetters(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun sanitizeSheetName(raw: String, idx: Int): String {
        val cleaned = raw.replace(Regex("[\\\\/?*\\[\\]:]"), "_").trim().ifBlank { "Hoja_${idx + 1}" }
        return cleaned.take(31)
    }

    private fun deduplicateSheetNames(names: List<String>): List<String> {
        val seen = mutableMapOf<String, Int>()
        return names.map { name ->
            val count = seen.getOrDefault(name, 0) + 1
            seen[name] = count
            if (count == 1) name else "${name.take(27)}_$count"
        }
    }

    private fun escapeXmlText(input: String): String = buildString(input.length) {
        input.forEach { ch ->
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                else -> if (ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r') append(ch)
            }
        }
    }

    private fun escapeXmlAttr(input: String): String = escapeXmlText(input).replace("\"", "&quot;")
}
