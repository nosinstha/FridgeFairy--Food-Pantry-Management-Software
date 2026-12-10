package com.softwarica.fridgefairy.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.softwarica.fridgefairy.repo.UserRepo

class ForgetPasswordViewModel(
    private val userRepo: UserRepo
) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> get() = _loading

    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {

        if (email.isBlank()) {
            callback(false, "Please enter your email address.")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email.trim())
                .matches()
        ) {
            callback(false, "Please enter a valid email address.")
            return
        }

        _loading.value = true

        userRepo.forgetPassword(email.trim()) { success, message ->

            _loading.postValue(false)

            callback(success, message)
        }
    }
}
