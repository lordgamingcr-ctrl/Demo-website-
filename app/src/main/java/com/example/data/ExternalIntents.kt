package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLEncoder

object ExternalIntents {

    fun copyText(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied $label to clipboard.", Toast.LENGTH_SHORT).show()
    }

    fun openWhatsAppEnquiry(
        context: Context,
        phoneNumber: String,
        guestName: String = "",
        roomName: String = "",
        checkIn: String = "",
        checkOut: String = "",
        guestCount: Int = 0,
        customMessage: String? = null,
    ) {
        val digits = phoneNumber.filter { it.isDigit() }.ifBlank { "918420232024" }
        val message = customMessage ?: buildString {
            append("Hello Live Inn Stay B&B, I would like to enquire about a stay.")
            if (guestName.isNotBlank()) append("\nGuest: $guestName")
            if (roomName.isNotBlank()) append("\nRoom: $roomName")
            if (checkIn.isNotBlank() && checkOut.isNotBlank()) {
                append("\nDates: $checkIn to $checkOut")
            }
            if (guestCount > 0) append("\nGuests: $guestCount")
        }
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        val uri = Uri.parse("https://wa.me/$digits?text=$encoded")
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            sharePlainTextFallback(
                context = context,
                title = "Send via WhatsApp / Messaging",
                text = "To: $phoneNumber\n\n$message",
            )
        }
    }

    fun dialPhone(context: Context, phoneNumber: String) {
        val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }.ifBlank { "+918420232024" }
        val uri = Uri.parse("tel:$sanitized")
        launchViewIntent(context, uri, "Unable to open phone dialer.")
    }

    fun sendSms(context: Context, phoneNumber: String, message: String) {
        val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
        if (sanitized.isBlank()) {
            Toast.makeText(context, "Customer phone number is missing.", Toast.LENGTH_SHORT).show()
            return
        }
        // Try standard Android SMS intent first
        val sendToIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$sanitized")).apply {
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(sendToIntent)
            return
        } catch (_: Exception) {
            // Try fallback VIEW sms: scheme
        }

        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:$sanitized")).apply {
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(viewIntent)
            return
        } catch (_: Exception) {
            // Final fallback: copy + open share sheet so it always works
            sharePlainTextFallback(
                context = context,
                title = "Send SMS to $sanitized",
                text = "To: $sanitized\n\n$message",
            )
        }
    }

    fun sendEmail(
        context: Context,
        email: String,
        subject: String = "Stay Enquiry - Live Inn Stay B&B",
        body: String = "",
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) {
            Toast.makeText(context, "Customer email address is missing.", Toast.LENGTH_SHORT).show()
            return
        }
        // Try standard mailto: ACTION_SENDTO first
        val mailtoIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotBlank()) {
                putExtra(Intent.EXTRA_TEXT, body)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(mailtoIntent)
            return
        } catch (_: Exception) {
            // Fallback to message/rfc822 chooser
        }

        val rfcIntent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotBlank()) {
                putExtra(Intent.EXTRA_TEXT, body)
            }
        }
        try {
            context.startActivity(Intent.createChooser(rfcIntent, "Send Email to $cleanEmail"))
            return
        } catch (_: Exception) {
            // Final fallback: copy + open share sheet so admin can still send via any app
            sharePlainTextFallback(
                context = context,
                title = "Send Email to $cleanEmail",
                text = "To: $cleanEmail\nSubject: $subject\n\n$body",
            )
        }
    }

    private fun sharePlainTextFallback(context: Context, title: String, text: String) {
        copyText(context, "message", text)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, title))
        } catch (_: Exception) {
            Toast.makeText(context, "No messaging app found — message copied to clipboard.", Toast.LENGTH_LONG).show()
        }
    }

    fun openMaps(context: Context, mapsLink: String) {
        val url = mapsLink.ifBlank {
            "https://www.google.com/maps/search/?api=1&query=Indresh+Hospital+Dehrakhas+Dehradun+Uttarakhand+248001"
        }
        launchViewIntent(context, Uri.parse(url), "No maps app available.")
    }

    fun openExternalUrl(context: Context, url: String) {
        if (url.isBlank()) return
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        launchViewIntent(context, Uri.parse(normalized), "Unable to open link.")
    }

    fun shareCsvReport(context: Context, csvContent: String, title: String = "Live Inn Stay Bookings CSV") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, csvContent)
        }
        try {
            context.startActivity(Intent.createChooser(intent, title))
        } catch (_: Exception) {
            Toast.makeText(context, "No app available to share CSV report.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareCsvFile(context: Context, file: File, fallbackCsv: String, title: String = "customer data.csv") {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, title))
        } catch (_: Exception) {
            shareCsvReport(context, fallbackCsv, title)
        }
    }

    fun saveCsvToUri(context: Context, uri: Uri, csvContent: String, fileName: String): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(csvContent.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: return false
            Toast.makeText(context, "Saved $fileName successfully.", Toast.LENGTH_SHORT).show()
            true
        } catch (_: Exception) {
            Toast.makeText(context, "Could not save $fileName.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun sharePdfFile(context: Context, file: File, title: String = file.name) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share $title"))
        } catch (_: Exception) {
            Toast.makeText(context, "No app available to share PDF invoice.", Toast.LENGTH_SHORT).show()
        }
    }

    fun savePdfToUri(context: Context, sourceFile: File, destUri: Uri, fileName: String): Boolean {
        return try {
            sourceFile.inputStream().use { input ->
                context.contentResolver.openOutputStream(destUri)?.use { output ->
                    input.copyTo(output)
                    output.flush()
                } ?: return false
            }
            Toast.makeText(context, "Saved $fileName successfully.", Toast.LENGTH_SHORT).show()
            true
        } catch (_: Exception) {
            Toast.makeText(context, "Could not save $fileName.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun addBookingToCalendar(
        context: Context,
        booking: BookingItem,
        settings: PropertySettings,
    ) {
        val startMillis = DateUtils.isoToMillis(booking.checkIn) ?: System.currentTimeMillis()
        val endMillis = DateUtils.isoToMillis(booking.checkOut) ?: (startMillis + 86_400_000L)
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = android.provider.CalendarContract.Events.CONTENT_URI
            putExtra(android.provider.CalendarContract.Events.TITLE, "${settings.propertyName} — ${booking.roomName}")
            putExtra(android.provider.CalendarContract.Events.EVENT_LOCATION, settings.address)
            putExtra(
                android.provider.CalendarContract.Events.DESCRIPTION,
                "Booking Reference: ${booking.bookingCode}\nGuest: ${booking.guestName}\nGuests: ${booking.adults} Adults, ${booking.children} Children\nAmount Due at Property: ${DateUtils.formatInr(booking.totalAmount)}\nPhone: ${settings.phone}",
            )
            putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
            putExtra(android.provider.CalendarContract.EXTRA_EVENT_ALL_DAY, true)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No calendar app available.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchViewIntent(context: Context, uri: Uri, errorMsg: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }
    }
}
