package com.example.mahkotasalon.uiSalon.screen.checkout

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.keranjang.Keranjang
import com.example.mahkotasalon.data.keranjang.KeranjangRepository
import com.example.mahkotasalon.data.pemesanan.Pemesanan
import com.example.mahkotasalon.data.pemesanan.PemesananRepository
import com.example.mahkotasalon.remote.ApiClient
import com.example.mahkotasalon.utils.Validasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class CheckoutViewModel : ViewModel() {

    private val keranjangRepository =
        KeranjangRepository(ApiClient.instance)

    private val pemesananRepository =
        PemesananRepository(ApiClient.instance)

    var daftarKeranjang by mutableStateOf<List<Keranjang>>(
        emptyList()
    )
        private set

    var hasilPemesanan by mutableStateOf<List<Pemesanan>>(
        emptyList()
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isProcessing by mutableStateOf(false)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    var dataSiap by mutableStateOf(false)
        private set

    var perluPeriksaRiwayat by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    val totalHarga: Double
        get() = daftarKeranjang.sumOf {
            it.harga
        }

    val jumlahLayanan: Int
        get() = daftarKeranjang.size

    init {
        ambilKeranjang()
    }

    fun ambilKeranjang() {

        if (
            isLoading ||
            isProcessing ||
            isSuccess ||
            perluPeriksaRiwayat
        ) return

        isLoading = true
        dataSiap = false
        errorMessage = ""

        viewModelScope.launch {

            try {

                daftarKeranjang =
                    keranjangRepository.getKeranjang()

                dataSiap = true

                if (daftarKeranjang.isEmpty()) {

                    errorMessage =
                        "Keranjang masih kosong"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal mengambil keranjang"

            } finally {

                isLoading = false
            }
        }
    }

    private fun validasiCheckout(): Boolean {

        if (!dataSiap) {

            errorMessage =
                "Data keranjang belum siap"

            return false
        }

        if (daftarKeranjang.isEmpty()) {

            errorMessage =
                "Keranjang tidak boleh kosong"

            return false
        }

        if (
            daftarKeranjang.distinctBy {
                it.id_layanan
            }.size != daftarKeranjang.size
        ) {

            errorMessage =
                "Terdapat layanan duplikat"

            return false
        }

        for (item in daftarKeranjang) {

            if (
                !Validasi.uuid(item.id_keranjang) ||
                !Validasi.uuid(item.id_layanan) ||
                !Validasi.uuid(item.id_jadwal)
            ) {

                errorMessage =
                    "Data layanan atau jadwal tidak valid"

                return false
            }

            if (!Validasi.harga(item.harga)) {

                errorMessage =
                    "Harga layanan tidak valid"

                return false
            }

            if (!Validasi.rentangJamValid(
                    item.tanggal,
                    item.jam_mulai,
                    item.jam_selesai
                )
            ) {

                errorMessage =
                    "Rentang jam tidak valid"

                return false
            }

            if (!Validasi.jadwalBelumLewat(
                    item.tanggal,
                    item.jam_mulai
                )
            ) {

                errorMessage =
                    "Jadwal ${item.nama_layanan} sudah lewat"

                return false
            }
        }

        if (!Validasi.harga(totalHarga)) {

            errorMessage =
                "Total harga tidak valid"

            return false
        }

        return true
    }

    fun checkout() {

        if (
            isLoading ||
            isProcessing ||
            isSuccess ||
            perluPeriksaRiwayat
        ) return

        errorMessage = ""

        if (!validasiCheckout()) return

        isProcessing = true

        viewModelScope.launch {

            try {

                val hasil =
                    pemesananRepository.checkout()

                hasilPemesanan = hasil.data

                daftarKeranjang = emptyList()

                isSuccess = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                perluPeriksaRiwayat = true

                errorMessage =
                    "Koneksi terputus saat checkout. " +
                            "Periksa riwayat sebelum memesan kembali."

            } catch (e: Exception) {

                perluPeriksaRiwayat = true

                errorMessage =
                    (e.message ?: "Checkout gagal") +
                            ". Periksa riwayat sebelum mencoba kembali."

            } finally {

                isProcessing = false
            }
        }
    }
}