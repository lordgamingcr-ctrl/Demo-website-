package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.BookingItem
import com.example.data.DateUtils
import com.example.data.DemoSeedData
import com.example.data.ExternalIntents
import com.example.data.PropertySettings
import com.example.data.RoomAvailabilityItem
import com.example.data.RoomItem
import com.example.data.UserProfile
import com.example.ui.components.BookingConfirmationDialog
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.HospitalityImage
import com.example.ui.components.RoomShowcaseCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmCream
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomsScreen(
    rooms: List<RoomItem>,
    availability: List<RoomAvailabilityItem>,
    hasSeededRooms: Boolean,
    settings: PropertySettings,
    userProfile: UserProfile?,
    userEmail: String,
    searchQuery: String,
    selectedType: String,
    filterCheckIn: String,
    filterCheckOut: String,
    isBusy: Boolean,
    lastCreatedBooking: BookingItem?,
    onDismissLastBooking: () -> Unit,
    isRoomAvailable: (String, String, String, List<RoomAvailabilityItem>) -> Boolean,
    onSearchChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onDatesChange: (String, String) -> Unit,
    selectedRoomForBooking: RoomItem?,
    onSelectRoomForBooking: (RoomItem?) -> Unit,
    onSubmitBooking: (
        room: RoomItem,
        guestName: String,
        guestEmail: String,
        guestPhone: String,
        checkIn: String,
        checkOut: String,
        adults: Int,
        children: Int,
        specialRequests: String,
        existingAvailability: List<RoomAvailabilityItem>,
        onError: (String) -> Unit,
        onComplete: () -> Unit,
    ) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var detailRoom by remember { mutableStateOf<RoomItem?>(null) }

    val catalog = if (rooms.isNotEmpty()) rooms else DemoSeedData.demoRooms
    val nights = DateUtils.nightsBetween(filterCheckIn, filterCheckOut).coerceAtLeast(1L)
    val filteredRooms = remember(catalog, searchQuery, selectedType) {
        catalog.filter { r ->
            val matchesType = selectedType == "All" || r.roomType.equals(selectedType, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                r.roomName.contains(q, ignoreCase = true) ||
                r.description.contains(q, ignoreCase = true) ||
                r.amenities.any { it.contains(q, ignoreCase = true) }
            matchesType && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ACCOMMODATIONS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                Text("Rooms & Booking", style = MaterialTheme.typography.displayMedium, color = DeepPine)
                Text(
                    "Choose your dates to view availability and live total prices, then book directly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!hasSeededRooms) {
                    DemoNoticeBanner(
                        text = "Preview catalog shown. Call or WhatsApp ${settings.phone} anytime.",
                    )
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search room, balcony, Wi-Fi...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ForestGreen) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("room_search_input"),
            )
        }

        // Stay Dates Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DatePickChip(
                            label = "Check-in",
                            isoDate = filterCheckIn,
                            modifier = Modifier.weight(1f),
                            onDateSelected = { picked ->
                                val nextOut = if (DateUtils.nightsBetween(picked, filterCheckOut) <= 0L) {
                                    DateUtils.addDaysIso(picked, 1)
                                } else filterCheckOut
                                onDatesChange(picked, nextOut)
                            },
                        )
                        DatePickChip(
                            label = "Check-out",
                            isoDate = filterCheckOut,
                            modifier = Modifier.weight(1f),
                            onDateSelected = { picked ->
                                if (DateUtils.nightsBetween(filterCheckIn, picked) > 0L) {
                                    onDatesChange(filterCheckIn, picked)
                                } else {
                                    onMessage("Check-out must be after check-in.")
                                }
                            },
                        )
                    }
                    Text(
                        text = "Showing live prices for $nights night(s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Room Type Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppConstants.ROOM_TYPES) { type ->
                    val selected = selectedType == type
                    FilterChip(
                        selected = selected,
                        onClick = { onTypeChange(type) },
                        label = { Text(type) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = WarmCream,
                        ),
                    )
                }
            }
        }

        if (filteredRooms.isEmpty()) {
            item {
                EmptyPlaceholderState(
                    title = "No matching rooms",
                    subtitle = "Try clearing your search or selecting 'All' room types.",
                    actionLabel = "Reset Filters",
                    onAction = {
                        onSearchChange("")
                        onTypeChange("All")
                    },
                )
            }
        } else {
            items(filteredRooms, key = { it.id }) { room ->
                val available = isRoomAvailable(room.id, filterCheckIn, filterCheckOut, availability)
                RoomShowcaseCard(
                    room = room,
                    available = available,
                    nights = nights,
                    onViewDetails = { detailRoom = room },
                    onBookNow = { onSelectRoomForBooking(room) },
                )
            }
        }
    }

    // Room Detail Modal
    detailRoom?.let { room ->
        val available = isRoomAvailable(room.id, filterCheckIn, filterCheckOut, availability)
        RoomDetailBottomSheet(
            room = room,
            available = available,
            settings = settings,
            checkIn = filterCheckIn,
            checkOut = filterCheckOut,
            nights = nights,
            onDismiss = { detailRoom = null },
            onBookNow = {
                detailRoom = null
                onSelectRoomForBooking(room)
            },
        )
    }

    // Booking Request Bottom Sheet
    selectedRoomForBooking?.let { room ->
        BookingFormBottomSheet(
            room = room,
            allRooms = catalog,
            hasSeededRooms = hasSeededRooms,
            availability = availability,
            settings = settings,
            userProfile = userProfile,
            userEmail = userEmail,
            initialCheckIn = filterCheckIn,
            initialCheckOut = filterCheckOut,
            isBusy = isBusy,
            isRoomAvailable = isRoomAvailable,
            onDismiss = { onSelectRoomForBooking(null) },
            onSubmit = { chosen, name, email, phone, checkIn, checkOut, adults, children, notes, onError ->
                onDatesChange(checkIn, checkOut)
                onSubmitBooking(
                    chosen,
                    name,
                    email,
                    phone,
                    checkIn,
                    checkOut,
                    adults,
                    children,
                    notes,
                    availability,
                    onError,
                ) {
                    onSelectRoomForBooking(null)
                }
            },
        )
    }

    // Full-screen hotel-background post-booking confirmation
    lastCreatedBooking?.let { bk ->
        val waMsg = buildBookingWhatsAppMessage(bk)
        BookingConfirmationDialog(
            booking = bk,
            settings = settings,
            onCallHotel = {
                ExternalIntents.dialPhone(context, settings.phone)
            },
            onAddToCalendar = {
                ExternalIntents.addBookingToCalendar(context, bk, settings)
            },
            onViewDirections = {
                ExternalIntents.openMaps(context, settings.googleMapsLink)
            },
            onWhatsApp = {
                ExternalIntents.openWhatsAppEnquiry(
                    context = context,
                    phoneNumber = settings.whatsapp,
                    customMessage = waMsg,
                )
            },
            onDone = onDismissLastBooking,
        )
    }
}

