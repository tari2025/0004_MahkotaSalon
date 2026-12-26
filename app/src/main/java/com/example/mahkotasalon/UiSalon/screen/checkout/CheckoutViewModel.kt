
package com.example.mahkotasalon.uiSalon.screen.checkout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    // =========================
    // REPOSITORY
    // =========================

    private val keranjangRepository =
        KeranjangRepository(ApiClient.instance)

    private val pemesananRepository =
        PemesananRepository(ApiClient.instance)


    // =========================
    // STATE KERANJANG
    // =========================

    var daftarKeranjang by mutableStateOf<List<Keranjang>>(
        emptyList()
    )
        private set

    var dataSiap by mutableStateOf(false)
        private set


    // =========================
    // STATE PEMESANAN
    // =========================

    var hasilPemesanan by mutableStateOf<List<Pemesanan>>(
        emptyList()
    )
        private set

    var isSuccess by mutableStateOf(false)
        private set

    var perluPeriksaRiwayat by mutableStateOf(false)
        private set


    // =========================
    // STATE LOADING
    // =========================

    var isLoading by mutableStateOf(false)
        private set

    var isProcessing by mutableStateOf(false)
        private set


    // =========================
    // PESAN
    // =========================

    var errorMessage by mutableStateOf("")
        private set


    // =========================
    // TOTAL
    // =========================

    val totalHarga: Double
        get() = daftarKeranjang.sumOf {
            it.harga
        }

    val jumlahLayanan: Int
        get() = daftarKeranjang.size


    // =========================
    // INIT
    // =========================

    init {
        ambilKeranjang()
    }


    // =========================
    // AMBIL KERANJANG
    // =========================

    fun ambilKeranjang() {

        if (
            isLoading ||
            isProcessing ||
            isSuccess ||
            perluPeriksaRiwayat
        ) {
            return
        }

        viewModelScope.launch {

            isLoading = true
            dataSiap = false
            errorMessage = ""

            try {

                val hasil =
                    keranjangRepository.getKeranjang()

                daftarKeranjang = hasil

                dataSiap = true

                if (hasil.isEmpty()) {

                    errorMessage =
                        "Keranjang masih kosong"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                dataSiap = false

                errorMessage =
                    "Gagal terhubung ke server. Periksa koneksi internet."

            } catch (e: Exception) {

                dataSiap = false

                errorMessage =
                    e.message
                        ?: "Gagal mengambil data keranjang."

            } finally {

                isLoading = false
            }
        }
    }


    // =========================
    // VALIDASI CHECKOUT
    // =========================

    private fun validasiCheckout(): Boolean {

        if (!dataSiap) {

            errorMessage =
                "Data keranjang belum siap. Silakan muat ulang."

            return false
        }

        if (daftarKeranjang.isEmpty()) {

            errorMessage =
                "Keranjang masih kosong."

            return false
        }

        // Memastikan tidak ada layanan duplikat.

        if (
            daftarKeranjang
                .distinctBy { it.id_layanan to it.id_jadwal }
                .size != daftarKeranjang.size
        ) {

            errorMessage =
                "Terdapat layanan duplikat di keranjang."

            return false
        }

        // Validasi setiap layanan.

        for (item in daftarKeranjang) {

            if (
                !Validasi.uuid(item.id_keranjang) ||
                !Validasi.uuid(item.id_layanan) ||
                !Validasi.uuid(item.id_jadwal)
            ) {

                errorMessage =
                    "Data layanan atau jadwal tidak valid."

                return false
            }

            if (!Validasi.harga(item.harga)) {

                errorMessage =
                    "Harga layanan ${item.nama_layanan} tidak valid."

                return false
            }

            if (
                !Validasi.rentangJamValid(
                    item.tanggal,
                    item.jam_mulai,
                    item.jam_selesai
                )
            ) {

                errorMessage =
                    "Rentang jam ${item.nama_layanan} tidak valid."

                return false
            }

            if (
                !Validasi.jadwalBelumLewat(
                    item.tanggal,
                    item.jam_mulai
                )
            ) {

                errorMessage =
                    "Jadwal ${item.nama_layanan} sudah lewat. " +
                            "Silakan pilih jadwal lain."

                return false
            }
        }

        // Validasi total harga.

        if (!Validasi.harga(totalHarga)) {

            errorMessage =
                "Total harga pemesanan tidak valid."

            return false
        }

        return true
    }


    // =========================
    // CHECKOUT
    // =========================

    fun checkout() {

        // Mencegah pengiriman pesanan berulang.

        if (
            isLoading ||
            isProcessing ||
            isSuccess ||
            perluPeriksaRiwayat
        ) {
            return
        }

        errorMessage = ""

        if (!validasiCheckout()) {
            return
        }

        viewModelScope.launch {

            isProcessing = true

            try {

                // Memanggil repository checkout.

                val hasil =
                    pemesananRepository.checkout()

                // Memastikan hasil pemesanan tersedia.

                if (hasil.data.isEmpty()) {

                    perluPeriksaRiwayat = true

                    errorMessage =
                        "Respons pemesanan kosong. " +
                                "Silakan periksa riwayat pemesanan."

                    return@launch
                }

                // Menyimpan hasil pemesanan.

                hasilPemesanan = hasil.data

                // Keranjang dikosongkan pada tampilan lokal.
                // Penghapusan sebenarnya mengikuti transaksi backend.

                daftarKeranjang = emptyList()

                dataSiap = true

                isSuccess = true

                errorMessage = ""

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                // Jangan langsung mengirim ulang.
                // Periksa riwayat terlebih dahulu.

                perluPeriksaRiwayat = true

                errorMessage =
                    "Koneksi terputus saat checkout. " +
                            "Periksa riwayat pemesanan sebelum mencoba kembali."

            } catch (e: Exception) {

                // Status transaksi mungkin tidak diketahui.
                // Hindari pengiriman pesanan ganda.

                perluPeriksaRiwayat = true

                errorMessage =
                    (e.message ?: "Checkout gagal") +
                            ". Periksa riwayat pemesanan terlebih dahulu."

            } finally {

                isProcessing = false
            }
        }
    }


    // =========================
    // HAPUS PESAN
    // =========================

    fun hapusPesan() {
        errorMessage = ""
    }


    // =========================
    // RESET STATUS PEMESANAN
    // =========================

    fun resetStatus() {

        if (isProcessing) return

        hasilPemesanan = emptyList()

        isSuccess = false

        perluPeriksaRiwayat = false

        errorMessage = ""

        dataSiap = false

        daftarKeranjang = emptyList()
    }
}
