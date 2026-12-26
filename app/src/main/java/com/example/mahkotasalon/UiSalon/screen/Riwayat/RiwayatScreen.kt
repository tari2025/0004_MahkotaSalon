
package com.example.mahkotasalon.uiSalon.screen.riwayat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import java.text.NumberFormat
import java.util.Locale

private val Maroon = Color(0xFF800035)
private val Gold = Color(0xFFF5D76E)
private val Background = Color(0xFFFFF5F8)

@Composable
fun RiwayatScreen(
    onDetail: (String) -> Unit,
    riwayatViewModel: RiwayatViewModel = viewModel()
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val rupiah = remember {
        NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )
    }

    LaunchedEffect(Unit) {
        riwayatViewModel.ambilRiwayat()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "Riwayat Pemesanan",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Maroon
            )

            IconButton(
                onClick = {
                    riwayatViewModel.ambilRiwayat()
                },
                enabled = !riwayatViewModel.isLoading
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Muat ulang",
                    tint = Maroon
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // PENCARIAN

        OutlinedTextField(
            value = riwayatViewModel.pencarian,
            onValueChange = {
                riwayatViewModel.ubahPencarian(it)
            },
            placeholder = {
                Text("Cari kode atau nama layanan")
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = Maroon
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = Gold,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(10.dp))

        // FILTER TANGGAL

        OutlinedTextField(
            value = riwayatViewModel.tanggal,
            onValueChange = {
                riwayatViewModel.ubahTanggal(it)
            },
            label = {
                Text("Tanggal pemesanan")
            },
            placeholder = {
                Text("YYYY-MM-DD")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = Gold,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(10.dp))

        // FILTER STATUS

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = {
                    expanded = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = "Status: ${riwayatViewModel.statusDipilih}",
                    color = Maroon,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = "Pilih status",
                    tint = Maroon
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                riwayatViewModel.daftarStatus.forEach { status ->

                    DropdownMenuItem(
                        text = {
                            Text(status)
                        },
                        onClick = {
                            riwayatViewModel.ubahStatus(status)
                            expanded = false
                        }
                    )
                }
            }
        }

        // RESET FILTER

        TextButton(
            onClick = {
                riwayatViewModel.resetFilter()
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                "Reset Filter",
                color = Maroon
            )
        }

        // ERROR

        if (riwayatViewModel.errorMessage.isNotBlank()) {

            Text(
                text = riwayatViewModel.errorMessage,
                color = Color.Red,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(8.dp))
        }

        // KONTEN

        when {

            riwayatViewModel.isLoading -> {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = Maroon
                    )
                }
            }

            riwayatViewModel.daftarRiwayat.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(70.dp),
                        tint = Maroon.copy(alpha = 0.4f)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = if (
                            riwayatViewModel.errorMessage.isNotBlank()
                        ) {
                            "Data tidak dapat ditampilkan"
                        } else {
                            "Tidak ada pemesanan ditemukan"
                        },
                        fontWeight = FontWeight.Bold,
                        color = Maroon
                    )

                    TextButton(
                        onClick = {
                            riwayatViewModel.ambilRiwayat()
                        }
                    ) {
                        Text(
                            "Muat Ulang",
                            color = Maroon
                        )
                    }
                }
            }

            else -> {

                Text(
                    "${riwayatViewModel.daftarRiwayat.size} pemesanan",
                    color = Color.Gray,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = riwayatViewModel.daftarRiwayat,
                        key = {
                            it.id_pemesanan
                        }
                    ) { item ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                // KODE DAN STATUS

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = item.kode_pemesanan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Maroon,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Surface(
                                        color = warnaStatusRiwayat(
                                            item.status
                                        ).copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {

                                        Text(
                                            text = item.status,
                                            color = warnaStatusRiwayat(
                                                item.status
                                            ),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 6.dp
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                HorizontalDivider(
                                    color = Gold
                                )

                                Spacer(Modifier.height(12.dp))

                                // NAMA LAYANAN

                                Text(
                                    text = "Layanan",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )

                                Spacer(Modifier.height(4.dp))

                                val namaLayanan = item.detail
                                    .mapNotNull { detail ->
                                        detail.nama_layanan
                                            .takeIf { it.isNotBlank() }
                                    }
                                    .distinct()

                                if (namaLayanan.isNotEmpty()) {

                                    namaLayanan.forEach { nama ->

                                        Text(
                                            text = "• $nama",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Maroon,
                                            fontSize = 15.sp
                                        )
                                    }

                                } else {

                                    Text(
                                        text = "Informasi layanan tidak tersedia",
                                        color = Color.Gray,
                                        fontSize = 13.sp
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                // TANGGAL

                                Text(
                                    text = "Tanggal: " +
                                            item.tanggal.substringBefore("T"),
                                    color = Color.DarkGray
                                )

                                Spacer(Modifier.height(4.dp))

                                // JAM

                                Text(
                                    text = "Jam: " +
                                            item.jam_mulai.take(5) +
                                            " - " +
                                            item.jam_selesai.take(5),
                                    color = Color.DarkGray
                                )

                                Spacer(Modifier.height(12.dp))

                                // TOTAL HARGA

                                Text(
                                    text = "Total Harga",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )

                                Text(
                                    text = "Rp " +
                                            rupiah.format(item.total_harga),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = Maroon
                                )

                                Spacer(Modifier.height(12.dp))

                                // DETAIL

                                Button(
                                    onClick = {
                                        onDetail(item.kode_pemesanan)
                                    },
                                    enabled = item.kode_pemesanan.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Maroon
                                    )
                                ) {

                                    Text("Lihat Detail")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// =====================================
// WARNA STATUS
// =====================================

private fun warnaStatusRiwayat(
    status: String
): Color {

    return when (status.lowercase(Locale.ROOT)) {

        "menunggu" ->
            Color(0xFFB45309)

        "dikonfirmasi" ->
            Color(0xFF2563EB)

        "selesai" ->
            Color(0xFF15803D)

        "dibatalkan" ->
            Color(0xFFDC2626)

        else ->
            Color.Gray
    }
}
