package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookingItem
import com.example.data.PropertySettings
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen

data class CustomerNotificationDispatch(
    val bookingCode: String,
    val guestName: String,
    val guestPhone: String,
    val guestEmail: String,
    val subject: String,
    val message: String,
) {
    companion object {
        fun forConfirmed(booking: BookingItem, settings: PropertySettings): CustomerNotificationDispatch {
            return CustomerNotificationDispatch(
                bookingCode = booking.bookingCode,
                guestName = booking.guestName,
                guestPhone = booking.guestPhone,
                guestEmail = booking.guestEmail,
                subject = "Room Confirmed · ${booking.bookingCode} - ${settings.propertyName}",
                message = "Hello ${booking.guestName}, your booking ${booking.bookingCode} for ${booking.roomName} (${booking.checkIn} to ${booking.checkOut}) is CONFIRMED at ${settings.propertyName}. Call ${settings.phone} for any help.",
            )
        }

        fun forRejected(
            booking: BookingItem,
            settings: PropertySettings,
            reason: String,
        ): CustomerNotificationDispatch {
            val reasonPart = if (reason.isNotBlank()) " Reason: ${reason.trim()}." else ""
            return CustomerNotificationDispatch(
                bookingCode = booking.bookingCode,
                guestName = booking.guestName,
                guestPhone = booking.guestPhone,
                guestEmail = booking.guestEmail,
                subject = "Booking Rejected · ${booking.bookingCode} - ${settings.propertyName}",
                message = "Hello ${booking.guestName}, sorry your booking ${booking.bookingCode} for ${booking.roomName} (${booking.checkIn} to ${booking.checkOut}) could not be accepted.$reasonPart Call ${settings.phone} for alternate dates.",
            )
        }

        fun forCheckedOut(booking: BookingItem, settings: PropertySettings): CustomerNotificationDispatch {
            return CustomerNotificationDispatch(
                bookingCode = booking.bookingCode,
                guestName = booking.guestName,
                guestPhone = booking.guestPhone,
                guestEmail = booking.guestEmail,
                subject = "Thank You for Staying · ${booking.bookingCode} - ${settings.propertyName}",
                message = "Hello ${booking.guestName}, thank you for staying with ${settings.propertyName}! Your stay ${booking.bookingCode} (${booking.roomName}) is verified and checked out. We look forward to hosting you again. Phone: ${settings.phone}.",
            )
        }

        fun forCurrentStatus(booking: BookingItem, settings: PropertySettings): CustomerNotificationDispatch {
            return when (booking.bookingStatus) {
                "Confirmed" -> forConfirmed(booking, settings)
                "Rejected" -> forRejected(booking, settings, booking.rejectionReason)
                "Cancelled" -> forRejected(booking, settings, booking.rejectionReason)
                else -> CustomerNotificationDispatch(
                    bookingCode = booking.bookingCode,
                    guestName = booking.guestName,
                    guestPhone = booking.guestPhone,
                    guestEmail = booking.guestEmail,
                    subject = "Booking Update · ${booking.bookingCode} - ${settings.propertyName}",
                    message = "Hello ${booking.guestName}, update on your booking ${booking.bookingCode} for ${booking.roomName} (${booking.checkIn} to ${booking.checkOut}). Status: ${booking.bookingStatus}. Call ${settings.phone} for details.",
                )
            }
        }
    }
}

@Composable
fun SendCustomerNotificationDialog(
    dispatch: CustomerNotificationDispatch,
    onSendSms: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onSendEmail: () -> Unit,
    onCopyMessage: () -> Unit,
    onDismiss: () -> Unit,
) {
    val hasPhone = dispatch.guestPhone.isNotBlank()
    val hasEmail = dispatch.guestEmail.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Send Notification to Customer")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Deliver this update directly to the phone number or email ${dispatch.guestName} entered:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AntiqueBrass),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (hasPhone) {
                            Text(
                                text = "Phone: ${dispatch.guestPhone}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepPine,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (hasEmail) {
                            Text(
                                text = "Email: ${dispatch.guestEmail}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepPine,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = dispatch.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                if (hasPhone) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onSendSms,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("dispatch_sms_button"),
                        ) {
                            Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SMS", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onSendWhatsApp,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("dispatch_whatsapp_button"),
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp", maxLines = 1)
                        }
                    }
                }

                if (hasEmail) {
                    Button(
                        onClick = onSendEmail,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepPine),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dispatch_email_button"),
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Email: ${dispatch.guestEmail}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCopyMessage,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dispatch_copy_button"),
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Copy Message", maxLines = 1)
                }

                if (!hasPhone && !hasEmail) {
                    Text(
                        text = "No phone number or email was saved on this booking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}
