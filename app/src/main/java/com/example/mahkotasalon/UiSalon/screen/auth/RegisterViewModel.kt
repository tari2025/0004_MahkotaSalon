package com.example.mahkotasalon.uiSalon.screen.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.user.RegisterRequest
import com.example.mahkotasalon.remote.ApiClient
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    var nama by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)

    fun register() {
        if (nama.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Semua kolom harus diisi"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val request = RegisterRequest(nama, email, password)
                val response = ApiClient.instance.register(request)

                if (response.isSuccessful) {
                    isSuccess = true
                } else {
                    errorMessage = "Registrasi gagal: Email mungkin sudah terdaftar"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}