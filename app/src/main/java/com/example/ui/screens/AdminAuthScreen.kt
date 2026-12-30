package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAuthScreen(
    isAccountCreated: Boolean,
    authError: String?,
    onCreateSingleAdmin: (fullName: String, email: String, password: String) -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val isSetupMode = !isAccountCreated

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isSetupMode) "Create Admin Account" else "Admin Login",
                        color = WarmCream,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = WarmCream)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepPine),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.5.dp, AntiqueBrass),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(DeepPine),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isSetupMode) Icons.Default.AdminPanelSettings else Icons.Default.Lock,
                            contentDescription = null,
                            tint = AntiqueBrass,
                            modifier = Modifier.size(32.dp),
                        )
                    }

                    StatusPill(
                        label = if (isSetupMode) "1 of 1 Admin Slot Available" else "Admin Slot Filled · Login Only",
                    )

                    Text(
                        text = if (isSetupMode) "Owner Admin Setup" else "Owner Admin Login",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepPine,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = if (isSetupMode) {
                            "This is the single admin slot for Live Inn Stay B&B. Once you create your account, sign-up is permanently locked and nobody else can create an admin account."
                        } else {
                            "The single admin slot is already registered. Sign-up is permanently disabled. Please log in with your admin email and password."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    if (isSetupMode) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; localError = null; onClearError() },
                            label = { Text("Full Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_setup_name_input"),
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; localError = null; onClearError() },
                        label = { Text("Admin Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_auth_email_input"),
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; localError = null; onClearError() },
                        label = { Text(if (isSetupMode) "Password (min 8 characters)" else "Password") },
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
                        modifier = Modifier.fillMaxWidth().testTag("admin_auth_password_input"),
                    )

                    if (isSetupMode) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; localError = null; onClearError() },
                            label = { Text("Confirm Password") },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_setup_confirm_password_input"),
                        )
                    }

                    val displayedError = localError ?: authError
                    if (!displayedError.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = displayedError,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            localError = null
                            if (isSetupMode) {
                                when {
                                    fullName.trim().length < 2 -> localError = "Please enter your full name."
                                    !email.contains("@") -> localError = "Please enter a valid email address."
                                    password.length < 8 -> localError = "Password must be at least 8 characters."
                                    password != confirmPassword -> localError = "Passwords do not match."
                                    else -> onCreateSingleAdmin(fullName, email, password)
                                }
                            } else {
                                if (email.isBlank() || password.isBlank()) {
                                    localError = "Please enter your admin email and password."
                                } else {
                                    onLogin(email, password)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag(if (isSetupMode) "admin_create_slot_button" else "admin_login_button"),
                    ) {
                        Text(
                            text = if (isSetupMode) "Create Admin Account & Lock Slot" else "Log In to Admin Panel",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
