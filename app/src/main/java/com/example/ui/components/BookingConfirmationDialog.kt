package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BookingItem
import com.example.data.DateUtils
import com.example.data.PropertySettings
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmCream

/**
 * Full-screen post-booking screen with the hotel photograph background, booking reference,
 * total price, hotel phone number, WhatsApp button, and warm call/WhatsApp thank-you message.
 */
@Composable
fun BookingConfirmationDialog(
    booking: BookingItem,
    settings: PropertySettings,
    onCallHotel: () -> Unit,
    onAddToCalendar: () -> Unit,
    onViewDirections: () -> Unit,
    onWhatsApp: () -> Unit,
    onDone: () -> Unit,
) {
    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { contentVisible = true }

    val motion = rememberInfiniteTransition(label = "booking_screen_motion")
    val bgScale by motion.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bg_scale",
    )
    val pulseScale by motion.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "badge_pulse_scale",
    )
    val pulseAlpha by motion.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "badge_pulse_alpha",
    )

    Dialog(
        onDismissRequest = onDone,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HospitalityImage(
                imageRef = "img_hero_property",
                contentDescription = settings.propertyName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = bgScale
                        scaleY = bgScale
                    },
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to DeepPine.copy(alpha = 0.68f),
                                0.45f to DeepPine.copy(alpha = 0.80f),
                                1.0f to Color(0xFF0A1F15).copy(alpha = 0.94f),
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = settings.propertyName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueBrass,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Booking Request Saved",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmCream,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(onClick = onDone) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = WarmCream)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    AnimatedVisibility(
                        visible = contentVisible,
                        enter = fadeIn(tween(300)) + scaleIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                            initialScale = 0.72f,
                        ),
                    ) {
                        Box(
                            modifier = Modifier.size(92.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                        alpha = pulseAlpha
                                    }
                                    .border(2.dp, AntiqueBrass, CircleShape),
                            )
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .background(AntiqueBrass.copy(alpha = 0.16f), CircleShape)
                                    .border(2.dp, AntiqueBrass, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Pending host approval",
                                    tint = AntiqueBrass,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = contentVisible,
                        enter = fadeIn(tween(360, delayMillis = 90)) + slideInVertically(
                            animationSpec = tween(380, delayMillis = 90, easing = FastOutSlowInEasing),
                            initialOffsetY = { it / 4 },
                        ),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "PENDING HOST APPROVAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiqueBrass,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Thank You, ${booking.guestName}!",
                                style = MaterialTheme.typography.displaySmall,
                                color = WarmCream,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Your booking request is saved in your account. For booking a room, please call or WhatsApp us. Thank you. Have a wonderful day ahead.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmCream.copy(alpha = 0.90f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = contentVisible,
                        enter = fadeIn(tween(380, delayMillis = 170)) + slideInVertically(
                            animationSpec = tween(420, delayMillis = 170, easing = FastOutSlowInEasing),
                            initialOffsetY = { it / 4 },
                        ),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = DeepPine.copy(alpha = 0.90f),
                            border = BorderStroke(1.5.dp, AntiqueBrass),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "HOTEL PHONE & WHATSAPP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AntiqueBrass,
                                    letterSpacing = 1.3.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = settings.phone,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = WarmCream,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("hotel_phone_display"),
                                )
                                Text(
                                    text = settings.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmCream.copy(alpha = 0.80f),
                                    textAlign = TextAlign.Center,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = onCallHotel,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AntiqueBrass,
                                            contentColor = DeepPine,
                                        ),
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("call_hotel_button"),
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Call Hotel", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(
                                        onClick = onWhatsApp,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.2.dp, WarmCream.copy(alpha = 0.72f)),
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("whatsapp_hotel_button"),
                                    ) {
                                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = WarmCream, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("WhatsApp", color = WarmCream, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = contentVisible,
                        enter = fadeIn(tween(400, delayMillis = 250)) + slideInVertically(
                            animationSpec = tween(420, delayMillis = 250, easing = FastOutSlowInEasing),
                            initialOffsetY = { it / 4 },
                        ),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Black.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.22f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Total Price",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WarmCream.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = DateUtils.formatInr(booking.totalAmount),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = AntiqueBrass,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                HorizontalDivider(color = WarmCream.copy(alpha = 0.16f), thickness = 1.dp)
                                FullScreenSummaryRow("Reference ID:", booking.bookingCode, AntiqueBrass, valueBold = true)
                                FullScreenSummaryRow("Status:", booking.bookingStatus, AntiqueBrass, valueBold = true)
                                FullScreenSummaryRow("Room:", booking.roomName, WarmCream, valueBold = true)
                                FullScreenSummaryRow("Dates:", "${DateUtils.formatDisplay(booking.checkIn)} → ${DateUtils.formatDisplay(booking.checkOut)}", WarmCream)
                                FullScreenSummaryRow("Stay:", "${booking.nights} night(s) × ${DateUtils.formatInr(booking.pricePerNight)}", WarmCream)
                                FullScreenSummaryRow("Guests:", "${booking.adults} Adult(s), ${booking.children} Child(ren)", WarmCream)

                                Spacer(Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = onAddToCalendar,
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.35f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp), tint = AntiqueBrass)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Calendar", color = WarmCream, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(
                                        onClick = onViewDirections,
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.35f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                    ) {
                                        Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp), tint = AntiqueBrass)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Directions", color = WarmCream, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.34f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onDone,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = WarmCream,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .height(52.dp)
                            .testTag("confirmation_done_button"),
                    ) {
                        Text("DONE", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FullScreenSummaryRow(
    label: String,
    value: String,
    valueColor: Color,
    valueBold: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = WarmCream.copy(alpha = 0.72f),
            modifier = Modifier.weight(0.38f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = if (valueBold) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.62f),
        )
    }
}
