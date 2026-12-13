package com.example.mahkotasalon.uiSalon.screen.layanan

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.layanan.Layanan
import com.example.mahkotasalon.data.layanan.LayananRepository
import com.example.mahkotasalon.remote.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class LayananViewModel : ViewModel() {

    private val repository =
        LayananRepository(ApiClient.instance)

    var daftarLayanan by mutableStateOf<List<Layanan>>(
        emptyList()
    )
        private set

    var pencarian by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    var errorPencarian by mutableStateOf("")
        private set

    val hasilPencarian: List<Layanan>
        get() = daftarLayanan.filter {
            it.nama_layanan.contains(
                pencarian.trim(),
                ignoreCase = true
            )
        }

    init {
        ambilLayanan()
    }

    fun ubahPencarian(value: String) {

        if (value.length > 100) {
            errorPencarian =
                "Pencarian maksimal 100 karakter"
            return
        }

        errorPencarian = ""
        pencarian = value
    }

    fun ambilLayanan() {

        if (isLoading) return

        isLoading = true
        errorMessage = ""

        viewModelScope.launch {

            try {

                daftarLayanan =
                    repository.getLayanan()

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server. Periksa koneksi."

            } catch (e: Exception) {

                errorMessage =
                    e.message ?: "Gagal memuat layanan"

            } finally {

                isLoading = false
            }
        }
    }

    fun layananValid(layanan: Layanan): Boolean {

        return daftarLayanan.any {
            it.id_layanan == layanan.id_layanan
        } &&
                layanan.nama_layanan.isNotBlank() &&
                layanan.harga.isFinite() &&
                layanan.harga >= 0
    }
}