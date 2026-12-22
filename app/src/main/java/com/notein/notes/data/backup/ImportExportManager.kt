package com.notein.notes.data.backup

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.notein.notes.data.local.NoteinDatabase
import com.notein.notes.data.model.NoteEntity
import com.notein.notes.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat(val extension: String, val mimeType: String) {
    JSON("json", "application/json"),
    TXT("txt", "text/plain"),
    PDF("pdf", "application/pdf"),
    HTML("html", "text/html")
}

@Serializable
data class ImportedNoteItem(
    val title: String,
    val content: String,
    val category: String = "عام",
    val createdAt: Long = System.currentTimeMillis()
)

class ImportExportManager(
    private val context: Context,
    private val db: NoteinDatabase
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun plainNote(note: NoteEntity): NoteBackupDto {
        val text = if (note.isLocked) {
            // Never leak ciphertext or silently decrypt locked data in a background export.
            // The UI must first obtain PIN/biometric approval and pass only unlocked notes.
            ""
        } else note.content
        return NoteBackupDto(
            id = note.id,
            title = note.title,
            content = text,
            category = note.category,
            isFavorite = note.isFavorite,
            isImportant = note.isImportant,
            isArchived = note.isArchived,
            isDeleted = note.isDeleted,
            isLocked = note.isLocked,
            createdAt = note.createdAt,
            updatedAt = note.updatedAt,
            deletedAt = note.deletedAt
        )
    }

    suspend fun exportNotesToUri(
        notes: List<NoteEntity>,
        format: ExportFormat,
        uri: Uri
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            require(notes.isNotEmpty()) { "No notes selected to export" }
            val plainNotes = notes.map { plainNote(it) }
            val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

            context.contentResolver.openOutputStream(uri)?.use { os ->
                when (format) {
                    ExportFormat.JSON -> {
                        val content = json.encodeToString(plainNotes)
                        os.write(content.toByteArray(Charsets.UTF_8))
                    }

                    ExportFormat.TXT -> {
                        val sb = StringBuilder()
                        plainNotes.forEachIndexed { idx, n ->
                            if (idx > 0) sb.append("\n\n====================================\n\n")
                            sb.append(n.title.ifBlank { "بدون عنوان" }).append("\n")
                            sb.append(sdf.format(Date(n.updatedAt))).append(" | ").append(n.category).append("\n")
                            sb.append("------------------------------------\n")
                            sb.append(n.content)
                        }
                        os.write(sb.toString().toByteArray(Charsets.UTF_8))
                    }

                    ExportFormat.HTML -> {
                        val sb = StringBuilder()
                        sb.append(
                            """
                            <!DOCTYPE html>
                            <html dir="rtl" lang="ar">
                            <head>
                              <meta charset="UTF-8" />
                              <title>Notein Export</title>
                              <style>
                                body { font-family: sans-serif; background: #0B0F19; color: #F8FAFC; padding: 24px; }
                                .note { background: #111827; border: 1px solid #F5C451; border-radius: 12px; padding: 20px; margin-bottom: 20px; }
                                h2 { color: #F5C451; margin-top: 0; }
                                .meta { color: #94A3B8; font-size: 12px; margin-bottom: 12px; }
                                pre { white-space: pre-wrap; font-family: inherit; line-height: 1.7; }
                              </style>
                            </head>
                            <body>
                            """.trimIndent()
                        )
                        plainNotes.forEach { n ->
                            sb.append("<div class=\"note\">")
                            sb.append("<h2>").append(escapeHtml(n.title.ifBlank { "بدون عنوان" })).append("</h2>")
                            sb.append("<div class=\"meta\">").append(escapeHtml(sdf.format(Date(n.updatedAt)))).append(" • ").append(escapeHtml(n.category)).append("</div>")
                            sb.append("<pre>").append(escapeHtml(n.content)).append("</pre>")
                            sb.append("</div>")
                        }
                        sb.append("</body></html>")
                        os.write(sb.toString().toByteArray(Charsets.UTF_8))
                    }

                    ExportFormat.PDF -> {
                        val pdf = PdfDocument()
                        val pageWidth = 595
                        val pageHeight = 842
                        val margin = 44
                        val contentWidth = pageWidth - margin * 2

                        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.parseColor("#111827")
                            textSize = 18f
                            typeface = Typeface.DEFAULT_BOLD
                        }
                        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.parseColor("#6B7280")
                            textSize = 10f
                        }
                        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.parseColor("#1F2937")
                            textSize = 12f
                        }
                        val linePaint = Paint().apply {
                            color = Color.parseColor("#D49B2A")
                            strokeWidth = 2f
                        }

                        var pageNum = 1
                        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                        var canvas = page.canvas
                        var y = margin.toFloat()

                        fun newPage() {
                            pdf.finishPage(page)
                            pageNum++
                            page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                            canvas = page.canvas
                            y = margin.toFloat()
                        }

                        plainNotes.forEach { note ->
                            if (y > pageHeight - 140) newPage()

                            val titleLayout = StaticLayout.Builder.obtain(
                                note.title.ifBlank { "بدون عنوان" }, 0,
                                note.title.ifBlank { "بدون عنوان" }.length,
                                titlePaint, contentWidth
                            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

                            canvas.save()
                            canvas.translate(margin.toFloat(), y)
                            titleLayout.draw(canvas)
                            canvas.restore()
                            y += titleLayout.height + 6f

                            canvas.drawText("${sdf.format(Date(note.updatedAt))}  |  ${note.category}", margin.toFloat(), y + 10f, metaPaint)
                            y += 18f

                            canvas.drawLine(margin.toFloat(), y, (pageWidth - margin).toFloat(), y, linePaint)
                            y += 14f

                            val bodyText = note.content.ifEmpty { " " }
                            val bodyLayout = StaticLayout.Builder.obtain(
                                bodyText, 0, bodyText.length, bodyPaint, contentWidth
                            ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(4f, 1.15f).build()

                            if (y + bodyLayout.height <= pageHeight - margin) {
                                canvas.save()
                                canvas.translate(margin.toFloat(), y)
                                bodyLayout.draw(canvas)
                                canvas.restore()
                                y += bodyLayout.height + 28f
                            } else {
                                // Paginate long notes line-by-line
                                for (lineIdx in 0 until bodyLayout.lineCount) {
                                    val lineTop = bodyLayout.getLineTop(lineIdx)
                                    val lineBottom = bodyLayout.getLineBottom(lineIdx)
                                    val lineHeight = (lineBottom - lineTop).toFloat()
                                    if (y + lineHeight > pageHeight - margin) {
                                        newPage()
                                    }
                                    val start = bodyLayout.getLineStart(lineIdx)
                                    val end = bodyLayout.getLineEnd(lineIdx)
                                    val lineStr = bodyText.substring(start, end)
                                    canvas.drawText(lineStr, margin.toFloat(), y - bodyLayout.getLineAscent(lineIdx), bodyPaint)
                                    y += lineHeight
                                }
                                y += 24f
                            }
                        }

                        pdf.finishPage(page)
                        pdf.writeTo(os)
                        pdf.close()
                    }
                }
                os.flush()
            } ?: error("Cannot write to selected file")

            plainNotes.size
        }
    }

    suspend fun importFromUri(uri: Uri, fileNameHint: String?): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Cannot read selected file")
            require(rawBytes.isNotEmpty()) { "Selected file is empty" }

            val ext = fileNameHint?.substringAfterLast('.', "")?.lowercase(Locale.ROOT) ?: ""
            val items: List<ImportedNoteItem> = when {
                ext == "pdf" || rawBytes.take(4) == "%PDF".toByteArray().toList() -> {
                    val extracted = extractTextFromPdfBytes(rawBytes)
                    require(extracted.isNotBlank()) { "Could not extract readable text from this PDF" }
                    val title = fileNameHint?.substringBeforeLast('.') ?: "Imported PDF"
                    listOf(ImportedNoteItem(title = title, content = extracted))
                }

                ext == "html" || ext == "htm" || rawBytes.decodeToString().trimStart().startsWith("<", ignoreCase = true) -> {
                    val html = rawBytes.decodeToString()
                    val title = Regex("<title>(.*?)</title>", RegexOption.IGNORE_CASE).find(html)?.groupValues?.getOrNull(1)?.trim()
                        ?: fileNameHint?.substringBeforeLast('.')
                        ?: "Imported HTML"
                    val plain = html
                        .replace(Regex("<(br|p|div|li|h[1-6])[^>]*>", RegexOption.IGNORE_CASE), "\n")
                        .replace(Regex("<style[^>]*>.*?</style>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
                        .replace(Regex("<script[^>]*>.*?</script>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
                        .replace(Regex("<[^>]+>"), "")
                        .replace("&nbsp;", " ")
                        .replace("&amp;", "&")
                        .replace("&lt;", "<")
                        .replace("&gt;", ">")
                        .replace(Regex("\n{3,}"), "\n\n")
                        .trim()
                    require(plain.isNotBlank()) { "HTML document contains no text" }
                    listOf(ImportedNoteItem(title = title, content = plain))
                }

                ext == "json" || rawBytes.decodeToString().trimStart().let { it.startsWith("{") || it.startsWith("[") } -> {
                    val text = rawBytes.decodeToString()
                    // Try full NoteinBackupPackage first
                    val asPackage = runCatching { json.decodeFromString<NoteinBackupPackage>(text) }.getOrNull()
                    if (asPackage != null && asPackage.notes.isNotEmpty()) {
                        asPackage.notes.map { ImportedNoteItem(it.title, it.content, it.category, it.createdAt) }
                    } else {
                        val asList = runCatching { json.decodeFromString<List<NoteBackupDto>>(text) }.getOrNull()
                        if (asList != null) {
                            asList.map { ImportedNoteItem(it.title, it.content, it.category, it.createdAt) }
                        } else {
                            val single = json.decodeFromString<NoteBackupDto>(text)
                            listOf(ImportedNoteItem(single.title, single.content, single.category, single.createdAt))
                        }
                    }
                }

                else -> {
                    val text = rawBytes.decodeToString().trim()
                    require(text.isNotBlank()) { "Text file is empty" }
                    val lines = text.lines()
                    val title = lines.firstOrNull()?.take(80)?.ifBlank { null }
                        ?: fileNameHint?.substringBeforeLast('.')
                        ?: "Imported Note"
                    val body = if (lines.size > 1) lines.drop(1).joinToString("\n").trimStart() else text
                    listOf(ImportedNoteItem(title = title, content = body))
                }
            }

            val seenFingerprints = db.noteDao().getAllNotesOnce()
                .map { "${it.title.trim()}|${it.content.trim()}" }
                .toMutableSet()

            val now = System.currentTimeMillis()
            val toInsert = items.mapNotNull { item ->
                val safeTitle = item.title.trim().take(240)
                val safeContent = item.content.trim()
                if (safeTitle.isBlank() && safeContent.isBlank()) return@mapNotNull null

                val fp = "$safeTitle|$safeContent"
                if (!seenFingerprints.add(fp)) null
                else NoteEntity(
                    title = safeTitle.ifBlank { "ملاحظة مستوردة" },
                    content = safeContent,
                    category = item.category.trim().ifBlank { "عام" }.take(80),
                    createdAt = item.createdAt.takeIf { it > 0L } ?: now,
                    updatedAt = now
                )
            }
            if (toInsert.isNotEmpty()) {
                db.noteDao().insertNotes(toInsert)
            }
            toInsert.size
        }
    }

    private fun extractTextFromPdfBytes(bytes: ByteArray): String {
        val raw = String(bytes, Charsets.ISO_8859_1)
        val matches = Regex("\\(([^()]{2,500})\\)").findAll(raw)
        val parts = matches.map { m ->
            m.groupValues[1]
                .replace("\\(", "(")
                .replace("\\)", ")")
                .replace("\\n", "\n")
        }.filter { s -> s.any { it.isLetterOrDigit() } }.toList()
        return parts.joinToString(" ").trim()
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
