package com.sakina.app.presentation.validation

object InputValidators {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateEmail(value: String): String? {
        val email = value.trim()
        return when {
            email.isBlank() -> "Email is required"
            !emailRegex.matches(email) -> "Enter a valid email address"
            else -> null
        }
    }

    fun validateLoginPassword(value: String): String? {
        return if (value.isBlank()) "Password is required" else null
    }

    fun validateSignupPassword(value: String): String? {
        return when {
            value.isBlank() -> "Password is required"
            value.length < 8 -> "Use at least 8 characters"
            value.none { it.isLetter() } -> "Use at least one letter"
            value.none { it.isDigit() } -> "Use at least one number"
            else -> null
        }
    }

    fun passwordGuidance(value: String): List<ValidationHint> {
        return listOf(
            ValidationHint("At least 8 characters", value.length >= 8),
            ValidationHint("Includes a letter", value.any { it.isLetter() }),
            ValidationHint("Includes a number", value.any { it.isDigit() })
        )
    }

    fun sanitiseUkPhoneInput(value: String): String {
        val trimmed = value.trim()
        val keepPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        return if (keepPlus) "+$digits" else digits
    }

    fun validateUkPhone(value: String): String? {
        val phone = sanitiseUkPhoneInput(value)
        val digitsOnly = phone.filter { it.isDigit() }
        return when {
            phone.isBlank() -> "Contact phone is required"
            phone.startsWith("+") && !phone.startsWith("+44") -> "Use a UK phone number"
            !phone.startsWith("+") && !phone.startsWith("0") -> "UK numbers should start with 0 or +44"
            digitsOnly.length !in 10..12 -> "Enter a valid UK phone number"
            else -> null
        }
    }
}

data class ValidationHint(
    val label: String,
    val passed: Boolean
)
