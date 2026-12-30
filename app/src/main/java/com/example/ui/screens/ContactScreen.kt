package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ExternalIntents
import com.example.data.PropertySettings
import com.example.data.UserProfile
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen

@Composable
fun ContactScreen(
    settings: PropertySettings,
    userProfile: UserProfile? = null,
    userEmail: String = "",
    isBusy: Boolean = false,
    onSubmitEnquiry: ((name: String, email: String, phone: String, message: String, onDone: () -> Unit) -> Unit)? = null,
) {
    val context = LocalContext.current
    var name by remember(userProfile) { mutableStateOf(userProfile?.fullName.orEmpty()) }
    var email by remember(userProfile, userEmail) { mutableStateOf(userProfile?.email?.ifBlank { userEmail } ?: userEmail) }
    var phone by remember(userProfile) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var message by remember { mutableStateOf("") }
    var activePolicyTitle by remember { mutableStateOf<String?>(null) }
    var activePolicyText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("GET IN TOUCH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                Text("Contact & Location", style = MaterialTheme.typography.displayMedium, color = DeepPine)
                Text(
                    "For booking a room, please call or WhatsApp us. Thank you. Have a wonderful day ahead.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Quick action contact card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = ForestGreen)
                        Column {
                            Text("Phone / WhatsApp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(settings.phone, style = MaterialTheme.typography.titleMedium, color = DeepPine)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = ForestGreen)
                        Column {
                            Text("Email", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(settings.email, style = MaterialTheme.typography.bodyLarge, color = DeepPine)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { ExternalIntents.dialPhone(context, settings.phone) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Call Host")
                        }
                        OutlinedButton(
                            onClick = {
                                ExternalIntents.openWhatsAppEnquiry(
                                    context = context,
                                    phoneNumber = settings.whatsapp,
                                    guestName = name,
                                )
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.45f)),
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = ForestGreen)
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp", color = ForestGreen)
                        }
                    }
                }
            }
        }

        // Map & Address Card
        item {
            DehradunLocationMapCard(
                settings = settings,
                onOpenDirections = { ExternalIntents.openMaps(context, settings.googleMapsLink) },
            )
        }

        // Enquiry Form (saves on device, plus direct WhatsApp button)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Send an Enquiry", style = MaterialTheme.typography.headlineMedium, color = DeepPine)
                    Text(
                        "Submit your question or preferred stay dates to our host inbox, or message us directly on WhatsApp.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("enquiry_name_input"),
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("enquiry_email_input"),
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("enquiry_phone_input"),
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message / Preferred Dates") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("enquiry_message_input"),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val composed = buildString {
                                    append("Hello Live Inn Stay B&B!")
                                    if (name.isNotBlank()) append("\nName: ${name.trim()}")
                                    if (phone.isNotBlank()) append("\nPhone: ${phone.trim()}")
                                    if (message.isNotBlank()) append("\n${message.trim()}")
                                    else append("\nI would like to enquire about booking a room.")
                                }
                                ExternalIntents.openWhatsAppEnquiry(
                                    context = context,
                                    phoneNumber = settings.whatsapp,
                                    customMessage = composed,
                                )
                            },
                            modifier = Modifier.weight(0.95f).height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp")
                        }
                        Button(
                            onClick = {
                                if (onSubmitEnquiry != null) {
                                    onSubmitEnquiry(
                                        name.trim(),
                                        email.trim(),
                                        phone.trim(),
                                        message.trim(),
                                    ) {
                                        message = ""
                                    }
                                } else {
                                    val composed = buildString {
                                        append("Hello Live Inn Stay B&B!")
                                        if (name.isNotBlank()) append("\nName: ${name.trim()}")
                                        if (message.isNotBlank()) append("\n${message.trim()}")
                                    }
                                    ExternalIntents.openWhatsAppEnquiry(
                                        context = context,
                                        phoneNumber = settings.whatsapp,
                                        customMessage = composed,
                                    )
                                }
                            },
                            enabled = !isBusy && name.trim().length >= 2 && message.trim().length >= 5,
                            modifier = Modifier.weight(1.25f).height(52.dp).testTag("submit_enquiry_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Send Enquiry")
                            }
                        }
                    }
                }
            }
        }

        // Check-in / Out & Policies
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Property Policies", style = MaterialTheme.typography.titleLarge, color = DeepPine)
                    Text("Check-in: ${settings.checkInTime}", style = MaterialTheme.typography.bodyMedium)
                    Text("Check-out: ${settings.checkOutTime}", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { activePolicyTitle = "Cancellation Policy"; activePolicyText = settings.cancellationPolicy }) {
                            Icon(Icons.Default.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cancellation")
                        }
                        TextButton(onClick = { activePolicyTitle = "Terms & Conditions"; activePolicyText = settings.termsText }) {
                            Text("Terms")
                        }
                        TextButton(onClick = { activePolicyTitle = "Privacy Policy"; activePolicyText = settings.privacyText }) {
                            Text("Privacy")
                        }
                    }
                }
            }
        }
    }

    activePolicyTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { activePolicyTitle = null },
            title = { Text(title, style = MaterialTheme.typography.headlineMedium) },
            text = { Text(activePolicyText, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { activePolicyTitle = null }) { Text("Close") }
            },
        )
    }
}
