package com.example.mahkotasalon.data.user

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val username: String? = null,
    val no_telepon: String? = null
)

data class AuthResponse(
    val message: String,
    val access_token: String? = null,
    val refresh_token: String? = null,
    val user: User? = null
)

data class RefreshRequest(
    val refresh_token: String
)