package com.softwarica.fridgefairy.model

data class UserModel(
    // Input fields
    val name: String = "",
    val gender: String = "",
    val age: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,

    // Field-level errors
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,

    // auth errors
    val authError: String? = null,
    val generalError: String? = null,

    // UI state
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false
) {
    val isNameError: Boolean get() = nameError != null
    val isEmailError: Boolean get() = emailError != null || authError != null
    val isPasswordError: Boolean get() = passwordError != null || authError != null


    fun toMap(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "gender" to gender,
            "age" to age,
            "email" to email
        )
    }
}