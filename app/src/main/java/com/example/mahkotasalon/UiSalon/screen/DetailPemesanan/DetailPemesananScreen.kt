package com.example.mahkotasalon.uiSalon.screen.detailpemesanan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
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
fun DetailPemesananScreen(
    kode: String,
    onBack: () -> Unit,
    detailViewModel: DetailPemesananViewModel =
        viewModel()
) {

    var konfirmasiBatal by remember {
        mutableStateOf(false)
    }

    var konfirmasiEdit by remember {
        mutableStateOf(false)
    }

    val rupiah = remember {

        NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )
    }

    LaunchedEffect(kode) {

        detailViewModel.ambilDetail(kode)
    }

    BackHandler(
        enabled = detailViewModel.isProcessing
    ) {
        // Tunggu sampai proses selesai.
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {

                    if (detailViewModel.isEdit) {

                        detailViewModel.tutupEdit()

                    } else {

                        onBack()
                    }
                },
                enabled =
                    !detailViewModel.isProcessing
            ) {

                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Maroon
                )
            }

            Text(
                text = if (detailViewModel.isEdit) {
                    "Edit Pemesanan"
                } else {
                    "Detail Pemesanan"
                },
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Maroon
            )
        }

        Spacer(Modifier.height(16.dp))

        if (
            detailViewModel.isLoading ||
            detailViewModel.isLoadingEdit
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    color = Maroon
                )
            }
        }

        val data = detailViewModel.pemesanan

        if (
            data != null &&
            !detailViewModel.isLoading &&
            !detailViewModel.isLoadingEdit
        ) {

            if (detailViewModel.isEdit) {

                Text(
                    "Pilih Layanan",
                    fontWeight = FontWeight.Bold,
                    color = Maroon,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(8.dp))

                detailViewModel.daftarLayanan.forEach {
                        layanan ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked =
                                    layanan.id_layanan in
                                            detailViewModel.layananDipilih,

                                onCheckedChange = {

                                    detailViewModel.pilihLayanan(
                                        layanan.id_layanan
                                    )
                                },

                                enabled =
                                    !detailViewModel.isProcessing,

                                colors = CheckboxDefaults.colors(
                                    checkedColor = Maroon
                                )
                            )

                            Column {

                                Text(
                                    layanan.nama_layanan,
                                    fontWeight = FontWeight.Bold,
                                    color = Maroon
                                )

                                Text(
                                    "Rp " +
                                            rupiah.format(layanan.harga)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    "Pilih Jadwal Baru",
                    fontWeight = FontWeight.Bold,
                    color = Maroon,
                    fontSize = 18.sp
                )

                OutlinedTextField(
                    value = detailViewModel.tanggalEdit,

                    onValueChange = {
                        detailViewModel.ubahTanggal(it)
                    },

                    label = {
                        Text("Tanggal")
                    },

                    placeholder = {
                        Text("YYYY-MM-DD")
                    },

                    singleLine = true,

                    enabled =
                        !detailViewModel.isProcessing,

                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        detailViewModel.cariJadwal()
                    },

                    enabled =
                        !detailViewModel.isProcessing,

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )
                ) {

                    Text("Cari Jadwal")
                }

                detailViewModel.daftarJadwal.forEach {
                        jadwal ->

                    val jadwalLama =
                        jadwal.id_jadwal == data.id_jadwal

                    val tersedia =
                        jadwalLama ||
                                (jadwal.tersedia && jadwal.kuota > 0)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected =
                                detailViewModel.idJadwalEdit ==
                                        jadwal.id_jadwal,

                            onClick = {

                                detailViewModel.pilihJadwal(
                                    jadwal
                                )
                            },

                            enabled =
                                tersedia &&
                                        !detailViewModel.isProcessing,

                            colors = RadioButtonDefaults.colors(
                                selectedColor = Maroon
                            )
                        )

                        Column {

                            Text(
                                jadwal.jam_mulai.take(5) +
                                        " - " +
                                        jadwal.jam_selesai.take(5)
                            )

                            Text(
                                text = when {

                                    jadwalLama ->
                                        "Jadwal saat ini"

                                    tersedia ->
                                        "Kuota: ${jadwal.kuota}"

                                    else ->
                                        "Tidak tersedia"
                                },

                                fontSize = 12.sp,

                                color = if (tersedia) {
                                    Color.Gray
                                } else {
                                    Color.Red
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = detailViewModel.catatanEdit,

                    onValueChange = {
                        detailViewModel.ubahCatatan(it)
                    },

                    label = {
                        Text("Catatan (opsional)")
                    },

                    enabled =
                        !detailViewModel.isProcessing,

                    modifier = Modifier.fillMaxWidth(),

                    minLines = 2,
                    maxLines = 4
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        konfirmasiEdit = true
                    },

                    enabled =
                        !detailViewModel.isProcessing &&
                                detailViewModel.layananDipilih.isNotEmpty() &&
                                detailViewModel.idJadwalEdit.isNotBlank(),

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )
                ) {

                    Text("Simpan Perubahan")
                }

                OutlinedButton(
                    onClick = {
                        detailViewModel.tutupEdit()
                    },

                    enabled =
                        !detailViewModel.isProcessing,

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        "Kembali",
                        color = Maroon
                    )
                }

            } else {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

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
                            data.kode_pemesanan,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )

                        Spacer(Modifier.height(12.dp))

                        Surface(
                            color = warnaStatus(
                                data.status
                            ).copy(alpha = 0.12f),

                            shape = RoundedCornerShape(8.dp)
                        ) {

                            Text(
                                data.status,

                                color = warnaStatus(data.status),

                                fontWeight = FontWeight.Bold,

                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 8.dp
                                )
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        HorizontalDivider(color = Gold)

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Tanggal Pemesanan",
                            color = Color.Gray
                        )

                        Text(
                            data.tanggal.substringBefore("T"),
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Jam Layanan",
                            color = Color.Gray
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
                            "Daftar Layanan",
                            fontWeight = FontWeight.Bold,
                            color = Maroon,
                            fontSize = 18.sp
                        )

                        if (data.detail.isEmpty()) {

                            Text(
                                "Rincian layanan belum tersedia",
                                color = Color.Gray
                            )
                        }

                        data.detail.forEach { layanan ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),

                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                Text(
                                    layanan.nama_layanan,

                                    modifier = Modifier.weight(1f)
                                )

                                Text(
                                    "Rp " +
                                            rupiah.format(layanan.harga)
                                )
                            }
                        }

                        HorizontalDivider(color = Gold)

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Total Harga",
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )

                        Text(
                            "Rp " +
                                    rupiah.format(data.total_harga),

                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Catatan",
                            color = Color.Gray
                        )

                        Text(
                            data.catatan
                                ?.takeIf { it.isNotBlank() }
                                ?: "-"
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Pembayaran dilakukan langsung di salon.",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (detailViewModel.dapatDiubah) {

                    Button(
                        onClick = {
                            detailViewModel.bukaEdit()
                        },

                        enabled =
                            !detailViewModel.isProcessing,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Maroon
                        )
                    ) {

                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("Edit Pemesanan")
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            konfirmasiBatal = true
                        },

                        enabled =
                            !detailViewModel.isProcessing,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {

                        Text(
                            "Batalkan Pemesanan",
                            color = Color.Red
                        )
                    }

                } else {

                    Text(
                        "Pemesanan dengan status ${data.status} " +
                                "tidak dapat diedit atau dibatalkan.",

                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (detailViewModel.isProcessing) {

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = Maroon
            )
        }

        if (detailViewModel.errorMessage.isNotBlank()) {

            Spacer(Modifier.height(12.dp))

            Text(
                detailViewModel.errorMessage,
                color = Color.Red,
                fontSize = 13.sp
            )

            if (data == null) {

                TextButton(
                    onClick = {
                        detailViewModel.ambilDetail(kode)
                    }
                ) {

                    Text("Coba Lagi")
                }
            }
        }

        if (detailViewModel.successMessage.isNotBlank()) {

            Spacer(Modifier.height(12.dp))

            Text(
                detailViewModel.successMessage,
                color = Color(0xFF15803D),
                fontSize = 13.sp
            )
        }
    }

    if (konfirmasiBatal) {

        AlertDialog(
            onDismissRequest = {
                konfirmasiBatal = false
            },

            title = {
                Text("Batalkan Pemesanan?")
            },

            text = {
                Text(
                    "Apakah Anda yakin ingin membatalkan " +
                            "pemesanan ini?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        konfirmasiBatal = false

                        detailViewModel.batalkanPemesanan()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626)
                    )
                ) {

                    Text("Ya, Batalkan")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        konfirmasiBatal = false
                    }
                ) {

                    Text("Kembali")
                }
            }
        )
    }

    if (konfirmasiEdit) {

        AlertDialog(
            onDismissRequest = {
                konfirmasiEdit = false
            },

            title = {
                Text("Simpan Perubahan?")
            },

            text = {
                Text(
                    "Pastikan layanan dan jadwal baru " +
                            "sudah sesuai."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        konfirmasiEdit = false

                        detailViewModel.simpanEdit()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )
                ) {

                    Text("Simpan")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        konfirmasiEdit = false
                    }
                ) {

                    Text("Batal")
                }
            }
        )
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