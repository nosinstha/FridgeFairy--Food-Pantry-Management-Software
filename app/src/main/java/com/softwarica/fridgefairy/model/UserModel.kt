package com.softwarica.fridgefairy.model

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val gender: String = "",
    val age: String = "",
    val email: String = "",
    val profileImage: String = ""
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "uid" to uid,
            "name" to name,
            "gender" to gender,
            "age" to age,
            "email" to email,
            "profileImage" to profileImage
        )
    }
}
