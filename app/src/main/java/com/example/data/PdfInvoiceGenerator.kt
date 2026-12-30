package com.example.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates crisp, offline A4 PDF booking receipts and check-out invoices
 * styled in the Live Inn Stay B&B palette using Android's native PdfDocument API.
 */
object PdfInvoiceGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f
    private const val INVOICE_DIR = "invoices"

    // Live Inn Stay B&B brand colors
    private val COLOR_DEEP_PINE = Color.parseColor("#153023")
    private val COLOR_FOREST_GREEN = Color.parseColor("#1E4D38")
    private val COLOR_ANTIQUE_BRASS = Color.parseColor("#C5A059")
    private val COLOR_WARM_CREAM = Color.parseColor("#F8F5EE")
    private val COLOR_SAGE_TINT = Color.parseColor("#E8EFEA")
    private val COLOR_BORDER = Color.parseColor("#D4CCC0")
    private val COLOR_TEXT_PRIMARY = Color.parseColor("#1A241E")
    private val COLOR_TEXT_MUTED = Color.parseColor("#5F6B64")
    private val COLOR_ERROR_BG = Color.parseColor("#FBEAEA")
    private val COLOR_ERROR_TEXT = Color.parseColor("#8C2D2D")

    private data class InvoiceData(
        val documentLabel: String,
        val bookingCode: String,
        val bookingStatus: String,
        val paymentStatus: String,
        val guestName: String,
        val guestPhone: String,
        val guestEmail: String,
        val roomName: String,
        val checkIn: String,
        val checkOut: String,
        val nights: Long,
        val adults: Long,
        val children: Long,
        val guestCount: Long,
        val pricePerNight: Long,
        val totalAmount: Long,
        val specialRequests: String,
        val rejectionReason: String,
        val checkedOutAtDisplay: String,
    )

    fun suggestedFileName(bookingCode: String, isCheckOut: Boolean = false): String {
        val safeCode = bookingCode.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "booking" }
        val prefix = if (isCheckOut) "LiveInn_Invoice" else "LiveInn_Receipt"
        return "${prefix}_${safeCode}.pdf"
    }

    fun generateForBooking(
        context: Context,
        booking: BookingItem,
        settings: PropertySettings,
    ): File? {
        val isRejected = booking.bookingStatus == "Rejected"
        val isCompleted = booking.bookingStatus == "Completed"
        val label = when {
            isRejected -> "BOOKING DECISION NOTICE"
            isCompleted -> "STAY INVOICE"
            booking.bookingStatus == "Confirmed" -> "CONFIRMED BOOKING RECEIPT"
            else -> "BOOKING REQUEST RECEIPT"
        }
        val data = InvoiceData(
            documentLabel = label,
            bookingCode = booking.bookingCode.ifBlank { booking.id },
            bookingStatus = booking.bookingStatus,
            paymentStatus = booking.paymentStatus,
            guestName = booking.guestName.ifBlank { "Guest" },
            guestPhone = booking.guestPhone,
            guestEmail = booking.guestEmail,
            roomName = booking.roomName.ifBlank { "Room" },
            checkIn = booking.checkIn,
            checkOut = booking.checkOut,
            nights = booking.nights.coerceAtLeast(1L),
            adults = booking.adults.coerceAtLeast(1L),
            children = booking.children.coerceAtLeast(0L),
            guestCount = booking.guestCount.coerceAtLeast(1L),
            pricePerNight = booking.pricePerNight.takeIf { it > 0L }
                ?: (booking.totalAmount / booking.nights.coerceAtLeast(1L)),
            totalAmount = booking.totalAmount,
            specialRequests = booking.specialRequests,
            rejectionReason = booking.rejectionReason,
            checkedOutAtDisplay = "",
        )
        return renderPdf(context, data, settings, suggestedFileName(data.bookingCode, isCheckOut = isCompleted))
    }

    fun generateForCustomerRecord(
        context: Context,
        record: CustomerDataRecord,
        settings: PropertySettings,
    ): File? {
        val data = InvoiceData(
            documentLabel = "CHECK-OUT INVOICE",
            bookingCode = record.bookingCode.ifBlank { record.id },
            bookingStatus = "Verified & Checked Out",
            paymentStatus = record.paymentStatus.ifBlank { "Verified" },
            guestName = record.guestName.ifBlank { "Guest" },
            guestPhone = record.guestPhone,
            guestEmail = record.guestEmail,
            roomName = record.roomName.ifBlank { "Room" },
            checkIn = record.checkIn,
            checkOut = record.checkOut,
            nights = record.nights.coerceAtLeast(1L),
            adults = record.adults.coerceAtLeast(1L),
            children = record.children.coerceAtLeast(0L),
            guestCount = record.guestCount.coerceAtLeast(1L),
            pricePerNight = record.pricePerNight.takeIf { it > 0L }
                ?: (record.totalAmount / record.nights.coerceAtLeast(1L)),
            totalAmount = record.totalAmount,
            specialRequests = record.specialRequests,
            rejectionReason = "",
            checkedOutAtDisplay = record.checkedOutAtDisplay,
        )
        return renderPdf(context, data, settings, suggestedFileName(data.bookingCode, isCheckOut = true))
    }

    private fun renderPdf(
        context: Context,
        data: InvoiceData,
        settings: PropertySettings,
        fileName: String,
    ): File? {
        val doc = PdfDocument()
        return try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            // Page background
            canvas.drawColor(Color.WHITE)

            drawHeader(canvas, settings, data.documentLabel)
            var y = 178f

            y = drawMetaRow(canvas, y, data)
            y += 18f

            y = drawGuestAndStayCards(canvas, y, data)
            y += 22f

            y = drawChargesTable(canvas, y, data)
            y += 18f

            if (data.rejectionReason.isNotBlank()) {
                y = drawNoteBox(
                    canvas = canvas,
                    startY = y,
                    title = "REASON FOR REJECTION",
                    body = data.rejectionReason,
                    bgColor = COLOR_ERROR_BG,
                    accentColor = COLOR_ERROR_TEXT,
                )
                y += 14f
            }

            if (data.specialRequests.isNotBlank()) {
                y = drawNoteBox(
                    canvas = canvas,
                    startY = y,
                    title = "SPECIAL REQUESTS",
                    body = data.specialRequests,
                    bgColor = COLOR_WARM_CREAM,
                    accentColor = COLOR_FOREST_GREEN,
                )
                y += 14f
            }

            drawPolicyAndFooter(canvas, settings, y)

            doc.finishPage(page)

            val dir = File(context.filesDir, INVOICE_DIR).apply { mkdirs() }
            val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val file = File(dir, safeName)
            FileOutputStream(file).use { out ->
                doc.writeTo(out)
                out.flush()
            }
            file
        } catch (_: Exception) {
            null
        } finally {
            doc.close()
        }
    }

    private fun drawHeader(canvas: Canvas, settings: PropertySettings, documentLabel: String) {
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_DEEP_PINE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 150f, headerPaint)

        // Brass accent stripe at bottom of header
        val brassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ANTIQUE_BRASS }
        canvas.drawRect(0f, 150f, PAGE_WIDTH.toFloat(), 155f, brassPaint)

        // Property Name
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_WARM_CREAM
            textSize = 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(settings.propertyName.ifBlank { "Live Inn Stay B&B" }, MARGIN, 52f, titlePaint)

        // Address & Contact
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D5E0D9")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val addressLines = wrapText(settings.address, subPaint, 300f)
        var textY = 74f
        addressLines.take(2).forEach { line ->
            canvas.drawText(line, MARGIN, textY, subPaint)
            textY += 14f
        }
        if (settings.landmark.isNotBlank()) {
            canvas.drawText("Near ${settings.landmark}", MARGIN, textY, subPaint)
            textY += 14f
        }
        val contactLine = listOfNotNull(
            settings.phone.takeIf { it.isNotBlank() },
            settings.email.takeIf { it.isNotBlank() },
        ).joinToString("  |  ")
        canvas.drawText(contactLine, MARGIN, textY.coerceAtMost(132f), subPaint)

        // Right-side badge label
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_PINE
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val badgeWidth = (badgeTextPaint.measureText(documentLabel) + 28f).coerceIn(130f, 200f)
        val badgeRect = RectF(PAGE_WIDTH - MARGIN - badgeWidth, 34f, PAGE_WIDTH - MARGIN, 58f)
        canvas.drawRoundRect(badgeRect, 12f, 12f, brassPaint)
        canvas.drawText(documentLabel, badgeRect.centerX(), badgeRect.centerY() + 3.2f, badgeTextPaint)
    }

    private fun drawMetaRow(canvas: Canvas, startY: Float, data: InvoiceData): Float {
        val boxRect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + 56f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_WARM_CREAM }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(boxRect, 8f, 8f, bgPaint)
        canvas.drawRoundRect(boxRect, 8f, 8f, borderPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_PINE
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val issueDate = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val cols = listOf(
            "REFERENCE" to data.bookingCode,
            "ISSUED ON" to (data.checkedOutAtDisplay.ifBlank { issueDate }),
            "BOOKING STATUS" to data.bookingStatus,
            "PAYMENT" to data.paymentStatus,
        )
        val colWidth = (PAGE_WIDTH - 2 * MARGIN) / cols.size
        cols.forEachIndexed { idx, (label, value) ->
            val x = MARGIN + 14f + idx * colWidth
            canvas.drawText(label, x, startY + 21f, labelPaint)
            val truncated = if (value.length > 20) value.take(19) + "…" else value
            canvas.drawText(truncated, x, startY + 40f, valuePaint)
        }
        return boxRect.bottom
    }

    private fun drawGuestAndStayCards(canvas: Canvas, startY: Float, data: InvoiceData): Float {
        val gap = 14f
        val halfWidth = (PAGE_WIDTH - 2 * MARGIN - gap) / 2f
        val cardHeight = 116f

        val leftRect = RectF(MARGIN, startY, MARGIN + halfWidth, startY + cardHeight)
        val rightRect = RectF(MARGIN + halfWidth + gap, startY, PAGE_WIDTH - MARGIN, startY + cardHeight)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_FOREST_GREEN
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_PRIMARY
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        // Guest Card
        canvas.drawRoundRect(leftRect, 8f, 8f, borderPaint)
        canvas.drawText("GUEST DETAILS", leftRect.left + 14f, leftRect.top + 22f, headerPaint)
        canvas.drawText(data.guestName, leftRect.left + 14f, leftRect.top + 44f, namePaint)
        var gy = leftRect.top + 64f
        if (data.guestPhone.isNotBlank()) {
            canvas.drawText("Phone: ${data.guestPhone}", leftRect.left + 14f, gy, bodyPaint)
            gy += 16f
        }
        if (data.guestEmail.isNotBlank()) {
            wrapText("Email: ${data.guestEmail}", bodyPaint, halfWidth - 28f).take(2).forEach { line ->
                canvas.drawText(line, leftRect.left + 14f, gy, bodyPaint)
                gy += 15f
            }
        }

        // Stay Card
        canvas.drawRoundRect(rightRect, 8f, 8f, borderPaint)
        canvas.drawText("STAY SUMMARY", rightRect.left + 14f, rightRect.top + 22f, headerPaint)
        wrapText(data.roomName, namePaint, halfWidth - 28f).take(1).forEach { line ->
            canvas.drawText(line, rightRect.left + 14f, rightRect.top + 44f, namePaint)
        }
        var sy = rightRect.top + 64f
        canvas.drawText("Check-In:  ${data.checkIn}", rightRect.left + 14f, sy, bodyPaint)
        sy += 16f
        canvas.drawText("Check-Out: ${data.checkOut}", rightRect.left + 14f, sy, bodyPaint)
        sy += 16f
        val guestsLabel = if (data.children > 0) {
            "${data.adults} Adults, ${data.children} Children"
        } else {
            "${data.guestCount} Guest${if (data.guestCount == 1L) "" else "s"}"
        }
        canvas.drawText("${data.nights} Night${if (data.nights == 1L) "" else "s"}  ·  $guestsLabel", rightRect.left + 14f, sy, bodyPaint)

        return startY + cardHeight
    }

    private fun drawChargesTable(canvas: Canvas, startY: Float, data: InvoiceData): Float {
        val left = MARGIN
        val right = PAGE_WIDTH - MARGIN
        val tableHeaderH = 30f
        val rowH = 42f
        val totalBarH = 42f

        val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SAGE_TINT }
        val headerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_PINE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val headerRight = Paint(headerText).apply { textAlign = Paint.Align.RIGHT }

        // Table Header
        canvas.drawRect(left, startY, right, startY + tableHeaderH, headerBg)
        canvas.drawText("DESCRIPTION", left + 12f, startY + 19f, headerText)
        canvas.drawText("NIGHTS", right - 200f, startY + 19f, headerRight)
        canvas.drawText("RATE / NIGHT", right - 108f, startY + 19f, headerRight)
        canvas.drawText("AMOUNT", right - 12f, startY + 19f, headerRight)

        // Row
        val rowTop = startY + tableHeaderH
        val rowText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_PRIMARY
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val rowRight = Paint(rowText).apply { textAlign = Paint.Align.RIGHT }
        val rowBoldRight = Paint(rowRight).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.9f
        }

        val roomLabel = "${data.roomName} (${data.checkIn} to ${data.checkOut})"
        val descLines = wrapText(roomLabel, rowText, 240f)
        canvas.drawText(descLines.firstOrNull().orEmpty(), left + 12f, rowTop + 25f, rowText)
        canvas.drawText(data.nights.toString(), right - 200f, rowTop + 25f, rowRight)
        canvas.drawText(DateUtils.formatInr(data.pricePerNight), right - 108f, rowTop + 25f, rowRight)
        canvas.drawText(DateUtils.formatInr(data.totalAmount), right - 12f, rowTop + 25f, rowBoldRight)
        canvas.drawLine(left, rowTop + rowH, right, rowTop + rowH, linePaint)

        // Total Bar
        val totalTop = rowTop + rowH + 10f
        val totalRect = RectF(left, totalTop, right, totalTop + totalBarH)
        val totalBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_FOREST_GREEN }
        canvas.drawRoundRect(totalRect, 8f, 8f, totalBg)

        val totalLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_WARM_CREAM
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val totalValue = Paint(totalLabel).apply {
            color = COLOR_ANTIQUE_BRASS
            textSize = 15f
            textAlign = Paint.Align.RIGHT
        }
        val captionText = if (data.paymentStatus.equals("Verified", ignoreCase = true)) {
            "TOTAL AMOUNT (VERIFIED)"
        } else {
            "TOTAL AMOUNT (PAYABLE AT PROPERTY)"
        }
        canvas.drawText(captionText, left + 16f, totalRect.centerY() + 4f, totalLabel)
        canvas.drawText(DateUtils.formatInr(data.totalAmount), right - 16f, totalRect.centerY() + 5f, totalValue)

        return totalRect.bottom
    }

    private fun drawNoteBox(
        canvas: Canvas,
        startY: Float,
        title: String,
        body: String,
        bgColor: Int,
        accentColor: Int,
    ): Float {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_PRIMARY
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val lines = wrapText(body, textPaint, PAGE_WIDTH - 2 * MARGIN - 30f).take(5)
        val boxHeight = 32f + lines.size * 14f
        val rect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + boxHeight)

        canvas.drawRoundRect(rect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
        canvas.drawRect(rect.left, rect.top, rect.left + 4f, rect.bottom, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(title, rect.left + 16f, rect.top + 18f, titlePaint)
        var ty = rect.top + 34f
        lines.forEach { line ->
            canvas.drawText(line, rect.left + 16f, ty, textPaint)
            ty += 14f
        }
        return rect.bottom
    }

    private fun drawPolicyAndFooter(canvas: Canvas, settings: PropertySettings, startY: Float) {
        val infoY = startY.coerceAtLeast(590f).coerceAtMost(700f)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 0.9f
        }
        canvas.drawLine(MARGIN, infoY, PAGE_WIDTH - MARGIN, infoY, linePaint)

        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_PINE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        canvas.drawText("CHECK-IN / CHECK-OUT & STAY NOTES", MARGIN, infoY + 20f, headPaint)
        canvas.drawText("Check-in: ${settings.checkInTime}   |   Check-out: ${settings.checkOutTime}", MARGIN, infoY + 36f, mutedPaint)
        wrapText(
            "Valid government photo ID is requested at check-in. For questions or date changes, contact ${settings.phone} or ${settings.email}.",
            mutedPaint,
            PAGE_WIDTH - 2 * MARGIN,
        ).take(3).forEachIndexed { idx, line ->
            canvas.drawText(line, MARGIN, infoY + 52f + idx * 14f, mutedPaint)
        }

        // Bottom signature band
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textSize = 8.5f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Thank you for choosing ${settings.propertyName} — Dehradun, Uttarakhand",
            PAGE_WIDTH / 2f,
            PAGE_HEIGHT - 36f,
            footPaint,
        )
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val clean = text.trim()
        if (clean.isEmpty()) return emptyList()
        val words = clean.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
