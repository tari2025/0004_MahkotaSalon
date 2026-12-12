package com.example.mahkotasalon.UiSalon.screen.Status

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.remote.ApiClient
import kotlinx.coroutines.launch

class StatusPemesananViewModel : ViewModel() {

    var statusPesanan by mutableStateOf("Memuat status...")
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun cekStatus(kodePesanan: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = ApiClient.instance.getStatusPesanan(kodePesanan)
                if (response.isSuccessful) {
                    statusPesanan = response.body()?.status ?: "Status tidak diketahui"
                } else {
                    errorMessage = "Gagal memuat status"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}