package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * On-device JSON persistence store so the app works immediately without any login or sign-in gate.
 */
class LocalLiveInnStore(context: Context) {

    private val storeLock = Any()
    private val storeFile = File(context.applicationContext.filesDir, "live_inn_store_v1.json")
    private val customerDataFile = File(context.applicationContext.filesDir, CUSTOMER_DATA_FILE_NAME)
    private val previousCustomersDataFile = File(context.applicationContext.filesDir, PREVIOUS_CUSTOMERS_FILE_NAME)
    private val bookingsCsvFile = File(context.applicationContext.filesDir, BOOKINGS_CSV_FILE_NAME)
    private val guestLogsCsvFile = File(context.applicationContext.filesDir, GUEST_LOGS_CSV_FILE_NAME)

    private val _userProfile = MutableStateFlow(UserProfile(id = "guest", uid = "guest", fullName = "Live Inn Guest", email = "", phone = "", role = "guest"))
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _settings = MutableStateFlow(DemoSeedData.defaultSettings)
    val settings: StateFlow<PropertySettings> = _settings.asStateFlow()

    private val _rooms = MutableStateFlow<List<RoomItem>>(DemoSeedData.demoRooms)
    val rooms: StateFlow<List<RoomItem>> = _rooms.asStateFlow()

    private val _bookings = MutableStateFlow<List<BookingItem>>(emptyList())
    val bookings: StateFlow<List<BookingItem>> = _bookings.asStateFlow()

    private val _availability = MutableStateFlow<List<RoomAvailabilityItem>>(emptyList())
    val availability: StateFlow<List<RoomAvailabilityItem>> = _availability.asStateFlow()

    private val _reviews = MutableStateFlow<List<ReviewItem>>(DemoSeedData.demoReviews)
    val reviews: StateFlow<List<ReviewItem>> = _reviews.asStateFlow()

    private val _gallery = MutableStateFlow<List<GalleryItem>>(DemoSeedData.demoGallery)
    val gallery: StateFlow<List<GalleryItem>> = _gallery.asStateFlow()

    private val _enquiries = MutableStateFlow<List<EnquiryItem>>(emptyList())
    val enquiries: StateFlow<List<EnquiryItem>> = _enquiries.asStateFlow()

    private val _customers = MutableStateFlow<List<UserProfile>>(emptyList())
    val customers: StateFlow<List<UserProfile>> = _customers.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _customerData = MutableStateFlow<List<CustomerDataRecord>>(emptyList())
    val customerData: StateFlow<List<CustomerDataRecord>> = _customerData.asStateFlow()

    private val _previousCustomersData = MutableStateFlow<List<PreviousCustomerRecord>>(emptyList())
    val previousCustomersData: StateFlow<List<PreviousCustomerRecord>> = _previousCustomersData.asStateFlow()

    companion object {
        const val CUSTOMER_DATA_FILE_NAME = "customer data.csv"
        const val PREVIOUS_CUSTOMERS_FILE_NAME = "previous customers data.csv"
        const val BOOKINGS_CSV_FILE_NAME = "live_inn_bookings.csv"
        const val GUEST_LOGS_CSV_FILE_NAME = "live_inn_guest_logs.csv"
        const val ONE_YEAR_MILLIS = 365L * 24L * 60L * 60L * 1000L
    }

    suspend fun load() = withContext(Dispatchers.IO) {
        if (!storeFile.exists()) {
            persist()
            return@withContext
        }
        runCatching {
            val root = JSONObject(storeFile.readText())
            root.optJSONObject("profile")?.let { _userProfile.value = parseUser(it) }
            root.optJSONObject("settings")?.let { _settings.value = parseSettings(it) }
            root.optJSONArray("rooms")?.let { arr -> _rooms.value = (0 until arr.length()).map { parseRoom(arr.getJSONObject(it)) } }
            root.optJSONArray("bookings")?.let { arr -> _bookings.value = (0 until arr.length()).map { parseBooking(arr.getJSONObject(it)) } }
            root.optJSONArray("availability")?.let { arr -> _availability.value = (0 until arr.length()).map { parseAvailability(arr.getJSONObject(it)) } }
            root.optJSONArray("reviews")?.let { arr -> _reviews.value = (0 until arr.length()).map { parseReview(arr.getJSONObject(it)) } }
            root.optJSONArray("gallery")?.let { arr -> _gallery.value = (0 until arr.length()).map { parseGallery(arr.getJSONObject(it)) } }
            root.optJSONArray("enquiries")?.let { arr -> _enquiries.value = (0 until arr.length()).map { parseEnquiry(arr.getJSONObject(it)) } }
            root.optJSONArray("customers")?.let { arr -> _customers.value = (0 until arr.length()).map { parseUser(arr.getJSONObject(it)) } }
            root.optJSONArray("notifications")?.let { arr -> _notifications.value = (0 until arr.length()).map { parseNotification(arr.getJSONObject(it)) } }
            root.optJSONArray("customerData")?.let { arr -> _customerData.value = (0 until arr.length()).map { parseCustomerData(arr.getJSONObject(it)) } }
            root.optJSONArray("previousCustomersData")?.let { arr ->
                val raw = (0 until arr.length()).map { parsePreviousCustomer(arr.getJSONObject(it)) }
                _previousCustomersData.value = filterLastOneYear(raw)
            }
            writeCustomerDataCsvFile()
            writePreviousCustomersCsvFile()
        }
    }

    private suspend fun persist() = withContext(Dispatchers.IO) {
        synchronized(storeLock) {
            runCatching {
                val root = JSONObject().apply {
                    put("profile", userToJson(_userProfile.value))
                    put("settings", settingsToJson(_settings.value))
                    put("rooms", JSONArray(_rooms.value.map(::roomToJson)))
                    put("bookings", JSONArray(_bookings.value.map(::bookingToJson)))
                    put("availability", JSONArray(_availability.value.map(::availabilityToJson)))
                    put("reviews", JSONArray(_reviews.value.map(::reviewToJson)))
                    put("gallery", JSONArray(_gallery.value.map(::galleryToJson)))
                    put("enquiries", JSONArray(_enquiries.value.map(::enquiryToJson)))
                    put("customers", JSONArray(_customers.value.map(::userToJson)))
                    put("notifications", JSONArray(_notifications.value.map(::notificationToJson)))
                    put("customerData", JSONArray(_customerData.value.map(::customerDataToJson)))
                    put("previousCustomersData", JSONArray(_previousCustomersData.value.map(::previousCustomerToJson)))
                }
                val tempFile = File(storeFile.parentFile, "${storeFile.name}.tmp")
                tempFile.writeText(root.toString())
                if (!tempFile.renameTo(storeFile)) {
                    storeFile.writeText(root.toString())
                    tempFile.delete()
                }
            }
        }
    }

