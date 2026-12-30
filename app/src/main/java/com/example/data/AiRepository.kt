package com.example.data

import kotlinx.coroutines.delay

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val isPlaceholder: Boolean = false,
)

/**
 * Single interface for Hotel AI Concierge requests.
 * Currently backed by PlaceholderHotelAiRepository because Firebase AI Logic
 * was declined; connect to Firebase.ai once Firebase is enabled.
 */
interface AiRepository {
    val requiresFirebaseSetup: Boolean
    suspend fun sendMessage(prompt: String, history: List<AiChatMessage>): Result<String>
}

class PlaceholderHotelAiRepository(
    private val settingsProvider: () -> PropertySettings,
    private val roomsProvider: () -> List<RoomItem>,
) : AiRepository {

    override val requiresFirebaseSetup: Boolean = true

    override suspend fun sendMessage(
        prompt: String,
        history: List<AiChatMessage>,
    ): Result<String> {
        val clean = prompt.trim()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please type a question for the hotel concierge."))
        }
        delay(220)
        val settings = settingsProvider()
        val rooms = roomsProvider().filter { it.active }
        val q = clean.lowercase()

        val body = when {
            listOf("price", "rate", "cost", "tariff", "room", "suite", "deluxe").any { it in q } -> {
                if (rooms.isEmpty()) {
                    "Current room rates are confirmed directly by our host. Please call or WhatsApp ${settings.phone}."
                } else {
                    val lines = rooms.joinToString("\n") { r ->
                        "• ${r.roomName} (${r.roomType}): ${DateUtils.formatInr(r.pricePerNight)}/night, up to ${r.capacity} guests"
                    }
                    "Here are our listed rooms at ${settings.propertyName}:\n$lines\n\nFor live confirmation, please call or WhatsApp ${settings.phone}."
                }
            }
            listOf("location", "address", "map", "where", "landmark", "hospital", "dehradun").any { it in q } -> {
                "${settings.propertyName} is located at:\n${settings.address}\nLandmark: ${settings.landmark}\n\nTap 'Open Google Maps' on the Home or Contact tab for directions."
            }
            listOf("check-in", "checkin", "check in", "check-out", "checkout", "check out", "time", "timing").any { it in q } -> {
                "Standard timings at ${settings.propertyName}:\n• Check-in: ${settings.checkInTime}\n• Check-out: ${settings.checkOutTime}\n\nEarly check-in or late check-out can be requested on ${settings.phone}."
            }
            listOf("book", "reserve", "booking", "cancel", "payment", "pay").any { it in q } -> {
                "You can submit a booking request directly from the Rooms tab. After submitting, our team confirms availability via phone or WhatsApp at ${settings.phone}. Payment is verified by the host."
            }
            listOf("contact", "phone", "call", "whatsapp", "email").any { it in q } -> {
                "Direct Desk for ${settings.propertyName}:\n• Phone / WhatsApp: ${settings.phone}\n• Email: ${settings.email}"
            }
            else -> {
                "Welcome to ${settings.propertyName}, Dehradun! You can ask about room prices, check-in/check-out times, our address near ${settings.landmark}, or how to book a stay. For urgent assistance, call or WhatsApp ${settings.phone}."
            }
        }

        val labeled = "[Sample response — requires Firebase for live Gemini AI]\n$body"
        return Result.success(labeled)
    }
}
