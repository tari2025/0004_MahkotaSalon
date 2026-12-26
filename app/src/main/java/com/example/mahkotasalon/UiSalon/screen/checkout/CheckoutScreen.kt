package com.example.mahkotasalon.uiSalon.screen.checkout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.mahkotasalon.utils.formatTanggal

private val Maroon = Color(0xFF800035)
private val Gold = Color(0xFFF5D76E)
private val Background = Color(0xFFFFF5F8)

@Composable
fun CheckoutScreen(

    onBack: () -> Unit,

    onRiwayat: () -> Unit,

    onHome: () -> Unit,

    checkoutViewModel: CheckoutViewModel = viewModel()

) {

    var konfirmasi by remember {
        mutableStateOf(false)
    }

    val rupiah = remember {

        NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )
    }

    BackHandler(
        enabled = checkoutViewModel.isProcessing
    ) {
        // Mencegah keluar selama checkout berlangsung.
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .padding(16.dp)

    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(

                onClick = onBack,

                enabled =
                    !checkoutViewModel.isProcessing

            ) {

                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Maroon
                )
            }

            Text(
                text = "Konfirmasi Pemesanan",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Maroon
            )
        }

        Spacer(Modifier.height(16.dp))

        when {

            checkoutViewModel.isLoading -> {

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

            checkoutViewModel.isSuccess -> {

                LazyColumn(

                    modifier = Modifier.weight(1f),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    item {

                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(90.dp)
                        )

                        Text(
                            text = "Pemesanan Berhasil!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )

                        Text(
                            text =
                                "${checkoutViewModel.hasilPemesanan.size} " +
                                        "pemesanan berhasil dibuat",

                            color = Color.DarkGray
                        )
                    }

                    items(
                        checkoutViewModel.hasilPemesanan,
                        key = { it.id_pemesanan }
                    ) { pesanan ->

                        Card(

                            modifier = Modifier.fillMaxWidth(),

                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )

                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    "Kode Pemesanan",
                                    color = Color.Gray
                                )

                                Text(
                                    pesanan.kode_pemesanan,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Maroon
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Status: ${pesanan.status}"
                                )

                                Text(
                                    "Total: Rp " +
                                            rupiah.format(
                                                pesanan.total_harga
                                            )
                                )
                            }
                        }
                    }
                }

                Button(

                    onClick = onRiwayat,

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )

                ) {

                    Text("Lihat Riwayat Pemesanan")
                }

                OutlinedButton(

                    onClick = onHome,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(
                        "Kembali ke Home",
                        color = Maroon
                    )
                }
            }

            else -> {

                LazyColumn(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    item {

                        Text(
                            "Ringkasan Layanan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Maroon
                        )
                    }

                    items(
                        checkoutViewModel.daftarKeranjang,
                        key = { it.id_keranjang }
                    ) { item ->

                        Card(

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(14.dp),

                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )

                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    item.nama_layanan,
                                    fontWeight = FontWeight.Bold,
                                    color = Maroon,
                                    fontSize = 17.sp
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Tanggal: " +
                                            item.tanggal.substringBefore("T")
                                )

                                Text(
                                    "Jam: " +
                                            item.jam_mulai.take(5) +
                                            " - " +
                                            item.jam_selesai.take(5)
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Rp " +
                                            rupiah.format(item.harga),

                                    fontWeight = FontWeight.Bold,
                                    color = Maroon
                                )
                            }
                        }
                    }
                }

                if (
                    checkoutViewModel.errorMessage.isNotEmpty()
                ) {

                    Text(
                        checkoutViewModel.errorMessage,
                        color = Color.Red,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(8.dp))
                }

                if (checkoutViewModel.perluPeriksaRiwayat) {

                    Button(
                        onClick = onRiwayat,
                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Maroon
                        )
                    ) {

                        Text("Periksa Riwayat")
                    }

                } else {

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )

                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                "Jumlah layanan: " +
                                        checkoutViewModel.jumlahLayanan
                            )

                            Spacer(Modifier.height(12.dp))

                            HorizontalDivider(color = Gold)

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Total Harga",
                                fontWeight = FontWeight.Bold,
                                color = Maroon
                            )

                            Text(
                                "Rp " + rupiah.format(
                                    checkoutViewModel.totalHarga
                                ),

                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Maroon
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Pembayaran dilakukan langsung di salon.",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Spacer(Modifier.height(16.dp))

                            Button(

                                onClick = {
                                    konfirmasi = true
                                },

                                enabled =
                                    checkoutViewModel.dataSiap &&
                                            !checkoutViewModel.isProcessing &&
                                            checkoutViewModel
                                                .daftarKeranjang.isNotEmpty(),

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Maroon
                                )

                            ) {

                                if (
                                    checkoutViewModel.isProcessing
                                ) {

                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )

                                } else {

                                    Text("Buat Pemesanan")
                                }
                            }

                            if (!checkoutViewModel.dataSiap) {

                                TextButton(
                                    onClick = {
                                        checkoutViewModel
                                            .ambilKeranjang()
                                    }
                                ) {

                                    Text(
                                        "Muat Ulang",
                                        color = Maroon
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (konfirmasi) {

        AlertDialog(

            onDismissRequest = {
                konfirmasi = false
            },

            title = {

                Text(
                    "Konfirmasi Pemesanan",
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )
            },

            text = {

                Text(
                    "Apakah Anda yakin ingin memesan " +
                            "seluruh layanan sesuai jadwal " +
                            "yang telah dipilih?"
                )
            },

            confirmButton = {

                Button(

                    onClick = {

                        konfirmasi = false

                        checkoutViewModel.checkout()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )

                ) {

                    Text("Ya, Pesan")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        konfirmasi = false
                    }

                ) {

                    Text("Batal")
                }
            }
        )
    }
}