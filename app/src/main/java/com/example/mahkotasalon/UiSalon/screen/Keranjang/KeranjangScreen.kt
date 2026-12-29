package com.example.mahkotasalon.uiSalon.screen.keranjang

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahkotasalon.R
import com.example.mahkotasalon.data.keranjang.Keranjang
import java.text.NumberFormat
import java.util.Locale
import com.example.mahkotasalon.utils.formatTanggal

private val Maroon = Color(0xFF800035)
private val Gold = Color(0xFFF5D76E)
private val Background = Color(0xFFFFF5F8)

@Composable
fun KeranjangScreen(
    onCheckout: () -> Unit,
    onKembaliHome: () -> Unit,
    keranjangViewModel: KeranjangViewModel = viewModel()
) {

    var itemHapus by remember {
        mutableStateOf<Keranjang?>(null)
    }

    var konfirmasiCheckout by remember {
        mutableStateOf(false)
    }

    val rupiah = remember {

        NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )
    }

    LaunchedEffect(Unit) {

        keranjangViewModel.ambilKeranjang()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "Keranjang Saya",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Maroon
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text =
                "${keranjangViewModel.jumlahLayanan} layanan",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(20.dp))

        when {

            keranjangViewModel.isLoading -> {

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

            keranjangViewModel.daftarKeranjang.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.ShoppingCart,

                        contentDescription = null,

                        modifier = Modifier.size(80.dp),

                        tint = Maroon.copy(alpha = 0.5f)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = if (
                            keranjangViewModel.errorMessage
                                .isNotEmpty()
                        ) {
                            "Keranjang gagal dimuat"
                        } else {
                            "Keranjang masih kosong"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Maroon
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Silakan pilih layanan terlebih dahulu",
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = onKembaliHome,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Maroon
                        )
                    ) {

                        Text("Pilih Layanan")
                    }

                    TextButton(
                        onClick = {
                            keranjangViewModel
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

            else -> {

                LazyColumn(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items =
                            keranjangViewModel.daftarKeranjang,

                        key = {
                            it.id_keranjang
                        }

                    ) { item ->

                        CardKeranjang(
                            item = item,

                            harga = rupiah.format(
                                item.harga
                            ),

                            enabled =
                                !keranjangViewModel.isProcessing,

                            onHapus = {
                                itemHapus = item
                            }
                        )
                    }
                }
            }
        }

        if (
            keranjangViewModel.errorMessage.isNotEmpty()
        ) {

            Text(
                text =
                    keranjangViewModel.errorMessage,

                color = Color.Red,

                fontSize = 13.sp,

                modifier = Modifier.padding(
                    vertical = 8.dp
                )
            )
        }

        if (
            keranjangViewModel.successMessage.isNotEmpty()
        ) {

            Text(
                text =
                    keranjangViewModel.successMessage,

                color = Color(0xFF15803D),

                fontSize = 13.sp,

                modifier = Modifier.padding(
                    vertical = 8.dp
                )
            )
        }

        if (
            keranjangViewModel.daftarKeranjang.isNotEmpty()
        ) {

            Spacer(Modifier.height(12.dp))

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

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            "Jumlah Layanan",
                            color = Color.DarkGray
                        )

                        Text(
                            "${keranjangViewModel.jumlahLayanan}",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    HorizontalDivider(color = Gold)

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Total Harga",

                            fontWeight = FontWeight.Bold,

                            color = Maroon
                        )

                        Text(
                            text = "Rp " +
                                    rupiah.format(
                                        keranjangViewModel.totalHarga
                                    ),

                            fontSize = 20.sp,

                            fontWeight = FontWeight.Bold,

                            color = Maroon
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text =
                            "Pembayaran dilakukan langsung di salon.",

                        fontSize = 12.sp,

                        color = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {

                            if (
                                keranjangViewModel
                                    .validasiCheckout()
                            ) {

                                konfirmasiCheckout = true
                            }
                        },

                        enabled =
                            !keranjangViewModel.isLoading &&
                                    !keranjangViewModel.isProcessing &&
                                    keranjangViewModel.daftarKeranjang
                                        .isNotEmpty(),

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),

                        shape = RoundedCornerShape(12.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Maroon
                        )
                    ) {

                        Text(
                            "Checkout",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    itemHapus?.let { item ->

        AlertDialog(

            onDismissRequest = {
                itemHapus = null
            },

            title = {

                Text(
                    "Hapus Layanan",
                    color = Maroon,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    "Hapus ${item.nama_layanan} " +
                            "dari keranjang?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        keranjangViewModel.hapusLayanan(
                            item.id_keranjang
                        )

                        itemHapus = null
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )
                ) {

                    Text("Hapus")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        itemHapus = null
                    }
                ) {

                    Text(
                        "Batal",
                        color = Maroon
                    )
                }
            }
        )
    }

    if (konfirmasiCheckout) {

        AlertDialog(

            onDismissRequest = {
                konfirmasiCheckout = false
            },

            title = {

                Text(
                    "Konfirmasi Checkout",
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )
            },

            text = {

                Text(
                    "Lanjutkan pemesanan " +
                            "${keranjangViewModel.jumlahLayanan} layanan " +
                            "sesuai jadwal yang telah dipilih?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        konfirmasiCheckout = false

                        if (
                            keranjangViewModel
                                .validasiCheckout()
                        ) {

                            onCheckout()
                        }
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Maroon
                    )
                ) {

                    Text("Lanjutkan")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        konfirmasiCheckout = false
                    }
                ) {

                    Text(
                        "Batal",
                        color = Maroon
                    )
                }
            }
        )
    }
}

@Composable
private fun CardKeranjang(
    item: Keranjang,
    harga: String,
    enabled: Boolean,
    onHapus: () -> Unit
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(
                    gambarKeranjang(item.nama_layanan)
                ),

                contentDescription = item.nama_layanan,

                contentScale = ContentScale.Crop,

                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = item.nama_layanan,

                    fontSize = 16.sp,

                    fontWeight = FontWeight.Bold,

                    color = Maroon
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = "Tanggal: " +
                            formatTanggalKeranjang(item.tanggal),
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                Text(
                    text = "Jam: " +
                            item.jam_mulai.take(5) +
                            " - " +
                            item.jam_selesai.take(5),

                    fontSize = 12.sp,

                    color = Color.DarkGray
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Rp $harga",

                    fontWeight = FontWeight.Bold,

                    color = Maroon
                )
            }

            IconButton(
                onClick = onHapus,
                enabled = enabled
            ) {

                Icon(
                    imageVector = Icons.Default.Delete,

                    contentDescription = "Hapus layanan",

                    tint = Color(0xFFDC2626)
                )
            }
        }
    }
}

private fun gambarKeranjang(
    nama: String
): Int {

    return when (
        nama.trim().lowercase(Locale.ROOT)
    ) {

        "hair styling" ->
            R.drawable.hairstyling

        "blow dry" ->
            R.drawable.blowdry

        "potong rambut" ->
            R.drawable.potongrambut

        "hair spa" ->
            R.drawable.hairspa

        "keramas" ->
            R.drawable.keramas

        "pewarnaan rambut" ->
            R.drawable.pewarnaanrambut

        "rebonding" ->
            R.drawable.rebonding

        else ->
            R.drawable.logosalon
    }
}

private fun formatTanggalKeranjang(tanggal: String): String {
    return try {
        val bagian = tanggal.substringBefore("T").split("-")

        if (bagian.size != 3) return tanggal

        "${bagian[2]}-${bagian[1]}-${bagian[0]}"
    } catch (e: Exception) {
        tanggal
    }
}