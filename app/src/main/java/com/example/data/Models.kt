package com.example.data

import androidx.annotation.Keep

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
data class UserProfile(
    val id: String = "",
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "customer",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@Keep
data class RoomItem(
    val id: String = "",
    val roomName: String = "",
    val roomType: String = "Deluxe",
    val description: String = "",
    val bedConfig: String = "",
    val pricePerNight: Long = 0L,
    val capacity: Long = 2L,
    val amenities: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val active: Boolean = true,
    val demoContent: Boolean = true,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@Keep
data class BookingItem(
    val id: String = "",
    val userId: String = "",
    val bookingCode: String = "",
    val guestName: String = "",
    val guestEmail: String = "",
    val guestPhone: String = "",
    val roomId: String = "",
    val roomName: String = "",
    val checkIn: String = "",
    val checkOut: String = "",
    val adults: Long = 1L,
    val children: Long = 0L,
    val guestCount: Long = 1L,
    val nights: Long = 1L,
    val pricePerNight: Long = 0L,
    val totalAmount: Long = 0L,
    val specialRequests: String = "",
    val bookingStatus: String = "Pending",
    val paymentStatus: String = "Unpaid",
    val rejectionReason: String = "",
    val demoContent: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@Keep
data class RoomAvailabilityItem(
    val id: String = "",
    val roomId: String = "",
    val date: String = "",
    val availabilityStatus: String = "Available",
    val bookingId: String = "",
    val updatedAt: Long = 0L,
)

@Keep
data class ReviewItem(
    val id: String = "",
    val userId: String = "",
    val guestName: String = "",
    val rating: Long = 5L,
    val reviewText: String = "",
    val approved: Boolean = false,
    val demoContent: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@Keep
data class GalleryItem(
    val id: String = "",
    val title: String = "",
    val category: String = "Property",
    val imageRef: String = "img_hero_property",
    val caption: String = "",
    val sortOrder: Long = 0L,
    val demoContent: Boolean = true,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@Keep
data class EnquiryItem(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val message: String = "",
    val status: String = "New",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@Keep
data class PropertySettings(
    val id: String = "property",
    val propertyName: String = "Live Inn Stay B&B",
    val tagline: String = "A quiet, welcoming homestay retreat in Dehradun, Uttarakhand.",
    val aboutIntro: String = "Located in Lane No. 1, Malviya Nagar, Industrial Area near Indresh Hospital in Dehrakhas, Live Inn Stay B&B offers calm, comfortable stays for families, travelers, and hospital visitors arriving in Dehradun.",
    val hospitalityNote: String = "Room counts, nightly tariffs, and final facility inclusions await owner verification. Listed sample details are clearly labeled as demo content until confirmed.",
    val address: String = "Lane No. 1, Malviya Nagar, Industrial Area, Dehradun, Uttarakhand – 248001",
    val landmark: String = "Indresh Hospital, Dehrakhas",
    val phone: String = "+91 8420 23 20 24",
    val whatsapp: String = "+918420232024",
    val email: String = "lordgamingcr@gmail.com",
    val googleMapsLink: String = "https://www.google.com/maps/search/?api=1&query=Indresh+Hospital+Dehrakhas+Dehradun+Uttarakhand+248001",
    val checkInTime: String = "12:00 PM (Pending confirmation)",
    val checkOutTime: String = "11:00 AM (Pending confirmation)",
    val cancellationPolicy: String = "Placeholder policy — please confirm final refund windows directly with Live Inn Stay B&B before arrival. Cancellation requests submitted in-app update your reservation status immediately.",
    val termsText: String = "Placeholder terms — valid government photo ID is typically required at check-in. Reservations start as Pending until confirmed by the property host. No payment is marked verified automatically.",
    val privacyText: String = "Guest booking details are saved on this device for reservation coordination. Contact Live Inn Stay B&B directly by phone or WhatsApp for any data requests.",
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val demoNotice: String = "Room rates, photos, facilities, and sample reviews are demo placeholders until verified by the owner.",
    val updatedAt: Long = 0L,
)

@Keep
data class AppNotification(
    val id: String = "",
    val audience: String = "admin", // "admin" or "guest"
    val title: String = "",
    val message: String = "",
    val bookingCode: String = "",
    val read: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Keep
data class CustomerDataRecord(
    val id: String = "",
    val bookingCode: String = "",
    val guestName: String = "",
    val guestEmail: String = "",
    val guestPhone: String = "",
    val roomId: String = "",
    val roomName: String = "",
    val checkIn: String = "",
    val checkOut: String = "",
    val adults: Long = 1L,
    val children: Long = 0L,
    val guestCount: Long = 1L,
    val nights: Long = 1L,
    val pricePerNight: Long = 0L,
    val totalAmount: Long = 0L,
    val specialRequests: String = "",
    val paymentStatus: String = "Verified",
    val verifiedByAdmin: Boolean = true,
    val checkedOutAtMillis: Long = System.currentTimeMillis(),
    val checkedOutAtDisplay: String = "",
)

@Keep
data class PreviousCustomerRecord(
    val id: String = "",
    val bookingCode: String = "",
    val guestName: String = "",
    val guestEmail: String = "",
    val guestPhone: String = "",
    val roomName: String = "",
    val checkIn: String = "",
    val checkOut: String = "",
    val nights: Long = 1L,
    val guestCount: Long = 1L,
    val totalAmount: Long = 0L,
    val outcome: String = "Verified", // "Verified", "Verified & Checked Out", "Rejected"
    val paymentStatus: String = "",
    val rejectionReason: String = "",
    val archivedAtMillis: Long = System.currentTimeMillis(),
    val archivedAtDisplay: String = "",
)

object AppConstants {
    const val ADMIN_EMAIL = "lordgamingcr@gmail.com"
    const val SETTINGS_DOC_ID = "property"
    val BOOKING_STATUSES = listOf("Pending", "Confirmed", "Rejected", "Cancelled", "Completed")
    val PAYMENT_STATUSES = listOf("Unpaid", "Verification Pending", "Verified")
    val GALLERY_CATEGORIES = listOf("All", "Rooms", "Property", "Common Areas", "Food")
    val ROOM_TYPES = listOf("All", "Deluxe", "Suite", "Standard")
    val AVAILABILITY_STATUSES = listOf("Available", "Blocked", "Booked")
    val ENQUIRY_STATUSES = listOf("New", "Replied", "Closed")
    val BUNDLED_IMAGE_KEYS = listOf(
        "img_hero_property",
        "img_room_deluxe",
        "img_room_suite",
        "img_dining_garden",
    )
}

object DemoSeedData {
    val defaultSettings = PropertySettings()

    val demoRooms = listOf(
        RoomItem(
            id = "demo_deluxe_garden",
            roomName = "Deluxe Garden Room (Demo)",
            roomType = "Deluxe",
            description = "Sample listing: Sunlit cream-and-sage room with balcony seating overlooking greenery. Owner confirmation needed for exact specs and tariff.",
            bedConfig = "1 Queen Bed (Demo)",
            pricePerNight = 2800L,
            capacity = 2L,
            amenities = listOf("Wi-Fi (confirm)", "Air Conditioning (confirm)", "Morning Tea (confirm)", "Private Balcony (demo)"),
            images = listOf("img_room_deluxe", "img_dining_garden"),
            active = true,
            demoContent = true,
        ),
        RoomItem(
            id = "demo_family_suite",
            roomName = "Family Terrace Suite (Demo)",
            roomType = "Suite",
            description = "Sample listing: Spacious homestay suite tailored for families visiting Dehradun or Indresh Hospital, with lounge corner and natural daylight.",
            bedConfig = "1 King Bed + 1 Daybed (Demo)",
            pricePerNight = 4200L,
            capacity = 4L,
            amenities = listOf("Family Seating (demo)", "Wi-Fi (confirm)", "Geyser (confirm)", "Work Desk (demo)"),
            images = listOf("img_room_suite", "img_hero_property"),
            active = true,
            demoContent = true,
        ),
        RoomItem(
            id = "demo_cozy_standard",
            roomName = "Comfort Homestay Room (Demo)",
            roomType = "Standard",
            description = "Sample listing: Calm, restful room with crisp linens and warm hospitality—ideal for solo travelers or short overnight stays.",
            bedConfig = "1 Double Bed (Demo)",
            pricePerNight = 2200L,
            capacity = 2L,
            amenities = listOf("Fresh Linens (demo)", "Attached Bath (confirm)", "Parking Enquiry (confirm)"),
            images = listOf("img_room_deluxe", "img_hero_property"),
            active = true,
            demoContent = true,
        ),
    )

    val demoGallery = listOf(
        GalleryItem(
            id = "demo_gal_exterior",
            title = "Villa Exterior (Demo Visual)",
            category = "Property",
            imageRef = "img_hero_property",
            caption = "Representative architectural image until owner uploads verified property photography.",
            sortOrder = 1L,
            demoContent = true,
        ),
        GalleryItem(
            id = "demo_gal_deluxe",
            title = "Deluxe Room Concept (Demo)",
            category = "Rooms",
            imageRef = "img_room_deluxe",
            caption = "Illustrative white, cream, and deep-green room styling.",
            sortOrder = 2L,
            demoContent = true,
        ),
        GalleryItem(
            id = "demo_gal_suite",
            title = "Family Suite Concept (Demo)",
            category = "Rooms",
            imageRef = "img_room_suite",
            caption = "Representative spacious family suite aesthetic.",
            sortOrder = 3L,
            demoContent = true,
        ),
        GalleryItem(
            id = "demo_gal_veranda",
            title = "Morning Veranda & Chai (Demo)",
            category = "Food",
            imageRef = "img_dining_garden",
            caption = "Illustrative breakfast and tea experience on the veranda.",
            sortOrder = 4L,
            demoContent = true,
        ),
        GalleryItem(
            id = "demo_gal_lounge",
            title = "Garden Common Area (Demo)",
            category = "Common Areas",
            imageRef = "img_hero_property",
            caption = "Illustrative garden courtyard and seating space.",
            sortOrder = 5L,
            demoContent = true,
        ),
    )

    val demoReviews = listOf(
        ReviewItem(
            id = "demo_rev_1",
            userId = "demo_seed",
            guestName = "Sample Guest Review (Demo)",
            rating = 5L,
            reviewText = "Placeholder testimonial: Peaceful atmosphere near Indresh Hospital, ideal for quiet stays in Dehradun.",
            approved = true,
            demoContent = true,
        ),
        ReviewItem(
            id = "demo_rev_2",
            userId = "demo_seed",
            guestName = "Sample Family Stay (Demo)",
            rating = 5L,
            reviewText = "Placeholder testimonial: Warm, clean homestay feel with easy communication via phone and WhatsApp.",
            approved = true,
            demoContent = true,
        ),
    )
}
