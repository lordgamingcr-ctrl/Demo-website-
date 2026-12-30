package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.AppNotification
import com.example.data.BookingItem
import com.example.data.CustomerDataRecord
import com.example.data.DateUtils
import com.example.data.EnquiryItem
import com.example.data.ExternalIntents
import com.example.data.GalleryItem
import com.example.data.LocalMediaStore
import com.example.data.PdfInvoiceGenerator
import com.example.data.PreviousCustomerRecord
import com.example.data.PropertySettings
import com.example.data.ReviewItem
import com.example.data.RoomAvailabilityItem
import com.example.data.RoomItem
import com.example.data.UserProfile
import com.example.ui.components.AdminAnalyticsChartsSection
import com.example.ui.components.CustomerNotificationDispatch
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.HospitalityImage
import com.example.ui.components.SendCustomerNotificationDialog
import com.example.ui.components.StarRatingRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmCream
import java.io.File

private enum class AdminSection(val label: String) {
    DASHBOARD("Dashboard"),
    BOOKINGS("Bookings"),
    ROOMS("Rooms"),
    AVAILABILITY("Availability"),
    PRICING("Pricing"),
    CUSTOMERS("Customers"),
    PREVIOUS_DATA("Previous Data"),
    GALLERY("Gallery"),
    REVIEWS("Reviews"),
    CONTENT("Content"),
    ENQUIRIES("Enquiries"),
    REPORTS("Reports"),
    SETTINGS("Settings"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    bookings: List<BookingItem>,
    rooms: List<RoomItem>,
    availability: List<RoomAvailabilityItem>,
    users: List<UserProfile>,
    customerData: List<CustomerDataRecord>,
    previousCustomersData: List<PreviousCustomerRecord>,
    isPreviousDataPasswordSet: Boolean?,
    isPreviousDataUnlocked: Boolean,
    previousDataAuthError: String?,
    isBusy: Boolean,
    onRefreshPreviousDataLockStatus: () -> Unit,
    onSetPreviousDataPassword: (String) -> Unit,
    onUnlockPreviousData: (String) -> Unit,
    onLockPreviousData: () -> Unit,
    gallery: List<GalleryItem>,
    reviews: List<ReviewItem>,
    enquiries: List<EnquiryItem>,
    settings: PropertySettings,
    adminNotifications: List<AppNotification>,
    onMarkAdminNotificationsRead: () -> Unit,
    csvBuilder: (List<BookingItem>) -> String,
    bookingsFileProvider: () -> File,
    guestLogsCsvBuilder: (List<UserProfile>, List<BookingItem>, List<CustomerDataRecord>) -> String,
    guestLogsFileProvider: () -> File,
    customerDataCsvBuilder: (List<CustomerDataRecord>) -> String,
    customerDataFileProvider: () -> File,
    previousDataCsvBuilder: (List<PreviousCustomerRecord>) -> String,
    previousDataFileProvider: () -> File,
    onSeedDemo: () -> Unit,
    onSaveRoom: (RoomItem, Boolean, () -> Unit) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onUpdateBooking: (BookingItem, String, String, () -> Unit) -> Unit,
    onRejectBooking: (BookingItem, String, () -> Unit) -> Unit,
    onCheckOutBooking: (BookingItem, () -> Unit) -> Unit,
    onSetAvailability: (roomId: String, date: String, status: String) -> Unit,
    onSaveGallery: (GalleryItem, Boolean, () -> Unit) -> Unit,
    onDeleteGallery: (String) -> Unit,
    onToggleReview: (String, Boolean) -> Unit,
    onDeleteReview: (String) -> Unit,
    onUpdateEnquiryStatus: (String, String) -> Unit,
    onSaveSettings: (PropertySettings) -> Unit,
    onSignOut: (() -> Unit)? = null,
    isSyncingSupabase: Boolean = false,
    supabaseSyncStatus: String? = null,
    onSyncSupabase: (() -> Unit)? = null,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        onSyncSupabase?.invoke()
    }

    val context = LocalContext.current
    var section by remember { mutableStateOf(AdminSection.DASHBOARD) }
    var editingRoom by remember { mutableStateOf<RoomItem?>(null) }
    var showNewRoomDialog by remember { mutableStateOf(false) }
    var editingGallery by remember { mutableStateOf<GalleryItem?>(null) }
    var showNewGalleryDialog by remember { mutableStateOf(false) }
    var pendingCheckOutBooking by remember { mutableStateOf<BookingItem?>(null) }
    var pendingRejectBooking by remember { mutableStateOf<BookingItem?>(null) }
    var pendingDispatch by remember { mutableStateOf<CustomerNotificationDispatch?>(null) }
    var previousDataFilter by remember { mutableStateOf("All") }
    var pendingCsvSave by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingPdfSave by remember { mutableStateOf<Pair<String, File>?>(null) }
    var pendingInvoiceDialog by remember { mutableStateOf<Triple<String, String, File>?>(null) }
    var bookingSearchQuery by remember { mutableStateOf("") }
    var bookingStatusFilter by remember { mutableStateOf("All") }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val pending = pendingCsvSave
        pendingCsvSave = null
        if (uri != null && pending != null) {
            ExternalIntents.saveCsvToUri(context, uri, pending.second, pending.first)
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        val pending = pendingPdfSave
        pendingPdfSave = null
        if (uri != null && pending != null) {
            ExternalIntents.savePdfToUri(context, pending.second, uri, pending.first)
        }
    }

    fun launchSaveCsv(fileName: String, csvContent: String) {
        pendingCsvSave = fileName to csvContent
        saveCsvLauncher.launch(fileName)
    }

