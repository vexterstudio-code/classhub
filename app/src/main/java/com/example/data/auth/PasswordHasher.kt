package com.example.data.auth

import com.example.BuildConfig
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ITERATIONS = 12000
    private const val KEY_LENGTH_BITS = 256

    fun hashPassword(password: String, existingSalt: String? = null): Pair<String, String> {
        val saltBytes = if (existingSalt != null) {
            hexToBytes(existingSalt)
        } else {
            ByteArray(16).also { SecureRandom().nextBytes(it) }
        }
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        return bytesToHex(derived) to bytesToHex(saltBytes)
    }

    fun verifyPassword(password: String, storedHash: String, salt: String): Boolean {
        return try {
            val (computedHash, _) = hashPassword(password, salt)
            MessageDigest.isEqual(
                computedHash.toByteArray(Charsets.UTF_8),
                storedHash.toByteArray(Charsets.UTF_8)
            )
        } catch (_: Exception) {
            false
        }
    }

    fun getEnvAdminPasscode(): String {
        return try {
            val field = BuildConfig::class.java.getField("ADMIN_PASSCODE")
            val raw = (field.get(null) as? String)?.trim().orEmpty()
            if (raw == "ADMIN_PASSCODE_NOT_SET") "" else raw
        } catch (_: Exception) {
            ""
        }
    }

    fun isEnvAdminConfigured(): Boolean = getEnvAdminPasscode().isNotEmpty()

    fun verifyEnvPasscode(candidate: String): Boolean {
        val expected = getEnvAdminPasscode()
        if (expected.isEmpty()) return false
        val digest = MessageDigest.getInstance("SHA-256")
        val a = digest.digest(candidate.toByteArray(Charsets.UTF_8))
        val b = digest.digest(expected.toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(a, b)
    }

    private fun bytesToHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.trim()
        val len = clean.length
        val out = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            out[i / 2] = ((Character.digit(clean[i], 16) shl 4) + Character.digit(clean[i + 1], 16)).toByte()
            i += 2
        }
        return out
    }
}
