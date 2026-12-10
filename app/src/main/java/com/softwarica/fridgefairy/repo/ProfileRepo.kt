package com.softwarica.fridgefairy.repo

import com.softwarica.fridgefairy.model.UserModel

interface ProfileRepo {

    fun getProfile(callback: (Boolean, String, UserModel?) -> Unit)

    fun updateProfile(
        name: String,
        age: String,
        gender: String,
        profileImage: String,
        callback: (Boolean, String) -> Unit
    )

    fun logout()
}
