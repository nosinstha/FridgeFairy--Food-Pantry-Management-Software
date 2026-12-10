package com.softwarica.fridgefairy.repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.softwarica.fridgefairy.model.UserModel

class ProfileRepoImpl : ProfileRepo {

    private val auth = FirebaseAuth.getInstance()

    private val usersRef = FirebaseDatabase.getInstance().getReference("users")

    override fun getProfile(callback: (Boolean, String, UserModel?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            callback(false, "Please log in again", null)
            return
        }
        usersRef.child(user.uid).get()
            .addOnSuccessListener { snapshot ->
                val saved = snapshot.getValue(UserModel::class.java) ?: UserModel()
                val profile = saved.copy(uid = user.uid, email = user.email.orEmpty())
                callback(true, "Profile loaded", profile)
            }
            .addOnFailureListener { error ->
                callback(false, error.message ?: "Could not load profile", null)
            }
    }

    override fun updateProfile(
        name: String,
        age: String,
        gender: String,
        profileImage: String,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(false, "Please log in again")
            return
        }
        val changes = mapOf<String, Any>(
            "name" to name,
            "age" to age,
            "gender" to gender,
            "profileImage" to profileImage
        )

        usersRef.child(uid).updateChildren(changes)
            .addOnSuccessListener { callback(true, "Profile saved") }
            .addOnFailureListener { error ->
                callback(false, error.message ?: "Could not save profile")
            }
    }

    override fun logout() {
        auth.signOut()
    }
}
