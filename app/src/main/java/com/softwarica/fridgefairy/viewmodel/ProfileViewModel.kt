package com.softwarica.fridgefairy.viewmodel

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.softwarica.fridgefairy.model.UserModel
import com.softwarica.fridgefairy.repo.ProfileRepo
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileViewModel(private val repo: ProfileRepo) : ViewModel() {

    private val maxSize = 320

    private val _profile = MutableLiveData<UserModel?>()
    val profile: LiveData<UserModel?> = _profile

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _newImage = MutableLiveData<String?>()
    val newImage: LiveData<String?> = _newImage

    fun loadProfile(onError: (String) -> Unit) {
        _loading.value = true
        repo.getProfile { success, message, user ->
            _loading.value = false
            if (success) _profile.value = user else onError(message)
        }
    }

    fun selectImage(resolver: ContentResolver, uri: Uri, onError: (String) -> Unit) {
        viewModelScope.launch {
            val encoded = withContext(Dispatchers.IO) { encodeImage(resolver, uri) }
            if (encoded != null) _newImage.value = encoded
            else onError("Could not read that picture")
        }
    }

    fun updateProfile(
        name: String,
        age: String,
        gender: String,
        callback: (Boolean, String) -> Unit
    ) {
        val current = _profile.value ?: return
        val image = _newImage.value ?: current.profileImage

        _loading.value = true
        repo.updateProfile(name, age, gender, image) { success, message ->
            _loading.value = false
            if (success) {
                _profile.value = current.copy(
                    name = name, age = age, gender = gender, profileImage = image
                )
                _newImage.value = null
            }
            callback(success, message)
        }
    }

    fun logout() = repo.logout()

    private fun encodeImage(resolver: ContentResolver, uri: Uri): String? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSize * 2) sample *= 2

        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null


        val rotation = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        val scale = minOf(1f, maxSize.toFloat() / maxOf(decoded.width, decoded.height))
        val matrix = Matrix().apply {
            postScale(scale, scale)
            postRotate(rotation)
        }
        val result = Bitmap.createBitmap(
            decoded, 0, 0, decoded.width, decoded.height, matrix, true
        )

        val output = ByteArrayOutputStream()
        result.compress(Bitmap.CompressFormat.JPEG, 80, output)
        Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()
}

class ProfileViewModelFactory(private val repo: ProfileRepo) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProfileViewModel(repo) as T
    }
}