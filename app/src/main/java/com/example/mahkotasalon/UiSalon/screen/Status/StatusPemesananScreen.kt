package com.example.mahkotasalon.uiSalon.screen.status

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
fun StatusPemesananScreen(

    kode: String = "",

    onBack: () -> Unit,

    onDetail: (String) -> Unit,

    statusViewModel: StatusPemesananViewModel =
        viewModel()

) {

    val rupiah = remember {

        NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )
    }

    LaunchedEffect(kode) {

        if (kode.isNotBlank()) {

            statusViewModel.cariBerdasarkanKode(kode)
        }
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)

    ) {

        Row(

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            IconButton(
                onClick = onBack
            ) {

                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Maroon
                )
            }

            Text(
                text = "Status Pemesanan",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Maroon
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Cek Status Pemesanan Anda",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Maroon
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Masukkan kode pemesanan untuk " +
                    "mengetahui status terbaru.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(20.dp))

        // INPUT KODE PEMESANAN

        OutlinedTextField(

            value = statusViewModel.kodePemesanan,

            onValueChange = {

                statusViewModel.ubahKode(it)
            },

            label = {

                Text("Kode Pemesanan")
            },

            placeholder = {

                Text("Masukkan kode pemesanan")
            },

            leadingIcon = {

                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = Maroon
                )
            },

            trailingIcon = {

                if (
                    statusViewModel.kodePemesanan.isNotEmpty()
                ) {

                    IconButton(

                        onClick = {
                            statusViewModel.resetPencarian()
                        },

                        enabled =
                            !statusViewModel.isLoading

                    ) {

                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Hapus kode"
                        )
                    }
                }
            },

            singleLine = true,

            enabled = !statusViewModel.isLoading,

            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),

            keyboardActions = KeyboardActions(

                onSearch = {

                    statusViewModel.cariStatus()
                }
            ),

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = Gold,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(Modifier.height(12.dp))

        // TOMBOL PENCARIAN

        Button(

            onClick = {

                statusViewModel.cariStatus()
            },

            enabled =
                !statusViewModel.isLoading &&
                        statusViewModel.kodePemesanan.isNotBlank(),

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(12.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon
            )

        ) {

            if (statusViewModel.isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Icon(
                    Icons.Default.Search,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Cari Status",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // PESAN ERROR

        if (
            statusViewModel.errorMessage.isNotBlank()
        ) {

            Spacer(Modifier.height(12.dp))

            Text(
                text = statusViewModel.errorMessage,
                color = Color.Red,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        val data = statusViewModel.pemesanan

        // HASIL PENCARIAN

        if (
            data != null &&
            !statusViewModel.isLoading
        ) {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )

            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        "Kode Pemesanan",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Text(
                        data.kode_pemesanan,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Maroon
                    )

                    Spacer(Modifier.height(16.dp))

                    Surface(

                        color = warnaStatus(
                            data.status
                        ).copy(alpha = 0.12f),

                        shape = RoundedCornerShape(10.dp),

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Column(

                            modifier = Modifier.padding(16.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally

                        ) {

                            Text(
                                "Status Saat Ini",
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                data.status,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = warnaStatus(data.status)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = deskripsiStatus(data.status),
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )

                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(color = Gold)

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Tanggal Layanan",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Text(
                        data.tanggal.substringBefore("T"),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Jam Layanan",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Text(
                        data.jam_mulai.take(5) +
                                " - " +
                                data.jam_selesai.take(5)
                    )

                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(color = Gold)

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Total Harga",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Text(
                        "Rp " +
                                rupiah.format(data.total_harga),

                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Maroon
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(

                        onClick = {

                            onDetail(data.kode_pemesanan)
                        },

                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Maroon
                        )

                    ) {

                        Text("Lihat Detail Pemesanan")
                    }

                    OutlinedButton(

                        onClick = {

                            statusViewModel.cariStatus()
                        },

                        enabled =
                            !statusViewModel.isLoading,

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Maroon
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Perbarui Status",
                            color = Maroon
                        )
                    }
                }
            }
        }

        if (
            data == null &&
            !statusViewModel.isLoading &&
            !statusViewModel.sudahMencari &&
            statusViewModel.errorMessage.isBlank()
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally

            ) {

                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = Maroon.copy(alpha = 0.3f)
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Belum ada hasil pencarian",
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "Silakan masukkan kode pemesanan.",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
}

private fun warnaStatus(status: String): Color {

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

private fun deskripsiStatus(status: String): String {

    return when (status.lowercase(Locale.ROOT)) {

        "menunggu" ->
            "Pemesanan Anda sedang menunggu " +
                    "konfirmasi dari pihak salon."

        "dikonfirmasi" ->
            "Pemesanan telah dikonfirmasi. " +
                    "Silakan datang sesuai jadwal."

        "selesai" ->
            "Layanan pemesanan Anda telah selesai."

        "dibatalkan" ->
            "Pemesanan Anda telah dibatalkan."

        else ->
            "Status pemesanan tidak diketahui."
    }
}