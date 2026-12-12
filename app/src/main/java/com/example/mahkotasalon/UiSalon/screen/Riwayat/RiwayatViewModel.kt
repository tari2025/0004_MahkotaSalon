package com.example.mahkotasalon.UiSalon.screen.Riwayat

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class RiwayatViewModel : ViewModel() {
    var riwayatList by mutableStateOf<List<String>>(emptyList())
    var isLoading by mutableStateOf(false)
}
