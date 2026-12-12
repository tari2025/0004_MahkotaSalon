package com.example.mahkotasalon.UiSalon.screen.Riwayat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RiwayatScreen(viewModel: RiwayatViewModel = viewModel()) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Riwayat Pemesanan", style = MaterialTheme.typography.headlineMedium)
    }
}