    private fun filterLastOneYear(list: List<PreviousCustomerRecord>): List<PreviousCustomerRecord> {
        val cutoff = System.currentTimeMillis() - ONE_YEAR_MILLIS
        return list.filter { it.archivedAtMillis >= cutoff }
    }

    private fun writeCustomerDataCsvFile() {
        synchronized(storeLock) {
            runCatching {
                customerDataFile.writeText(buildCustomerDataCsv(_customerData.value))
            }
        }
    }

    private fun writePreviousCustomersCsvFile() {
        synchronized(storeLock) {
            runCatching {
                val fresh = filterLastOneYear(_previousCustomersData.value)
                _previousCustomersData.value = fresh
                previousCustomersDataFile.writeText(buildPreviousCustomersCsv(fresh))
            }
        }
    }

    fun getCustomerDataFile(): File {
        if (!customerDataFile.exists()) {
            writeCustomerDataCsvFile()
        }
        return customerDataFile
    }

    fun getPreviousCustomersDataFile(): File {
        writePreviousCustomersCsvFile()
        return previousCustomersDataFile
    }

    fun getBookingsCsvFile(): File {
        synchronized(storeLock) {
            runCatching {
                bookingsCsvFile.writeText(buildBookingsCsv(_bookings.value))
            }
        }
        return bookingsCsvFile
    }

    fun getGuestLogsCsvFile(): File {
        synchronized(storeLock) {
            runCatching {
                guestLogsCsvFile.writeText(
                    buildGuestLogsCsv(_customers.value, _bookings.value, _customerData.value)
                )
            }
        }
        return guestLogsCsvFile
    }

