package com.example.mahkotasalon.data.keranjang

import com.example.mahkotasalon.remote.ApiService
import com.example.mahkotasalon.utils.Validasi
import org.json.JSONObject
import retrofit2.Response

class KeranjangRepository(
    private val apiService: ApiService
) {

    suspend fun getKeranjang(): List<Keranjang> {

        val response = apiService.getKeranjang()

        periksaResponse(response)

        val body = response.body()
            ?: throw Exception(
                "Data keranjang tidak tersedia"
            )

        val data = body.data

        if (data.any { item ->

                !Validasi.uuid(item.id_keranjang) ||
                        !Validasi.uuid(item.id_layanan) ||
                        !Validasi.uuid(item.id_jadwal) ||
                        item.nama_layanan.isBlank() ||
                        !Validasi.harga(item.harga)

            }) {

            throw Exception(
                "Terdapat data keranjang yang tidak valid"
            )
        }

        if (
            data.distinctBy {
                it.id_layanan to it.id_jadwal
            }.size != data.size
        ) {

            throw Exception(
                "Terdapat layanan duplikat dalam keranjang"
            )
        }

        return data
    }

    suspend fun hapusKeranjang(
        idKeranjang: String
    ) {

        require(Validasi.uuid(idKeranjang)) {
            "ID keranjang tidak valid"
        }

        val response =
            apiService.hapusKeranjang(idKeranjang)

        periksaResponse(response)
    }

    private fun periksaResponse(
        response: Response<*>
    ) {

        if (response.isSuccessful) return

        val pesanBackend = runCatching {

            JSONObject(
                response.errorBody()?.string()
                    ?: "{}"
            ).optString("message")

        }.getOrNull()

        val pesan = when (response.code()) {

            400 -> pesanBackend
                ?.takeIf { it.isNotBlank() }
                ?: "Data tidak valid"

            401 ->
                "Sesi berakhir. Silakan login kembali"

            403 ->
                "Akses ditolak"

            404 ->
                "Data tidak ditemukan"

            409 -> pesanBackend
                ?.takeIf { it.isNotBlank() }
                ?: "Terjadi konflik data"

            else ->
                "Terjadi kesalahan pada server"
        }

        throw Exception(pesan)
    }
}