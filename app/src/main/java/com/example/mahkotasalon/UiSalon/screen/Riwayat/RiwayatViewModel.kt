package com.example.mahkotasalon.uiSalon.screen.riwayat

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.pemesanan.Pemesanan
import com.example.mahkotasalon.data.pemesanan.PemesananRepository
import com.example.mahkotasalon.remote.ApiClient
import com.example.mahkotasalon.utils.Validasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class RiwayatViewModel : ViewModel() {

    private val repository =
        PemesananRepository(ApiClient.instance)

    private var semuaPemesanan by mutableStateOf<List<Pemesanan>>(
        emptyList()
    )

    var daftarRiwayat by mutableStateOf<List<Pemesanan>>(
        emptyList()
    )
        private set

    var pencarian by mutableStateOf("")
        private set

    var tanggal by mutableStateOf("")
        private set

    var statusDipilih by mutableStateOf("Semua")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    val daftarStatus = listOf(
        "Semua",
        "Menunggu",
        "Dikonfirmasi",
        "Selesai",
        "Dibatalkan"
    )

    fun ambilRiwayat() {

        if (isLoading) return

        isLoading = true
        errorMessage = ""

        viewModelScope.launch {

            try {

                semuaPemesanan =
                    repository.getRiwayat()

                filterRiwayat()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    e.message ?: "Gagal mengambil riwayat"

            } finally {

                isLoading = false
            }
        }
    }

    fun ubahPencarian(value: String) {

        pencarian = value

        filterRiwayat()
    }

    fun ubahTanggal(value: String) {

        tanggal = value

        filterRiwayat()
    }

    fun ubahStatus(value: String) {

        if (value !in daftarStatus) {

            errorMessage = "Status tidak valid"

            return
        }

        statusDipilih = value

        filterRiwayat()
    }

    fun filterRiwayat() {

        errorMessage = ""

        val kode = pencarian.trim()
        val tanggalBersih = tanggal.trim()

        if (kode.length > 20) {

            errorMessage =
                "Kode pemesanan maksimal 20 karakter"

            daftarRiwayat = emptyList()

            return
        }

        if (
            kode.isNotEmpty() &&
            !kode.matches(Regex("^[a-zA-Z0-9-]+$"))
        ) {

            errorMessage =
                "Format kode pemesanan tidak valid"

            daftarRiwayat = emptyList()

            return
        }

        if (
            tanggalBersih.isNotEmpty() &&
            !Validasi.tanggal(tanggalBersih)
        ) {

            errorMessage =
                "Gunakan format tanggal YYYY-MM-DD"

            daftarRiwayat = emptyList()

            return
        }

        daftarRiwayat = semuaPemesanan.filter { item ->

            val cocokKode =
                kode.isBlank() ||
                        item.kode_pemesanan.contains(
                            kode,
                            ignoreCase = true
                        )

            val cocokTanggal =
                tanggalBersih.isBlank() ||
                        item.tanggal.substringBefore("T") ==
                        tanggalBersih

            val cocokStatus =
                statusDipilih == "Semua" ||
                        item.status.equals(
                            statusDipilih,
                            ignoreCase = true
                        )

            cocokKode &&
                    cocokTanggal &&
                    cocokStatus

        }.sortedByDescending {
            it.created_at.orEmpty()
        }
    }

    fun resetFilter() {

        pencarian = ""
        tanggal = ""
        statusDipilih = "Semua"

        filterRiwayat()
    }
}