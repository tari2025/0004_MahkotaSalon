package com.example.mahkotasalon.uiSalon.screen.jadwal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahkotasalon.utils.formatTanggal


private val Maroon = Color(0xFF800035)
private val Gold = Color(0xFFF5D76E)
private val Background = Color(0xFFFFF5F8)

@Composable
fun JadwalScreen(
    idLayanan: String,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    jadwalViewModel: JadwalViewModel = viewModel()
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack,
                enabled = !jadwalViewModel.isSubmitting
            ) {

                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Maroon
                )
            }

            Text(
                text = "Pilih Jadwal",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Maroon
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Pilih tanggal dan jam perawatan",
            fontSize = 15.sp,
            color = Color.DarkGray
        )

        Spacer(Modifier.height(20.dp))

        when {

            jadwalViewModel.isLoading -> {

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

            jadwalViewModel.daftarJadwal.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.Center
                ) {

                    Text(
                        text = "Belum ada jadwal tersedia",
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            jadwalViewModel.ambilJadwal()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Maroon
                        )
                    ) {

                        Text("Muat Ulang")
                    }
                }
            }

            else -> {

                Text(
                    text = "Tanggal",
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )

                Spacer(Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    items(
                        jadwalViewModel.daftarTanggal
                    ) { tanggal ->

                        FilterChip(
                            selected =
                                tanggal ==
                                        jadwalViewModel.tanggalTerpilih,

                            onClick = {
                                jadwalViewModel
                                    .pilihTanggal(tanggal)
                            },

                            enabled =
                                !jadwalViewModel.isSubmitting,

                            label = {
                                Text(formatTanggal(tanggal))
                            },

                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Maroon,
                                    selectedLabelColor = Color.White
                                )
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Jam Tersedia",
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(
                        items = jadwalViewModel.jadwalHarian,
                        key = { it.id_jadwal }
                    ) { jadwal ->

                        val tersedia =
                            jadwalViewModel.jadwalValid(jadwal)

                        val terpilih =
                            jadwalViewModel.jadwalTerpilih
                                ?.id_jadwal ==
                                    jadwal.id_jadwal

                        Card(
                            modifier = Modifier.fillMaxWidth(),

                            onClick = {
                                jadwalViewModel
                                    .pilihJadwal(jadwal)
                            },

                            enabled =
                                tersedia &&
                                        !jadwalViewModel.isSubmitting,

                            shape = RoundedCornerShape(14.dp),

                            colors = CardDefaults.cardColors(
                                containerColor =
                                    if (terpilih) {
                                        Gold.copy(alpha = 0.4f)
                                    } else {
                                        Color.White
                                    },

                                disabledContainerColor =
                                    Color(0xFFECECEC)
                            )
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text =
                                            "${jadwal.jam_mulai.take(5)} - " +
                                                    jadwal.jam_selesai.take(5),

                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = Maroon
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    Text(
                                        text = if (tersedia) {
                                            "Sisa kuota: ${jadwal.kuota}"
                                        } else {
                                            "Tidak tersedia"
                                        },

                                        color = if (tersedia) {
                                            Color(0xFF15803D)
                                        } else {
                                            Color.Red
                                        }
                                    )
                                }

                                RadioButton(
                                    selected = terpilih,

                                    onClick = {
                                        jadwalViewModel
                                            .pilihJadwal(jadwal)
                                    },

                                    enabled =
                                        tersedia &&
                                                !jadwalViewModel.isSubmitting,

                                    colors =
                                        RadioButtonDefaults.colors(
                                            selectedColor = Maroon
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        if (jadwalViewModel.errorMessage.isNotEmpty()) {

            Text(
                text = jadwalViewModel.errorMessage,
                color = Color.Red,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                jadwalViewModel.tambahKeKeranjang(
                    idLayanan
                )
            },

            enabled =
                jadwalViewModel.jadwalTerpilih != null &&
                        !jadwalViewModel.isLoading &&
                        !jadwalViewModel.isSubmitting &&
                        !jadwalViewModel.isSuccess,

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(12.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon
            )
        ) {

            if (jadwalViewModel.isSubmitting) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text = "Tambah ke Keranjang",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (jadwalViewModel.isSuccess) {

        AlertDialog(

            onDismissRequest = {},

            title = {
                Text(
                    text = "Berhasil",
                    color = Maroon,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    jadwalViewModel.successMessage
                )
            },

            confirmButton = {

                Button(
                    onClick = {
                        jadwalViewModel.resetSuccess()
                        onSuccess()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )
                ) {

                    Text("OK")
                }
            }
        )
    }
}