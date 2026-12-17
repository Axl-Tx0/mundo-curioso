package com.example.services

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.model.CustomQuestionSpec
import com.example.data.model.PrintableTestEntity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object PdfAndPrintService {

    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842
    private const val MARGIN = 44f
    private const val CONTENT_WIDTH = A4_WIDTH - (MARGIN * 2)

    fun generateStudentA4Pdf(
        context: Context,
        test: PrintableTestEntity,
        questions: List<CustomQuestionSpec>
    ): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "prueba_alumna_${test.id}_${System.currentTimeMillis()}.pdf")
        writeTestPdf(file = file, test = test, questions = questions, includeSolutions = false)
        return file
    }

    fun generateSolutionsA4Pdf(
        context: Context,
        test: PrintableTestEntity,
        questions: List<CustomQuestionSpec>
    ): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "solucionario_mama_${test.id}_${System.currentTimeMillis()}.pdf")
        writeTestPdf(file = file, test = test, questions = questions, includeSolutions = true)
        return file
    }

    fun generateProgressReportPdf(
        context: Context,
        title: String,
        lines: List<String>
    ): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "informe_mundo_curioso_${System.currentTimeMillis()}.pdf")
        val doc = PdfDocument()

        val titlePaint = Paint().apply {
            color = Color.rgb(108, 77, 246)
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 27, 46)
            textSize = 11.5f
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
        var y = MARGIN + 10f
        page.canvas.drawText(title, MARGIN, y, titlePaint)
        y += 28f

        for (rawLine in lines) {
            val wrapped = wrapText(rawLine, bodyPaint, CONTENT_WIDTH)
            for (line in wrapped) {
                if (y > A4_HEIGHT - MARGIN) {
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
                    y = MARGIN + 10f
                }
                page.canvas.drawText(line, MARGIN, y, bodyPaint)
                y += 16f
            }
            y += 4f
        }

        doc.finishPage(page)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    fun sharePdfFile(context: Context, file: File, chooserTitle: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun printPdfFile(context: Context, file: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    private fun writeTestPdf(
        file: File,
        test: PrintableTestEntity,
        questions: List<CustomQuestionSpec>,
        includeSolutions: Boolean
    ) {
        val doc = PdfDocument()

        val brandPaint = Paint().apply {
            color = Color.rgb(108, 77, 246)
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(13, 148, 136)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 27, 46)
            textSize = 11.5f
        }
        val boldPaint = Paint().apply {
            color = Color.rgb(30, 27, 46)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val linePaint = Paint().apply {
            color = Color.rgb(180, 175, 210)
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN + 8f

        fun newPage() {
            doc.finishPage(page)
            pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
            canvas = page.canvas
            y = MARGIN + 8f
        }

        // Header
        val docLabel = if (includeSolutions) "SOLUCIONARIO PARA MAMÁ — ${test.title}" else "MUNDO CURIOSO — ${test.title}"
        canvas.drawText(docLabel, MARGIN, y, brandPaint)
        y += 20f
        canvas.drawText("Alumna: ${test.studentName}    Fecha: ${test.dateLabel}    Puntuación: _____ / ${questions.size}", MARGIN, y, subtitlePaint)
        y += 18f
        if (test.instructions.isNotBlank() && !includeSolutions) {
            for (line in wrapText("Instrucciones: ${test.instructions}", bodyPaint, CONTENT_WIDTH)) {
                canvas.drawText(line, MARGIN, y, bodyPaint)
                y += 15f
            }
        }
        canvas.drawLine(MARGIN, y, A4_WIDTH - MARGIN, y, linePaint)
        y += 20f

        questions.forEachIndexed { idx, q ->
            val estimatedNeeded = if (includeSolutions) 76f else if (q.options.isNotEmpty()) 96f else 120f
            if (y + estimatedNeeded > A4_HEIGHT - MARGIN) {
                newPage()
            }

            val promptLines = wrapText("${idx + 1}. ${q.prompt}", boldPaint, CONTENT_WIDTH)
            for (line in promptLines) {
                canvas.drawText(line, MARGIN, y, boldPaint)
                y += 16f
            }

            if (includeSolutions) {
                val ansLines = wrapText("Respuesta esperada: ${q.correctAnswer.ifBlank { "(Respuesta abierta: revisar desarrollo)" }}", subtitlePaint, CONTENT_WIDTH - 12f)
                for (line in ansLines) {
                    canvas.drawText(line, MARGIN + 12f, y, subtitlePaint)
                    y += 15f
                }
                if (q.explanation.isNotBlank()) {
                    for (line in wrapText("Guía: ${q.explanation}", bodyPaint, CONTENT_WIDTH - 12f)) {
                        canvas.drawText(line, MARGIN + 12f, y, bodyPaint)
                        y += 14f
                    }
                }
                y += 10f
            } else {
                if (q.options.isNotEmpty()) {
                    val letters = listOf("A", "B", "C", "D")
                    q.options.take(4).forEachIndexed { optIdx, opt ->
                        val optText = "(  ) ${letters.getOrElse(optIdx) { "-" }}) $opt"
                        for (line in wrapText(optText, bodyPaint, CONTENT_WIDTH - 16f)) {
                            canvas.drawText(line, MARGIN + 16f, y, bodyPaint)
                            y += 15f
                        }
                    }
                    y += 12f
                } else if (test.subjectId == "matematicas") {
                    // Work box for math operations
                    canvas.drawRect(MARGIN + 10f, y, A4_WIDTH - MARGIN, y + 66f, linePaint)
                    canvas.drawText("Espacio para calcular y responder:", MARGIN + 18f, y + 14f, linePaint)
                    y += 80f
                } else {
                    // Ruled writing lines
                    repeat(3) {
                        y += 20f
                        canvas.drawLine(MARGIN + 10f, y, A4_WIDTH - MARGIN, y, linePaint)
                    }
                    y += 16f
                }
            }
        }

        doc.finishPage(page)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val test = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(test) <= maxWidth) {
                current = StringBuilder(test)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return if (lines.isEmpty()) listOf("") else lines
    }

    fun buildStudentA4Html(test: PrintableTestEntity, questions: List<CustomQuestionSpec>): String =
        buildA4Html(test, questions, includeSolutions = false)

    fun buildSolutionsA4Html(test: PrintableTestEntity, questions: List<CustomQuestionSpec>): String =
        buildA4Html(test, questions, includeSolutions = true)

    private fun buildA4Html(
        test: PrintableTestEntity,
        questions: List<CustomQuestionSpec>,
        includeSolutions: Boolean
    ): String {
        val heading = if (includeSolutions) "SOLUCIONARIO PARA MAMÁ — ${test.title}" else "MUNDO CURIOSO — ${test.title}"
        val itemsHtml = questions.mapIndexed { idx, q ->
            if (includeSolutions) {
                "<div class='q'><b>${idx + 1}. ${escapeHtml(q.prompt)}</b><br/>" +
                    "<span class='ans'>Respuesta: ${escapeHtml(q.correctAnswer.ifBlank { "Respuesta abierta" })}</span>" +
                    (if (q.explanation.isNotBlank()) "<br/><small>${escapeHtml(q.explanation)}</small>" else "") +
                    "</div>"
            } else {
                val space = when {
                    q.options.isNotEmpty() -> q.options.joinToString("") { "<div>( ) ${escapeHtml(it)}</div>" }
                    test.subjectId == "matematicas" -> "<div class='box'></div>"
                    else -> "<div class='line'></div><div class='line'></div><div class='line'></div>"
                }
                "<div class='q'><b>${idx + 1}. ${escapeHtml(q.prompt)}</b>$space</div>"
            }
        }.joinToString("\n")

        return """
            <!DOCTYPE html><html lang="es"><head><meta charset="utf-8"/>
            <style>@page{size:A4;margin:18mm;}body{font-family:sans-serif;color:#1E1B2E;}
            h1{color:#6C4DF6;font-size:18pt;}.meta{color:#0D9488;margin-bottom:12px;}
            .q{margin:14px 0;}.box{border:1px solid #B4AFD2;height:56px;margin-top:6px;}
            .line{border-bottom:1px solid #B4AFD2;height:22px;}.ans{color:#0D9488;font-weight:bold;}</style>
            </head><body><h1>${escapeHtml(heading)}</h1>
            <div class="meta">Alumna: ${escapeHtml(test.studentName)} | Fecha: ${escapeHtml(test.dateLabel)} | Puntuación: ____ / ${questions.size}</div>
            ${if (!includeSolutions && test.instructions.isNotBlank()) "<p>${escapeHtml(test.instructions)}</p>" else ""}
            <hr/>$itemsHtml</body></html>
        """.trimIndent()
    }

    private fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}

