package com.example.android.core.util

object Validators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.isNotBlank() && EMAIL_REGEX.matches(trimmed)
    }

    fun isValidPassword(password: String): Boolean {
        if (password.codePointCount(0, password.length) !in 8..64) return false
        if (!containsLetter(password)) return false
        if (!containsDigit(password)) return false
        return password.toByteArray(Charsets.UTF_8).size <= 72
    }

    fun isValidFullName(fullName: String): Boolean {
        val trimmed = fullName.trim()
        return trimmed.codePointCount(0, trimmed.length) in 2..80
    }

    private fun containsLetter(value: String): Boolean = containsCharacter(value, Character::isLetter)

    private fun containsDigit(value: String): Boolean = containsCharacter(value, Character::isDigit)

    private fun containsCharacter(value: String, predicate: (Int) -> Boolean): Boolean {
        var index = 0
        while (index < value.length) {
            val codePoint = value.codePointAt(index)
            if (predicate(codePoint)) return true
            index += Character.charCount(codePoint)
        }
        return false
    }
}
