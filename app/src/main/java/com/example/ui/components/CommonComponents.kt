package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BookingItem
import com.example.data.DateUtils
import com.example.data.LocalMediaStore
import com.example.data.RoomItem
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueBrassSoft
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.StatusCancelledBg
import com.example.ui.theme.StatusCancelledFg
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedFg
import com.example.ui.theme.StatusConfirmedBg
import com.example.ui.theme.StatusConfirmedFg
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingFg

fun resolveDrawableRes(imageRef: String): Int? = when (imageRef.trim()) {
    "img_hero_property" -> R.drawable.img_hero_property
    "img_room_deluxe" -> R.drawable.img_room_deluxe
    "img_room_suite" -> R.drawable.img_room_suite
    "img_dining_garden" -> R.drawable.img_dining_garden
    else -> null
}

@Composable
fun HospitalityImage(
    imageRef: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val localRes = resolveDrawableRes(imageRef)
    val customFile = if (localRes == null && LocalMediaStore.isLocalImageRef(imageRef)) {
        LocalMediaStore.resolveFile(context, imageRef)
    } else {
        null
    }
    val model: Any = localRes ?: customFile ?: imageRef.ifBlank { R.drawable.img_hero_property }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(localRes ?: R.drawable.img_hero_property)
    } else {
        null
    }

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(R.drawable.img_hero_property),
        contentScale = contentScale,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Composable
fun DemoNoticeBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AntiqueBrassSoft,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Demo notice",
                tint = DeepPine,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = DeepPine,
            )
        }
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    modifier: Modifier = Modifier,
) {
    val (targetBg, targetFg) = when (label) {
        "Confirmed", "Available", "Verified", "Verified & Checked Out", "Approved", "Active" -> StatusConfirmedBg to StatusConfirmedFg
        "Pending", "Verification Pending", "New", "Demo" -> StatusPendingBg to StatusPendingFg
        "Cancelled", "Rejected", "Blocked", "Unpaid", "Inactive" -> StatusCancelledBg to StatusCancelledFg
        "Completed", "Checked Out", "Booked", "Replied", "Closed" -> StatusCompletedBg to StatusCompletedFg
        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    val bg by animateColorAsState(targetValue = targetBg, animationSpec = tween(220), label = "pill_bg")
    val fg by animateColorAsState(targetValue = targetFg, animationSpec = tween(220), label = "pill_fg")
    Surface(
        modifier = modifier.animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        color = bg,
        shape = CircleShape,
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.92f))
                    .togetherWith(fadeOut(tween(120)))
            },
            label = "pill_label",
        ) { animatedLabel ->
            Text(
                text = animatedLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun StarRatingRow(
    rating: Int,
    modifier: Modifier = Modifier,
    sizeDp: Int = 16,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = AntiqueBrass,
                modifier = Modifier.size(sizeDp.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomShowcaseCard(
    room: RoomItem,
    available: Boolean,
    onViewDetails: () -> Unit,
    onBookNow: () -> Unit,
    modifier: Modifier = Modifier,
    nights: Long? = null,
) {
    val totalForStay = if (nights != null && nights > 0L) nights * room.pricePerNight else null
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onViewDetails)
            .testTag("room_card_${room.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                HospitalityImage(
                    imageRef = room.images.firstOrNull() ?: "img_room_deluxe",
                    contentDescription = room.roomName,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                                startY = 180f,
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    StatusPill(label = room.roomType.ifBlank { "Room" })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(label = if (available) "Available" else "Blocked")
                        if (room.demoContent) {
                            StatusPill(label = "Demo")
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = DateUtils.formatInr(room.pricePerNight),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Text(
                        text = " / night",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = room.roomName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = room.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(16.dp), tint = ForestGreen)
                        Text("Up to ${room.capacity} guests", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (room.bedConfig.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Default.Bed, contentDescription = null, modifier = Modifier.size(16.dp), tint = ForestGreen)
                            Text(room.bedConfig, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (room.amenities.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        room.amenities.take(4).forEach { amenity ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = amenity,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepPine,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
                if (totalForStay != null) {
                    Surface(
                        color = AntiqueBrassSoft,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Total ($nights night(s))",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepPine,
                            )
                            Text(
                                text = DateUtils.formatInr(totalForStay),
                                style = MaterialTheme.typography.titleMedium,
                                color = ForestGreen,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onViewDetails,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.45f)),
                    ) {
                        Text("Details", color = ForestGreen)
                    }
                    Button(
                        onClick = onBookNow,
                        enabled = available,
                        modifier = Modifier.weight(1.2f).testTag("book_now_${room.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    ) {
                        Text(if (available) "Book Now" else "Unavailable")
                    }
                }
            }
        }
    }
}

@Composable
fun BookingSummaryCard(
    booking: BookingItem,
    onCancel: (() -> Unit)? = null,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = booking.bookingCode,
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(label = booking.bookingStatus)
                    StatusPill(label = booking.paymentStatus)
                }
            }
            Text(
                text = booking.roomName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${DateUtils.formatDisplay(booking.checkIn)} → ${DateUtils.formatDisplay(booking.checkOut)} · ${booking.nights} night(s) · ${booking.guestCount} guest(s)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = DateUtils.formatInr(booking.totalAmount),
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepPine,
                )
                val statusHint = when (booking.bookingStatus) {
                    "Confirmed" -> "Approved & confirmed"
                    "Rejected" -> "Rejected by admin"
                    "Cancelled" -> "Cancelled"
                    "Completed", "Checked Out" -> "Stay completed"
                    else -> "Awaiting host approval"
                }
                val statusHintColor = when (booking.bookingStatus) {
                    "Confirmed" -> ForestGreen
                    "Rejected", "Cancelled" -> StatusCancelledFg
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = statusHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusHintColor,
                    fontWeight = if (booking.bookingStatus in listOf("Confirmed", "Rejected")) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
            if (booking.bookingStatus == "Pending") {
                Surface(
                    color = AntiqueBrassSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Your room is not confirmed yet. You will be notified once the admin approves your booking.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepPine,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            } else if (booking.bookingStatus == "Confirmed") {
                Surface(
                    color = StatusConfirmedBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Approved by admin — your room is booked!",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusConfirmedFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            } else if (booking.bookingStatus == "Rejected" || (booking.bookingStatus == "Cancelled" && booking.rejectionReason.isNotBlank())) {
                Surface(
                    color = StatusCancelledBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Booking rejected by admin",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusCancelledFg,
                            fontWeight = FontWeight.Bold,
                        )
                        if (booking.rejectionReason.isNotBlank()) {
                            Text(
                                text = "Reason: ${booking.rejectionReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusCancelledFg,
                            )
                        }
                    }
                }
            }
            if (booking.specialRequests.isNotBlank()) {
                Text(
                    text = "Note: ${booking.specialRequests}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp")
                }
                if (onCancel != null && booking.bookingStatus in listOf("Pending", "Confirmed")) {
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancel Stay", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyPlaceholderState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = ForestGreen)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Text(actionLabel)
            }
        }
    }
}