    private fun upsertPreviousCustomerRecord(
        bookingCode: String,
        guestName: String,
        guestEmail: String,
        guestPhone: String,
        roomName: String,
        checkIn: String,
        checkOut: String,
        nights: Long,
        guestCount: Long,
        totalAmount: Long,
        outcome: String,
        paymentStatus: String,
        rejectionReason: String,
        archivedAtMillis: Long = System.currentTimeMillis(),
    ) {
        val now = if (archivedAtMillis > 0L) archivedAtMillis else System.currentTimeMillis()
        val displayTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ROOT).format(Date(now))
        val record = PreviousCustomerRecord(
            id = "prev_${bookingCode.ifBlank { UUID.randomUUID().toString().take(10) }}",
            bookingCode = bookingCode,
            guestName = guestName,
            guestEmail = guestEmail,
            guestPhone = guestPhone,
            roomName = roomName,
            checkIn = checkIn,
            checkOut = checkOut,
            nights = nights,
            guestCount = guestCount,
            totalAmount = totalAmount,
            outcome = outcome,
            paymentStatus = paymentStatus,
            rejectionReason = rejectionReason.trim().take(500),
            archivedAtMillis = now,
            archivedAtDisplay = displayTime,
        )
        val filtered = filterLastOneYear(_previousCustomersData.value)
            .filterNot { it.bookingCode == record.bookingCode && it.bookingCode.isNotBlank() }
        _previousCustomersData.value = filterLastOneYear(listOf(record) + filtered)
        writePreviousCustomersCsvFile()
    }

    suspend fun updateProfile(fullName: String, phone: String): Result<Unit> {
        val cleanName = fullName.trim()
        if (cleanName.isEmpty() || cleanName.length > 120) return Result.failure(IllegalArgumentException("Full name must be 1–120 characters."))
        _userProfile.value = _userProfile.value.copy(fullName = cleanName, phone = phone.trim().take(30))
        persist()
        return Result.success(Unit)
    }

    suspend fun saveSettings(updated: PropertySettings): Result<Unit> {
        if (updated.propertyName.trim().length < 2) return Result.failure(IllegalArgumentException("Property name is required."))
        _settings.value = updated.copy(
            propertyName = updated.propertyName.trim(),
            address = updated.address.trim(),
            phone = updated.phone.trim(),
            whatsapp = updated.whatsapp.trim(),
            email = updated.email.trim(),
            googleMapsLink = updated.googleMapsLink.trim(),
        )
        persist()
        return Result.success(Unit)
    }

    suspend fun saveRoom(room: RoomItem, isNew: Boolean): Result<String> {
        if (room.roomName.trim().length < 2) return Result.failure(IllegalArgumentException("Room name must be 2+ characters."))
        if (room.description.trim().length < 5) return Result.failure(IllegalArgumentException("Description must be 5+ characters."))
        val id = if (isNew || room.id.isBlank()) "room_${UUID.randomUUID().toString().replace("-", "").take(10)}" else room.id
        val normalized = room.copy(
            id = id,
            roomName = room.roomName.trim(),
            description = room.description.trim(),
            images = room.images.ifEmpty { listOf("img_room_deluxe") },
        )
        val current = _rooms.value.toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx >= 0) current[idx] = normalized else current.add(normalized)
        _rooms.value = current.sortedBy { it.pricePerNight }
        persist()
        return Result.success(id)
    }

    suspend fun deleteRoom(roomId: String): Result<Unit> {
        _rooms.value = _rooms.value.filterNot { it.id == roomId }
        persist()
        return Result.success(Unit)
    }

    suspend fun setAvailability(roomId: String, date: String, status: String, bookingId: String = ""): Result<Unit> {
        if (roomId.isBlank()) return Result.failure(IllegalArgumentException("Select a room first."))
        if (!DateUtils.isValidIsoDate(date)) return Result.failure(IllegalArgumentException("Invalid date."))
        val id = "${roomId}_$date"
        val updated = RoomAvailabilityItem(id = id, roomId = roomId, date = date, availabilityStatus = status, bookingId = bookingId)
        val list = _availability.value.toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx >= 0) list[idx] = updated else list.add(updated)
        _availability.value = list
        persist()
        return Result.success(Unit)
    }

    fun buildValidatedBooking(
        room: RoomItem,
        guestName: String,
        guestEmail: String,
        guestPhone: String,
        checkIn: String,
        checkOut: String,
        adults: Int,
        children: Int,
        specialRequests: String,
    ): Result<BookingItem> {
        val cleanName = guestName.trim()
        val cleanEmail = guestEmail.trim()
        val cleanPhone = guestPhone.trim()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Please enter your full name (at least 2 characters)."))
        if (cleanEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address (required for booking notifications)."))
        }
        if (cleanPhone.filter(Char::isDigit).length < 7) return Result.failure(IllegalArgumentException("Please enter a valid phone number (at least 7 digits)."))
        val nights = DateUtils.nightsBetween(checkIn, checkOut)
        if (nights < 1L || nights > 90L) return Result.failure(IllegalArgumentException("Check-out must be after check-in (max 90 nights)."))
        val guestCount = adults + children
        if (guestCount < 1 || guestCount > 20) return Result.failure(IllegalArgumentException("Please select between 1 and 20 guests."))

        val stayDates = DateUtils.enumerateStayDates(checkIn, checkOut)
        val blocked = _availability.value.firstOrNull {
            it.roomId == room.id && it.date in stayDates && it.availabilityStatus in listOf("Blocked", "Booked")
        }
        if (blocked != null) return Result.failure(IllegalArgumentException("Room unavailable on ${blocked.date}. Choose different dates."))

        val booking = BookingItem(
            id = "bk_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            userId = "guest",
            bookingCode = DateUtils.generateBookingCode(),
            guestName = cleanName,
            guestEmail = cleanEmail,
            guestPhone = cleanPhone,
            roomId = room.id,
            roomName = room.roomName,
            checkIn = checkIn,
            checkOut = checkOut,
            adults = adults.toLong(),
            children = children.toLong(),
            guestCount = guestCount.toLong(),
            nights = nights,
            pricePerNight = room.pricePerNight,
            totalAmount = nights * room.pricePerNight,
            specialRequests = specialRequests.trim().take(1000),
            bookingStatus = "Pending",
            paymentStatus = "Unpaid",
            demoContent = room.demoContent,
        )
        return Result.success(booking)
    }

    suspend fun recordBooking(booking: BookingItem): Result<BookingItem> {
        _bookings.value = listOf(booking) + _bookings.value

        // Keep customer directory updated from bookings
        val customerId = booking.guestPhone.filter(Char::isDigit).ifBlank { booking.guestEmail.lowercase() }
        val customers = _customers.value.toMutableList()
        val existingIdx = customers.indexOfFirst { it.id == customerId }
        val customerRecord = UserProfile(
            id = customerId,
            uid = customerId,
            fullName = booking.guestName,
            email = booking.guestEmail,
            phone = booking.guestPhone,
            role = "customer",
        )
        if (existingIdx >= 0) customers[existingIdx] = customerRecord else customers.add(0, customerRecord)
        _customers.value = customers

        persist()
        return Result.success(booking)
    }

    suspend fun createBooking(
        room: RoomItem,
        guestName: String,
        guestEmail: String,
        guestPhone: String,
        checkIn: String,
        checkOut: String,
        adults: Int,
        children: Int,
        specialRequests: String,
    ): Result<BookingItem> {
        val validated = buildValidatedBooking(
            room = room,
            guestName = guestName,
            guestEmail = guestEmail,
            guestPhone = guestPhone,
            checkIn = checkIn,
            checkOut = checkOut,
            adults = adults,
            children = children,
            specialRequests = specialRequests,
        )
        return validated.mapCatching { booking ->
            recordBooking(booking).getOrThrow()
        }
    }

    suspend fun mergeSupabaseBookings(remoteBookings: List<BookingItem>) {
        val archivedCodes = _customerData.value.map { it.bookingCode }.filter { it.isNotBlank() }.toSet()
        val activeRemote = remoteBookings.filterNot { it.bookingCode.isNotBlank() && it.bookingCode in archivedCodes }

        val mergedByCode = linkedMapOf<String, BookingItem>()
        activeRemote.forEach { remote ->
            val key = remote.bookingCode.ifBlank { remote.id }
            val existingLocal = _bookings.value.firstOrNull {
                (remote.bookingCode.isNotBlank() && it.bookingCode == remote.bookingCode) || it.id == remote.id
            }
            mergedByCode[key] = if (existingLocal != null) {
                remote.copy(
                    id = existingLocal.id,
                    rejectionReason = existingLocal.rejectionReason,
                    demoContent = existingLocal.demoContent,
                )
            } else {
                remote
            }
        }

        // Preserve any local-only bookings not yet present in Supabase response
        _bookings.value.forEach { local ->
            val key = local.bookingCode.ifBlank { local.id }
            if (key !in mergedByCode) {
                mergedByCode[key] = local
            }
        }

        _bookings.value = mergedByCode.values.sortedByDescending { it.createdAt }

        // Keep guest directory populated from Supabase bookings
        val customerMap = _customers.value.associateBy { it.id }.toMutableMap()
        _bookings.value.forEach { b ->
            val customerId = b.guestPhone.filter(Char::isDigit).ifBlank { b.guestEmail.lowercase() }
            if (customerId.isNotBlank() && customerId !in customerMap) {
                customerMap[customerId] = UserProfile(
                    id = customerId,
                    uid = customerId,
                    fullName = b.guestName,
                    email = b.guestEmail,
                    phone = b.guestPhone,
                    role = "customer",
                )
            }
        }
        _customers.value = customerMap.values.toList()

        // Also record Verified, Completed, and Rejected Supabase bookings into 1-year previous customers data
        remoteBookings.forEach { rb ->
            val outcome = when {
                rb.bookingStatus.equals("Rejected", ignoreCase = true) ||
                    rb.bookingStatus.equals("Cancelled", ignoreCase = true) -> "Rejected"
                rb.bookingStatus.equals("Completed", ignoreCase = true) -> "Verified & Checked Out"
                rb.paymentStatus.equals("Verified", ignoreCase = true) -> "Verified"
                else -> null
            }
            if (outcome != null && rb.bookingCode.isNotBlank()) {
                val existingLocal = _bookings.value.firstOrNull { it.bookingCode == rb.bookingCode }
                upsertPreviousCustomerRecord(
                    bookingCode = rb.bookingCode,
                    guestName = rb.guestName,
                    guestEmail = rb.guestEmail,
                    guestPhone = rb.guestPhone,
                    roomName = rb.roomName,
                    checkIn = rb.checkIn,
                    checkOut = rb.checkOut,
                    nights = rb.nights,
                    guestCount = rb.guestCount,
                    totalAmount = rb.totalAmount,
                    outcome = outcome,
                    paymentStatus = rb.paymentStatus,
                    rejectionReason = existingLocal?.rejectionReason.orEmpty(),
                    archivedAtMillis = rb.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis(),
                )
            }
        }

        persist()
    }

    suspend fun mergeSupabaseEnquiries(remoteEnquiries: List<EnquiryItem>) {
        val merged = linkedMapOf<String, EnquiryItem>()
        remoteEnquiries.forEach { remote ->
            val existingLocal = _enquiries.value.firstOrNull {
                it.id == remote.id || (
                    it.name.equals(remote.name, ignoreCase = true) &&
                        it.phone == remote.phone &&
                        it.message.trim() == remote.message.trim()
                    )
            }
            val key = existingLocal?.id ?: remote.id
            merged[key] = if (existingLocal != null) {
                remote.copy(
                    id = existingLocal.id,
                    email = existingLocal.email.ifBlank { remote.email },
                    status = existingLocal.status.ifBlank { remote.status },
                )
            } else {
                remote
            }
        }
        _enquiries.value.forEach { local ->
            if (local.id !in merged) {
                merged[local.id] = local
            }
        }
        _enquiries.value = merged.values.sortedByDescending { it.createdAt }
        persist()
    }

    suspend fun cancelBooking(booking: BookingItem): Result<Unit> {
        val stayDates = DateUtils.enumerateStayDates(booking.checkIn, booking.checkOut)
        _bookings.value = _bookings.value.map {
            if (it.id == booking.id) it.copy(bookingStatus = "Cancelled") else it
        }
        if (booking.bookingStatus == "Confirmed") {
            _availability.value = _availability.value.map {
                if (it.roomId == booking.roomId && it.date in stayDates && it.bookingId == booking.id) {
                    it.copy(availabilityStatus = "Available", bookingId = "")
                } else it
            }
        }
        persist()
        return Result.success(Unit)
    }

    suspend fun adminUpdateBooking(
        booking: BookingItem,
        newStatus: String,
        newPaymentStatus: String,
        rejectionReason: String = booking.rejectionReason,
    ): Result<Unit> {
        val stayDates = DateUtils.enumerateStayDates(booking.checkIn, booking.checkOut)
        if (newStatus == "Confirmed" && booking.bookingStatus != "Confirmed") {
            val conflict = _availability.value.firstOrNull {
                it.roomId == booking.roomId &&
                    it.date in stayDates &&
                    it.availabilityStatus in listOf("Booked", "Blocked") &&
                    it.bookingId != booking.id
            }
            if (conflict != null) {
                val reason = if (conflict.availabilityStatus == "Blocked") "blocked" else "already booked"
                return Result.failure(IllegalArgumentException("Cannot confirm: ${conflict.date} is $reason."))
            }
        }

        val updatedReason = when (newStatus) {
            "Rejected", "Cancelled" -> rejectionReason.trim().take(500)
            "Confirmed" -> ""
            else -> booking.rejectionReason
        }
        _bookings.value = _bookings.value.map {
            if (it.id == booking.id) {
                it.copy(
                    bookingStatus = newStatus,
                    paymentStatus = newPaymentStatus,
                    rejectionReason = updatedReason,
                )
            } else it
        }
        val availMap = _availability.value.associateBy { it.id }.toMutableMap()
        if (newStatus == "Confirmed") {
            stayDates.forEach { date ->
                val id = "${booking.roomId}_$date"
                availMap[id] = RoomAvailabilityItem(id = id, roomId = booking.roomId, date = date, availabilityStatus = "Booked", bookingId = booking.id)
            }
        } else if ((newStatus == "Cancelled" || newStatus == "Rejected") && booking.bookingStatus == "Confirmed") {
            stayDates.forEach { date ->
                val id = "${booking.roomId}_$date"
                val existing = availMap[id]
                if (existing == null || existing.bookingId == booking.id || existing.bookingId.isBlank()) {
                    availMap[id] = RoomAvailabilityItem(id = id, roomId = booking.roomId, date = date, availabilityStatus = "Available")
                }
            }
        }
        _availability.value = availMap.values.toList()
        if (newStatus == "Rejected") {
            upsertPreviousCustomerRecord(
                bookingCode = booking.bookingCode,
                guestName = booking.guestName,
                guestEmail = booking.guestEmail,
                guestPhone = booking.guestPhone,
                roomName = booking.roomName,
                checkIn = booking.checkIn,
                checkOut = booking.checkOut,
                nights = booking.nights,
                guestCount = booking.guestCount,
                totalAmount = booking.totalAmount,
                outcome = "Rejected",
                paymentStatus = newPaymentStatus,
                rejectionReason = updatedReason,
            )
        } else if (newPaymentStatus == "Verified" && newStatus !in listOf("Rejected", "Cancelled")) {
            upsertPreviousCustomerRecord(
                bookingCode = booking.bookingCode,
                guestName = booking.guestName,
                guestEmail = booking.guestEmail,
                guestPhone = booking.guestPhone,
                roomName = booking.roomName,
                checkIn = booking.checkIn,
                checkOut = booking.checkOut,
                nights = booking.nights,
                guestCount = booking.guestCount,
                totalAmount = booking.totalAmount,
                outcome = "Verified",
                paymentStatus = "Verified",
                rejectionReason = "",
            )
        }
        persist()
        return Result.success(Unit)
    }

    /**
     * Verifies payment (if not already verified), archives the guest's complete stay record
     * into "customer data.csv", removes the booking from active orders, and releases the room dates.
     */
    suspend fun checkOutAndArchiveBooking(booking: BookingItem): Result<CustomerDataRecord> {
        val now = System.currentTimeMillis()
        val displayTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ROOT).format(Date(now))
        val record = CustomerDataRecord(
            id = "cd_${booking.id}",
            bookingCode = booking.bookingCode,
            guestName = booking.guestName,
            guestEmail = booking.guestEmail,
            guestPhone = booking.guestPhone,
            roomId = booking.roomId,
            roomName = booking.roomName,
            checkIn = booking.checkIn,
            checkOut = booking.checkOut,
            adults = booking.adults,
            children = booking.children,
            guestCount = booking.guestCount,
            nights = booking.nights,
            pricePerNight = booking.pricePerNight,
            totalAmount = booking.totalAmount,
            specialRequests = booking.specialRequests,
            paymentStatus = "Verified",
            verifiedByAdmin = true,
            checkedOutAtMillis = now,
            checkedOutAtDisplay = displayTime,
        )

        // Archive to customer data list (avoid duplicates if tapped twice)
        val currentArchive = _customerData.value.filterNot { it.bookingCode == record.bookingCode && it.bookingCode.isNotBlank() }
        _customerData.value = listOf(record) + currentArchive

        // Remove from active orders/bookings
        _bookings.value = _bookings.value.filterNot { it.id == booking.id }

        // Release any Booked availability dates for this booking so the room is bookable again
        val stayDates = DateUtils.enumerateStayDates(booking.checkIn, booking.checkOut)
        _availability.value = _availability.value.map { slot ->
            if (slot.bookingId == booking.id || (slot.roomId == booking.roomId && slot.date in stayDates && slot.availabilityStatus == "Booked" && slot.bookingId.isBlank())) {
                slot.copy(availabilityStatus = "Available", bookingId = "")
            } else {
                slot
            }
        }

        // Ensure guest directory still has this guest
        val customerId = booking.guestPhone.filter(Char::isDigit).ifBlank { booking.guestEmail.lowercase() }
        if (customerId.isNotBlank() && _customers.value.none { it.id == customerId }) {
            _customers.value = listOf(
                UserProfile(
                    id = customerId,
                    uid = customerId,
                    fullName = booking.guestName,
                    email = booking.guestEmail,
                    phone = booking.guestPhone,
                    role = "customer",
                )
            ) + _customers.value
        }

        withContext(Dispatchers.IO) {
            writeCustomerDataCsvFile()
            upsertPreviousCustomerRecord(
                bookingCode = record.bookingCode,
                guestName = record.guestName,
                guestEmail = record.guestEmail,
                guestPhone = record.guestPhone,
                roomName = record.roomName,
                checkIn = record.checkIn,
                checkOut = record.checkOut,
                nights = record.nights,
                guestCount = record.guestCount,
                totalAmount = record.totalAmount,
                outcome = "Verified & Checked Out",
                paymentStatus = "Verified",
                rejectionReason = "",
            )
        }
        persist()
        return Result.success(record)
    }

    suspend fun submitReview(guestName: String, rating: Int, reviewText: String): Result<Unit> {
        if (guestName.trim().length < 2 || reviewText.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Enter your name and at least 5 characters."))
        }
        val review = ReviewItem(
            id = "rev_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            userId = "guest",
            guestName = guestName.trim(),
            rating = rating.coerceIn(1, 5).toLong(),
            reviewText = reviewText.trim(),
            approved = false,
            demoContent = false,
        )
        _reviews.value = listOf(review) + _reviews.value
        persist()
        return Result.success(Unit)
    }

    suspend fun toggleReviewApproval(reviewId: String, approved: Boolean): Result<Unit> {
        _reviews.value = _reviews.value.map { if (it.id == reviewId) it.copy(approved = approved) else it }
        persist()
        return Result.success(Unit)
    }

    suspend fun deleteReview(reviewId: String): Result<Unit> {
        _reviews.value = _reviews.value.filterNot { it.id == reviewId }
        persist()
        return Result.success(Unit)
    }

    suspend fun saveGalleryItem(item: GalleryItem, isNew: Boolean): Result<Unit> {
        val id = if (isNew || item.id.isBlank()) "gal_${UUID.randomUUID().toString().replace("-", "").take(10)}" else item.id
        val normalized = item.copy(id = id, title = item.title.trim(), imageRef = item.imageRef.trim())
        val list = _gallery.value.toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx >= 0) list[idx] = normalized else list.add(normalized)
        _gallery.value = list.sortedBy { it.sortOrder }
        persist()
        return Result.success(Unit)
    }

    suspend fun deleteGalleryItem(id: String): Result<Unit> {
        _gallery.value = _gallery.value.filterNot { it.id == id }
        persist()
        return Result.success(Unit)
    }

    suspend fun submitEnquiry(name: String, email: String, phone: String, message: String): Result<EnquiryItem> {
        val cleanEmail = email.trim()
        if (name.trim().length < 2 || !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() || phone.filter(Char::isDigit).length < 7 || message.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Please enter a valid name, email, phone number, and message."))
        }
        val enquiry = EnquiryItem(
            id = "enq_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            userId = "guest",
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            message = message.trim(),
            status = "New",
        )
        _enquiries.value = listOf(enquiry) + _enquiries.value
        persist()
        return Result.success(enquiry)
    }

    suspend fun updateEnquiryStatus(id: String, status: String): Result<Unit> {
        _enquiries.value = _enquiries.value.map { if (it.id == id) it.copy(status = status) else it }
        persist()
        return Result.success(Unit)
    }

    suspend fun resetDemoCatalog(): Result<Unit> {
        _settings.value = DemoSeedData.defaultSettings
        _rooms.value = DemoSeedData.demoRooms
        _gallery.value = DemoSeedData.demoGallery
        _reviews.value = DemoSeedData.demoReviews
        persist()
        return Result.success(Unit)
    }

    suspend fun addNotification(audience: String, title: String, message: String, bookingCode: String) {
        val item = AppNotification(
            id = "ntf_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            audience = audience,
            title = title,
            message = message,
            bookingCode = bookingCode,
            read = false,
            timestampMillis = System.currentTimeMillis(),
        )
        _notifications.value = listOf(item) + _notifications.value.take(49)
        persist()
    }

    suspend fun markNotificationsRead(audience: String) {
        _notifications.value = _notifications.value.map {
            if (it.audience == audience) it.copy(read = true) else it
        }
        persist()
    }

    fun buildBookingsCsv(bookings: List<BookingItem>): String {
        fun esc(v: String): String = "\"${v.replace("\"", "\"\"")}\""
        val header = "BookingID,GuestName,Email,Phone,Room,CheckIn,CheckOut,Nights,Guests,TotalINR,BookingStatus,PaymentStatus,RejectionReason,Demo"
        val rows = bookings.map { b ->
            listOf(
                esc(b.bookingCode), esc(b.guestName), esc(b.guestEmail), esc(b.guestPhone),
                esc(b.roomName), esc(b.checkIn), esc(b.checkOut), b.nights.toString(),
                b.guestCount.toString(), b.totalAmount.toString(), esc(b.bookingStatus),
                esc(b.paymentStatus), esc(b.rejectionReason), b.demoContent.toString(),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildCustomerDataCsv(records: List<CustomerDataRecord>): String {
        fun esc(v: String): String = "\"${v.replace("\"", "\"\"")}\""
        val header = "BookingID,GuestName,Email,Phone,Room,CheckIn,CheckOut,Adults,Children,Guests,Nights,PricePerNightINR,TotalINR,PaymentStatus,VerifiedByAdmin,SpecialRequests,CheckedOutAt"
        val rows = records.map { r ->
            listOf(
                esc(r.bookingCode), esc(r.guestName), esc(r.guestEmail), esc(r.guestPhone),
                esc(r.roomName), esc(r.checkIn), esc(r.checkOut),
                r.adults.toString(), r.children.toString(), r.guestCount.toString(),
                r.nights.toString(), r.pricePerNight.toString(), r.totalAmount.toString(),
                esc(r.paymentStatus), r.verifiedByAdmin.toString(),
                esc(r.specialRequests), esc(r.checkedOutAtDisplay),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildPreviousCustomersCsv(records: List<PreviousCustomerRecord>): String {
        fun esc(v: String): String = "\"${v.replace("\"", "\"\"")}\""
        val header = "BookingID,GuestName,Email,Phone,Room,CheckIn,CheckOut,Nights,Guests,TotalINR,Outcome,PaymentStatus,RejectionReason,ArchivedAt"
        val rows = filterLastOneYear(records).map { r ->
            listOf(
                esc(r.bookingCode), esc(r.guestName), esc(r.guestEmail), esc(r.guestPhone),
                esc(r.roomName), esc(r.checkIn), esc(r.checkOut),
                r.nights.toString(), r.guestCount.toString(), r.totalAmount.toString(),
                esc(r.outcome), esc(r.paymentStatus), esc(r.rejectionReason), esc(r.archivedAtDisplay),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildGuestLogsCsv(
        users: List<UserProfile>,
        bookings: List<BookingItem>,
        customerData: List<CustomerDataRecord>,
    ): String {
        fun esc(v: String): String = "\"${v.replace("\"", "\"\"")}\""
        val header = "GuestName,Email,Phone,ActiveOrders,CheckedOutStays,TotalStays,VerifiedSpendINR,LatestCheckIn,LatestStatus"

        // Merge directory users plus any guest present only in bookings or checked-out records
        val guestMap = linkedMapOf<String, Triple<String, String, String>>()
        fun addGuest(name: String, email: String, phone: String) {
            val key = phone.filter(Char::isDigit).ifBlank { email.trim().lowercase() }
            if (key.isBlank()) return
            if (key !in guestMap) {
                guestMap[key] = Triple(name.trim(), email.trim(), phone.trim())
            }
        }
        users.forEach { addGuest(it.fullName, it.email, it.phone) }
        bookings.forEach { addGuest(it.guestName, it.guestEmail, it.guestPhone) }
        customerData.forEach { addGuest(it.guestName, it.guestEmail, it.guestPhone) }

        val rows = guestMap.map { (key, info) ->
            val (name, email, phone) = info
            val matchingBookings = bookings.filter { b ->
                val bKey = b.guestPhone.filter(Char::isDigit).ifBlank { b.guestEmail.trim().lowercase() }
                bKey == key || (email.isNotBlank() && b.guestEmail.equals(email, ignoreCase = true))
            }
            val matchingArchived = customerData.filter { cd ->
                val cdKey = cd.guestPhone.filter(Char::isDigit).ifBlank { cd.guestEmail.trim().lowercase() }
                cdKey == key || (email.isNotBlank() && cd.guestEmail.equals(email, ignoreCase = true))
            }
            val verifiedSpend = matchingBookings
                .filter { it.paymentStatus == "Verified" && it.bookingStatus !in listOf("Cancelled", "Rejected") }
                .sumOf { it.totalAmount } + matchingArchived.sumOf { it.totalAmount }
            val latestBooking = matchingBookings.maxByOrNull { it.checkIn }
            val latestArchived = matchingArchived.maxByOrNull { it.checkIn }
            val latestCheckIn = listOfNotNull(latestBooking?.checkIn, latestArchived?.checkIn).maxOrNull().orEmpty()
            val latestStatus = when {
                latestBooking != null && (latestArchived == null || latestBooking.checkIn >= latestArchived.checkIn) -> latestBooking.bookingStatus
                latestArchived != null -> "Checked Out"
                else -> "Directory"
            }

            listOf(
                esc(name), esc(email), esc(phone),
                matchingBookings.size.toString(),
                matchingArchived.size.toString(),
                (matchingBookings.size + matchingArchived.size).toString(),
                verifiedSpend.toString(),
                esc(latestCheckIn),
                esc(latestStatus),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun userToJson(u: UserProfile) = JSONObject().apply {
        put("id", u.id); put("uid", u.uid); put("fullName", u.fullName)
        put("email", u.email); put("phone", u.phone); put("role", u.role)
    }
    private fun parseUser(o: JSONObject) = UserProfile(
        id = o.optString("id"), uid = o.optString("uid"), fullName = o.optString("fullName"),
        email = o.optString("email"), phone = o.optString("phone"), role = o.optString("role", "customer"),
    )

    private fun settingsToJson(s: PropertySettings) = JSONObject().apply {
        put("propertyName", s.propertyName); put("tagline", s.tagline); put("aboutIntro", s.aboutIntro)
        put("hospitalityNote", s.hospitalityNote); put("address", s.address); put("landmark", s.landmark)
        put("phone", s.phone); put("whatsapp", s.whatsapp); put("email", s.email)
        put("googleMapsLink", s.googleMapsLink); put("checkInTime", s.checkInTime); put("checkOutTime", s.checkOutTime)
        put("cancellationPolicy", s.cancellationPolicy); put("termsText", s.termsText); put("privacyText", s.privacyText)
        put("instagramUrl", s.instagramUrl); put("facebookUrl", s.facebookUrl); put("demoNotice", s.demoNotice)
    }
    private fun parseSettings(o: JSONObject) = PropertySettings(
        propertyName = o.optString("propertyName", DemoSeedData.defaultSettings.propertyName),
        tagline = o.optString("tagline", DemoSeedData.defaultSettings.tagline),
        aboutIntro = o.optString("aboutIntro", DemoSeedData.defaultSettings.aboutIntro),
        hospitalityNote = o.optString("hospitalityNote", DemoSeedData.defaultSettings.hospitalityNote),
        address = o.optString("address", DemoSeedData.defaultSettings.address),
        landmark = o.optString("landmark", DemoSeedData.defaultSettings.landmark),
        phone = o.optString("phone", DemoSeedData.defaultSettings.phone),
        whatsapp = o.optString("whatsapp", DemoSeedData.defaultSettings.whatsapp),
        email = o.optString("email", DemoSeedData.defaultSettings.email),
        googleMapsLink = o.optString("googleMapsLink", DemoSeedData.defaultSettings.googleMapsLink),
        checkInTime = o.optString("checkInTime", DemoSeedData.defaultSettings.checkInTime),
        checkOutTime = o.optString("checkOutTime", DemoSeedData.defaultSettings.checkOutTime),
        cancellationPolicy = o.optString("cancellationPolicy", DemoSeedData.defaultSettings.cancellationPolicy),
        termsText = o.optString("termsText", DemoSeedData.defaultSettings.termsText),
        privacyText = o.optString("privacyText", DemoSeedData.defaultSettings.privacyText),
        instagramUrl = o.optString("instagramUrl"), facebookUrl = o.optString("facebookUrl"),
        demoNotice = o.optString("demoNotice", DemoSeedData.defaultSettings.demoNotice),
    )

    private fun roomToJson(r: RoomItem) = JSONObject().apply {
        put("id", r.id); put("roomName", r.roomName); put("roomType", r.roomType)
        put("description", r.description); put("bedConfig", r.bedConfig)
        put("pricePerNight", r.pricePerNight); put("capacity", r.capacity)
        put("amenities", JSONArray(r.amenities)); put("images", JSONArray(r.images))
        put("active", r.active); put("demoContent", r.demoContent)
    }
    private fun parseRoom(o: JSONObject) = RoomItem(
        id = o.optString("id"), roomName = o.optString("roomName"), roomType = o.optString("roomType", "Deluxe"),
        description = o.optString("description"), bedConfig = o.optString("bedConfig"),
        pricePerNight = o.optLong("pricePerNight"), capacity = o.optLong("capacity", 2L),
        amenities = o.optJSONArray("amenities")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty(),
        images = o.optJSONArray("images")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty(),
        active = o.optBoolean("active", true), demoContent = o.optBoolean("demoContent", true),
    )

    private fun bookingToJson(b: BookingItem) = JSONObject().apply {
        put("id", b.id); put("userId", b.userId); put("bookingCode", b.bookingCode)
        put("guestName", b.guestName); put("guestEmail", b.guestEmail); put("guestPhone", b.guestPhone)
        put("roomId", b.roomId); put("roomName", b.roomName); put("checkIn", b.checkIn); put("checkOut", b.checkOut)
        put("adults", b.adults); put("children", b.children); put("guestCount", b.guestCount)
        put("nights", b.nights); put("pricePerNight", b.pricePerNight); put("totalAmount", b.totalAmount)
        put("specialRequests", b.specialRequests); put("bookingStatus", b.bookingStatus)
        put("paymentStatus", b.paymentStatus); put("rejectionReason", b.rejectionReason); put("demoContent", b.demoContent)
    }
    private fun parseBooking(o: JSONObject) = BookingItem(
        id = o.optString("id"), userId = o.optString("userId"), bookingCode = o.optString("bookingCode"),
        guestName = o.optString("guestName"), guestEmail = o.optString("guestEmail"), guestPhone = o.optString("guestPhone"),
        roomId = o.optString("roomId"), roomName = o.optString("roomName"),
        checkIn = o.optString("checkIn"), checkOut = o.optString("checkOut"),
        adults = o.optLong("adults", 1L), children = o.optLong("children", 0L),
        guestCount = o.optLong("guestCount", 1L), nights = o.optLong("nights", 1L),
        pricePerNight = o.optLong("pricePerNight"), totalAmount = o.optLong("totalAmount"),
        specialRequests = o.optString("specialRequests"), bookingStatus = o.optString("bookingStatus", "Pending"),
        paymentStatus = o.optString("paymentStatus", "Unpaid"),
        rejectionReason = o.optString("rejectionReason"),
        demoContent = o.optBoolean("demoContent", false),
    )

    private fun availabilityToJson(a: RoomAvailabilityItem) = JSONObject().apply {
        put("id", a.id); put("roomId", a.roomId); put("date", a.date)
        put("availabilityStatus", a.availabilityStatus); put("bookingId", a.bookingId)
    }
    private fun parseAvailability(o: JSONObject) = RoomAvailabilityItem(
        id = o.optString("id"), roomId = o.optString("roomId"), date = o.optString("date"),
        availabilityStatus = o.optString("availabilityStatus", "Available"), bookingId = o.optString("bookingId"),
    )

    private fun reviewToJson(r: ReviewItem) = JSONObject().apply {
        put("id", r.id); put("userId", r.userId); put("guestName", r.guestName)
        put("rating", r.rating); put("reviewText", r.reviewText); put("approved", r.approved); put("demoContent", r.demoContent)
    }
    private fun parseReview(o: JSONObject) = ReviewItem(
        id = o.optString("id"), userId = o.optString("userId"), guestName = o.optString("guestName"),
        rating = o.optLong("rating", 5L), reviewText = o.optString("reviewText"),
        approved = o.optBoolean("approved", false), demoContent = o.optBoolean("demoContent", false),
    )

    private fun galleryToJson(g: GalleryItem) = JSONObject().apply {
        put("id", g.id); put("title", g.title); put("category", g.category)
        put("imageRef", g.imageRef); put("caption", g.caption); put("sortOrder", g.sortOrder); put("demoContent", g.demoContent)
    }
    private fun parseGallery(o: JSONObject) = GalleryItem(
        id = o.optString("id"), title = o.optString("title"), category = o.optString("category", "Property"),
        imageRef = o.optString("imageRef", "img_hero_property"), caption = o.optString("caption"),
        sortOrder = o.optLong("sortOrder", 0L), demoContent = o.optBoolean("demoContent", true),
    )

    private fun enquiryToJson(e: EnquiryItem) = JSONObject().apply {
        put("id", e.id); put("userId", e.userId); put("name", e.name)
        put("email", e.email); put("phone", e.phone); put("message", e.message); put("status", e.status)
    }
    private fun parseEnquiry(o: JSONObject) = EnquiryItem(
        id = o.optString("id"), userId = o.optString("userId"), name = o.optString("name"),
        email = o.optString("email"), phone = o.optString("phone"), message = o.optString("message"),
        status = o.optString("status", "New"),
    )

    private fun notificationToJson(n: AppNotification) = JSONObject().apply {
        put("id", n.id); put("audience", n.audience); put("title", n.title)
        put("message", n.message); put("bookingCode", n.bookingCode)
        put("read", n.read); put("timestampMillis", n.timestampMillis)
    }
    private fun parseNotification(o: JSONObject) = AppNotification(
        id = o.optString("id"), audience = o.optString("audience", "admin"),
        title = o.optString("title"), message = o.optString("message"),
        bookingCode = o.optString("bookingCode"), read = o.optBoolean("read", false),
        timestampMillis = o.optLong("timestampMillis", 0L),
    )

    private fun customerDataToJson(r: CustomerDataRecord) = JSONObject().apply {
        put("id", r.id); put("bookingCode", r.bookingCode); put("guestName", r.guestName)
        put("guestEmail", r.guestEmail); put("guestPhone", r.guestPhone)
        put("roomId", r.roomId); put("roomName", r.roomName)
        put("checkIn", r.checkIn); put("checkOut", r.checkOut)
        put("adults", r.adults); put("children", r.children); put("guestCount", r.guestCount)
        put("nights", r.nights); put("pricePerNight", r.pricePerNight); put("totalAmount", r.totalAmount)
        put("specialRequests", r.specialRequests); put("paymentStatus", r.paymentStatus)
        put("verifiedByAdmin", r.verifiedByAdmin); put("checkedOutAtMillis", r.checkedOutAtMillis)
        put("checkedOutAtDisplay", r.checkedOutAtDisplay)
    }
    private fun parseCustomerData(o: JSONObject) = CustomerDataRecord(
        id = o.optString("id"), bookingCode = o.optString("bookingCode"), guestName = o.optString("guestName"),
        guestEmail = o.optString("guestEmail"), guestPhone = o.optString("guestPhone"),
        roomId = o.optString("roomId"), roomName = o.optString("roomName"),
        checkIn = o.optString("checkIn"), checkOut = o.optString("checkOut"),
        adults = o.optLong("adults", 1L), children = o.optLong("children", 0L),
        guestCount = o.optLong("guestCount", 1L), nights = o.optLong("nights", 1L),
        pricePerNight = o.optLong("pricePerNight"), totalAmount = o.optLong("totalAmount"),
        specialRequests = o.optString("specialRequests"), paymentStatus = o.optString("paymentStatus", "Verified"),
        verifiedByAdmin = o.optBoolean("verifiedByAdmin", true),
        checkedOutAtMillis = o.optLong("checkedOutAtMillis", 0L),
        checkedOutAtDisplay = o.optString("checkedOutAtDisplay"),
    )

    private fun previousCustomerToJson(r: PreviousCustomerRecord) = JSONObject().apply {
        put("id", r.id); put("bookingCode", r.bookingCode); put("guestName", r.guestName)
        put("guestEmail", r.guestEmail); put("guestPhone", r.guestPhone)
        put("roomName", r.roomName); put("checkIn", r.checkIn); put("checkOut", r.checkOut)
        put("nights", r.nights); put("guestCount", r.guestCount); put("totalAmount", r.totalAmount)
        put("outcome", r.outcome); put("paymentStatus", r.paymentStatus)
        put("rejectionReason", r.rejectionReason); put("archivedAtMillis", r.archivedAtMillis)
        put("archivedAtDisplay", r.archivedAtDisplay)
    }
    private fun parsePreviousCustomer(o: JSONObject) = PreviousCustomerRecord(
        id = o.optString("id"), bookingCode = o.optString("bookingCode"), guestName = o.optString("guestName"),
        guestEmail = o.optString("guestEmail"), guestPhone = o.optString("guestPhone"),
        roomName = o.optString("roomName"), checkIn = o.optString("checkIn"), checkOut = o.optString("checkOut"),
        nights = o.optLong("nights", 1L), guestCount = o.optLong("guestCount", 1L),
        totalAmount = o.optLong("totalAmount"), outcome = o.optString("outcome", "Verified"),
        paymentStatus = o.optString("paymentStatus"), rejectionReason = o.optString("rejectionReason"),
        archivedAtMillis = o.optLong("archivedAtMillis", 0L),
        archivedAtDisplay = o.optString("archivedAtDisplay"),
    )
}
