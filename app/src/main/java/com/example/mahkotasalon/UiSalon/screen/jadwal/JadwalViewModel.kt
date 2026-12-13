package com.example.mahkotasalon.uiSalon.screen.jadwal

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.jadwal.Jadwal
import com.example.mahkotasalon.data.jadwal.JadwalRepository
import com.example.mahkotasalon.remote.ApiClient
import com.example.mahkotasalon.utils.Validasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class JadwalViewModel : ViewModel() {

    private val repository =
        JadwalRepository(ApiClient.instance)

    var daftarJadwal by mutableStateOf<List<Jadwal>>(
        emptyList()
    )
        private set

    var tanggalTerpilih by mutableStateOf("")
        private set

    var jadwalTerpilih by mutableStateOf<Jadwal?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    var successMessage by mutableStateOf("")
        private set

    val daftarTanggal: List<String>
        get() = daftarJadwal.map {
            it.tanggal.substringBefore("T")
        }.distinct().sorted()

    val jadwalHarian: List<Jadwal>
        get() = daftarJadwal.filter {
            it.tanggal.substringBefore("T") ==
                    tanggalTerpilih
        }

    init {
        ambilJadwal()
    }

    fun ambilJadwal() {

        if (isLoading || isSubmitting) return

        isLoading = true
        errorMessage = ""
        jadwalTerpilih = null

        viewModelScope.launch {

            try {

                daftarJadwal = repository.getJadwal()

                tanggalTerpilih =
                    daftarTanggal.firstOrNull() ?: ""

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    e.message ?: "Gagal mengambil jadwal"

            } finally {

                isLoading = false
            }
        }
    }

    fun pilihTanggal(tanggal: String) {

        if (isSubmitting) return

        if (tanggal !in daftarTanggal) {

            errorMessage = "Tanggal tidak tersedia"
            return
        }

        tanggalTerpilih = tanggal
        jadwalTerpilih = null
        errorMessage = ""
    }

    fun jadwalValid(jadwal: Jadwal): Boolean {

        return Validasi.uuid(jadwal.id_jadwal) &&

                jadwal.tersedia &&

                jadwal.kuota > 0 &&

                Validasi.rentangJamValid(
                    jadwal.tanggal,
                    jadwal.jam_mulai,
                    jadwal.jam_selesai
                ) &&

                Validasi.jadwalBelumLewat(
                    jadwal.tanggal,
                    jadwal.jam_mulai
                )
    }

    fun pilihJadwal(jadwal: Jadwal) {

        if (isSubmitting) return

        if (jadwal !in jadwalHarian) {

            errorMessage = "Jadwal tidak valid"
            return
        }

        if (!jadwalValid(jadwal)) {

            errorMessage =
                "Jadwal sudah penuh atau tidak tersedia"

            return
        }

        jadwalTerpilih = jadwal
        errorMessage = ""
    }

    fun tambahKeKeranjang(idLayanan: String) {

        if (isSubmitting || isLoading || isSuccess) return

        errorMessage = ""

        if (!Validasi.uuid(idLayanan)) {

            errorMessage = "ID layanan tidak valid"
            return
        }

        val jadwal = jadwalTerpilih

        if (jadwal == null) {

            errorMessage =
                "Silakan pilih tanggal dan jam terlebih dahulu"

            return
        }

        if (!jadwalValid(jadwal)) {

            errorMessage =
                "Jadwal sudah tidak tersedia"

            return
        }

        isSubmitting = true

        viewModelScope.launch {

            try {

                successMessage =
                    repository.tambahKeranjang(
                        idLayanan,
                        jadwal.id_jadwal
                    )

                isSuccess = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal menambahkan layanan"

            } finally {

                isSubmitting = false
            }
        }
    }

    fun resetSuccess() {
        isSuccess = false
        successMessage = ""
    }
}