package com.softwarica.fridgefairy.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.softwarica.fridgefairy.model.UserModel
import com.softwarica.fridgefairy.repo.UserRepo

class UserViewModel(private val userRepo: UserRepo) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _users = MutableLiveData<UserModel?>()
    val users: LiveData<UserModel?> get() = _users

    private val _allUsers = MutableLiveData<List<UserModel>?>()
    val allUsers: LiveData<List<UserModel>?> get() = _allUsers

    // authentication
    fun login(
        email: String, password: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.login(email, password) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun register(
        email: String, password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.register(email, password) { success, msg, userId ->
            _loading.postValue(false)
            callback(success, msg, userId)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        userRepo.logout(callback)
    }

    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.forgetPassword(email) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    // database
    fun addUserToDatabase(
        id: String, model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.addUserToDatabase(id, model) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun editProfile(
        userId: String, model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.editProfile(userId, model) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun deleteUser(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        userRepo.deleteUser(userId) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun getUserById(id: String) {
        _loading.postValue(true)
        userRepo.getUserById(id) { _, _, user ->
            _loading.postValue(false)
            _users.postValue(user)
        }
    }

    fun getAllUser() {
        _loading.postValue(true)
        userRepo.getAllUser { _, _, list ->
            _loading.postValue(false)
            _allUsers.postValue(list)
        }
    }
}