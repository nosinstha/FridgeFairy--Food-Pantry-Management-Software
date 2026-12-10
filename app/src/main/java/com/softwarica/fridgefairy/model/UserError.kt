package com.softwarica.fridgefairy.model

sealed class UserError(val message: String) {

    data object EmptyName :
        UserError("Name is required.")

    data object EmptyEmail :
        UserError("Email is required.")

    data object InvalidEmail :
        UserError("Please enter a valid email address.")

    data object EmptyPassword :
        UserError("Password is required.")

    data object WeakPassword :
        UserError("Password must be at least 6 characters.")

    data object EmailAlreadyExists :
        UserError("This email is already registered.")

    data object InvalidCredentials :
        UserError("Invalid email or password.")

    data object NetworkError :
        UserError("Please check your internet connection.")

    data object UserNotFound :
        UserError("User account not found.")

    data object UnknownError :
        UserError("Something went wrong. Please try again.")
}