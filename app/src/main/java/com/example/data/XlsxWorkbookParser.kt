package com.example.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream

data class SheetBlock(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
)

data class ParsedSheet(
    val name: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val introLines: List<String> = emptyList(),
    val sections: List<SheetBlock> = emptyList(),
    val footnotes: List<String> = emptyList(),
)

data class ParsedWorkbook(
    val fileName: String,
    val sizeKb: Int,
    val sha256Short: String,
    val sheets: List<ParsedSheet>,
)

object XlsxWorkbookParser {

    private const val REL_NS = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
    private val SHEET_MARKER_REGEX = Regex(
        pattern = """^={2,}\s*(?:HOJA\s+\d+\s*:\s*)?(.+?)\s*={2,}$""",
        option = RegexOption.IGNORE_CASE,
    )

    fun parse(fileName: String, inputStream: InputStream): ParsedWorkbook {
        val rawBytes = inputStream.readBytes()
        require(rawBytes.isNotEmpty()) { "El archivo está vacío." }

        val sizeKb = (rawBytes.size / 1024).coerceAtLeast(1)
        val sha256Short = computeSha256Short(rawBytes)

        val looksLikeZip = rawBytes.size >= 4 &&
            rawBytes[0] == 0x50.toByte() &&
            rawBytes[1] == 0x4B.toByte()

        if (fileName.endsWith(".csv", ignoreCase = true) ||
            fileName.endsWith(".tsv", ignoreCase = true) ||
            fileName.endsWith(".txt", ignoreCase = true) ||
            !looksLikeZip
        ) {
            if (!looksLikeZip && !fileName.endsWith(".csv", ignoreCase = true) &&
                !fileName.endsWith(".tsv", ignoreCase = true) &&
                !fileName.endsWith(".txt", ignoreCase = true)
            ) {
                // Check if it looks like plain UTF-8 delimited text before rejecting
                val sample = rawBytes.copyOfRange(0, rawBytes.size.coerceAtMost(512))
                    .toString(Charsets.UTF_8)
                val hasTextMarkers = sample.contains(',') || sample.contains(';') || sample.contains('\t')
                if (!hasTextMarkers) {
                    throw IllegalArgumentException(
                        "El archivo no es un libro .xlsx o .csv válido (si es .xls antiguo, guárdalo como .xlsx o .csv)."
                    )
                }
            }
            return parseCsvAsWorkbook(fileName, sizeKb, sha256Short, rawBytes)
        }

        val entries = HashMap<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(rawBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val name = entry.name.trimStart('/')
                    if (name.endsWith(".xml", ignoreCase = true) ||
                        name.endsWith(".rels", ignoreCase = true)
                    ) {
                        entries[name] = zis.readBytes()
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val workbookBytes = entries["xl/workbook.xml"]
            ?: throw IllegalArgumentException("No se encontró xl/workbook.xml dentro del archivo .xlsx.")

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val relsMap = entries["xl/_rels/workbook.xml.rels"]?.let { parseWorkbookRels(it) } ?: emptyMap()
        val sheetRefs = parseWorkbookSheetRefs(workbookBytes)

        val parsedSheets = sheetRefs.mapIndexedNotNull { idx, (sheetName, rId) ->
            val targetPath = relsMap[rId] ?: "xl/worksheets/sheet${idx + 1}.xml"
            val sheetBytes = entries[targetPath]
                ?: entries.entries.firstOrNull { it.key.equals(targetPath, ignoreCase = true) }?.value
                ?: entries["xl/worksheets/sheet${idx + 1}.xml"]
                ?: return@mapIndexedNotNull null
            parseWorksheet(sheetName, sheetBytes, sharedStrings)
        }

        require(parsedSheets.isNotEmpty()) {
            "No se encontraron pestañas con datos legibles en el libro Excel."
        }

        return ParsedWorkbook(
            fileName = fileName,
            sizeKb = sizeKb,
            sha256Short = sha256Short,
            sheets = parsedSheets,
        )
    }

    fun parsePastedSheets(
        workbookName: String,
        tabs: List<Pair<String, String>>,
    ): ParsedWorkbook {
        val parsedSheets = tabs.mapIndexedNotNull { idx, (rawName, rawText) ->
            val records = splitCsvRecords(rawText.removePrefix("\uFEFF"))
            if (records.isEmpty()) return@mapIndexedNotNull null
            val firstNonBlank = records.firstOrNull { it.isNotBlank() } ?: return@mapIndexedNotNull null
            val delimiter = detectDelimiter(firstNonBlank)
            val allRows = records.map { splitDelimitedLine(it, delimiter) }
            buildParsedSheet(rawName.trim().ifBlank { "Pestaña ${idx + 1}" }, allRows)
        }
        require(parsedSheets.isNotEmpty()) {
            "Pega al menos una tabla con fila de encabezados y datos."
        }
        val totalBytes = tabs.sumOf { it.second.toByteArray(Charsets.UTF_8).size }
        return ParsedWorkbook(
            fileName = workbookName.trim().ifBlank { "Libro pegado de Excel" },
            sizeKb = (totalBytes / 1024).coerceAtLeast(1),
            sha256Short = computeSha256Short(tabs.joinToString("\n") { it.second }.toByteArray(Charsets.UTF_8)),
            sheets = parsedSheets,
        )
    }

    private fun parseCsvAsWorkbook(
        fileName: String,
        sizeKb: Int,
        sha256Short: String,
        rawBytes: ByteArray,
    ): ParsedWorkbook {
        val text = rawBytes.toString(Charsets.UTF_8).removePrefix("\uFEFF")
        val records = splitCsvRecords(text).filter { it.isNotBlank() }
        require(records.isNotEmpty()) { "El archivo CSV está vacío." }

        val sampleLine = records.firstOrNull { line ->
            val firstCell = line.substringBefore(',').substringBefore(';').trim()
            !SHEET_MARKER_REGEX.matches(firstCell) && (line.contains(',') || line.contains(';') || line.contains('\t'))
        } ?: records.first()
        val delimiter = detectDelimiter(sampleLine)

        val buckets = mutableListOf<Pair<String, MutableList<List<String>>>>()
        var currentName = "Hoja 1"
        var currentRows = mutableListOf<List<String>>()
        var foundSheetMarkers = false

        for (record in records) {
            val cells = splitDelimitedLine(record, delimiter)
            val firstNonBlankIdx = cells.indexOfFirst { it.isNotBlank() }
            if (firstNonBlankIdx < 0) continue

            val nonBlankCount = cells.count { it.isNotBlank() }
            val candidate = cells[firstNonBlankIdx].trim()
            val markerMatch = if (nonBlankCount == 1) SHEET_MARKER_REGEX.matchEntire(candidate) else null

            if (markerMatch != null) {
                foundSheetMarkers = true
                if (currentRows.isNotEmpty()) {
                    buckets.add(currentName to currentRows)
                }
                currentName = markerMatch.groupValues[1].trim().ifBlank { "Hoja ${buckets.size + 1}" }
                currentRows = mutableListOf()
            } else {
                currentRows.add(cells)
            }
        }
        if (currentRows.isNotEmpty()) {
            buckets.add(currentName to currentRows)
        }

        val parsedSheets = if (foundSheetMarkers) {
            buckets.mapIndexedNotNull { idx, (name, rows) ->
                buildParsedSheet(name.ifBlank { "Hoja ${idx + 1}" }, rows)
            }
        } else {
            val defaultName = fileName.substringBeforeLast('.').ifBlank { "Hoja 1" }.take(28)
            listOfNotNull(buildParsedSheet(defaultName, buckets.firstOrNull()?.second.orEmpty()))
        }

        require(parsedSheets.isNotEmpty()) { "No se encontraron hojas con datos legibles en el CSV." }

        return ParsedWorkbook(
            fileName = fileName,
            sizeKb = sizeKb,
            sha256Short = sha256Short,
            sheets = parsedSheets,
        )
    }

    private fun buildParsedSheet(
        sheetName: String,
        rawRows: List<List<String>>,
    ): ParsedSheet? {
        if (rawRows.isEmpty()) return null

        val introLines = mutableListOf<String>()
        val footnotes = mutableListOf<String>()
        val blocks = mutableListOf<SheetBlock>()

        val pendingSingles = mutableListOf<String>()
        var currentTitle: String? = null
        var currentColIndices: List<Int>? = null
        var currentHeaders: List<String>? = null
        var currentRows = mutableListOf<List<String>>()

        fun flushActiveBlock() {
            val h = currentHeaders
            val cols = currentColIndices
            if (h != null && cols != null) {
                val cleanHeaders = normalizeHeaders(h)
                val cleanRows = currentRows.map { r ->
                    cols.map { colIdx -> r.getOrElse(colIdx) { "" }.trim() }
                }
                blocks.add(
                    SheetBlock(
                        title = currentTitle?.takeIf { it.isNotBlank() } ?: sheetName,
                        headers = cleanHeaders,
                        rows = cleanRows,
                    )
                )
            }
            currentTitle = null
            currentColIndices = null
            currentHeaders = null
            currentRows = mutableListOf()
        }

        for (rawRow in rawRows) {
            val nonBlankCols = rawRow.indices.filter { rawRow[it].isNotBlank() }
            if (nonBlankCols.isEmpty()) continue

            if (nonBlankCols.size == 1) {
                val singleText = rawRow[nonBlankCols[0]].trim()
                pendingSingles.add(singleText)
                continue
            }

            // Multi-column row (nonBlankCols.size >= 2)
            val activeCols = currentColIndices
            if (activeCols == null) {
                // Opening the very first table block
                if (pendingSingles.isNotEmpty()) {
                    val last = pendingSingles.last()
                    if (last.length <= 85 && !last.endsWith(".")) {
                        currentTitle = pendingSingles.removeAt(pendingSingles.lastIndex)
                    }
                    introLines.addAll(pendingSingles)
                    pendingSingles.clear()
                }
                currentColIndices = nonBlankCols
                currentHeaders = nonBlankCols.map { rawRow[it].trim() }
            } else if (pendingSingles.isNotEmpty()) {
                // Pending single-cell lines appeared between previous table and this new table
                flushActiveBlock()
                val last = pendingSingles.last()
                if (last.length <= 85 && !last.endsWith(".")) {
                    currentTitle = pendingSingles.removeAt(pendingSingles.lastIndex)
                }
                if (pendingSingles.isNotEmpty()) {
                    footnotes.addAll(pendingSingles)
                    pendingSingles.clear()
                }
                currentColIndices = nonBlankCols
                currentHeaders = nonBlankCols.map { rawRow[it].trim() }
            } else if (
                nonBlankCols.any { it !in activeCols } ||
                isMiniTableHeaderAfterNumericData(rawRow, activeCols, currentRows)
            ) {
                // Adjacent sub-table started without an intervening 1-column heading
                flushActiveBlock()
                currentTitle = rawRow[nonBlankCols.first()].trim()
                currentColIndices = nonBlankCols
                currentHeaders = nonBlankCols.map { rawRow[it].trim() }
            } else {
                // Normal data row belonging to current block
                currentRows.add(rawRow)
            }
        }

        flushActiveBlock()

        if (pendingSingles.isNotEmpty()) {
            if (blocks.isEmpty()) {
                introLines.addAll(pendingSingles)
            } else {
                footnotes.addAll(pendingSingles)
            }
        }

        if (blocks.isEmpty() && introLines.isEmpty()) return null

        val primaryBlock = blocks.maxByOrNull { it.rows.size }
        val defaultHeaders = primaryBlock?.headers ?: listOf("Contenido")
        val defaultRows = primaryBlock?.rows ?: introLines.map { listOf(it) }

        return ParsedSheet(
            name = sheetName,
            headers = defaultHeaders,
            rows = defaultRows,
            introLines = introLines,
            sections = blocks,
            footnotes = footnotes,
        )
    }

    private fun isMiniTableHeaderAfterNumericData(
        candidateRow: List<String>,
        activeCols: List<Int>,
        previousRows: List<List<String>>,
    ): Boolean {
        if (previousRows.isEmpty() || activeCols.size < 2) return false
        val valueColIdx = activeCols[1]
        val prevValues = previousRows.mapNotNull { r ->
            r.getOrElse(valueColIdx) { "" }.trim().takeIf { it.isNotEmpty() }
        }
        if (prevValues.isEmpty()) return false
        val allPrevNumeric = prevValues.all { it.replace(",", ".").toDoubleOrNull() != null }
        val candidateCell = candidateRow.getOrElse(valueColIdx) { "" }.trim()
        val candidateIsNonNumericHeader = candidateCell.isNotEmpty() &&
            candidateCell.replace(",", ".").toDoubleOrNull() == null
        return allPrevNumeric && candidateIsNonNumericHeader
    }

    private fun detectDelimiter(line: String): Char = when {
        line.contains('\t') -> '\t'
        line.count { it == ';' } > line.count { it == ',' } -> ';'
        else -> ','
    }

    private fun splitCsvRecords(text: String): List<String> {
        val records = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '"' -> {
                    sb.append(c)
                    if (inQuotes && i + 1 < text.length && text[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == '\r' -> {
                    if (!inQuotes) {
                        if (i + 1 < text.length && text[i + 1] == '\n') i++
                        records.add(sb.toString())
                        sb.clear()
                    } else {
                        sb.append(' ')
                    }
                }
                c == '\n' -> {
                    if (!inQuotes) {
                        records.add(sb.toString())
                        sb.clear()
                    } else {
                        sb.append(' ')
                    }
                }
                else -> sb.append(c)
            }
            i++
        }
        if (sb.isNotEmpty()) {
            records.add(sb.toString())
        }
        return records
    }

    private fun splitDelimitedLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == delimiter && !inQuotes -> {
                    result.add(sb.toString().trim())
                    sb.clear()
                }
                else -> sb.append(c)
            }
            i++
        }
        result.add(sb.toString().trim())
        return result
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val list = ArrayList<String>()
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(ByteArrayInputStream(bytes), "UTF-8")
        }
        var inSi = false
        var inPhonetic = false
        val currentText = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "si" -> {
                        inSi = true
                        currentText.clear()
                    }
                    "rPh" -> inPhonetic = true
                    "t" -> if (inSi && !inPhonetic) {
                        currentText.append(parser.nextText())
                    }
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "rPh" -> inPhonetic = false
                    "si" -> {
                        if (inSi) {
                            list.add(currentText.toString())
                            inSi = false
                        }
                    }
                }
            }
            event = parser.next()
        }
        return list
    }

    private fun parseWorkbookRels(bytes: ByteArray): Map<String, String> {
        val map = HashMap<String, String>()
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(ByteArrayInputStream(bytes), "UTF-8")
        }
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "Relationship") {
                val id = parser.getAttributeValue(null, "Id")
                val target = parser.getAttributeValue(null, "Target")
                if (!id.isNullOrBlank() && !target.isNullOrBlank()) {
                    val cleaned = target.removePrefix("../").trimStart('/')
                    val normalized = if (cleaned.startsWith("xl/")) cleaned else "xl/$cleaned"
                    map[id] = normalized
                }
            }
            event = parser.next()
        }
        return map
    }

    private fun parseWorkbookSheetRefs(bytes: ByteArray): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(ByteArrayInputStream(bytes), "UTF-8")
        }
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "sheet") {
                val name = parser.getAttributeValue(null, "name") ?: "Hoja ${list.size + 1}"
                var rId = parser.getAttributeValue(REL_NS, "id")
                    ?: parser.getAttributeValue(null, "r:id")
                if (rId == null) {
                    for (i in 0 until parser.attributeCount) {
                        val attrName = parser.getAttributeName(i)
                        if (attrName == "id" || attrName.endsWith(":id")) {
                            rId = parser.getAttributeValue(i)
                            break
                        }
                    }
                }
                list.add(name to (rId ?: ""))
            }
            event = parser.next()
        }
        return list
    }

    private fun parseWorksheet(
        sheetName: String,
        bytes: ByteArray,
        sharedStrings: List<String>,
    ): ParsedSheet? {
        val rawRows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(ByteArrayInputStream(bytes), "UTF-8")
        }

        var currentRow: MutableList<String>? = null
        var colCursor = 0
        var activeColIdx = -1
        var activeCellType: String? = null
        var inInlineString = false
        val cellBuffer = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> {
                        currentRow = mutableListOf()
                        colCursor = 0
                    }
                    "c" -> {
                        val ref = parser.getAttributeValue(null, "r")
                        activeColIdx = decodeColumnIndex(ref) ?: colCursor
                        activeCellType = parser.getAttributeValue(null, "t")
                        inInlineString = false
                        cellBuffer.clear()
                    }
                    "is" -> inInlineString = true
                    "v" -> {
                        if (activeColIdx >= 0) {
                            cellBuffer.append(parser.nextText())
                        }
                    }
                    "t" -> {
                        if (activeColIdx >= 0 && inInlineString) {
                            cellBuffer.append(parser.nextText())
                        }
                    }
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "is" -> inInlineString = false
                    "c" -> {
                        val row = currentRow
                        if (row != null && activeColIdx >= 0) {
                            while (row.size <= activeColIdx) row.add("")
                            val formatted = formatCellValue(
                                raw = cellBuffer.toString(),
                                cellType = activeCellType,
                                sharedStrings = sharedStrings,
                            )
                            row[activeColIdx] = formatted
                            colCursor = activeColIdx + 1
                        }
                        activeColIdx = -1
                        activeCellType = null
                    }
                    "row" -> {
                        val row = currentRow
                        if (row != null && row.any { it.isNotBlank() }) {
                            rawRows.add(row)
                        }
                        currentRow = null
                    }
                }
            }
            event = parser.next()
        }

        return buildParsedSheet(sheetName, rawRows)
    }

    private fun decodeColumnIndex(cellRef: String?): Int? {
        if (cellRef.isNullOrBlank()) return null
        var col = 0
        var hasLetters = false
        for (ch in cellRef) {
            if (ch in 'A'..'Z') {
                hasLetters = true
                col = col * 26 + (ch - 'A' + 1)
            } else if (ch in 'a'..'z') {
                hasLetters = true
                col = col * 26 + (ch - 'a' + 1)
            } else {
                break
            }
        }
        return if (hasLetters) col - 1 else null
    }

    private fun formatCellValue(
        raw: String,
        cellType: String?,
        sharedStrings: List<String>,
    ): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return when (cellType) {
            "s" -> {
                val idx = trimmed.toIntOrNull() ?: return ""
                sharedStrings.getOrElse(idx) { "" }.trim()
            }
            "b" -> if (trimmed == "1" || trimmed.equals("true", ignoreCase = true)) "Sí" else "No"
            "inlineStr", "str", "e" -> trimmed
            else -> {
                val d = trimmed.toDoubleOrNull()
                if (d != null && d % 1.0 == 0.0 && !trimmed.contains('E', ignoreCase = true) && trimmed.length < 15) {
                    d.toLong().toString()
                } else {
                    trimmed
                }
            }
        }
    }

    private fun normalizeHeaders(raw: List<String>): List<String> {
        val trimmed = raw.toMutableList()
        while (trimmed.isNotEmpty() && trimmed.last().isBlank()) {
            trimmed.removeAt(trimmed.lastIndex)
        }
        val seen = HashMap<String, Int>()
        return trimmed.mapIndexed { idx, h ->
            val base = h.trim().ifBlank { "Columna ${idx + 1}" }
            val count = (seen[base] ?: 0) + 1
            seen[base] = count
            if (count == 1) base else "$base ($count)"
        }
    }

    private fun computeSha256Short(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val hex = digest.joinToString("") { "%02x".format(it) }
        return "sha256:${hex.take(12)}..."
    }
}