private fun buildBookingWhatsAppMessage(booking: BookingItem): String = buildString {
    append("Hello Live Inn Stay B&B! I have submitted a booking request.")
    append("\n\nReference: ${booking.bookingCode}")
    append("\nGuest: ${booking.guestName}")
    if (booking.guestPhone.isNotBlank()) append("\nPhone: ${booking.guestPhone}")
    append("\nRoom: ${booking.roomName}")
    append("\nCheck-in: ${DateUtils.formatDisplay(booking.checkIn)}")
    append("\nCheck-out: ${DateUtils.formatDisplay(booking.checkOut)} (${booking.nights} night(s))")
    append("\nGuests: ${booking.adults} Adult(s), ${booking.children} Child(ren)")
    append("\nTotal Price: ${DateUtils.formatInr(booking.totalAmount)}")
    if (booking.specialRequests.isNotBlank()) append("\nNote: ${booking.specialRequests}")
}

@Composable
fun DatePickChip(
    label: String,
    isoDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier.clickable {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                DateUtils.isoToMillis(isoDate)?.let { timeInMillis = it }
            }
            DatePickerDialog(
                context,
                { _, y, m, d ->
                    val formatted = String.format(Locale.ROOT, "%04d-%02d-%02d", y, m + 1, d)
                    onDateSelected(formatted)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH),
            ).show()
        },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(DateUtils.formatDisplay(isoDate), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RoomDetailBottomSheet(
    room: RoomItem,
    available: Boolean,
    settings: PropertySettings,
    checkIn: String,
    checkOut: String,
    nights: Long,
    onDismiss: () -> Unit,
    onBookNow: () -> Unit,
) {
    val context = LocalContext.current
    val total = nights * room.pricePerNight
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = WarmCream) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(room.roomName, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(room.images.ifEmpty { listOf("img_room_deluxe") }) { img ->
                    HospitalityImage(
                        imageRef = img,
                        contentDescription = room.roomName,
                        modifier = Modifier.width(260.dp).aspectRatio(4f / 3f).clip(RoundedCornerShape(18.dp)),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(DateUtils.formatInr(room.pricePerNight), style = MaterialTheme.typography.headlineLarge, color = ForestGreen)
                Text("/ night", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                StatusPill(if (available) "Available" else "Blocked")
                if (room.demoContent) StatusPill("Demo")
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Total for $nights night(s)", style = MaterialTheme.typography.labelLarge, color = DeepPine)
                    Text(DateUtils.formatInr(total), style = MaterialTheme.typography.titleMedium, color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            }

            Text(room.description, style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.People, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Text("Max ${room.capacity} guests", style = MaterialTheme.typography.labelLarge)
                }
                if (room.bedConfig.isNotBlank()) {
                    Text("· ${room.bedConfig}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (room.amenities.isNotEmpty()) {
                Text("Amenities", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    room.amenities.forEach { a ->
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                            Text(a, style = MaterialTheme.typography.labelMedium, color = DeepPine, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        val quickMsg = "Hello Live Inn Stay B&B, I would like to enquire about ${room.roomName} from ${DateUtils.formatDisplay(checkIn)} to ${DateUtils.formatDisplay(checkOut)} ($nights night(s), Total: ${DateUtils.formatInr(total)})."
                        ExternalIntents.openWhatsAppEnquiry(context, settings.whatsapp, customMessage = quickMsg)
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp")
                }
                Button(
                    onClick = onBookNow,
                    enabled = available,
                    modifier = Modifier.weight(1.2f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Text(if (available) "Book Now" else "Unavailable")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingFormBottomSheet(
    room: RoomItem,
    allRooms: List<RoomItem>,
    hasSeededRooms: Boolean,
    availability: List<RoomAvailabilityItem>,
    settings: PropertySettings,
    userProfile: UserProfile?,
    userEmail: String,
    initialCheckIn: String,
    initialCheckOut: String,
    isBusy: Boolean,
    isRoomAvailable: (String, String, String, List<RoomAvailabilityItem>) -> Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        chosen: RoomItem,
        guestName: String,
        guestEmail: String,
        guestPhone: String,
        checkIn: String,
        checkOut: String,
        adults: Int,
        children: Int,
        specialRequests: String,
        onError: (String) -> Unit,
    ) -> Unit,
) {
    val context = LocalContext.current
    var chosenRoom by remember { mutableStateOf(room) }
    var checkIn by remember { mutableStateOf(initialCheckIn) }
    var checkOut by remember { mutableStateOf(initialCheckOut) }
    var adults by remember { mutableIntStateOf(1) }
    var children by remember { mutableIntStateOf(0) }
    var guestName by remember(userProfile) { mutableStateOf(userProfile?.fullName.orEmpty()) }
    var guestEmail by remember(userProfile, userEmail) { mutableStateOf(userProfile?.email?.ifBlank { userEmail } ?: userEmail) }
    var guestPhone by remember(userProfile) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var specialRequests by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val nights = DateUtils.nightsBetween(checkIn, checkOut)
    val total = (nights.coerceAtLeast(0L)) * chosenRoom.pricePerNight
    val guestTotal = adults + children
    val overCapacity = guestTotal > chosenRoom.capacity.toInt()
    val isAvailable = isRoomAvailable(chosenRoom.id, checkIn, checkOut, availability)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = WarmCream) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Reserve Your Stay", style = MaterialTheme.typography.headlineMedium, color = DeepPine)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }

            if (!hasSeededRooms) {
                DemoNoticeBanner(
                    text = "Sample rooms are currently displayed. You can still message us on WhatsApp below.",
                )
            }

            // Room selector pills
            Text("Selected Room", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allRooms, key = { it.id }) { r ->
                    FilterChip(
                        selected = chosenRoom.id == r.id,
                        onClick = { chosenRoom = r; formError = null },
                        label = { Text("${r.roomName} · ${DateUtils.formatInr(r.pricePerNight)}") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = WarmCream),
                    )
                }
            }

            // Dates
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DatePickChip("Check-in", checkIn, { picked ->
                    checkIn = picked
                    formError = null
                    if (DateUtils.nightsBetween(picked, checkOut) <= 0L) checkOut = DateUtils.addDaysIso(picked, 1)
                }, Modifier.weight(1f))
                DatePickChip("Check-out", checkOut, { picked ->
                    checkOut = picked
                    formError = if (DateUtils.nightsBetween(checkIn, picked) <= 0L) {
                        "Check-out date must be after check-in date."
                    } else null
                }, Modifier.weight(1f))
            }

            if (!isAvailable) {
                Text(
                    "Selected dates are blocked or already booked for ${chosenRoom.roomName}. Please choose different dates.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            // Adults & Children steppers
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                GuestStepper(
                    label = "Adults",
                    value = adults,
                    onDecrement = { if (adults > 1) adults-- },
                    onIncrement = { if (adults < chosenRoom.capacity.toInt() && guestTotal < chosenRoom.capacity.toInt()) adults++ },
                    modifier = Modifier.weight(1f),
                )
                GuestStepper(
                    label = "Children",
                    value = children,
                    onDecrement = { if (children > 0) children-- },
                    onIncrement = { if (children < 8 && guestTotal < chosenRoom.capacity.toInt()) children++ },
                    modifier = Modifier.weight(1f),
                )
            }
            if (overCapacity) {
                Text(
                    "Maximum capacity for ${chosenRoom.roomName} is ${chosenRoom.capacity} guests.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            OutlinedTextField(
                value = guestName,
                onValueChange = { guestName = it; formError = null },
                label = { Text("Full Name *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("booking_name_input"),
            )
            OutlinedTextField(
                value = guestEmail,
                onValueChange = { guestEmail = it; formError = null },
                label = { Text("Email *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("booking_email_input"),
            )
            OutlinedTextField(
                value = guestPhone,
                onValueChange = { guestPhone = it; formError = null },
                label = { Text("Phone / WhatsApp Number *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("booking_phone_input"),
            )
            OutlinedTextField(
                value = specialRequests,
                onValueChange = { specialRequests = it },
                label = { Text("Special Requests (optional)") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("booking_notes_input"),
            )

            if (formError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = formError.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            // Total Price Breakdown Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${DateUtils.formatInr(chosenRoom.pricePerNight)} × ${nights.coerceAtLeast(0L)} night(s)",
                            color = WarmCream.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = DateUtils.formatInr(total),
                            color = AntiqueBrass,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("calculated_total_price"),
                        )
                    }
                    Text(
                        "Payment is marked Unpaid until host confirms your stay via call or WhatsApp.",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmCream.copy(alpha = 0.84f),
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        val quickMsg = buildString {
                            append("Hello Live Inn Stay B&B, I would like to book ${chosenRoom.roomName}.")
                            if (guestName.isNotBlank()) append("\nName: ${guestName.trim()}")
                            if (guestPhone.isNotBlank()) append("\nPhone: ${guestPhone.trim()}")
                            append("\nDates: ${DateUtils.formatDisplay(checkIn)} to ${DateUtils.formatDisplay(checkOut)} ($nights night(s))")
                            append("\nGuests: $adults Adult(s), $children Child(ren)")
                            append("\nTotal Price: ${DateUtils.formatInr(total)}")
                        }
                        ExternalIntents.openWhatsAppEnquiry(
                            context = context,
                            phoneNumber = settings.whatsapp,
                            customMessage = quickMsg,
                        )
                    },
                    modifier = Modifier.weight(0.85f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("WhatsApp")
                }
                Button(
                    onClick = {
                        when {
                            nights < 1L -> formError = "Check-out date must be after check-in date."
                            !isAvailable -> formError = "Selected dates are unavailable."
                            overCapacity -> formError = "Guest count exceeds room capacity (${chosenRoom.capacity})."
                            guestName.trim().length < 2 -> formError = "Please enter your full name."
                            guestEmail.trim().isBlank() || !guestEmail.contains("@") -> formError = "Please enter a valid email address."
                            guestPhone.trim().length < 8 -> formError = "Please enter a valid phone number."
                            !hasSeededRooms -> {
                                formError = "Online booking rooms are not published yet. Please tap WhatsApp or call ${settings.phone} to reserve."
                            }
                            else -> {
                                formError = null
                                onSubmit(
                                    chosenRoom,
                                    guestName.trim(),
                                    guestEmail.trim(),
                                    guestPhone.trim(),
                                    checkIn,
                                    checkOut,
                                    adults,
                                    children,
                                    specialRequests.trim(),
                                ) { err -> formError = err }
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.weight(1.4f).height(52.dp).testTag("submit_booking_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = WarmCream)
                    } else {
                        Text("Confirm Booking Request")
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestStepper(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onDecrement) { Icon(Icons.Default.Remove, contentDescription = "Decrease $label") }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onIncrement) { Icon(Icons.Default.Add, contentDescription = "Increase $label") }
        }
    }
}
