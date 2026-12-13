package com.example.mahkotasalon.uiSalon.screen.status

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.pemesanan.Pemesanan
import com.example.mahkotasalon.data.pemesanan.PemesananRepository
import com.example.mahkotasalon.remote.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

class StatusPemesananViewModel : ViewModel() {

    private val repository =
        PemesananRepository(ApiClient.instance)

    var kodePemesanan by mutableStateOf("")
        private set

    var pemesanan by mutableStateOf<Pemesanan?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    var sudahMencari by mutableStateOf(false)
        private set

    fun ubahKode(value: String) {

        if (isLoading) return

        kodePemesanan = value.uppercase(Locale.ROOT)

        errorMessage = ""
        pemesanan = null
        sudahMencari = false
    }

    private fun validasiKode(): Boolean {

        val kode = kodePemesanan.trim()

        if (kode.isBlank()) {

            errorMessage =
                "Kode pemesanan wajib diisi"

            return false
        }

        if (kode.length > 20) {

            errorMessage =
                "Kode pemesanan maksimal 20 karakter"

            return false
        }

        if (!kode.matches(
                Regex("^[A-Z0-9-]+$")
            )
        ) {

            errorMessage =
                "Kode hanya boleh berisi huruf, " +
                        "angka, dan tanda hubung"

            return false
        }

        if (!kode.any { it.isLetterOrDigit() }) {

            errorMessage =
                "Kode pemesanan tidak valid"

            return false
        }

        return true
    }

    fun cariStatus() {

        if (isLoading) return

        errorMessage = ""
        pemesanan = null
        sudahMencari = false

        if (!validasiKode()) return

        val kode = kodePemesanan.trim()

        isLoading = true
        sudahMencari = true

        viewModelScope.launch {

            try {

                val hasil =
                    repository.getStatusPesanan(kode)

                if (!hasil.kode_pemesanan.equals(
                        kode,
                        ignoreCase = true
                    )
                ) {

                    throw Exception(
                        "Kode pemesanan tidak sesuai"
                    )
                }

                val statusValid = listOf(
                    "Menunggu",
                    "Dikonfirmasi",
                    "Selesai",
                    "Dibatalkan"
                )

                if (statusValid.none {
                        it.equals(
                            hasil.status,
                            ignoreCase = true
                        )
                    }
                ) {

                    throw Exception(
                        "Status pemesanan tidak valid"
                    )
                }

                pemesanan = hasil

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server. " +
                            "Periksa koneksi Anda."

            } catch (e: Exception) {

                errorMessage =
                    e.message
                        ?: "Gagal mengambil status pemesanan"

            } finally {

                isLoading = false
            }
        }
    }

    fun cariBerdasarkanKode(kode: String) {

        if (isLoading) return

        ubahKode(kode)

        cariStatus()
    }

    fun resetPencarian() {

        if (isLoading) return

        kodePemesanan = ""
        pemesanan = null
        errorMessage = ""
        sudahMencari = false
    }
}