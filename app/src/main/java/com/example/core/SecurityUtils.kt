package com.example.core

import java.security.MessageDigest

object SecurityUtils {

    fun normalizePhoneNumber(countryCode: String, rawPhone: String): String {
        val codeDigits = countryCode.filter { it.isDigit() }
        val phoneDigits = rawPhone.trim().let { raw ->
            if (raw.startsWith("+")) {
                return@let raw.drop(1).filter { it.isDigit() }
            }
            raw.filter { it.isDigit() }.trimStart('0')
        }
        val combined = if (rawPhone.trim().startsWith("+")) {
            phoneDigits
        } else {
            "$codeDigits$phoneDigits"
        }
        return if (combined.isNotEmpty()) "+$combined" else ""
    }

    fun isValidPhoneDigits(normalizedPhone: String): Boolean {
        val digits = normalizedPhone.filter { it.isDigit() }
        return digits.length in 7..15
    }

    fun hashPhoneNumber(normalizedPhone: String): String {
        val digitsOnly = normalizedPhone.filter { it.isDigit() }
        return sha256Hex("benniechat_phone_v1:$digitsOnly")
    }

    fun hashAppPin(uid: String, pin: String): String {
        return sha256Hex("benniechat_pin_v1:$uid:$pin")
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
