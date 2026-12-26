package com.example.mahkotasalon.uiSalon.screen.keranjang

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.keranjang.Keranjang
import com.example.mahkotasalon.data.keranjang.KeranjangRepository
import com.example.mahkotasalon.remote.ApiClient
import com.example.mahkotasalon.utils.Validasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class KeranjangViewModel : ViewModel() {

    private val repository =
        KeranjangRepository(ApiClient.instance)

    var daftarKeranjang by mutableStateOf<List<Keranjang>>(
        emptyList()
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isProcessing by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    var successMessage by mutableStateOf("")
        private set

    val jumlahLayanan: Int
        get() = daftarKeranjang.size

    val totalHarga: Double
        get() = daftarKeranjang.sumOf {
            it.harga
        }

    init {
        ambilKeranjang()
    }

    fun ambilKeranjang() {

        if (isLoading || isProcessing) return

        isLoading = true
        errorMessage = ""

        viewModelScope.launch {

            try {

                daftarKeranjang =
                    repository.getKeranjang()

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

    fun hapusLayanan(idKeranjang: String) {

        if (isProcessing || isLoading) return

        errorMessage = ""
        successMessage = ""

        if (!Validasi.uuid(idKeranjang)) {

            errorMessage =
                "ID keranjang tidak valid"

            return
        }

        if (daftarKeranjang.none {
                it.id_keranjang == idKeranjang
            }
        ) {

            errorMessage =
                "Layanan tidak ditemukan"

            return
        }

        isProcessing = true

        viewModelScope.launch {

            try {

                repository.hapusKeranjang(
                    idKeranjang
                )

                daftarKeranjang =
                    daftarKeranjang.filterNot {
                        it.id_keranjang == idKeranjang
                    }

                successMessage =
                    "Layanan berhasil dihapus"

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal menghapus layanan"

            } finally {

                isProcessing = false
            }
        }
    }

    fun validasiCheckout(): Boolean {

        errorMessage = ""

        if (isLoading || isProcessing) {

            errorMessage =
                "Mohon tunggu proses selesai"

            return false
        }

        if (daftarKeranjang.isEmpty()) {

            errorMessage =
                "Keranjang masih kosong"

            return false
        }

        if (
            daftarKeranjang.distinctBy {
                it.id_layanan to it.id_jadwal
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
                    "Jam ${item.nama_layanan} tidak valid"

                return false
            }

            if (!Validasi.jadwalBelumLewat(
                    item.tanggal,
                    item.jam_mulai
                )
            ) {

                errorMessage =
                    "Jadwal ${item.nama_layanan} sudah lewat. " +
                            "Hapus layanan dan pilih jadwal baru."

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

    fun hapusPesan() {

        errorMessage = ""
        successMessage = ""
    }
}