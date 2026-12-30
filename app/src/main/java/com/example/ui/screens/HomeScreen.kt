package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.DemoSeedData
import com.example.data.ExternalIntents
import com.example.data.GalleryItem
import com.example.data.PropertySettings
import com.example.data.ReviewItem
import com.example.data.RoomItem
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.HospitalityImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StarRatingRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.SageTint
import com.example.ui.theme.WarmCream

@Composable
fun HomeScreen(
    settings: PropertySettings,
    rooms: List<RoomItem>,
    gallery: List<GalleryItem>,
    reviews: List<ReviewItem>,
    hasSeededRooms: Boolean,
    onBookStayClick: () -> Unit,
    onRoomSelected: (RoomItem) -> Unit,
    onNavigateRooms: () -> Unit,
    onNavigateGallery: () -> Unit,
    onNavigateContact: () -> Unit,
    isAdmin: Boolean = false,
    adminFooterLabel: String = "Admin Sign Up / Login",
    onNavigateAdmin: () -> Unit = {},
) {
    val context = LocalContext.current
    val displayRooms = if (rooms.isNotEmpty()) rooms else DemoSeedData.demoRooms
    val displayGallery = if (gallery.isNotEmpty()) gallery else DemoSeedData.demoGallery
    val displayReviews = if (reviews.isNotEmpty()) reviews else DemoSeedData.demoReviews

    var heroVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { heroVisible = true }

    val heroMotion = rememberInfiniteTransition(label = "hero_ken_burns")
    val heroScale by heroMotion.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_scale",
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // 1. Full-Bleed Editorial Hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp)
                    .clip(RoundedCornerShape(0.dp)),
            ) {
                HospitalityImage(
                    imageRef = "img_hero_property",
                    contentDescription = settings.propertyName,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = heroScale
                            scaleY = heroScale
                        },
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to DeepPine.copy(alpha = 0.25f),
                                    0.45f to DeepPine.copy(alpha = 0.45f),
                                    1.0f to DeepPine.copy(alpha = 0.90f),
                                )
                            )
                        )
                )

                // Top bar inside hero
                AnimatedVisibility(
                    visible = heroVisible,
                    enter = fadeIn(tween(380)) + slideInVertically(
                        animationSpec = tween(380, easing = FastOutSlowInEasing),
                        initialOffsetY = { -it / 2 },
                    ),
                    modifier = Modifier.align(Alignment.TopStart),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = DeepPine.copy(alpha = 0.65f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(14.dp))
                                Text("Dehradun, Uttarakhand", style = MaterialTheme.typography.labelSmall, color = WarmCream)
                            }
                        }
                    }
                }

                // Bottom Hero Copy & CTAs
                AnimatedVisibility(
                    visible = heroVisible,
                    enter = fadeIn(tween(460, delayMillis = 120)) + slideInVertically(
                        animationSpec = tween(480, delayMillis = 120, easing = FastOutSlowInEasing),
                        initialOffsetY = { it / 4 },
                    ),
                    modifier = Modifier.align(Alignment.BottomStart),
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "HOMESTAY & B&B",
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueBrass,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = settings.propertyName,
                            style = MaterialTheme.typography.displayLarge,
                            color = WarmCream,
                        )
                        Text(
                            text = settings.tagline,
                            style = MaterialTheme.typography.bodyLarge,
                            color = WarmCream.copy(alpha = 0.9f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onBookStayClick,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AntiqueBrass,
                                    contentColor = DeepPine,
                                ),
                                modifier = Modifier.weight(1.3f).height(48.dp).testTag("hero_book_button"),
                            ) {
                                Text("Book Your Stay", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { ExternalIntents.openWhatsAppEnquiry(context, settings.whatsapp) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = WarmCream, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("WhatsApp", color = WarmCream)
                            }
                        }
                    }
                }
            }
        }

        // Demo transparency notice
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DemoNoticeBanner(
                    text = if (hasSeededRooms) settings.demoNotice else "Sample room tariffs shown. For booking a room, please call or WhatsApp us at ${settings.phone}.",
                )
            }
        }

        // 2. Featured Rooms Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    eyebrow = "Accommodations",
                    title = "Featured Rooms",
                    actionLabel = "View all",
                    onActionClick = onNavigateRooms,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(displayRooms, key = { it.id }) { room ->
                        Card(
                            modifier = Modifier
                                .width(270.dp)
                                .clickable { onRoomSelected(room) },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column {
                                Box(Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
                                    HospitalityImage(
                                        imageRef = room.images.firstOrNull() ?: "img_room_deluxe",
                                        contentDescription = room.roomName,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    if (room.demoContent) {
                                        StatusPill(
                                            label = "Demo",
                                            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = room.roomName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "${room.capacity} guests · ${room.bedConfig.ifBlank { "Confirm bed setup" }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${DateUtils.formatInr(room.pricePerNight)} / night",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ForestGreen,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "Book →",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ForestGreen,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Facilities Overview (clearly noting confirmation status)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionHeader(
                    eyebrow = "Hospitality",
                    title = "Facilities Overview",
                )
                Text(
                    text = "Listed amenities below are typical homestay inclusions and require owner confirmation before publishing final rates.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FacilityTile(Icons.Default.Wifi, "Wi-Fi", "Confirm speed", Modifier.weight(1f))
                    FacilityTile(Icons.Default.Coffee, "Meals / Tea", "Enquire", Modifier.weight(1f))
                    FacilityTile(Icons.Default.LocalParking, "Parking", "Enquire", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FacilityTile(Icons.Default.LocalHospital, "Near Indresh", "Landmark", Modifier.weight(1f))
                    FacilityTile(Icons.Default.SupportAgent, "Direct Host", "Phone/WA", Modifier.weight(1f))
                    FacilityTile(Icons.Default.CheckCircle, "Clean Stays", "Homestay", Modifier.weight(1f))
                }
            }
        }

        // 4. Property Gallery Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    eyebrow = "Atmosphere",
                    title = "Property Gallery",
                    actionLabel = "Full gallery",
                    onActionClick = onNavigateGallery,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(displayGallery, key = { it.id }) { item ->
                        Box(
                            modifier = Modifier
                                .size(width = 200.dp, height = 140.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(onClick = onNavigateGallery),
                        ) {
                            HospitalityImage(
                                imageRef = item.imageRef,
                                contentDescription = item.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)), startY = 120f))
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                            ) {
                                Text(item.category, style = MaterialTheme.typography.labelSmall, color = AntiqueBrass)
                                Text(item.title, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 5. About Live Inn Stay B&B
        item {
            Card(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("ABOUT US", style = MaterialTheme.typography.labelSmall, color = AntiqueBrass, fontWeight = FontWeight.Bold)
                    Text("Why choose ${settings.propertyName}?", style = MaterialTheme.typography.headlineMedium, color = WarmCream)
                    Text(settings.aboutIntro, style = MaterialTheme.typography.bodyLarge, color = WarmCream.copy(alpha = 0.9f))
                    Text(settings.hospitalityNote, style = MaterialTheme.typography.bodyMedium, color = SageTint)
                }
            }
        }

        // 6. Guest Testimonials
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionHeader(eyebrow = "Reviews", title = "Guest Testimonials")
                displayReviews.take(3).forEach { review ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StarRatingRow(rating = review.rating.toInt())
                                if (review.demoContent) StatusPill(label = "Demo")
                            }
                            Text("\"${review.reviewText}\"", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("— ${review.guestName}", style = MaterialTheme.typography.labelMedium, color = ForestGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 7. Interactive Styled Location Card & Nearby Landmarks
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionHeader(eyebrow = "Location", title = "Dehradun, Uttarakhand")
                DehradunLocationMapCard(
                    settings = settings,
                    onOpenDirections = { ExternalIntents.openMaps(context, settings.googleMapsLink) },
                )
            }
        }

        // 8. Quick Contact & Footer
        item {
            Card(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Direct Enquiries", style = MaterialTheme.typography.titleLarge, color = DeepPine)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Text(settings.phone, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Text(settings.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { ExternalIntents.dialPhone(context, settings.phone) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        ) {
                            Text("Call Now")
                        }
                        OutlinedButton(
                            onClick = onNavigateContact,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.4f)),
                        ) {
                            Text("Contact Form", color = ForestGreen)
                        }
                    }
                    Text(
                        text = "Direct Desk · ${settings.phone} · ${settings.email}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 9. App Footer (Admin Sign-Up / Login link lives exclusively here)
        item {
            Surface(
                color = DeepPine,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "© 2026 ${settings.propertyName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmCream,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${settings.address} · Near ${settings.landmark}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SageTint,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = adminFooterLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = AntiqueBrass,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onNavigateAdmin)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("footer_admin_link"),
                    )
                }
            }
        }
    }
}

@Composable
private fun FacilityTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SageTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.labelMedium, color = DeepPine, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
fun DehradunLocationMapCard(
    settings: PropertySettings,
    onOpenDirections: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            // Stylized Dehradun terrain & road map canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(Color(0xFFE7EDE5))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Soft green park zones
                    drawCircle(Color(0xFFCEE0CE), radius = w * 0.22f, center = Offset(w * 0.18f, h * 0.25f))
                    drawCircle(Color(0xFFD5E4D3), radius = w * 0.18f, center = Offset(w * 0.85f, h * 0.78f))

                    // Stylized arterial roads
                    val road1 = Path().apply {
                        moveTo(0f, h * 0.65f)
                        cubicTo(w * 0.3f, h * 0.55f, w * 0.6f, h * 0.48f, w, h * 0.32f)
                    }
                    val road2 = Path().apply {
                        moveTo(w * 0.28f, 0f)
                        cubicTo(w * 0.36f, h * 0.4f, w * 0.52f, h * 0.65f, w * 0.62f, h)
                    }
                    drawPath(road1, color = Color.White, style = Stroke(width = 16f, cap = StrokeCap.Round))
                    drawPath(road2, color = Color.White, style = Stroke(width = 12f, cap = StrokeCap.Round))
                    drawPath(road1, color = Color(0xFFD4CFC2), style = Stroke(width = 2f))

                    // Pin beacon halo
                    drawCircle(ForestGreen.copy(alpha = 0.18f), radius = 44f, center = Offset(w * 0.52f, h * 0.48f))
                    drawCircle(ForestGreen, radius = 14f, center = Offset(w * 0.52f, h * 0.48f))
                    drawCircle(AntiqueBrass, radius = 6f, center = Offset(w * 0.52f, h * 0.48f))
                }

                Surface(
                    color = DeepPine.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                ) {
                    Text(
                        text = "Landmark: ${settings.landmark}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmCream,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    color = PureWhiteOverlay,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                ) {
                    Text(
                        text = "Live Inn Stay Pin",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepPine,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(settings.address, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "Nearby: Indresh Hospital (Dehrakhas) · Exact distances to ISBT Dehradun, Railway Station & Mussoorie Road can be confirmed with the host.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onOpenDirections,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_directions_button"),
                ) {
                    Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Google Maps Directions")
                }
            }
        }
    }
}

private val PureWhiteOverlay = Color(0xEEFFFFFF)
