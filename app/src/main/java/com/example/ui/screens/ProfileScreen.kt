package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.AppNotification
import com.example.data.BookingItem
import com.example.data.ExternalIntents
import com.example.data.PropertySettings
import com.example.data.UserProfile
import com.example.ui.components.BookingSummaryCard
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageTint
import com.example.ui.theme.WarmCream

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    userEmail: String,
    isAdmin: Boolean,
    bookings: List<BookingItem>,
    guestNotifications: List<AppNotification>,
    settings: PropertySettings,
    isBusy: Boolean,
    onUpdateProfile: (fullName: String, phone: String) -> Unit,
    onCancelBooking: (BookingItem) -> Unit,
    onSubmitReview: (guestName: String, rating: Int, text: String, onDone: () -> Unit) -> Unit,
    onMarkGuestNotificationsRead: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    val displayName = userProfile?.fullName?.takeIf { it.isNotBlank() } ?: "Live Inn Guest"

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("GUEST PROFILE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                Text("Bookings & Preferences", style = MaterialTheme.typography.displayMedium, color = DeepPine)
            }
        }

        // Profile Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(AntiqueBrass),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = DeepPine, modifier = Modifier.size(30.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(displayName, style = MaterialTheme.typography.headlineMedium, color = WarmCream)
                            if (userEmail.isNotBlank()) {
                                Text(userEmail, style = MaterialTheme.typography.bodyMedium, color = SageTint)
                            }
                            if (!userProfile?.phone.isNullOrBlank()) {
                                Text(userProfile?.phone.orEmpty(), style = MaterialTheme.typography.labelMedium, color = AntiqueBrass)
                            }
                        }
                        StatusPill(label = "Active")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.6f)),
                        ) {
                            Text("Edit Profile", color = WarmCream)
                        }
                        Button(
                            onClick = { showReviewDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("write_review_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass, contentColor = DeepPine),
                        ) {
                            Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Review")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        if (isAdmin) {
                            Button(
                                onClick = onOpenAdmin,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("open_admin_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepPine, contentColor = WarmCream),
                            ) {
                                Text("Admin Panel")
                            }
                        }
                        if (onSignOut != null) {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sign_out_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.75f)),
                            ) {
                                Text("Log Out", color = AntiqueBrass, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Guest Notifications (shown ONLY after admin approves or updates a booking)
        if (guestNotifications.isNotEmpty()) {
            item {
                val unreadCount = guestNotifications.count { !it.read }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, if (unreadCount > 0) ForestGreen else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                Text("Booking Updates", style = MaterialTheme.typography.titleMedium, color = DeepPine)
                            }
                            if (unreadCount > 0) {
                                TextButton(onClick = onMarkGuestNotificationsRead) {
                                    Text("Mark read", color = ForestGreen)
                                }
                            }
                        }
                        guestNotifications.take(3).forEach { n ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(n.title, style = MaterialTheme.typography.labelLarge, color = ForestGreen, fontWeight = FontWeight.Bold)
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Booking History
        item {
            Text("Booking History (${bookings.size})", style = MaterialTheme.typography.headlineMedium, color = DeepPine)
        }

        if (bookings.isEmpty()) {
            item {
                EmptyPlaceholderState(
                    title = "No reservations yet",
                    subtitle = "Your stay requests and confirmed bookings will appear here.",
                )
            }
        } else {
            items(bookings, key = { it.id }) { booking ->
                BookingSummaryCard(
                    booking = booking,
                    onCancel = { onCancelBooking(booking) },
                    onWhatsApp = {
                        ExternalIntents.openWhatsAppEnquiry(
                            context = context,
                            phoneNumber = settings.whatsapp,
                            guestName = booking.guestName,
                            roomName = "${booking.roomName} (Ref: ${booking.bookingCode})",
                            checkIn = booking.checkIn,
                            checkOut = booking.checkOut,
                            guestCount = booking.guestCount.toInt(),
                        )
                    },
                )
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var phoneInput by remember { mutableStateOf(userProfile?.phone.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Guest Profile", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, phoneInput)
                        showEditDialog = false
                    },
                    enabled = !isBusy && nameInput.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showReviewDialog) {
        var guestName by remember { mutableStateOf(displayName) }
        var rating by remember { mutableIntStateOf(5) }
        var reviewText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Share Your Experience", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = guestName,
                        onValueChange = { guestName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Rating:", style = MaterialTheme.typography.labelLarge)
                        for (i in 1..5) {
                            IconButton(onClick = { rating = i }) {
                                Icon(
                                    imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "$i stars",
                                    tint = AntiqueBrass,
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Your review (min 5 characters)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitReview(guestName, rating, reviewText) {
                            showReviewDialog = false
                        }
                    },
                    enabled = !isBusy && guestName.trim().length >= 2 && reviewText.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("Cancel") }
            },
        )
    }
}