    fun launchSavePdf(fileName: String, file: File) {
        pendingPdfSave = fileName to file
        savePdfLauncher.launch(fileName)
    }

    fun openBookingPdf(booking: BookingItem) {
        val file = PdfInvoiceGenerator.generateForBooking(context, booking, settings)
        if (file != null) {
            val fileName = PdfInvoiceGenerator.suggestedFileName(booking.bookingCode, isCheckOut = booking.bookingStatus == "Completed")
            pendingInvoiceDialog = Triple(
                fileName,
                "${booking.bookingCode} · ${booking.guestName} · ${DateUtils.formatInr(booking.totalAmount)}",
                file,
            )
        } else {
            Toast.makeText(context, "Could not generate PDF receipt.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openCustomerRecordPdf(record: CustomerDataRecord) {
        val file = PdfInvoiceGenerator.generateForCustomerRecord(context, record, settings)
        if (file != null) {
            val fileName = PdfInvoiceGenerator.suggestedFileName(record.bookingCode, isCheckOut = true)
            pendingInvoiceDialog = Triple(
                fileName,
                "${record.bookingCode} · ${record.guestName} · ${DateUtils.formatInr(record.totalAmount)}",
                file,
            )
        } else {
            Toast.makeText(context, "Could not generate PDF invoice.", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin · ${section.label}", color = WarmCream) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to app", tint = WarmCream)
                    }
                },
                actions = {
                    if (onSyncSupabase != null) {
                        IconButton(
                            onClick = onSyncSupabase,
                            enabled = !isSyncingSupabase,
                            modifier = Modifier.testTag("admin_sync_supabase_button"),
                        ) {
                            if (isSyncingSupabase) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = AntiqueBrass,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Supabase data", tint = AntiqueBrass)
                            }
                        }
                    }
                    if (onSignOut != null) {
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("admin_sign_out_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = AntiqueBrass)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepPine),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // 12-Section Admin Navigation Strip
            Surface(color = ForestGreen, modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val unreadAlerts = adminNotifications.count { !it.read }
                    items(AdminSection.entries) { tab ->
                        val chipLabel = if (tab == AdminSection.BOOKINGS && unreadAlerts > 0) {
                            "${tab.label} ($unreadAlerts)"
                        } else {
                            tab.label
                        }
                        FilterChip(
                            selected = section == tab,
                            onClick = { section = tab },
                            label = { Text(chipLabel, fontWeight = FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueBrass,
                                selectedLabelColor = DeepPine,
                                containerColor = DeepPine.copy(alpha = 0.45f),
                                labelColor = WarmCream,
                            ),
                            border = null,
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = section,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val enterOffset: (Int) -> Int = { if (forward) it / 14 else -it / 14 }
                    val exitOffset: (Int) -> Int = { if (forward) -it / 18 else it / 18 }
                    (fadeIn(tween(220)) + slideInHorizontally(tween(240), enterOffset))
                        .togetherWith(fadeOut(tween(150)) + slideOutHorizontally(tween(180), exitOffset))
                },
                label = "admin_section_transition",
                modifier = Modifier.fillMaxSize(),
            ) { targetSection ->
            val filteredBookings = remember(bookings, bookingSearchQuery, bookingStatusFilter) {
                val q = bookingSearchQuery.trim()
                bookings.filter { b ->
                    val matchesStatus = bookingStatusFilter == "All" ||
                        b.bookingStatus.equals(bookingStatusFilter, ignoreCase = true)
                    val matchesQuery = q.isEmpty() ||
                        b.bookingCode.contains(q, ignoreCase = true) ||
                        b.guestName.contains(q, ignoreCase = true) ||
                        b.guestPhone.contains(q, ignoreCase = true) ||
                        b.guestEmail.contains(q, ignoreCase = true) ||
                        b.roomName.contains(q, ignoreCase = true)
                    matchesStatus && matchesQuery
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (targetSection) {
                    AdminSection.DASHBOARD -> {
                        val pendingCount = bookings.count { it.bookingStatus == "Pending" }
                        val confirmedCount = bookings.count { it.bookingStatus == "Confirmed" }
                        val activeVerifiedRevenue = bookings
                            .filter { it.paymentStatus == "Verified" && it.bookingStatus !in listOf("Cancelled", "Rejected") }
                            .sumOf { it.totalAmount }
                        val archivedRevenue = customerData.sumOf { it.totalAmount }
                        val verifiedRevenue = activeVerifiedRevenue + archivedRevenue

                        item {
                            Text("Property Overview", style = MaterialTheme.typography.headlineMedium, color = DeepPine)
                        }
                        if (onSyncSupabase != null) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth().testTag("admin_supabase_status_card"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.45f)),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Icon(Icons.Default.CloudDone, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                                                Text("Supabase Live Data", style = MaterialTheme.typography.titleMedium, color = DeepPine, fontWeight = FontWeight.Bold)
                                            }
                                            StatusPill(if (isSyncingSupabase) "Syncing..." else "${bookings.size}B · ${enquiries.size}E")
                                        }
                                        Text(
                                            supabaseSyncStatus ?: "Connected to Supabase. Bookings and enquiries load automatically.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Button(
                                            onClick = onSyncSupabase,
                                            enabled = !isSyncingSupabase,
                                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                            modifier = Modifier.fillMaxWidth().testTag("dashboard_sync_supabase_button"),
                                        ) {
                                            if (isSyncingSupabase) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    color = WarmCream,
                                                    strokeWidth = 2.dp,
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text("Refreshing...")
                                            } else {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text("Refresh from Supabase")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                KpiTile("Active Orders", bookings.size.toString(), Modifier.weight(1f))
                                KpiTile("Pending", pendingCount.toString(), Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                KpiTile("Confirmed", confirmedCount.toString(), Modifier.weight(1f))
                                KpiTile("Total Rooms", rooms.size.toString(), Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                KpiTile("Customer Data", customerData.size.toString(), Modifier.weight(1f))
                                KpiTile("Verified Revenue", DateUtils.formatInr(verifiedRevenue), Modifier.weight(1f))
                            }
                        }
                        item {
                            AdminAnalyticsChartsSection(
                                bookings = bookings,
                                customerData = customerData,
                                previousCustomersData = previousCustomersData,
                            )
                        }
                        if (adminNotifications.isNotEmpty()) {
                            item {
                                val unreadCount = adminNotifications.count { !it.read }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, if (unreadCount > 0) AntiqueBrass else MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                                Text("Booking Alerts", style = MaterialTheme.typography.titleMedium, color = DeepPine)
                                            }
                                            if (unreadCount > 0) StatusPill("$unreadCount New")
                                        }
                                        adminNotifications.take(4).forEach { n ->
                                            Surface(
                                                color = if (!n.read) AntiqueBrass.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(n.title, style = MaterialTheme.typography.labelLarge, color = DeepPine, fontWeight = FontWeight.Bold)
                                                    Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    onMarkAdminNotificationsRead()
                                                    section = AdminSection.BOOKINGS
                                                },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                            ) {
                                                Text("View Bookings")
                                            }
                                            if (unreadCount > 0) {
                                                OutlinedButton(
                                                    onClick = onMarkAdminNotificationsRead,
                                                    modifier = Modifier.weight(1f),
                                                ) {
                                                    Text("Mark Read")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            CsvExportCard(
                                bookingsCount = bookings.size,
                                guestCount = (users.map { it.phone.filter(Char::isDigit).ifBlank { it.email.lowercase() } } +
                                    bookings.map { it.guestPhone.filter(Char::isDigit).ifBlank { it.guestEmail.lowercase() } } +
                                    customerData.map { it.guestPhone.filter(Char::isDigit).ifBlank { it.guestEmail.lowercase() } })
                                    .filter { it.isNotBlank() }.toSet().size,
                                checkedOutCount = customerData.size,
                                onSaveBookings = { launchSaveCsv("live_inn_bookings.csv", csvBuilder(bookings)) },
                                onShareBookings = {
                                    ExternalIntents.shareCsvFile(
                                        context = context,
                                        file = bookingsFileProvider(),
                                        fallbackCsv = csvBuilder(bookings),
                                        title = "live_inn_bookings.csv",
                                    )
                                },
                                onSaveGuestLogs = {
                                    launchSaveCsv("live_inn_guest_logs.csv", guestLogsCsvBuilder(users, bookings, customerData))
                                },
                                onShareGuestLogs = {
                                    ExternalIntents.shareCsvFile(
                                        context = context,
                                        file = guestLogsFileProvider(),
                                        fallbackCsv = guestLogsCsvBuilder(users, bookings, customerData),
                                        title = "live_inn_guest_logs.csv",
                                    )
                                },
                                onSaveCustomerData = {
                                    launchSaveCsv("customer data.csv", customerDataCsvBuilder(customerData))
                                },
                                onShareCustomerData = {
                                    ExternalIntents.shareCsvFile(
                                        context = context,
                                        file = customerDataFileProvider(),
                                        fallbackCsv = customerDataCsvBuilder(customerData),
                                        title = "customer data.csv",
                                    )
                                },
                            )
                        }
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Quick Actions", style = MaterialTheme.typography.titleMedium, color = DeepPine)
                                    Button(
                                        onClick = onSeedDemo,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                    ) {
                                        Text("Seed / Reset Demo Rooms, Gallery & Settings")
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.BOOKINGS -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "Active Orders (${filteredBookings.size}/${bookings.size})",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DeepPine,
                                    )
                                    val pendingCount = bookings.count { it.bookingStatus == "Pending" }
                                    if (pendingCount > 0) {
                                        StatusPill("$pendingCount Pending")
                                    }
                                }
                                OutlinedTextField(
                                    value = bookingSearchQuery,
                                    onValueChange = { bookingSearchQuery = it },
                                    placeholder = { Text("Search code, guest, phone, email, room...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ForestGreen) },
                                    trailingIcon = {
                                        if (bookingSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { bookingSearchQuery = "" }) {
                                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_booking_search_input"),
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("All", "Pending", "Confirmed", "Rejected", "Cancelled")) { status ->
                                        val count = if (status == "All") bookings.size else bookings.count { it.bookingStatus == status }
                                        FilterChip(
                                            selected = bookingStatusFilter == status,
                                            onClick = { bookingStatusFilter = status },
                                            label = { Text("$status ($count)") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ForestGreen,
                                                selectedLabelColor = WarmCream,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                        if (filteredBookings.isEmpty()) {
                            item {
                                EmptyPlaceholderState(
                                    if (bookings.isEmpty()) "No active orders" else "No matching orders",
                                    if (bookings.isEmpty()) {
                                        "New guest requests appear here. Verified check-outs move to customer data.csv."
                                    } else {
                                        "Try clearing your search query or switching the status filter."
                                    },
                                )
                            }
                        } else {
                            items(filteredBookings, key = { it.id }) { b ->
                                AdminBookingCard(
                                    booking = b,
                                    onUpdate = { st, pay ->
                                        onUpdateBooking(b, st, pay) {
                                            if (st == "Confirmed" && b.bookingStatus != "Confirmed") {
                                                pendingDispatch = CustomerNotificationDispatch.forConfirmed(b, settings)
                                            }
                                        }
                                    },
                                    onReject = { pendingRejectBooking = b },
                                    onCheckOut = { pendingCheckOutBooking = b },
                                    onNotify = {
                                        pendingDispatch = CustomerNotificationDispatch.forCurrentStatus(b, settings)
                                    },
                                    onInvoicePdf = { openBookingPdf(b) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }

                    AdminSection.ROOMS -> {
                        item {
                            Button(
                                onClick = { showNewRoomDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier.fillMaxWidth().testTag("admin_add_room_button"),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Unlimited Room Listing")
                            }
                        }
                        items(rooms, key = { it.id }) { r ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        HospitalityImage(
                                            imageRef = r.images.firstOrNull().orEmpty(),
                                            contentDescription = r.roomName,
                                            modifier = Modifier.size(width = 84.dp, height = 64.dp).clip(RoundedCornerShape(12.dp)),
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(r.roomName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                                StatusPill(if (r.active) "Active" else "Inactive")
                                            }
                                            Text("${DateUtils.formatInr(r.pricePerNight)}/night · ${r.capacity} guests · ${r.roomType}", style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                "${r.images.size} photo${if (r.images.size == 1) "" else "s"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { editingRoom = r }, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Edit")
                                        }
                                        IconButton(onClick = { onDeleteRoom(r.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete room", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.AVAILABILITY -> {
                        item {
                            AvailabilityManagerCard(
                                rooms = rooms,
                                availability = availability,
                                onSetAvailability = onSetAvailability,
                            )
                        }
                        items(availability.sortedByDescending { it.date }.take(30), key = { it.id }) { a ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(a.date, style = MaterialTheme.typography.titleSmall)
                                        Text("Room: ${rooms.firstOrNull { it.id == a.roomId }?.roomName ?: a.roomId}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    StatusPill(a.availabilityStatus)
                                }
                            }
                        }
                    }

                    AdminSection.PRICING -> {
                        items(rooms, key = { it.id }) { r ->
                            PricingEditorRow(
                                room = r,
                                onUpdatePrice = { newPrice -> onSaveRoom(r.copy(pricePerNight = newPrice), false) {} },
                            )
                        }
                    }

                    AdminSection.CUSTOMERS -> {
                        item {
                            val totalArchivedRevenue = customerData.sumOf { it.totalAmount }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, AntiqueBrass),
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                            Text("customer data.csv", style = MaterialTheme.typography.titleMedium, color = DeepPine, fontWeight = FontWeight.Bold)
                                        }
                                        StatusPill("${customerData.size} archived")
                                    }
                                    Text(
                                        "Verified guests moved out of active Orders on check-out. Total verified value: ${DateUtils.formatInr(totalArchivedRevenue)}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Button(
                                        onClick = {
                                            ExternalIntents.shareCsvFile(
                                                context = context,
                                                file = customerDataFileProvider(),
                                                fallbackCsv = customerDataCsvBuilder(customerData),
                                                title = "customer data.csv",
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("share_customer_data_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Share customer data.csv")
                                    }
                                }
                            }
                        }

                        if (customerData.isEmpty()) {
                            item {
                                EmptyPlaceholderState(
                                    "No checked-out records yet",
                                    "Tap Verify & Check Out on any booking in Orders to archive it here.",
                                )
                            }
                        } else {
                            items(customerData, key = { it.id }) { cd ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().animateItem(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(cd.bookingCode, style = MaterialTheme.typography.labelLarge, color = ForestGreen, fontWeight = FontWeight.Bold)
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                StatusPill("Verified")
                                                StatusPill("Checked Out")
                                            }
                                        }
                                        Text("${cd.guestName} · ${cd.guestPhone}", style = MaterialTheme.typography.titleSmall)
                                        if (cd.guestEmail.isNotBlank()) {
                                            Text(cd.guestEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("${cd.roomName} · ${cd.checkIn} → ${cd.checkOut} (${cd.nights}n)", style = MaterialTheme.typography.bodyMedium)
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column {
                                                Text("Total: ${DateUtils.formatInr(cd.totalAmount)}", style = MaterialTheme.typography.labelLarge, color = DeepPine)
                                                if (cd.checkedOutAtDisplay.isNotBlank()) {
                                                    Text("Out: ${cd.checkedOutAtDisplay}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = { openCustomerRecordPdf(cd) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(48.dp).testTag("customer_invoice_pdf_button_${cd.bookingCode}"),
                                            ) {
                                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Invoice PDF", color = ForestGreen, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (users.isNotEmpty()) {
                            item {
                                Text(
                                    "Guest Directory (${users.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepPine,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            items(users, key = { it.id }) { u ->
                                val activeCount = bookings.count { b ->
                                    val bookingCustomerId = b.guestPhone.filter(Char::isDigit).ifBlank { b.guestEmail.lowercase() }
                                    bookingCustomerId == u.uid || (u.email.isNotBlank() && b.guestEmail.equals(u.email, ignoreCase = true))
                                }
                                val archivedCount = customerData.count { cd ->
                                    val cdId = cd.guestPhone.filter(Char::isDigit).ifBlank { cd.guestEmail.lowercase() }
                                    cdId == u.uid || (u.email.isNotBlank() && cd.guestEmail.equals(u.email, ignoreCase = true))
                                }
                                val count = activeCount + archivedCount
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(u.fullName, style = MaterialTheme.typography.titleMedium)
                                            if (u.email.isNotBlank()) Text(u.email, style = MaterialTheme.typography.bodyMedium)
                                            if (u.phone.isNotBlank()) Text(u.phone, style = MaterialTheme.typography.labelMedium)
                                        }
                                        Text("$count stays", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.PREVIOUS_DATA -> {
                        if (!isPreviousDataUnlocked) {
                            item {
                                PreviousCustomersLockCard(
                                    isPasswordSet = isPreviousDataPasswordSet,
                                    isBusy = isBusy,
                                    errorMessage = previousDataAuthError,
                                    onRefreshStatus = onRefreshPreviousDataLockStatus,
                                    onSetOneTimePassword = onSetPreviousDataPassword,
                                    onUnlock = onUnlockPreviousData,
                                )
                            }
                        } else {
                            val filteredPrevious = when (previousDataFilter) {
                                "Verified" -> previousCustomersData.filter { it.outcome.startsWith("Verified") }
                                "Rejected" -> previousCustomersData.filter { it.outcome == "Rejected" }
                                else -> previousCustomersData
                            }
                            item {
                                PreviousCustomersHeaderCard(
                                    records = previousCustomersData,
                                    selectedFilter = previousDataFilter,
                                    onFilterChange = { previousDataFilter = it },
                                    onShareFile = {
                                        ExternalIntents.shareCsvFile(
                                            context = context,
                                            file = previousDataFileProvider(),
                                            fallbackCsv = previousDataCsvBuilder(previousCustomersData),
                                            title = "previous customers data.csv",
                                        )
                                    },
                                    onLock = onLockPreviousData,
                                )
                            }
                            if (filteredPrevious.isEmpty()) {
                                item { PreviousCustomersEmptyCard() }
                            } else {
                                items(filteredPrevious, key = { it.id }) { record ->
                                    PreviousCustomerRecordCard(
                                        record = record,
                                        modifier = Modifier.animateItem(),
                                    )
                                }
                            }
                        }
                    }

                    AdminSection.GALLERY -> {
                        item {
                            Button(
                                onClick = { showNewGalleryDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Gallery Photo")
                            }
                        }
                        items(gallery, key = { it.id }) { g ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    HospitalityImage(
                                        imageRef = g.imageRef,
                                        contentDescription = g.title,
                                        modifier = Modifier.size(width = 68.dp, height = 52.dp).clip(RoundedCornerShape(10.dp)),
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(g.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${g.category} · ${LocalMediaStore.formatDisplayLabel(g.imageRef)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { editingGallery = g }) { Icon(Icons.Default.Edit, contentDescription = "Edit photo") }
                                        IconButton(onClick = { onDeleteGallery(g.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete photo", tint = MaterialTheme.colorScheme.error) }
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.REVIEWS -> {
                        if (reviews.isEmpty()) {
                            item { EmptyPlaceholderState("No reviews yet", "Guest testimonials appear here for moderation.") }
                        } else {
                            items(reviews, key = { it.id }) { rev ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            StarRatingRow(rev.rating.toInt())
                                            StatusPill(if (rev.approved) "Approved" else "Pending")
                                        }
                                        Text(rev.reviewText, style = MaterialTheme.typography.bodyMedium)
                                        Text("— ${rev.guestName}", style = MaterialTheme.typography.labelMedium)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { onToggleReview(rev.id, !rev.approved) }, modifier = Modifier.weight(1f)) {
                                                Text(if (rev.approved) "Hide" else "Approve")
                                            }
                                            IconButton(onClick = { onDeleteReview(rev.id) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete review", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AdminSection.CONTENT -> {
                        item { WebsiteContentEditor(settings = settings, onSave = onSaveSettings) }
                    }

                    AdminSection.ENQUIRIES -> {
                        if (enquiries.isEmpty()) {
                            item { EmptyPlaceholderState("No enquiries yet", "Messages from the Contact form appear here.") }
                        } else {
                            items(enquiries, key = { it.id }) { e ->
                                AdminEnquiryCard(
                                    enquiry = e,
                                    onUpdateStatus = { st -> onUpdateEnquiryStatus(e.id, st) },
                                    onReplyWhatsApp = {
                                        ExternalIntents.openWhatsAppEnquiry(
                                            context = context,
                                            phoneNumber = e.phone,
                                            customMessage = "Hello ${e.name}, thank you for contacting Live Inn Stay B&B Dehradun regarding your enquiry.",
                                        )
                                    },
                                )
                            }
                        }
                    }

                    AdminSection.REPORTS -> {
                        item {
                            val activeVerifiedSum = bookings
                                .filter { it.paymentStatus == "Verified" && it.bookingStatus !in listOf("Cancelled", "Rejected") }
                                .sumOf { it.totalAmount }
                            val archivedSum = customerData.sumOf { it.totalAmount }
                            val verifiedSum = activeVerifiedSum + archivedSum
                            val pendingSum = bookings
                                .filter { it.paymentStatus != "Verified" && it.bookingStatus !in listOf("Cancelled", "Rejected") }
                                .sumOf { it.totalAmount }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Booking & Customer Reports", style = MaterialTheme.typography.headlineMedium, color = DeepPine)
                                    Text("Active Orders: ${bookings.size}")
                                    Text("Archived in customer data.csv: ${customerData.size}")
                                    Text("Total Verified Revenue: ${DateUtils.formatInr(verifiedSum)}")
                                    Text("Pending Unverified Value: ${DateUtils.formatInr(pendingSum)}")
                                }
                            }
                        }
                        item {
                            CsvExportCard(
                                bookingsCount = bookings.size,
                                guestCount = (users.map { it.phone.filter(Char::isDigit).ifBlank { it.email.lowercase() } } +
                                    bookings.map { it.guestPhone.filter(Char::isDigit).ifBlank { it.guestEmail.lowercase() } } +
                                    customerData.map { it.guestPhone.filter(Char::isDigit).ifBlank { it.guestEmail.lowercase() } })
                                    .filter { it.isNotBlank() }.toSet().size,
                                checkedOutCount = customerData.size,
                                onSaveBookings = { launchSaveCsv("live_inn_bookings.csv", csvBuilder(bookings)) },
                                onShareBookings = {
                                    ExternalIntents.shareCsvFile(
                                        context = context,
                                        file = bookingsFileProvider(),
                                        fallbackCsv = csvBuilder(bookings),
                                        title = "live_inn_bookings.csv",
                                    )
                                },
                                onSaveGuestLogs = {
                                    launchSaveCsv("live_inn_guest_logs.csv", guestLogsCsvBuilder(users, bookings, customerData))
                                },
                                onShareGuestLogs = {
                                    ExternalIntents.shareCsvFile(
                                        context = context,
                                        file = guestLogsFileProvider(),
                                        fallbackCsv = guestLogsCsvBuilder(users, bookings, customerData),
                                        title = "live_inn_guest_logs.csv",
                                    )
                                },
                                onSaveCustomerData = {
                                    launchSaveCsv("customer data.csv", customerDataCsvBuilder(customerData))
                                },
                                onShareCustomerData = {
                                    ExternalIntents.shareCsvFile(
                                        context = context,
                                        file = customerDataFileProvider(),
                                        fallbackCsv = customerDataCsvBuilder(customerData),
                                        title = "customer data.csv",
                                    )
                                },
                            )
                        }
                    }

                    AdminSection.SETTINGS -> {
                        item { PropertySettingsEditor(settings = settings, onSave = onSaveSettings) }
                    }
                }
            }
            }
        }
    }

    if (showNewRoomDialog || editingRoom != null) {
        RoomEditorDialog(
            initial = editingRoom,
            onDismiss = { showNewRoomDialog = false; editingRoom = null },
            onSave = { room, isNew ->
                onSaveRoom(room, isNew) { showNewRoomDialog = false; editingRoom = null }
            },
        )
    }

    if (showNewGalleryDialog || editingGallery != null) {
        GalleryEditorDialog(
            initial = editingGallery,
            onDismiss = { showNewGalleryDialog = false; editingGallery = null },
            onSave = { item, isNew ->
                onSaveGallery(item, isNew) { showNewGalleryDialog = false; editingGallery = null }
            },
        )
    }

    pendingCheckOutBooking?.let { booking ->
        val alreadyVerified = booking.paymentStatus == "Verified"
        AlertDialog(
            onDismissRequest = { pendingCheckOutBooking = null },
            title = {
                Text(if (alreadyVerified) "Check Out & Archive" else "Verify & Check Out")
            },
            text = {
                Text(
                    buildString {
                        if (!alreadyVerified) {
                            append("Payment will be marked Verified. ")
                        }
                        append("${booking.guestName} (${booking.bookingCode}, ${DateUtils.formatInr(booking.totalAmount)}) will be saved to the file \"customer data.csv\", removed from active Orders, and the room dates will be freed for new bookings.")
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingCheckOutBooking = null
                        onCheckOutBooking(booking) {
                            pendingDispatch = CustomerNotificationDispatch.forCheckedOut(booking, settings)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.testTag("confirm_checkout_button"),
                ) {
                    Text(if (alreadyVerified) "Check Out" else "Verify & Check Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCheckOutBooking = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    pendingRejectBooking?.let { booking ->
        RejectBookingDialog(
            booking = booking,
            onDismiss = { pendingRejectBooking = null },
            onConfirmReject = { reason ->
                pendingRejectBooking = null
                onRejectBooking(booking, reason) {
                    pendingDispatch = CustomerNotificationDispatch.forRejected(booking, settings, reason)
                }
            },
        )
    }

    pendingDispatch?.let { dispatch ->
        SendCustomerNotificationDialog(
            dispatch = dispatch,
            onSendSms = {
                ExternalIntents.sendSms(context, dispatch.guestPhone, dispatch.message)
            },
            onSendWhatsApp = {
                ExternalIntents.openWhatsAppEnquiry(
                    context = context,
                    phoneNumber = dispatch.guestPhone,
                    customMessage = dispatch.message,
                )
            },
            onSendEmail = {
                ExternalIntents.sendEmail(
                    context = context,
                    email = dispatch.guestEmail,
                    subject = dispatch.subject,
                    body = dispatch.message,
                )
            },
            onCopyMessage = {
                ExternalIntents.copyText(
                    context = context,
                    label = "customer notification",
                    text = buildString {
                        if (dispatch.guestPhone.isNotBlank()) append("Phone: ${dispatch.guestPhone}\n")
                        if (dispatch.guestEmail.isNotBlank()) append("Email: ${dispatch.guestEmail}\n")
                        append("\n${dispatch.message}")
                    },
                )
            },
            onDismiss = { pendingDispatch = null },
        )
    }

    pendingInvoiceDialog?.let { (fileName, subtitle, file) ->
        AlertDialog(
            onDismissRequest = { pendingInvoiceDialog = null },
            icon = {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(28.dp))
            },
            title = { Text("Booking Receipt & Invoice PDF") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(subtitle, style = MaterialTheme.typography.titleSmall, color = DeepPine)
                    Text(
                        "File: $fileName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = {
                            pendingInvoiceDialog = null
                            launchSavePdf(fileName, file)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_invoice_pdf_button"),
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save PDF to Device")
                    }
                    OutlinedButton(
                        onClick = {
                            pendingInvoiceDialog = null
                            ExternalIntents.sharePdfFile(context, file, fileName)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_invoice_pdf_button"),
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share PDF (WhatsApp / Email)", color = ForestGreen)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingInvoiceDialog = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun CsvExportCard(
    bookingsCount: Int,
    guestCount: Int,
    checkedOutCount: Int,
    onSaveBookings: () -> Unit,
    onShareBookings: () -> Unit,
    onSaveGuestLogs: () -> Unit,
    onShareGuestLogs: () -> Unit,
    onSaveCustomerData: () -> Unit,
    onShareCustomerData: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("csv_export_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Export CSV Files", style = MaterialTheme.typography.titleMedium, color = DeepPine, fontWeight = FontWeight.Bold)
                    Text(
                        "Save directly to device or share booking lists and guest logs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            CsvExportRow(
                title = "Bookings List",
                subtitle = "$bookingsCount active orders · live_inn_bookings.csv",
                onSave = onSaveBookings,
                onShare = onShareBookings,
                saveTag = "save_bookings_csv_button",
                shareTag = "share_bookings_csv_button",
            )
            CsvExportRow(
                title = "Guest Logs",
                subtitle = "$guestCount guests · live_inn_guest_logs.csv",
                onSave = onSaveGuestLogs,
                onShare = onShareGuestLogs,
                saveTag = "save_guest_logs_csv_button",
                shareTag = "share_guest_logs_csv_button",
            )
            CsvExportRow(
                title = "Verified Check-Outs",
                subtitle = "$checkedOutCount records · customer data.csv",
                onSave = onSaveCustomerData,
                onShare = onShareCustomerData,
                saveTag = "save_customer_data_csv_button",
                shareTag = "share_customer_data_csv_button",
            )
        }
    }
}

@Composable
private fun CsvExportRow(
    title: String,
    subtitle: String,
    onSave: () -> Unit,
    onShare: () -> Unit,
    saveTag: String,
    shareTag: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = DeepPine, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag(saveTag),
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save CSV", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onShare,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag(shareTag),
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun KpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineLarge, color = ForestGreen, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminBookingCard(
    booking: BookingItem,
    onUpdate: (status: String, paymentStatus: String) -> Unit,
    onReject: () -> Unit,
    onCheckOut: () -> Unit,
    onNotify: () -> Unit,
    onInvoicePdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isVerified = booking.paymentStatus == "Verified"
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(booking.bookingCode, style = MaterialTheme.typography.labelLarge, color = ForestGreen, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(booking.bookingStatus)
                    StatusPill(booking.paymentStatus)
                }
            }
            Text("${booking.guestName} · ${booking.guestPhone}", style = MaterialTheme.typography.titleSmall)
            if (booking.guestEmail.isNotBlank()) {
                Text(booking.guestEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${booking.roomName} · ${booking.checkIn} → ${booking.checkOut} (${booking.nights}n)", style = MaterialTheme.typography.bodyMedium)
            Text("Total: ${DateUtils.formatInr(booking.totalAmount)}", style = MaterialTheme.typography.labelLarge)
            if (booking.rejectionReason.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Rejection reason: ${booking.rejectionReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = { onUpdate("Confirmed", booking.paymentStatus) },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("Confirm", maxLines = 1) }
                OutlinedButton(
                    onClick = { onUpdate(booking.bookingStatus, "Verified") },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("Verify", maxLines = 1) }
                OutlinedButton(
                    onClick = onReject,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).testTag("reject_booking_button_${booking.bookingCode}"),
                ) { Text("Reject", color = MaterialTheme.colorScheme.error, maxLines = 1) }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onCheckOut,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPine, contentColor = WarmCream),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).testTag("checkout_booking_button_${booking.bookingCode}"),
                ) { Text(if (isVerified) "Check Out" else "Verify & Check Out") }
                TextButton(
                    onClick = onInvoicePdf,
                    modifier = Modifier.height(48.dp).testTag("pdf_booking_button_${booking.bookingCode}"),
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", color = ForestGreen)
                }
                TextButton(
                    onClick = onNotify,
                    modifier = Modifier.height(48.dp).testTag("notify_booking_button_${booking.bookingCode}"),
                ) { Text("Notify") }
            }
        }
    }
}

@Composable
private fun RejectBookingDialog(
    booking: BookingItem,
    onDismiss: () -> Unit,
    onConfirmReject: (String) -> Unit,
) {
    var reason by remember(booking.id) { mutableStateOf(booking.rejectionReason) }
    var localError by remember { mutableStateOf<String?>(null) }
    val quickReasons = listOf(
        "Dates unavailable",
        "Room under maintenance",
        "Guest count exceeds room limit",
        "Incomplete contact details",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Reject Booking · ${booking.bookingCode}")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Write the reason for rejecting ${booking.guestName}'s booking. The customer will receive a notification with your message.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickReasons) { suggestion ->
                        FilterChip(
                            selected = reason == suggestion,
                            onClick = { reason = suggestion; localError = null },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it; localError = null },
                    label = { Text("Reason for rejection (writing pad)") },
                    placeholder = { Text("Explain why this booking is rejected...") },
                    minLines = 3,
                    maxLines = 6,
                    isError = localError != null,
                    supportingText = localError?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reject_reason_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = reason.trim()
                    if (clean.length < 2) {
                        localError = "Please write a reason before rejecting."
                    } else {
                        onConfirmReject(clean)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_reject_button"),
            ) {
                Text("Reject & Notify Guest")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun AvailabilityManagerCard(
    rooms: List<RoomItem>,
    availability: List<RoomAvailabilityItem>,
    onSetAvailability: (String, String, String) -> Unit,
) {
    var selectedRoomId by remember(rooms) { mutableStateOf(rooms.firstOrNull()?.id.orEmpty()) }
    var selectedDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var selectedStatus by remember { mutableStateOf("Blocked") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Set Date Availability", style = MaterialTheme.typography.titleMedium, color = DeepPine)
            if (rooms.isEmpty()) {
                Text("Add or seed rooms first.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(rooms, key = { it.id }) { r ->
                        FilterChip(selected = selectedRoomId == r.id, onClick = { selectedRoomId = r.id }, label = { Text(r.roomName) })
                    }
                }
                DatePickChip("Target Date", selectedDate, { selectedDate = it }, Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppConstants.AVAILABILITY_STATUSES.forEach { st ->
                        FilterChip(selected = selectedStatus == st, onClick = { selectedStatus = st }, label = { Text(st) })
                    }
                }
                Button(
                    onClick = { onSetAvailability(selectedRoomId, selectedDate, selectedStatus) },
                    enabled = selectedRoomId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) { Text("Update Availability (${availability.size} records)") }
            }
        }
    }
}

@Composable
private fun PricingEditorRow(room: RoomItem, onUpdatePrice: (Long) -> Unit) {
    var priceText by remember(room.pricePerNight) { mutableStateOf(room.pricePerNight.toString()) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(room.roomName, style = MaterialTheme.typography.titleSmall)
                Text(room.roomType, style = MaterialTheme.typography.labelSmall)
            }
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter(Char::isDigit) },
                label = { Text("₹/night") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(110.dp),
            )
            Button(
                onClick = { priceText.toLongOrNull()?.let(onUpdatePrice) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) { Text("Save") }
        }
    }
}

@Composable
private fun AdminEnquiryCard(
    enquiry: EnquiryItem,
    onUpdateStatus: (String) -> Unit,
    onReplyWhatsApp: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(enquiry.name, style = MaterialTheme.typography.titleSmall)
                StatusPill(enquiry.status)
            }
            Text("${enquiry.phone} · ${enquiry.email}", style = MaterialTheme.typography.labelSmall)
            Text(enquiry.message, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onUpdateStatus("Replied") }) { Text("Replied") }
                OutlinedButton(onClick = { onUpdateStatus("Closed") }) { Text("Close") }
                TextButton(onClick = onReplyWhatsApp) { Text("WhatsApp") }
            }
        }
    }
}

@Composable
private fun WebsiteContentEditor(settings: PropertySettings, onSave: (PropertySettings) -> Unit) {
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var aboutIntro by remember(settings) { mutableStateOf(settings.aboutIntro) }
    var note by remember(settings) { mutableStateOf(settings.hospitalityNote) }
    var cancelPolicy by remember(settings) { mutableStateOf(settings.cancellationPolicy) }
    var terms by remember(settings) { mutableStateOf(settings.termsText) }
    var privacy by remember(settings) { mutableStateOf(settings.privacyText) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(tagline, { tagline = it }, label = { Text("Hero Tagline") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(aboutIntro, { aboutIntro = it }, label = { Text("About Introduction") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(note, { note = it }, label = { Text("Hospitality / Verification Note") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(cancelPolicy, { cancelPolicy = it }, label = { Text("Cancellation Policy") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(terms, { terms = it }, label = { Text("Terms & Conditions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(privacy, { privacy = it }, label = { Text("Privacy Policy") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                onSave(settings.copy(tagline = tagline, aboutIntro = aboutIntro, hospitalityNote = note, cancellationPolicy = cancelPolicy, termsText = terms, privacyText = privacy))
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) { Text("Save Website Content") }
    }
}

@Composable
private fun PropertySettingsEditor(settings: PropertySettings, onSave: (PropertySettings) -> Unit) {
    var name by remember(settings) { mutableStateOf(settings.propertyName) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var landmark by remember(settings) { mutableStateOf(settings.landmark) }
    var phone by remember(settings) { mutableStateOf(settings.phone) }
    var whatsapp by remember(settings) { mutableStateOf(settings.whatsapp) }
    var email by remember(settings) { mutableStateOf(settings.email) }
    var maps by remember(settings) { mutableStateOf(settings.googleMapsLink) }
    var checkIn by remember(settings) { mutableStateOf(settings.checkInTime) }
    var checkOut by remember(settings) { mutableStateOf(settings.checkOutTime) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text("Property Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(address, { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(landmark, { landmark = it }, label = { Text("Nearby Landmark") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("Display Phone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(whatsapp, { whatsapp = it }, label = { Text("WhatsApp Number (with country code)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Contact Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(maps, { maps = it }, label = { Text("Google Maps Link") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(checkIn, { checkIn = it }, label = { Text("Check-in Time") }, modifier = Modifier.weight(1f))
            OutlinedTextField(checkOut, { checkOut = it }, label = { Text("Check-out Time") }, modifier = Modifier.weight(1f))
        }
        Button(
            onClick = {
                onSave(settings.copy(propertyName = name, address = address, landmark = landmark, phone = phone, whatsapp = whatsapp, email = email, googleMapsLink = maps, checkInTime = checkIn, checkOutTime = checkOut))
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) { Text("Save Property Settings") }
    }
}
