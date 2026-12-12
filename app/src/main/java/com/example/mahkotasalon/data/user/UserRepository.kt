package com.example.mahkotasalon.data.user

import com.example.mahkotasalon.remote.ApiClient

class UserRepository {
    private val api = ApiClient.instance

    // Fungsi login yang benar
    suspend fun login(email: String, password: String): User {
        // 1. Buat objek LoginRequest (sesuai yang diminta ApiService)
        val request = LoginRequest(email, password)

        // 2. Panggil API
        val response = api.login(request)

        // 3. Cek balasan
        if (response.isSuccessful) {
            // response.body() adalah AuthResponse. Ambil data user-nya.
            val authResponse = response.body()

            // Jika user ada, kembalikan. Jika tidak, lempar error.
            return authResponse?.user ?: throw Exception("User tidak ditemukan di response")
        } else {
            throw Exception("Login Gagal: ${response.message()}")
        }
    }
}