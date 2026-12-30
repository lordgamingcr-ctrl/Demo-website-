package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.PreviousCustomerRecord
import com.example.ui.components.EmptyPlaceholderState
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmCream

@Composable
fun PreviousCustomersLockCard(
    isPasswordSet: Boolean?,
    isBusy: Boolean,
    errorMessage: String?,
    onRefreshStatus: () -> Unit,
    onSetOneTimePassword: (String) -> Unit,
    onUnlock: (String) -> Unit,
) {
    LaunchedEffect(Unit) {
        onRefreshStatus()
    }

    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val needsSetup = isPasswordSet == false

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, AntiqueBrass),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(DeepPine),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked archive file",
                    tint = AntiqueBrass,
                    modifier = Modifier.size(30.dp),
                )
            }

            StatusPill(
                label = when (isPasswordSet) {
                    null -> "Checking lock..."
                    false -> "One-Time Password Setup"
                    true -> "Locked File"
                }
            )

            Text(
                text = "previous customers data",
                style = MaterialTheme.typography.headlineSmall,
                color = DeepPine,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Text(
                text = if (needsSetup) {
                    "Set a ONE-TIME password to protect this file. Once saved, it cannot be changed or set again. This file keeps only the last 1 year of rejected and verified orders."
                } else {
                    "Enter the one-time password to open \"previous customers data\" (last 1 year of rejected and verified orders)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (isPasswordSet == null) {
                CircularProgressIndicator(color = ForestGreen, modifier = Modifier.size(24.dp))
            } else {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null },
                    label = { Text(if (needsSetup) "Set one-time password (min 8 chars)" else "One-time password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("previous_data_password_input"),
                )

                if (needsSetup) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; localError = null },
                        label = { Text("Confirm one-time password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("previous_data_confirm_password_input"),
                    )
                }

                val shownError = localError ?: errorMessage
                if (!shownError.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = shownError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Button(
                    onClick = {
                        localError = null
                        if (needsSetup) {
                            when {
                                password.length < 8 -> localError = "Password must be at least 8 characters."
                                password != confirmPassword -> localError = "Passwords do not match."
                                else -> onSetOneTimePassword(password)
                            }
                        } else {
                            if (password.isEmpty()) {
                                localError = "Enter your password."
                            } else {
                                onUnlock(password)
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag(if (needsSetup) "set_previous_data_password_button" else "unlock_previous_data_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = WarmCream, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = if (needsSetup) "Set One-Time Password & Open" else "Unlock previous customers data",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PreviousCustomersHeaderCard(
    records: List<PreviousCustomerRecord>,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    onShareFile: () -> Unit,
    onLock: (() -> Unit)? = null,
) {
    val verifiedCount = records.count { it.outcome.startsWith("Verified") }
    val rejectedCount = records.count { it.outcome == "Rejected" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, AntiqueBrass),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Text(
                        text = "previous customers data.csv",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepPine,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (onLock != null) {
                    OutlinedButton(
                        onClick = onLock,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("lock_previous_data_button"),
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Lock")
                    }
                }
            }

            Surface(
                color = ForestGreen.copy(alpha = 0.08f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Last 1 year only · Older records auto-remove after 365 days. Verified: $verifiedCount · Rejected: $rejectedCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepPine,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Verified", "Rejected")) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter) },
                    )
                }
            }

            Button(
                onClick = onShareFile,
                modifier = Modifier.fillMaxWidth().testTag("share_previous_data_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share previous customers data.csv")
            }
        }
    }
}

@Composable
fun PreviousCustomerRecordCard(
    record: PreviousCustomerRecord,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = record.bookingCode,
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                )
                StatusPill(record.outcome)
            }
            Text("${record.guestName} · ${record.guestPhone}", style = MaterialTheme.typography.titleSmall)
            if (record.guestEmail.isNotBlank()) {
                Text(record.guestEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${record.roomName} · ${record.checkIn} → ${record.checkOut} (${record.nights}n)", style = MaterialTheme.typography.bodyMedium)
            if (record.rejectionReason.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Rejection reason: ${record.rejectionReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total: ${DateUtils.formatInr(record.totalAmount)}", style = MaterialTheme.typography.labelLarge, color = DeepPine)
                if (record.archivedAtDisplay.isNotBlank()) {
                    Text(record.archivedAtDisplay, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun PreviousCustomersEmptyCard() {
    EmptyPlaceholderState(
        title = "No records in the last 1 year",
        subtitle = "Verified and rejected orders are automatically saved here and kept for 365 days.",
    )
}
