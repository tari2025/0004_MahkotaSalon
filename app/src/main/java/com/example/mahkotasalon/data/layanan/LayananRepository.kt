package com.example.mahkotasalon.data.layanan

import com.example.mahkotasalon.remote.ApiService
import java.util.UUID

class LayananRepository(
    private val apiService: ApiService
) {

    suspend fun getLayanan(): List<Layanan> {

        val response = apiService.getLayanan()

        if (!response.isSuccessful) {
            throw Exception(
                "Gagal mengambil layanan (${response.code()})"
            )
        }

        val data = response.body()
            ?: throw Exception("Data layanan tidak tersedia")

        return data.filter { layanan ->

            val idValid = runCatching {
                UUID.fromString(
                    layanan.id_layanan
                ).toString().equals(
                    layanan.id_layanan,
                    ignoreCase = true
                )
            }.getOrDefault(false)

            idValid &&
                    layanan.nama_layanan.isNotBlank() &&
                    layanan.harga.isFinite() &&
                    layanan.harga >= 0
        }
    }
}