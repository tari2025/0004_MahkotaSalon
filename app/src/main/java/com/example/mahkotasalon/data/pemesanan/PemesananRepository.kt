
package com.example.mahkotasalon.data.pemesanan

import com.example.mahkotasalon.remote.ApiService
import com.example.mahkotasalon.utils.Validasi

import retrofit2.Response
import org.json.JSONObject

class PemesananRepository(
    private val apiService: ApiService
) {

    // =====================================
    // CHECKOUT / BUAT PEMESANAN
    // =====================================

    suspend fun checkout(): PemesananResponse {

        val response = apiService.buatPemesanan(
            PemesananRequest()
        )

        periksaResponse(response)

        val hasil = response.body()
            ?: throw Exception(
                "Respons pemesanan tidak tersedia"
            )

        require(hasil.data.isNotEmpty()) {
            "Data hasil pemesanan tidak tersedia"
        }

        require(
            hasil.jumlah_pemesanan == hasil.data.size
        ) {
            "Respons pemesanan tidak lengkap. " +
                    "Silakan periksa riwayat pemesanan."
        }

        hasil.data.forEach { pemesanan ->
            validasiPemesanan(pemesanan)
        }

        return hasil
    }

    // =====================================
    // DETAIL PEMESANAN
    // =====================================

    suspend fun getDetailPemesanan(
        kode: String
    ): Pemesanan {

        val kodeBersih = kode.trim()

        validasiKode(kodeBersih)

        val response =
            apiService.getDetailPemesanan(kodeBersih)

        periksaResponse(response)

        val data = response.body()
            ?: throw Exception(
                "Pemesanan tidak ditemukan"
            )

        validasiPemesanan(data)

        return data
    }

    // =====================================
    // STATUS PEMESANAN
    // =====================================

    suspend fun getStatusPesanan(
        kode: String
    ): Pemesanan {

        val kodeBersih = kode.trim()

        validasiKode(kodeBersih)

        val response =
            apiService.getStatusPesanan(kodeBersih)

        periksaResponse(response)

        val data = response.body()
            ?: throw Exception(
                "Status pemesanan tidak ditemukan"
            )

        validasiPemesanan(data)

        return data
    }

    // =====================================
    // RIWAYAT PEMESANAN
    // =====================================

    suspend fun getRiwayat(): List<Pemesanan> {

        val response =
            apiService.getRiwayat()

        periksaResponse(response)

        val data = response.body()
            ?: throw Exception(
                "Data riwayat tidak tersedia"
            )

        data.forEach { pemesanan ->
            validasiPemesanan(pemesanan)
        }

        return data
    }

    // =====================================
    // EDIT PEMESANAN
    // =====================================

    suspend fun editPemesanan(
        pemesanan: Pemesanan,
        idJadwal: String,
        daftarLayanan: List<String>,
        catatan: String?
    ): String {

        require(
            Validasi.uuid(pemesanan.id_pemesanan)
        ) {
            "ID pemesanan tidak valid"
        }

        require(
            pemesanan.status.equals(
                "Menunggu",
                ignoreCase = true
            )
        ) {
            "Hanya pemesanan berstatus Menunggu " +
                    "yang dapat diedit"
        }

        require(Validasi.uuid(idJadwal)) {
            "ID jadwal tidak valid"
        }

        require(daftarLayanan.isNotEmpty()) {
            "Minimal pilih satu layanan"
        }

        require(
            daftarLayanan.all {
                Validasi.uuid(it)
            }
        ) {
            "Terdapat ID layanan tidak valid"
        }

        require(
            daftarLayanan.distinct().size ==
                    daftarLayanan.size
        ) {
            "Layanan tidak boleh duplikat"
        }

        val response = apiService.editPemesanan(
            id = pemesanan.id_pemesanan,
            request = EditPemesananRequest(
                id_jadwal = idJadwal,
                id_layanan = daftarLayanan,
                catatan = catatan
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
            )
        )

        periksaResponse(response)

        return response.body()?.message
            ?.takeIf { it.isNotBlank() }
            ?: "Pemesanan berhasil diperbarui"
    }

    // =====================================
    // BATAL PEMESANAN
    // =====================================

    suspend fun batalkanPemesanan(
        pemesanan: Pemesanan
    ): String {

        require(
            Validasi.uuid(pemesanan.id_pemesanan)
        ) {
            "ID pemesanan tidak valid"
        }

        require(
            pemesanan.status.equals(
                "Menunggu",
                ignoreCase = true
            )
        ) {
            "Pemesanan tidak dapat dibatalkan"
        }

        val response =
            apiService.batalkanPemesanan(
                pemesanan.id_pemesanan
            )

        periksaResponse(response)

        return response.body()?.message
            ?.takeIf { it.isNotBlank() }
            ?: "Pemesanan berhasil dibatalkan"
    }

    // =====================================
    // VALIDASI KODE PEMESANAN
    // =====================================

    private fun validasiKode(kode: String) {

        require(kode.isNotBlank()) {
            "Kode pemesanan wajib diisi"
        }

        require(kode.length <= 20) {
            "Kode pemesanan tidak valid"
        }

        require(
            kode.matches(
                Regex("^[a-zA-Z0-9-]+$")
            )
        ) {
            "Format kode pemesanan tidak valid"
        }
    }

    // =====================================
    // VALIDASI DATA PEMESANAN
    // =====================================

    private fun validasiPemesanan(
        pemesanan: Pemesanan
    ) {

        require(
            Validasi.uuid(pemesanan.id_pemesanan)
        ) {
            "ID pemesanan tidak valid. Periksa pemetaan id_pemesanan dari API."
        }

        require(
            pemesanan.kode_pemesanan.isNotBlank() &&
                    pemesanan.kode_pemesanan.length <= 20
        ) {
            "Kode pemesanan tidak valid"
        }

        require(
            Validasi.uuid(pemesanan.id_jadwal)
        ) {
            "ID jadwal tidak valid"
        }

        require(
            Validasi.harga(pemesanan.total_harga)
        ) {
            "Total harga tidak valid"
        }

        val statusValid = listOf(
            "Menunggu",
            "Dikonfirmasi",
            "Selesai",
            "Dibatalkan"
        )

        require(
            statusValid.any {
                it.equals(
                    pemesanan.status,
                    ignoreCase = true
                )
            }
        ) {
            "Status pemesanan tidak valid"
        }
    }

    // =====================================
    // VALIDASI RESPONSE API
    // =====================================

    private fun periksaResponse(
        response: Response<*>
    ) {

        if (response.isSuccessful) {
            return
        }

        val pesanBackend = runCatching {

            val errorJson = JSONObject(
                response.errorBody()?.string()
                    ?: "{}"
            )

            errorJson.optString("message")
                .takeIf { it.isNotBlank() }

        }.getOrNull()

        val pesan = when (response.code()) {

            400 -> pesanBackend
                ?: "Data pemesanan tidak valid"

            401 ->
                "Sesi berakhir. Silakan login kembali"

            403 ->
                "Anda tidak memiliki akses"

            404 ->
                "Pemesanan tidak ditemukan"

            409 -> pesanBackend
                ?: "Jadwal tidak tersedia atau terjadi konflik"

            422 -> pesanBackend
                ?: "Data tidak memenuhi validasi"

            500 ->
                "Terjadi kesalahan pada server"

            else ->
                pesanBackend
                    ?: "Terjadi kesalahan. Kode: ${response.code()}"
        }

        throw Exception(pesan)
    }
}
