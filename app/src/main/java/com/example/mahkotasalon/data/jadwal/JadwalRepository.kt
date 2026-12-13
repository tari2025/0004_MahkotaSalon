package com.example.mahkotasalon.data.jadwal

import com.example.mahkotasalon.remote.ApiService
import com.example.mahkotasalon.data.keranjang.TambahKeranjangRequest
import com.example.mahkotasalon.utils.Validasi
import org.json.JSONObject

class JadwalRepository(
    private val apiService: ApiService
) {

    suspend fun getJadwal(): List<Jadwal> {

        val response = apiService.getJadwal()

        if (!response.isSuccessful) {

            throw Exception(
                when (response.code()) {
                    401 -> "Sesi berakhir. Silakan login kembali"
                    403 -> "Akses ditolak"
                    else -> "Gagal mengambil jadwal"
                }
            )
        }

        val data = response.body()
            ?: throw Exception("Data jadwal tidak tersedia")

        return data.filter { jadwal ->

            Validasi.uuid(jadwal.id_jadwal) &&

                    Validasi.rentangJamValid(
                        jadwal.tanggal,
                        jadwal.jam_mulai,
                        jadwal.jam_selesai
                    ) &&

                    Validasi.jadwalBelumLewat(
                        jadwal.tanggal,
                        jadwal.jam_mulai
                    ) &&

                    jadwal.kuota >= 0

        }.distinctBy {
            it.id_jadwal
        }.sortedWith(
            compareBy<Jadwal> {
                it.tanggal
            }.thenBy {
                it.jam_mulai
            }
        )
    }

    suspend fun tambahKeranjang(
        idLayanan: String,
        idJadwal: String
    ): String {

        require(Validasi.uuid(idLayanan)) {
            "ID layanan tidak valid"
        }

        require(Validasi.uuid(idJadwal)) {
            "ID jadwal tidak valid"
        }

        val response = apiService.tambahKeranjang(
            TambahKeranjangRequest(
                id_layanan = idLayanan,
                id_jadwal = idJadwal
            )
        )

        if (!response.isSuccessful) {

            val pesanBackend = runCatching {

                JSONObject(
                    response.errorBody()?.string()
                        ?: "{}"
                ).optString("message")

            }.getOrNull()

            throw Exception(

                when (response.code()) {

                    401 ->
                        "Sesi berakhir. Silakan login kembali"

                    403 ->
                        "Akses ditolak"

                    400, 404, 409 ->
                        pesanBackend
                            ?.takeIf { it.isNotBlank() }
                            ?: "Layanan atau jadwal tidak valid"

                    else ->
                        "Gagal menambahkan layanan ke keranjang"
                }
            )
        }

        return response.body()?.message
            ?.takeIf { it.isNotBlank() }
            ?: "Layanan berhasil ditambahkan"
    }
}