package com.example.mahkotasalon.data.user

data class User(
    val id: String,
    val nama: String,
    val username: String? = null,
    val email: String
)