package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AiRepository
import com.example.data.AppNotification
import com.example.data.BookingItem
import com.example.data.CustomerDataRecord
import com.example.data.DateUtils
import com.example.data.GalleryItem
import com.example.data.LocalAdminAuthStore
import com.example.data.LocalArchiveAuthStore
import com.example.data.LocalLiveInnStore
import com.example.data.PreviousCustomerRecord
import com.example.data.PropertySettings
import com.example.data.ReviewItem
import com.example.data.RoomAvailabilityItem
import com.example.data.RoomItem
import com.example.data.SupabaseBookingClient
import com.example.data.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LiveInnViewModel(
    val store: LocalLiveInnStore,
    private val supabaseClient: SupabaseBookingClient? = null,
    private val adminAuthStore: LocalAdminAuthStore? = null,
    private val archiveAuthStore: LocalArchiveAuthStore? = null,
    private val aiRepository: AiRepository? = null,
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val events = _events.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isSyncingSupabase = MutableStateFlow(false)
    val isSyncingSupabase: StateFlow<Boolean> = _isSyncingSupabase.asStateFlow()

    private val _supabaseSyncStatus = MutableStateFlow<String?>(null)
    val supabaseSyncStatus: StateFlow<String?> = _supabaseSyncStatus.asStateFlow()

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError.asStateFlow()

    private val _previousDataAuthError = MutableStateFlow<String?>(null)
    val previousDataAuthError: StateFlow<String?> = _previousDataAuthError.asStateFlow()

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "ai_welcome",
                fromUser = false,
                text = "Welcome to Live Inn Stay B&B! Ask me about room prices, check-in timings, our location near Indresh Hospital, or how to book.",
                isPlaceholder = aiRepository?.requiresFirebaseSetup == true,
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    val aiRequiresFirebaseSetup: Boolean
        get() = aiRepository?.requiresFirebaseSetup == true

    private val _roomSearch = MutableStateFlow("")
    val roomSearch: StateFlow<String> = _roomSearch.asStateFlow()

    private val _roomTypeFilter = MutableStateFlow("All")
    val roomTypeFilter: StateFlow<String> = _roomTypeFilter.asStateFlow()

    private val _filterCheckIn = MutableStateFlow(DateUtils.todayIso())
    val filterCheckIn: StateFlow<String> = _filterCheckIn.asStateFlow()

    private val _filterCheckOut = MutableStateFlow(DateUtils.addDaysIso(DateUtils.todayIso(), 2))
    val filterCheckOut: StateFlow<String> = _filterCheckOut.asStateFlow()

    private val _lastCreatedBooking = MutableStateFlow<BookingItem?>(null)
    val lastCreatedBooking: StateFlow<BookingItem?> = _lastCreatedBooking.asStateFlow()

    private val _fallbackAdminCreated = MutableStateFlow(false)
    val isAdminAccountCreated: StateFlow<Boolean> = adminAuthStore?.isAccountCreated ?: _fallbackAdminCreated.asStateFlow()

    private val _fallbackAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = adminAuthStore?.isLoggedIn ?: _fallbackAdminLoggedIn.asStateFlow()

    private val _fallbackPrevPasswordSet = MutableStateFlow<Boolean?>(false)
    val isPreviousDataPasswordSet: StateFlow<Boolean> = archiveAuthStore?.isPasswordSet ?: MutableStateFlow(false).asStateFlow()

    private val _fallbackPrevUnlocked = MutableStateFlow(false)
    val isPreviousDataUnlocked: StateFlow<Boolean> = archiveAuthStore?.isUnlocked ?: _fallbackPrevUnlocked.asStateFlow()

    val userProfile: StateFlow<UserProfile> = store.userProfile
    val settings: StateFlow<PropertySettings> = store.settings
    val rooms: StateFlow<List<RoomItem>> = store.rooms
    val bookings: StateFlow<List<BookingItem>> = store.bookings
    val availability: StateFlow<List<RoomAvailabilityItem>> = store.availability
    val reviews: StateFlow<List<ReviewItem>> = store.reviews
    val gallery: StateFlow<List<GalleryItem>> = store.gallery
    val enquiries = store.enquiries
    val customers: StateFlow<List<UserProfile>> = store.customers
    val notifications: StateFlow<List<AppNotification>> = store.notifications
    val customerData: StateFlow<List<CustomerDataRecord>> = store.customerData
    val previousCustomersData: StateFlow<List<PreviousCustomerRecord>> = store.previousCustomersData

    init {
        viewModelScope.launch {
            store.load()
            adminAuthStore?.refreshStatus()
            archiveAuthStore?.refreshStatus()
            syncFromSupabase(silent = true)
            while (isActive) {
                delay(10_000L)
                if (supabaseClient?.isConfigured == true) {
                    syncFromSupabase(silent = true)
                }
            }
        }
    }

    fun clearAdminAuthError() {
        _adminAuthError.value = null
    }

    fun createSingleAdminAccount(fullName: String, email: String, password: String) {
        val auth = adminAuthStore ?: run {
            _adminAuthError.value = "Admin authentication store is unavailable."
            return
        }
        auth.createSingleAdminAccount(fullName, email, password)
            .onSuccess {
                _adminAuthError.value = null
                _events.tryEmit("Admin account created. This single admin slot is now locked.")
            }
            .onFailure { err ->
                _adminAuthError.value = err.message ?: "Unable to create admin account."
            }
    }

    fun loginAdmin(email: String, password: String) {
        val auth = adminAuthStore ?: run {
            _adminAuthError.value = "Admin authentication store is unavailable."
            return
        }
        auth.login(email, password)
            .onSuccess {
                _adminAuthError.value = null
                syncFromSupabase(silent = true)
                _events.tryEmit("Logged in to Owner Admin Panel.")
            }
            .onFailure { err ->
                _adminAuthError.value = err.message ?: "Email or password is incorrect."
            }
    }

    fun logoutAdmin() {
        adminAuthStore?.logout()
        archiveAuthStore?.lock()
        _adminAuthError.value = null
        _previousDataAuthError.value = null
        _events.tryEmit("Logged out of Admin Panel.")
    }

    fun refreshPreviousDataLockStatus() {
        archiveAuthStore?.refreshStatus()
        _previousDataAuthError.value = null
    }

    fun setPreviousDataOneTimePassword(password: String) {
        val lock = archiveAuthStore ?: run {
            _previousDataAuthError.value = "Archive lock store is unavailable."
            return
        }
        lock.setOneTimePassword(password)
            .onSuccess {
                _previousDataAuthError.value = null
                _events.tryEmit("One-time password saved. Opening previous customers data.")
            }
            .onFailure { err ->
                _previousDataAuthError.value = err.message ?: "Could not set one-time password."
            }
    }

    fun unlockPreviousData(password: String) {
        val lock = archiveAuthStore ?: run {
            _previousDataAuthError.value = "Archive lock store is unavailable."
            return
        }
        lock.unlock(password)
            .onSuccess {
                _previousDataAuthError.value = null
            }
            .onFailure { err ->
                _previousDataAuthError.value = err.message ?: "Incorrect password."
            }
    }

    fun lockPreviousData() {
        archiveAuthStore?.lock()
        _previousDataAuthError.value = null
    }

    fun sendAiMessage(prompt: String) {
        val repo = aiRepository ?: return
        val clean = prompt.trim()
        if (clean.isEmpty() || _isAiThinking.value) return
        val userMsg = AiChatMessage(
            id = "u_${UUID.randomUUID().toString().take(8)}",
            fromUser = true,
            text = clean,
        )
        _aiMessages.value = _aiMessages.value + userMsg
        viewModelScope.launch {
            _isAiThinking.value = true
            repo.sendMessage(clean, _aiMessages.value)
                .onSuccess { reply ->
                    _aiMessages.value = _aiMessages.value + AiChatMessage(
                        id = "a_${UUID.randomUUID().toString().take(8)}",
                        fromUser = false,
                        text = reply,
                        isPlaceholder = repo.requiresFirebaseSetup,
                    )
                }
                .onFailure { err ->
                    _events.tryEmit(err.message ?: "Unable to answer right now.")
                }
            _isAiThinking.value = false
        }
    }

    fun syncFromSupabase(silent: Boolean = false) {
        val client = supabaseClient
        if (client == null || !client.isConfigured) {
            val msg = "Supabase is not configured."
            _supabaseSyncStatus.value = msg
            if (!silent) _events.tryEmit(msg)
            return
        }
        if (_isSyncingSupabase.value) return
        viewModelScope.launch {
            _isSyncingSupabase.value = true
            val bookingsResult = client.fetchBookings()
            val enquiriesResult = client.fetchEnquiries()

            val errors = mutableListOf<String>()
            var bookingsCount = 0
            var enquiriesCount = 0

            bookingsResult.onSuccess { list ->
                bookingsCount = list.size
                store.mergeSupabaseBookings(list)
            }.onFailure { err ->
                errors.add(err.message ?: "Unable to load bookings from Supabase.")
            }

            enquiriesResult.onSuccess { list ->
                enquiriesCount = list.size
                store.mergeSupabaseEnquiries(list)
            }.onFailure { err ->
                errors.add(err.message ?: "Unable to load enquiries from Supabase.")
            }

            val timeStr = SimpleDateFormat("hh:mm:ss a", Locale.ROOT).format(Date())
            val statusMessage = if (errors.isEmpty()) {
                "Live Sync (every 10s) · $bookingsCount bookings & $enquiriesCount enquiries · $timeStr"
            } else {
                errors.joinToString(" · ")
            }
            _supabaseSyncStatus.value = statusMessage
            if (!silent) {
                _events.tryEmit(statusMessage)
            }
            _isSyncingSupabase.value = false
        }
    }

    fun updateSearch(query: String) {
        _roomSearch.value = query
    }

    fun updateRoomTypeFilter(type: String) {
        _roomTypeFilter.value = type
    }

    fun updateFilterDates(checkIn: String, checkOut: String) {
        _filterCheckIn.value = checkIn
        _filterCheckOut.value = checkOut
    }

    fun dismissLastBooking() {
        _lastCreatedBooking.value = null
    }

    fun emitMessage(message: String) {
        _events.tryEmit(message)
    }

    fun isRoomAvailable(
        roomId: String,
        checkIn: String,
        checkOut: String,
        list: List<RoomAvailabilityItem>,
    ): Boolean {
        val dates = DateUtils.enumerateStayDates(checkIn, checkOut)
        if (dates.isEmpty()) return true
        return list.none {
            it.roomId == roomId && it.date in dates && it.availabilityStatus in listOf("Blocked", "Booked")
        }
    }

    fun updateProfile(fullName: String, phone: String) {
        viewModelScope.launch {
            _isBusy.value = true
            store.updateProfile(fullName, phone)
                .onSuccess { _events.tryEmit("Profile saved.") }
                .onFailure { _events.tryEmit(it.message ?: "Unable to update profile.") }
            _isBusy.value = false
        }
    }

    fun submitBooking(
        room: RoomItem,
        guestName: String,
        guestEmail: String,
        guestPhone: String,
        checkIn: String,
        checkOut: String,
        adults: Int,
        children: Int,
        specialRequests: String,
        @Suppress("UNUSED_PARAMETER") existingAvailability: List<RoomAvailabilityItem>,
        onError: (String) -> Unit,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val validated = store.buildValidatedBooking(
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
            val booking = validated.getOrElse { err ->
                val msg = err.message ?: "Booking request failed."
                onError(msg)
                _events.tryEmit(msg)
                _isBusy.value = false
                return@launch
            }

            if (supabaseClient != null && supabaseClient.isConfigured) {
                supabaseClient.saveBooking(booking).onFailure { err ->
                    val msg = err.message ?: "Unable to save booking to Supabase."
                    onError(msg)
                    _events.tryEmit(msg)
                    _isBusy.value = false
                    return@launch
                }
            }

            store.recordBooking(booking).onSuccess { created ->
                _lastCreatedBooking.value = created
                store.addNotification(
                    audience = "admin",
                    title = "New Booking ${created.bookingCode}",
                    message = "${created.guestName} requested ${created.roomName} (${created.checkIn} → ${created.checkOut}).",
                    bookingCode = created.bookingCode,
                )
                val savedMsg = if (supabaseClient?.isConfigured == true) {
                    "Booking ${created.bookingCode} saved to Supabase!"
                } else {
                    "Booking request ${created.bookingCode} saved!"
                }
                _events.tryEmit(savedMsg)
                onComplete()
            }.onFailure { err ->
                val msg = err.message ?: "Booking request failed."
                onError(msg)
                _events.tryEmit(msg)
            }
            _isBusy.value = false
        }
    }

    fun cancelBooking(booking: BookingItem) {
        viewModelScope.launch {
            _isBusy.value = true
            store.cancelBooking(booking)
                .onSuccess {
                    if (supabaseClient?.isConfigured == true && booking.bookingCode.isNotBlank()) {
                        supabaseClient.updateBookingStatus(booking.bookingCode, "Cancelled", booking.paymentStatus)
                            .onFailure { err ->
                                _events.tryEmit("Cancelled locally; Supabase sync warning: ${err.message ?: "blocked"}")
                            }
                    }
                    _events.tryEmit("Booking ${booking.bookingCode} cancelled.")
                }
                .onFailure { _events.tryEmit(it.message ?: "Could not cancel booking.") }
            _isBusy.value = false
        }
    }

    fun submitReview(guestName: String, rating: Int, reviewText: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            store.submitReview(guestName, rating, reviewText)
                .onSuccess {
                    _events.tryEmit("Thank you! Your review was submitted for approval.")
                    onDone()
                }
                .onFailure { _events.tryEmit(it.message ?: "Could not submit review.") }
            _isBusy.value = false
        }
    }

    fun submitEnquiry(name: String, email: String, phone: String, message: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val cleanName = name.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanMessage = message.trim()
            if (cleanName.length < 2 || !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() || cleanPhone.filter(Char::isDigit).length < 7 || cleanMessage.length < 5) {
                _events.tryEmit("Please enter a valid name, email, phone number, and message.")
                _isBusy.value = false
                return@launch
            }
            if (supabaseClient != null && supabaseClient.isConfigured) {
                supabaseClient.saveEnquiry(
                    name = cleanName,
                    phone = cleanPhone,
                    message = cleanMessage,
                ).onFailure { err ->
                    _events.tryEmit(err.message ?: "Unable to save enquiry to Supabase.")
                    _isBusy.value = false
                    return@launch
                }
            }
            store.submitEnquiry(cleanName, cleanEmail, cleanPhone, cleanMessage)
                .onSuccess {
                    _events.tryEmit(
                        if (supabaseClient?.isConfigured == true) "Enquiry saved to Supabase!"
                        else "Enquiry sent! We will respond shortly."
                    )
                    onDone()
                }
                .onFailure { _events.tryEmit(it.message ?: "Could not send enquiry.") }
            _isBusy.value = false
        }
    }

    fun resetDemoCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            store.resetDemoCatalog()
                .onSuccess { _events.tryEmit("Demo rooms, gallery, reviews & settings reset!") }
                .onFailure { _events.tryEmit(it.message ?: "Could not reset demo catalog.") }
            _isBusy.value = false
        }
    }

    fun saveRoom(room: RoomItem, isNew: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            store.saveRoom(room, isNew)
                .onSuccess {
                    _events.tryEmit(if (isNew) "Room added." else "Room updated.")
                    onDone()
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to save room.") }
            _isBusy.value = false
        }
    }

    fun deleteRoom(roomId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            store.deleteRoom(roomId)
                .onSuccess { _events.tryEmit("Room deleted.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to delete room.") }
            _isBusy.value = false
        }
    }

    fun adminUpdateBooking(
        booking: BookingItem,
        status: String,
        paymentStatus: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            store.adminUpdateBooking(booking, status, paymentStatus)
                .onSuccess {
                    var syncWarning: String? = null
                    if (supabaseClient?.isConfigured == true && booking.bookingCode.isNotBlank()) {
                        supabaseClient.updateBookingStatus(booking.bookingCode, status, paymentStatus)
                            .onFailure { err ->
                                syncWarning = err.message ?: "Supabase update blocked (check RLS policy)."
                            }
                    }
                    store.addNotification(
                        audience = "guest",
                        title = "Booking ${booking.bookingCode} Updated",
                        message = "Status: $status · Payment: $paymentStatus",
                        bookingCode = booking.bookingCode,
                    )
                    if (syncWarning != null) {
                        _events.tryEmit("Updated ${booking.bookingCode} locally. Supabase warning: $syncWarning")
                    } else {
                        _events.tryEmit("Updated ${booking.bookingCode} → $status / $paymentStatus")
                    }
                    onDone()
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update booking.") }
            _isBusy.value = false
        }
    }

    fun rejectBooking(booking: BookingItem, reason: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            store.adminUpdateBooking(booking, "Rejected", booking.paymentStatus, rejectionReason = reason)
                .onSuccess {
                    var syncWarning: String? = null
                    if (supabaseClient?.isConfigured == true && booking.bookingCode.isNotBlank()) {
                        supabaseClient.updateBookingStatus(booking.bookingCode, "Rejected", booking.paymentStatus)
                            .onFailure { err ->
                                syncWarning = err.message ?: "Supabase update blocked (check RLS policy)."
                            }
                    }
                    if (syncWarning != null) {
                        _events.tryEmit("Rejected ${booking.bookingCode} locally. Supabase warning: $syncWarning")
                    } else {
                        _events.tryEmit("Rejected ${booking.bookingCode}.")
                    }
                    onDone()
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to reject booking.") }
            _isBusy.value = false
        }
    }

    fun checkOutBooking(booking: BookingItem, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            store.checkOutAndArchiveBooking(booking)
                .onSuccess {
                    if (supabaseClient?.isConfigured == true && booking.bookingCode.isNotBlank()) {
                        supabaseClient.updateBookingStatus(booking.bookingCode, "Completed", "Verified")
                            .onFailure { err ->
                                _events.tryEmit("Archived locally. Supabase warning: ${err.message ?: "blocked"}")
                            }
                    }
                    _events.tryEmit("${booking.bookingCode} verified & archived to customer data.csv")
                    onDone()
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to check out booking.") }
            _isBusy.value = false
        }
    }

    fun setRoomAvailability(roomId: String, date: String, status: String) {
        viewModelScope.launch {
            _isBusy.value = true
            store.setAvailability(roomId, date, status)
                .onSuccess { _events.tryEmit("Set $date to $status.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update availability.") }
            _isBusy.value = false
        }
    }

    fun saveGalleryItem(item: GalleryItem, isNew: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            store.saveGalleryItem(item, isNew)
                .onSuccess {
                    _events.tryEmit("Gallery updated.")
                    onDone()
                }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update gallery.") }
            _isBusy.value = false
        }
    }

    fun deleteGalleryItem(id: String) {
        viewModelScope.launch {
            _isBusy.value = true
            store.deleteGalleryItem(id)
                .onSuccess { _events.tryEmit("Photo removed.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to remove photo.") }
            _isBusy.value = false
        }
    }

    fun toggleReviewApproval(reviewId: String, approved: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            store.toggleReviewApproval(reviewId, approved)
                .onSuccess { _events.tryEmit(if (approved) "Review approved." else "Review hidden.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update review.") }
            _isBusy.value = false
        }
    }

    fun deleteReview(reviewId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            store.deleteReview(reviewId)
                .onSuccess { _events.tryEmit("Review deleted.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to delete review.") }
            _isBusy.value = false
        }
    }

    fun updateEnquiryStatus(id: String, status: String) {
        viewModelScope.launch {
            _isBusy.value = true
            store.updateEnquiryStatus(id, status)
                .onSuccess { _events.tryEmit("Enquiry marked $status.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to update enquiry.") }
            _isBusy.value = false
        }
    }

    fun saveSettings(updated: PropertySettings) {
        viewModelScope.launch {
            _isBusy.value = true
            store.saveSettings(updated)
                .onSuccess { _events.tryEmit("Property settings saved.") }
                .onFailure { _events.tryEmit(it.message ?: "Failed to save settings.") }
            _isBusy.value = false
        }
    }

    fun markNotificationsRead(audience: String) {
        viewModelScope.launch {
            store.markNotificationsRead(audience)
        }
    }
}
