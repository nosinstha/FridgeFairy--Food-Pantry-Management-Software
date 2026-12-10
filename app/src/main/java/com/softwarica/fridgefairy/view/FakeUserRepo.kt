package com.softwarica.fridgefairy.view

import com.softwarica.fridgefairy.model.UserModel
import com.softwarica.fridgefairy.repo.UserRepo

class FakeUserRepo : UserRepo {
    override fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {}
    override fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {}
    override fun addUserToDatabase(id: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
    override fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
    override fun deleteUser(userId: String, callback: (Boolean, String) -> Unit) {}
    override fun getUserById(id: String, callback: (Boolean, String, UserModel?) -> Unit) {}
    override fun getAllUser(callback: (Boolean, String, List<UserModel>?) -> Unit) {}
    override fun logout(callback: (Boolean, String) -> Unit) {}
    override fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {}
}