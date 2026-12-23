package com.example.data.remote

object SharedRoomModeration {
    const val MIN_LENGTH = 10
    const val MAX_LENGTH = 500

    private val blockedTerms = listOf(
        "insult",
        "hate",
        "spam",
        "http://",
        "https://",
        "follow me",
        "subscribe",
        "dm me",
        "sex",
        "porn"
    )

    sealed interface ValidationResult {
        data object Valid : ValidationResult
        data class Invalid(val reason: String) : ValidationResult
    }

    const val CALM_REJECTION_MESSAGE = "This thought does not belong in the quiet room."

    fun validate(rawText: String): ValidationResult {
        val text = rawText.trim()
        if (text.length < MIN_LENGTH || text.length > MAX_LENGTH) {
            return ValidationResult.Invalid(CALM_REJECTION_MESSAGE)
        }
        val lower = text.lowercase()
        val hit = blockedTerms.firstOrNull { lower.contains(it) }
        if (hit != null) {
            return ValidationResult.Invalid(CALM_REJECTION_MESSAGE)
        }
        return ValidationResult.Valid
    }
}
