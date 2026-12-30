package com.example.data

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * One-time password lock protecting the "previous customers data" archive file.
 * Once the admin sets this password, it cannot be changed or reset.
 */
class LocalArchiveAuthStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isPasswordSet = MutableStateFlow(readIsPasswordSet())
    val isPasswordSet: StateFlow<Boolean> = _isPasswordSet.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    companion object {
        private const val PREFS_NAME = "live_inn_previous_data_lock"
        private const val KEY_SET = "otp_set"
        private const val KEY_SALT = "otp_salt"
        private const val KEY_HASH = "otp_hash"
        private const val MIN_PASSWORD_LENGTH = 8
    }

    private fun readIsPasswordSet(): Boolean {
        return prefs.getBoolean(KEY_SET, false) &&
            !prefs.getString(KEY_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_HASH, null).isNullOrBlank()
    }

    fun refreshStatus() {
        _isPasswordSet.value = readIsPasswordSet()
    }

    fun setOneTimePassword(password: String): Result<Unit> {
        if (readIsPasswordSet()) {
            _isPasswordSet.value = true
            return Result.failure(
                IllegalStateException("One-time password is already set and cannot be changed.")
            )
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Result.failure(
                IllegalArgumentException("Password must be at least $MIN_PASSWORD_LENGTH characters.")
            )
        }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = sha256(salt, password)
        val saved = prefs.edit()
            .putBoolean(KEY_SET, true)
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .commit()
        if (!saved) {
            return Result.failure(IllegalStateException("Could not save password securely."))
        }
        _isPasswordSet.value = true
        _isUnlocked.value = true
        return Result.success(Unit)
    }

    fun unlock(password: String): Result<Unit> {
        if (!readIsPasswordSet()) {
            _isPasswordSet.value = false
            return Result.failure(IllegalStateException("Set the one-time password first."))
        }
        val saltB64 = prefs.getString(KEY_SALT, "").orEmpty()
        val hashB64 = prefs.getString(KEY_HASH, "").orEmpty()
        val matches = runCatching {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
            MessageDigest.isEqual(expectedHash, sha256(salt, password))
        }.getOrDefault(false)

        return if (matches) {
            _isUnlocked.value = true
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Incorrect password for previous customers data."))
        }
    }

    fun lock() {
        _isUnlocked.value = false
    }

    private fun sha256(salt: ByteArray, password: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(password.toByteArray(Charsets.UTF_8))
        return digest.digest()
    }
}
