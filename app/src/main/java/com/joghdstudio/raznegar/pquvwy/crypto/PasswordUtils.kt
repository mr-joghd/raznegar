package com.joghdstudio.raznegar.pquvwy.crypto

import java.security.SecureRandom

object PasswordUtils {
    private val secureRandom = SecureRandom()
    
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val ALL_CHARS = LOWERCASE + DIGITS

    fun generateSecurePassword(length: Int = 16): String {
        require(length >= 4) { "Length must be at least 4" }
        val password = StringBuilder()
        
        // Ensure we have at least one lowercase letter and one digit
        password.append(LOWERCASE[secureRandom.nextInt(LOWERCASE.length)])
        password.append(DIGITS[secureRandom.nextInt(DIGITS.length)])
        
        // Fill the rest of the password with alphanumeric character choices
        for (i in 2 until length) {
            password.append(ALL_CHARS[secureRandom.nextInt(ALL_CHARS.length)])
        }
        
        // Shuffle the characters securely
        val chars = password.toString().toCharArray()
        for (i in chars.indices.reversed()) {
            val j = secureRandom.nextInt(i + 1)
            val temp = chars[i]
            chars[i] = chars[j]
            chars[j] = temp
        }
        
        return String(chars)
    }
}
