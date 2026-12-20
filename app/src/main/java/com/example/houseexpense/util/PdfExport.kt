package com.example.houseexpense.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.houseexpense.data.ExpenseEntity
import com.example.houseexpense.data.MemberTotal
import com.example.houseexpense.data.PurposeTotal
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/**
 * Builds PDF copies of the Expense Sheet and the Hisaab report, then opens the share sheet
 * so the user can save them to Files or Drive, or send them on.
 */
object PdfExport {

    private const val PAGE_W = 595      // A4 width in points
    private const val PAGE_H = 842      // A4 height in points
    private const val MARGIN = 36f
    private const val ROW_H = 20f
    private const val BOTTOM_LIMIT = 790f

    private const val X_NO = 36f
    private const val X_DATE = 84f
    private const val X_TIME = 170f
    private const val X_NAME = 252f
    private const val X_PURPOSE = 352f
    private const val X_AMOUNT = 559f   // right edge of the amount column

    private val ink = Color.rgb(20, 28, 44)
    private val muted = Color.rgb(100, 110, 125)
    private val accent = Color.rgb(8, 145, 178)
    private val red = Color.rgb(190, 30, 60)
    private val band = Color.rgb(236, 241, 247)
    private val lineColor = Color.rgb(205, 212, 222)

    /** Expense sheet for one period: a table with serial, date, time, name, purpose and amount. */
    fun exportSheet(
        context: Context,
        periodTitle: String,
        expenses: List<ExpenseEntity>,
        received: Long,
        spent: Long
    ): File {
        val doc = PdfDocument()
        val pages = PdfPages(doc)
        pages.newPage()
        pages.y = heading(pages.canvas, "House Expense Sheet", periodTitle)
        text(
            pages.canvas,
            "Received ${formatRs(received)}     Spent ${formatRs(spent)}     Remaining ${formatRs(received - spent)}",
            MARGIN,
            pages.y + 12f,
            11f,
            ink
        )
        pages.y += 28f
        pages.y = columnHeader(pages.canvas, pages.y)

        for (e in expenses) {
            if (pages.full(ROW_H)) {
                pages.newPage()
                pages.y = columnHeader(pages.canvas, pages.y)
            }
            pages.y = sheetRow(pages.canvas, pages.y, e)
        }
        if (pages.full(ROW_H)) pages.newPage()
        pages.y = totalRow(pages.canvas, pages.y, expenses.size, spent)
        pages.finish()
        return save(context, doc, "Expense_Sheet_${safeName(periodTitle)}.pdf")
    }

    /** Hisaab report for one period: summary, where money went, biggest entry and breakdowns. */
    fun exportHisaab(
        context: Context,
        periodTitle: String,
        received: Long,
        spent: Long,
        byPurpose: List<PurposeTotal>,
        byMember: List<MemberTotal>,
        biggest: ExpenseEntity?
    ): File {
        val doc = PdfDocument()
        val pages = PdfPages(doc)
        pages.newPage()
        pages.y = heading(pages.canvas, "House Hisaab", periodTitle)

        section(pages, "Summary")
        labelRow(pages, "Received", formatRs(received))
        labelRow(pages, "Spent", formatRs(spent), red)
        labelRow(pages, "Remaining", formatRs(received - spent), ink, bold = true)

        section(pages, "Where most money went")
        val top = byPurpose.firstOrNull()
        if (top == null) {
            labelRow(pages, "No spending in this period", "")
        } else {
            labelRow(
                pages,
                top.purpose,
                "${formatRs(top.total)} · ${percentOf(top.total, spent)}%",
                bold = true
            )
        }

        section(pages, "Biggest single entry")
        if (biggest == null) {
            labelRow(pages, "No entries in this period", "")
        } else {
            labelRow(
                pages,
                "${biggest.memberName} · ${formatFullDate(LocalDate.ofEpochDay(biggest.dateEpochDay))}",
                formatRs(biggest.amount)
            )
        }

        section(pages, "Top spender")
        val topMember = byMember.firstOrNull()
        if (topMember == null) {
            labelRow(pages, "No spending yet", "")
        } else {
            labelRow(
                pages,
                topMember.memberName,
                "${formatRs(topMember.total)} · ${percentOf(topMember.total, spent)}%",
                bold = true
            )
        }

        section(pages, "By purpose")
        byPurpose.forEach { p ->
            labelRow(pages, p.purpose, "${formatRs(p.total)} · ${percentOf(p.total, spent)}%")
        }

        section(pages, "By member (who spent)")
        byMember.forEach { m ->
            labelRow(pages, m.memberName, "${formatRs(m.total)} · ${percentOf(m.total, spent)}%")
        }

        pages.finish()
        return save(context, doc, "Hisaab_${safeName(periodTitle)}.pdf")
    }

