package com.example.satalignsolutions.util

import android.util.Patterns

/**
 * Utility class for validating email addresses
 */
object EmailValidator {

    /**
     * Validates if the given email address is valid
     * @param email The email address to validate
     * @return true if the email is valid, false otherwise
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Validates email and returns a validation result with error message if invalid
     * @param email The email address to validate
     * @return ValidationResult containing isValid flag and optional error message
     */
    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult(false, "L'email est requis")
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> ValidationResult(false, "Format d'email invalide")
            else -> ValidationResult(true, null)
        }
    }
}

/**
 * Data class representing a validation result
 */
data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String?
)
