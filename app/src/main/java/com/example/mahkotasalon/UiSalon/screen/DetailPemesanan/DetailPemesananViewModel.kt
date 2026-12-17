package com.example.mahkotasalon.uiSalon.screen.detailpemesanan

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.jadwal.Jadwal
import com.example.mahkotasalon.data.layanan.Layanan
import com.example.mahkotasalon.data.pemesanan.Pemesanan
import com.example.mahkotasalon.data.pemesanan.PemesananRepository
import com.example.mahkotasalon.remote.ApiClient
import com.example.mahkotasalon.utils.Validasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class DetailPemesananViewModel : ViewModel() {

    private val apiService = ApiClient.instance

    private val repository =
        PemesananRepository(apiService)

    var pemesanan by mutableStateOf<Pemesanan?>(null)
        private set

    var daftarLayanan by mutableStateOf<List<Layanan>>(
        emptyList()
    )
        private set

    var daftarJadwal by mutableStateOf<List<Jadwal>>(
        emptyList()
    )
        private set

    var layananDipilih by mutableStateOf<List<String>>(
        emptyList()
    )
        private set

    var tanggalEdit by mutableStateOf("")
        private set

    var idJadwalEdit by mutableStateOf("")
        private set

    var catatanEdit by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isLoadingEdit by mutableStateOf(false)
        private set

    var isProcessing by mutableStateOf(false)
        private set

    var isEdit by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    var successMessage by mutableStateOf("")
        private set

    private var kodeAktif = ""

    val dapatDiubah: Boolean
        get() = pemesanan?.status.equals(
            "Menunggu",
            ignoreCase = true
        )

    // ==================================
    // MENGAMBIL DETAIL PEMESANAN
    // ==================================

    fun ambilDetail(kode: String) {

        if (isLoading || isProcessing) return

        errorMessage = ""

        val kodeBersih = kode.trim().uppercase()

        // Validasi kode pemesanan, bukan UUID
        if (
            kodeBersih.isBlank() ||
            kodeBersih.length > 30 ||
            !kodeBersih.matches(Regex("^[A-Z0-9-]+$"))
        ) {
            errorMessage = "Kode pemesanan tidak valid"
            return
        }

        kodeAktif = kodeBersih
        isLoading = true

        viewModelScope.launch {
            try {
                val hasil = repository.getDetailPemesanan(kodeBersih)

                pemesanan = hasil
                errorMessage = ""

            } catch (e: CancellationException) {
                throw e

            } catch (e: IOException) {
                errorMessage = "Gagal terhubung ke server"

            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Gagal mengambil detail pemesanan"

            } finally {
                isLoading = false
            }
        }
    }



    // ==================================
    // MEMBUKA HALAMAN EDIT
    // ==================================

    fun bukaEdit() {

        if (
            isProcessing ||
            isLoading ||
            isLoadingEdit
        ) return

        errorMessage = ""
        successMessage = ""

        val data = pemesanan ?: run {

            errorMessage =
                "Data pemesanan tidak ditemukan"

            return
        }

        if (!dapatDiubah) {

            errorMessage =
                "Pemesanan hanya dapat diubah " +
                        "ketika berstatus Menunggu"

            return
        }

        tanggalEdit =
            data.tanggal.substringBefore("T")

        idJadwalEdit = data.id_jadwal

        catatanEdit = data.catatan.orEmpty()

        layananDipilih = data.detail.map {
            it.id_layanan
        }.distinct()

        daftarLayanan = emptyList()

        daftarJadwal = emptyList()

        isEdit = true

        isLoadingEdit = true

        viewModelScope.launch {

            try {

                val responseLayanan =
                    apiService.getLayanan()

                if (!responseLayanan.isSuccessful) {

                    throw Exception(
                        "Gagal mengambil daftar layanan"
                    )
                }

                daftarLayanan =
                    responseLayanan.body()
                        ?: emptyList()

                val responseJadwal =
                    apiService.getJadwal(
                        tanggalEdit
                    )

                if (!responseJadwal.isSuccessful) {

                    throw Exception(
                        "Gagal mengambil daftar jadwal"
                    )
                }

                daftarJadwal =
                    responseJadwal.body()
                        ?: emptyList()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal membuka edit pemesanan"

            } finally {

                isLoadingEdit = false
            }
        }
    }

    // ==================================
    // MENGUBAH TANGGAL
    // ==================================

    fun ubahTanggal(value: String) {

        if (
            isProcessing ||
            isLoadingEdit ||
            !isEdit
        ) return

        if (value != tanggalEdit) {

            tanggalEdit = value

            idJadwalEdit = ""

            daftarJadwal = emptyList()

            errorMessage = ""
        }
    }

    // ==================================
    // MENCARI JADWAL
    // ==================================

    fun cariJadwal() {

        if (
            isProcessing ||
            isLoadingEdit ||
            !isEdit
        ) return

        errorMessage = ""

        val tanggal = tanggalEdit.trim()

        if (!Validasi.tanggal(tanggal)) {

            errorMessage =
                "Format tanggal harus YYYY-MM-DD"

            return
        }

        if (!Validasi.jadwalBelumLewat(
                tanggal,
                "23:59:59"
            )
        ) {

            errorMessage =
                "Tanggal tidak boleh sudah lewat"

            return
        }

        isLoadingEdit = true

        daftarJadwal = emptyList()

        idJadwalEdit = ""

        viewModelScope.launch {

            try {

                val response =
                    apiService.getJadwal(tanggal)

                if (!response.isSuccessful) {

                    throw Exception(
                        "Gagal mengambil jadwal"
                    )
                }

                daftarJadwal =
                    response.body()
                        ?: emptyList()

                if (daftarJadwal.isEmpty()) {

                    errorMessage =
                        "Tidak ada jadwal pada tanggal tersebut"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal mencari jadwal"

            } finally {

                isLoadingEdit = false
            }
        }
    }

    // ==================================
    // MEMILIH JADWAL
    // ==================================

    fun pilihJadwal(jadwal: Jadwal) {

        if (
            isProcessing ||
            isLoadingEdit ||
            !isEdit
        ) return

        errorMessage = ""

        if (!Validasi.uuid(jadwal.id_jadwal)) {

            errorMessage =
                "ID jadwal tidak valid"

            return
        }

        if (!Validasi.jadwalBelumLewat(
                tanggalEdit.trim(),
                jadwal.jam_mulai
            )
        ) {

            errorMessage =
                "Jadwal sudah lewat"

            return
        }

        if (!Validasi.rentangJamValid(
                tanggalEdit.trim(),
                jadwal.jam_mulai,
                jadwal.jam_selesai
            )
        ) {

            errorMessage =
                "Rentang waktu jadwal tidak valid"

            return
        }

        val jadwalLama =
            pemesanan?.id_jadwal

        if (
            jadwal.id_jadwal != jadwalLama &&
            (!jadwal.tersedia || jadwal.kuota <= 0)
        ) {

            errorMessage =
                "Jadwal tidak tersedia atau kuota penuh"

            return
        }

        idJadwalEdit = jadwal.id_jadwal
    }

    // ==================================
    // MEMILIH LAYANAN
    // ==================================

    fun pilihLayanan(id: String) {

        if (
            isProcessing ||
            isLoadingEdit ||
            !isEdit
        ) return

        errorMessage = ""

        if (!Validasi.uuid(id)) {

            errorMessage =
                "ID layanan tidak valid"

            return
        }

        if (id in layananDipilih) {

            layananDipilih =
                layananDipilih.filter {
                    it != id
                }

        } else {

            val layanan = daftarLayanan.find {
                it.id_layanan == id
            }

            if (layanan == null) {

                errorMessage =
                    "Layanan tidak ditemukan"

                return
            }

            layananDipilih =
                layananDipilih + id
        }
    }

    // ==================================
    // MENGUBAH CATATAN
    // ==================================

    fun ubahCatatan(value: String) {

        if (isProcessing || !isEdit) return

        catatanEdit = value

        errorMessage = ""
    }

    // ==================================
    // MENUTUP HALAMAN EDIT
    // ==================================

    fun tutupEdit() {

        if (
            isProcessing ||
            isLoadingEdit
        ) return

        isEdit = false

        errorMessage = ""

        daftarLayanan = emptyList()

        daftarJadwal = emptyList()

        layananDipilih = emptyList()

        tanggalEdit = ""

        idJadwalEdit = ""

        catatanEdit = ""
    }

    // ==================================
    // VALIDASI EDIT PEMESANAN
    // ==================================

    private fun validasiEdit(): Boolean {

        if (!dapatDiubah) {

            errorMessage =
                "Status pemesanan tidak dapat diubah"

            return false
        }

        if (layananDipilih.isEmpty()) {

            errorMessage =
                "Pilih minimal satu layanan"

            return false
        }

        if (layananDipilih.any {
                !Validasi.uuid(it)
            }
        ) {

            errorMessage =
                "Terdapat ID layanan tidak valid"

            return false
        }

        if (
            layananDipilih.distinct().size !=
            layananDipilih.size
        ) {

            errorMessage =
                "Layanan tidak boleh duplikat"

            return false
        }

        if (!Validasi.tanggal(tanggalEdit)) {

            errorMessage =
                "Tanggal tidak valid"

            return false
        }

        if (!Validasi.uuid(idJadwalEdit)) {

            errorMessage =
                "Silakan pilih jadwal"

            return false
        }

        val jadwal = daftarJadwal.find {
            it.id_jadwal == idJadwalEdit
        }

        if (jadwal == null) {

            errorMessage =
                "Jadwal tidak ditemukan"

            return false
        }

        if (!Validasi.jadwalBelumLewat(
                tanggalEdit.trim(),
                jadwal.jam_mulai
            )
        ) {

            errorMessage =
                "Jadwal sudah lewat"

            return false
        }

        if (!Validasi.rentangJamValid(
                tanggalEdit.trim(),
                jadwal.jam_mulai,
                jadwal.jam_selesai
            )
        ) {

            errorMessage =
                "Rentang waktu jadwal tidak valid"

            return false
        }

        if (
            idJadwalEdit != pemesanan?.id_jadwal &&
            (!jadwal.tersedia || jadwal.kuota <= 0)
        ) {

            errorMessage =
                "Jadwal penuh atau tidak tersedia"

            return false
        }

        return true
    }

    // ==================================
    // MENYIMPAN EDIT PEMESANAN
    // ==================================

    fun simpanEdit() {

        if (
            isProcessing ||
            isLoadingEdit ||
            !isEdit
        ) return

        errorMessage = ""

        successMessage = ""

        val data = pemesanan ?: run {

            errorMessage =
                "Data pemesanan tidak ditemukan"

            return
        }

        if (!validasiEdit()) return

        isProcessing = true

        viewModelScope.launch {

            try {

                val pesan =
                    repository.editPemesanan(

                        pemesanan = data,

                        idJadwal = idJadwalEdit,

                        daftarLayanan =
                            layananDipilih.toList(),

                        catatan =
                            catatanEdit.trim()
                                .ifBlank { null }
                    )

                successMessage =
                    pesan.ifBlank {
                        "Pemesanan berhasil diperbarui"
                    }

                isEdit = false

                try {

                    pemesanan =
                        repository.getDetailPemesanan(
                            kodeAktif
                        )

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    errorMessage =
                        "Perubahan berhasil, tetapi gagal " +
                                "memuat ulang detail pemesanan"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Koneksi terputus. Periksa riwayat " +
                            "sebelum mengulangi perubahan."

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal memperbarui pemesanan"

            } finally {

                isProcessing = false
            }
        }
    }

    // ==================================
    // MEMBATALKAN PEMESANAN
    // ==================================

    fun batalkanPemesanan() {

        if (
            isProcessing ||
            isLoading ||
            isLoadingEdit ||
            isEdit
        ) return

        errorMessage = ""

        successMessage = ""

        val data = pemesanan ?: run {

            errorMessage =
                "Data pemesanan tidak ditemukan"

            return
        }

        if (!dapatDiubah) {

            errorMessage =
                "Pemesanan hanya dapat dibatalkan " +
                        "ketika berstatus Menunggu"

            return
        }

        if (!Validasi.uuid(data.id_pemesanan)) {

            errorMessage =
                "ID pemesanan tidak valid"

            return
        }

        isProcessing = true

        viewModelScope.launch {

            try {

                val pesan =
                    repository.batalkanPemesanan(
                        data
                    )

                pemesanan = data.copy(
                    status = "Dibatalkan"
                )

                successMessage =
                    pesan.ifBlank {
                        "Pemesanan berhasil dibatalkan"
                    }

                try {

                    pemesanan =
                        repository.getDetailPemesanan(
                            kodeAktif
                        )

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    errorMessage =
                        "Pembatalan berhasil, tetapi gagal " +
                                "memuat ulang detail"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Koneksi terputus. Periksa status " +
                            "sebelum mengulangi pembatalan."

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal membatalkan pemesanan"

            } finally {

                isProcessing = false
            }
        }
    }
}