    /** Opens the Android share sheet for the PDF (Save to Files or Drive, WhatsApp, Print...). */
    fun share(context: Context, file: File, subject: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            clipData = ClipData.newRawUri(subject, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Export PDF"))
    }

    // ---- drawing helpers ----

    private fun heading(c: Canvas, title: String, subtitle: String): Float {
        text(c, title, MARGIN, MARGIN + 16f, 18f, ink, bold = true)
        text(c, subtitle, MARGIN, MARGIN + 34f, 11f, muted)
        text(c, "Printed on " + formatFullDate(LocalDate.now()), MARGIN, MARGIN + 50f, 9f, muted)
        return MARGIN + 62f
    }

    private fun columnHeader(c: Canvas, y: Float): Float {
        fill(c, y, band)
        val base = y + 14f
        text(c, "NO.", X_NO, base, 9f, muted, bold = true)
        text(c, "DATE", X_DATE, base, 9f, muted, bold = true)
        text(c, "TIME", X_TIME, base, 9f, muted, bold = true)
        text(c, "NAME", X_NAME, base, 9f, muted, bold = true)
        text(c, "PURPOSE", X_PURPOSE, base, 9f, muted, bold = true)
        text(c, "AMOUNT", X_AMOUNT, base, 9f, muted, bold = true, align = Paint.Align.RIGHT)
        return y + ROW_H
    }

    private fun sheetRow(c: Canvas, y: Float, e: ExpenseEntity): Float {
        val base = y + 14f
        text(c, formatSerial(e.serial), X_NO, base, 10f, accent)
        text(c, formatFullDate(LocalDate.ofEpochDay(e.dateEpochDay)), X_DATE, base, 10f, ink)
        text(c, formatTime(e.minuteOfDay), X_TIME, base, 10f, muted)
        text(c, e.memberName, X_NAME, base, 10f, ink)
        text(c, e.purpose, X_PURPOSE, base, 10f, ink)
        text(c, formatPlain(e.amount), X_AMOUNT, base, 10f, red, align = Paint.Align.RIGHT)
        divider(c, y + ROW_H)
        return y + ROW_H
    }

    private fun totalRow(c: Canvas, y: Float, count: Int, spent: Long): Float {
        fill(c, y, band)
        val base = y + 14f
        text(c, "TOTAL · $count entries", X_NO, base, 10f, ink, bold = true)
        text(c, formatPlain(spent), X_AMOUNT, base, 10f, ink, bold = true, align = Paint.Align.RIGHT)
        return y + ROW_H
    }

    private fun section(pages: PdfPages, title: String) {
        if (pages.full(ROW_H * 2)) pages.newPage()
        pages.y += 10f
        text(pages.canvas, title.uppercase(), MARGIN, pages.y + 12f, 9f, accent, bold = true)
        pages.y += 18f
    }

    private fun labelRow(
        pages: PdfPages,
        label: String,
        value: String,
        color: Int = ink,
        bold: Boolean = false
    ) {
        if (pages.full(ROW_H)) pages.newPage()
        val base = pages.y + 14f
        text(pages.canvas, label, MARGIN, base, 11f, ink, bold)
        text(pages.canvas, value, PAGE_W - MARGIN, base, 11f, color, bold, Paint.Align.RIGHT)
        divider(pages.canvas, pages.y + ROW_H)
        pages.y += ROW_H
    }

    private fun fill(c: Canvas, top: Float, fillColor: Int) {
        val p = Paint()
        p.color = fillColor
        c.drawRect(MARGIN, top, PAGE_W - MARGIN, top + ROW_H, p)
    }

    private fun divider(c: Canvas, y: Float) {
        val p = Paint().apply {
            color = lineColor
            strokeWidth = 0.6f
        }
        c.drawLine(MARGIN, y, PAGE_W - MARGIN, y, p)
    }

    private fun text(
        c: Canvas,
        s: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            textAlign = align
        }
        c.drawText(s, x, y, p)
    }

    // ---- page and file handling ----

    /** Keeps track of the current page and the vertical position on it. */
    private class PdfPages(private val doc: PdfDocument) {
        private var number = 0
        private var open: PdfDocument.Page? = null
        lateinit var canvas: Canvas
        var y = MARGIN

        fun newPage() {
            open?.let { doc.finishPage(it) }
            number++
            val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, number).create())
            open = page
            canvas = page.canvas
            y = MARGIN
        }

        /** True when a line of this height would run past the bottom margin. */
        fun full(height: Float): Boolean = y + height > BOTTOM_LIMIT

        fun finish() {
            open?.let { doc.finishPage(it) }
            open = null
        }
    }

    private fun save(context: Context, doc: PdfDocument, name: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, name)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    private fun safeName(title: String): String =
        title.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_')
}
