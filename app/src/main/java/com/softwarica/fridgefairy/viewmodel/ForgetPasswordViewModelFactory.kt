package com.softwarica.fridgefairy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.softwarica.fridgefairy.repo.UserRepo

class ForgetPasswordViewModelFactory(
    private val repo: UserRepo
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                ForgetPasswordViewModel::class.java
            )
        ) {
            return ForgetPasswordViewModel(repo) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}