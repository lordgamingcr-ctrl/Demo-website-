package com.example.data

import android.content.Context
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class SupabaseBookingClient(
    private val supabaseUrl: String,
    private val publishableKey: String,
) {
    constructor(context: Context) : this(
        supabaseUrl = context.applicationContext.getString(R.string.supabase_url).trim().trimEnd('/'),
        publishableKey = context.applicationContext.getString(R.string.supabase_publishable_key).trim(),
    )

    val isConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") && publishableKey.isNotBlank()

    suspend fun saveBooking(booking: BookingItem): Result<Unit> {
        val payload = JSONObject().apply {
            put("booking_code", booking.bookingCode)
            put("user_id", booking.userId.takeIf { it.isNotBlank() && it != "guest" } ?: JSONObject.NULL)
            put("room_id", booking.roomId)
            put("room_name", booking.roomName)
            put("guest_name", booking.guestName)
            put("guest_email", booking.guestEmail)
            put("guest_phone", booking.guestPhone)
            put("check_in", booking.checkIn)
            put("check_out", booking.checkOut)
            put("nights", booking.nights)
            put("adults", booking.adults)
            put("children", booking.children)
            put("price_per_night", booking.pricePerNight)
            put("total_amount", booking.totalAmount)
            put("special_requests", booking.specialRequests)
            put("booking_status", "Pending")
            put("payment_status", "Unpaid")
        }
        return request(
            method = "POST",
            path = "/rest/v1/bookings",
            body = payload.toString(),
            prefer = "return=minimal",
            fallbackError = "Unable to save booking to Supabase.",
        ).map { Unit }
    }

    suspend fun saveEnquiry(
        name: String,
        phone: String,
        message: String,
    ): Result<Unit> {
        val payload = JSONObject().apply {
            put("name", name)
            put("phone", phone)
            put("message", message)
        }
        return request(
            method = "POST",
            path = "/rest/v1/enquiries",
            body = payload.toString(),
            prefer = "return=minimal",
            fallbackError = "Unable to save enquiry to Supabase.",
        ).map { Unit }
    }

    suspend fun fetchBookings(): Result<List<BookingItem>> {
        return request(
            method = "GET",
            path = "/rest/v1/bookings?select=*&order=created_at.desc",
            body = null,
            prefer = null,
            fallbackError = "Unable to load bookings from Supabase.",
        ).mapCatching { raw ->
            val arr = JSONArray(raw.ifBlank { "[]" })
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val adults = o.optLong("adults", 1L).coerceAtLeast(1L)
                    val children = o.optLong("children", 0L).coerceAtLeast(0L)
                    val code = o.optString("booking_code")
                    val id = o.optString("id").ifBlank { "sb_${code.ifBlank { i.toString() }}" }
                    add(
                        BookingItem(
                            id = id,
                            userId = o.optString("user_id").takeUnless { it == "null" }.orEmpty().ifBlank { "guest" },
                            bookingCode = code,
                            guestName = o.optString("guest_name"),
                            guestEmail = o.optString("guest_email"),
                            guestPhone = o.optString("guest_phone"),
                            roomId = o.optString("room_id"),
                            roomName = o.optString("room_name"),
                            checkIn = o.optString("check_in"),
                            checkOut = o.optString("check_out"),
                            adults = adults,
                            children = children,
                            guestCount = adults + children,
                            nights = o.optLong("nights", 1L).coerceAtLeast(1L),
                            pricePerNight = o.optDouble("price_per_night", 0.0).toLong(),
                            totalAmount = o.optDouble("total_amount", 0.0).toLong(),
                            specialRequests = o.optString("special_requests").takeUnless { it == "null" }.orEmpty(),
                            bookingStatus = o.optString("booking_status", "Pending"),
                            paymentStatus = o.optString("payment_status", "Unpaid"),
                            demoContent = false,
                            createdAt = parseIsoTimestamp(o.optString("created_at")),
                            updatedAt = parseIsoTimestamp(o.optString("created_at")),
                        )
                    )
                }
            }
        }
    }

    suspend fun fetchEnquiries(): Result<List<EnquiryItem>> {
        return request(
            method = "GET",
            path = "/rest/v1/enquiries?select=*&order=created_at.desc",
            body = null,
            prefer = null,
            fallbackError = "Unable to load enquiries from Supabase.",
        ).mapCatching { raw ->
            val arr = JSONArray(raw.ifBlank { "[]" })
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = o.optString("id").ifBlank { "sb_enq_$i" }
                    add(
                        EnquiryItem(
                            id = id,
                            userId = "guest",
                            name = o.optString("name"),
                            email = "",
                            phone = o.optString("phone").takeUnless { it == "null" }.orEmpty(),
                            message = o.optString("message"),
                            status = "New",
                            createdAt = parseIsoTimestamp(o.optString("created_at")),
                            updatedAt = parseIsoTimestamp(o.optString("created_at")),
                        )
                    )
                }
            }
        }
    }

    suspend fun updateBookingStatus(
        bookingCode: String,
        bookingStatus: String,
        paymentStatus: String,
    ): Result<Unit> {
        if (bookingCode.isBlank()) {
            return Result.failure(IllegalArgumentException("Missing booking code."))
        }
        val mappedStatus = when (bookingStatus) {
            "Pending", "Confirmed", "Cancelled", "Completed" -> bookingStatus
            "Rejected" -> "Cancelled"
            else -> "Pending"
        }
        val mappedPayment = when (paymentStatus) {
            "Unpaid", "Verified" -> paymentStatus
            else -> "Unpaid"
        }
        val encodedCode = URLEncoder.encode(bookingCode, "UTF-8")
        val payload = JSONObject().apply {
            put("booking_status", mappedStatus)
            put("payment_status", mappedPayment)
        }
        return request(
            method = "PATCH",
            path = "/rest/v1/bookings?booking_code=eq.$encodedCode",
            body = payload.toString(),
            prefer = "return=minimal",
            fallbackError = "Unable to update booking status in Supabase.",
        ).map { Unit }
    }

    private suspend fun request(
        method: String,
        path: String,
        body: String?,
        prefer: String?,
        fallbackError: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Supabase is not configured."))
        }
        var connection: HttpURLConnection? = null
        try {
            val url = URL("$supabaseUrl$path")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15_000
                readTimeout = 15_000
                // Modern sb_publishable_ keys are non-JWT: send ONLY via apikey header (never Authorization: Bearer).
                setRequestProperty("apikey", publishableKey)
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    doOutput = true
                }
                if (!prefer.isNullOrBlank()) {
                    setRequestProperty("Prefer", prefer)
                }
            }

            if (body != null) {
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(body)
                    writer.flush()
                }
            }

            val statusCode = connection.responseCode
            if (statusCode in 200..299) {
                val responseText = connection.inputStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                Result.success(responseText)
            } else {
                val errorText = connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                Result.failure(IllegalStateException(parseErrorMessage(statusCode, errorText, fallbackError)))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message?.takeIf { it.isNotBlank() } ?: fallbackError, e))
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseIsoTimestamp(raw: String?): Long {
        if (raw.isNullOrBlank() || raw == "null") return 0L
        val normalized = raw.replace(Regex("(\\.\\d{3})\\d+"), "$1").replace("Z", "+0000")
            .replace(Regex("([+-]\\d{2}):(\\d{2})$"), "$1$2")
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd HH:mm:ssZ",
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(normalized)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return 0L
    }

    private fun parseErrorMessage(statusCode: Int, rawBody: String, fallbackError: String): String {
        val parsed = runCatching { if (rawBody.isNotBlank()) JSONObject(rawBody) else null }.getOrNull()
        val code = parsed?.optString("code").orEmpty()
        val message = parsed?.optString("message").orEmpty()
        val details = parsed?.optString("details").orEmpty()

        return when {
            statusCode == 404 || code == "PGRST205" || code == "42P01" ->
                "Supabase table not found. Please run supabase_bookings_setup.sql in your Supabase SQL Editor."
            statusCode == 401 || statusCode == 403 || code == "42501" ->
                "Supabase blocked this request (RLS policy). Check table policies in Supabase."
            message.isNotBlank() -> message
            details.isNotBlank() -> details
            else -> "$fallbackError (HTTP $statusCode)"
        }
    }
}
