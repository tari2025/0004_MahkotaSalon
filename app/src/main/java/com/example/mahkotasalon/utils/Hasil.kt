package com.example.mahkotasalon.utils

sealed class Hasil<out T> {

    data class Sukses<T>(
        val data: T
    ) : Hasil<T>()

    data class Gagal(
        val pesan: String
    ) : Hasil<Nothing>()

    object Loading : Hasil<Nothing>()
}