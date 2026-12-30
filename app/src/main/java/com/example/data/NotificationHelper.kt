package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {

    private const val CHANNEL_ADMIN = "admin_booking_alerts"
    private const val CHANNEL_GUEST = "guest_booking_updates"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val adminChannel = NotificationChannel(
            CHANNEL_ADMIN,
            "Admin Booking Alerts",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifies the property admin whenever a guest submits a new booking request."
        }

        val guestChannel = NotificationChannel(
            CHANNEL_GUEST,
            "Guest Booking Updates",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifies guests only after the admin approves or updates their booking."
        }

        manager.createNotificationChannel(adminChannel)
        manager.createNotificationChannel(guestChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Fires ONLY to alert the property admin that a new Pending booking request arrived.
     * Does NOT send any "room booked/confirmed" notification to the guest.
     */
    fun notifyAdminNewBooking(context: Context, booking: BookingItem) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val title = "New Booking Request · ${booking.bookingCode}"
        val body = "${booking.guestName} requested ${booking.roomName} (${booking.checkIn} to ${booking.checkOut}). Open Admin Panel to approve."

        postNotification(
            context = context,
            channelId = CHANNEL_ADMIN,
            notificationId = booking.id.hashCode(),
            title = title,
            body = body,
        )
    }

    /**
     * Fires to the guest ONLY AFTER the admin approves/confirms the booking.
     */
    fun notifyGuestBookingConfirmed(context: Context, booking: BookingItem, settings: PropertySettings) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val title = "Room Confirmed! · ${booking.bookingCode}"
        val body = "Your stay in ${booking.roomName} (${booking.checkIn} to ${booking.checkOut}) is approved by ${settings.propertyName}. Call ${settings.phone} for assistance."

        postNotification(
            context = context,
            channelId = CHANNEL_GUEST,
            notificationId = ("confirm_" + booking.id).hashCode(),
            title = title,
            body = body,
        )
    }

    /**
     * Fires to the guest if the admin rejects/cancels a booking, including the admin's written reason.
     */
    fun notifyGuestBookingCancelled(
        context: Context,
        booking: BookingItem,
        settings: PropertySettings,
        reason: String = "",
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val cleanReason = reason.trim()
        val title = if (cleanReason.isNotEmpty()) {
            "Booking Rejected · ${booking.bookingCode}"
        } else {
            "Booking Update · ${booking.bookingCode}"
        }
        val body = if (cleanReason.isNotEmpty()) {
            "Your request for ${booking.roomName} was rejected. Reason: $cleanReason. Call ${settings.phone} for help."
        } else {
            "Your request for ${booking.roomName} was cancelled/declined. Call ${settings.phone} to check alternate dates."
        }

        postNotification(
            context = context,
            channelId = CHANNEL_GUEST,
            notificationId = ("cancel_" + booking.id).hashCode(),
            title = title,
            body = body,
        )
    }

    /**
     * Fires to the guest after the admin verifies and checks out their stay.
     */
    fun notifyGuestCheckedOut(context: Context, record: CustomerDataRecord, settings: PropertySettings) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val title = "Checked Out · ${record.bookingCode}"
        val body = "Thank you for staying in ${record.roomName} at ${settings.propertyName}! Your stay is verified and checked out."

        postNotification(
            context = context,
            channelId = CHANNEL_GUEST,
            notificationId = ("checkout_" + record.id).hashCode(),
            title = title,
            body = body,
        )
    }

    private fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently; fail gracefully without crashing.
        }
    }
}
