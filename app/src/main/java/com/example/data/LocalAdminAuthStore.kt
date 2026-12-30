package com.example.data

import android.content.Context
import android.util.Base64
import android.util.Patterns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Single-slot owner Admin authentication stored locally with a salted SHA-256 hash.
 * Once the single admin account is created, further sign-ups are permanently blocked
 * so only that admin account can log in.
 */
class LocalAdminAuthStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isAccountCreated = MutableStateFlow(readIsAccountCreated())
    val isAccountCreated: StateFlow<Boolean> = _isAccountCreated.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _adminEmail = MutableStateFlow(prefs.getString(KEY_EMAIL, "").orEmpty())
    val adminEmail: StateFlow<String> = _adminEmail.asStateFlow()

    private val _adminName = MutableStateFlow(prefs.getString(KEY_NAME, "").orEmpty())
    val adminName: StateFlow<String> = _adminName.asStateFlow()

    companion object {
        private const val PREFS_NAME = "live_inn_admin_auth"
        private const val KEY_LOCKED = "slot_locked"
        private const val KEY_NAME = "admin_name"
        private const val KEY_EMAIL = "admin_email"
        private const val KEY_SALT = "admin_salt"
        private const val KEY_HASH = "admin_hash"
        private const val MIN_PASSWORD_LENGTH = 8
    }

    private fun readIsAccountCreated(): Boolean {
        return prefs.getBoolean(KEY_LOCKED, false) &&
            !prefs.getString(KEY_EMAIL, null).isNullOrBlank() &&
            !prefs.getString(KEY_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_HASH, null).isNullOrBlank()
    }

    fun refreshStatus() {
        _isAccountCreated.value = readIsAccountCreated()
        _adminEmail.value = prefs.getString(KEY_EMAIL, "").orEmpty()
        _adminName.value = prefs.getString(KEY_NAME, "").orEmpty()
    }

    fun createSingleAdminAccount(
        fullName: String,
        email: String,
        password: String,
    ): Result<Unit> {
        if (readIsAccountCreated()) {
            _isAccountCreated.value = true
            return Result.failure(
                IllegalStateException("Admin slot is already filled. No other admin account can be created.")
            )
        }
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter your full name."))
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Result.failure(IllegalArgumentException("Password must be at least $MIN_PASSWORD_LENGTH characters."))
        }

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = sha256(salt, password)
        val saved = prefs.edit()
            .putBoolean(KEY_LOCKED, true)
            .putString(KEY_NAME, cleanName)
            .putString(KEY_EMAIL, cleanEmail)
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .commit()

        if (!saved) {
            return Result.failure(IllegalStateException("Could not save admin account securely."))
        }
        _isAccountCreated.value = true
        _adminName.value = cleanName
        _adminEmail.value = cleanEmail
        _isLoggedIn.value = true
        return Result.success(Unit)
    }

    fun login(email: String, password: String): Result<Unit> {
        if (!readIsAccountCreated()) {
            _isAccountCreated.value = false
            return Result.failure(IllegalStateException("No admin account exists yet. Create the single admin account first."))
        }
        val cleanEmail = email.trim().lowercase()
        val storedEmail = prefs.getString(KEY_EMAIL, "").orEmpty()
        val saltB64 = prefs.getString(KEY_SALT, "").orEmpty()
        val hashB64 = prefs.getString(KEY_HASH, "").orEmpty()

        val emailMatches = cleanEmail.isNotEmpty() && cleanEmail == storedEmail
        val passwordMatches = runCatching {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
            val actualHash = sha256(salt, password)
            MessageDigest.isEqual(expectedHash, actualHash)
        }.getOrDefault(false)

        return if (emailMatches && passwordMatches) {
            _isLoggedIn.value = true
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Email or password is incorrect."))
        }
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    private fun sha256(salt: ByteArray, password: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(password.toByteArray(Charsets.UTF_8))
        return digest.digest()
    }
}
