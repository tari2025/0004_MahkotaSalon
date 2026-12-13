package com.example.mahkotasalon.data.user

import com.example.mahkotasalon.remote.ApiClient
import java.lang.Exception

class UserRepository {

    private val apiService
        get() = ApiClient.instance

    suspend fun login(
        email: String,
        password: String
    ): AuthResponse {

        val response = apiService.login(
            LoginRequest(
                email = email.trim(),
                password = password
            )
        )

        if (!response.isSuccessful) {
            throw Exception("Login gagal")
        }

        return response.body()
            ?: throw Exception("Respons login kosong")
    }

    suspend fun register(
        request: RegisterRequest
    ): AuthResponse {

        val response = apiService.register(request)

        if (!response.isSuccessful) {
            throw Exception("Registrasi gagal")
        }

        return response.body()
            ?: throw Exception("Respons registrasi kosong")
    }

    suspend fun refresh(
        refreshToken: String
    ): AuthResponse {

        val response = apiService.refresh(
            RefreshRequest(
                refresh_token = refreshToken
            )
        )

        if (!response.isSuccessful) {
            throw Exception("Gagal memperbarui token")
        }

        return response.body()
            ?: throw Exception("Respons token kosong")
    }

    suspend fun logout(
        refreshToken: String
    ): Boolean {

        val response = apiService.logout(
            RefreshRequest(
                refresh_token = refreshToken
            )
        )

        return response.isSuccessful
    }
}