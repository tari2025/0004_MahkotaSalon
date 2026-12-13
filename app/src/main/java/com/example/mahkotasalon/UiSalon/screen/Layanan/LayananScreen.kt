package com.example.mahkotasalon.uiSalon.screen.layanan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ExitToApp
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
import com.example.mahkotasalon.data.layanan.Layanan
import java.text.NumberFormat
import java.util.Locale

private val Burgundy = Color(0xFF831843)
private val Pink = Color(0xFFDB2777)
private val BackgroundSalon = Color(0xFFFFF5F8)
private val Gold = Color(0xFFE9C88D)

@Composable
fun LayananScreen(
    onPesan: (String) -> Unit,
    onLogout: () -> Unit,
    layananViewModel: LayananViewModel = viewModel()
) {

    var layananTerpilih by remember {
        mutableStateOf<Layanan?>(null)
    }

    var tampilLogout by remember {
        mutableStateOf(false)
    }

    var pesanError by remember {
        mutableStateOf("")
    }

    val rupiah = remember {
        NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )
    }

    fun pesanLayanan(layanan: Layanan) {

        if (!layananViewModel.layananValid(layanan)) {

            pesanError = "Data layanan tidak valid"

        } else {

            layananTerpilih = null

            onPesan(layanan.id_layanan)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSalon)
            .safeDrawingPadding()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "Mahkota Beauty Salon",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Burgundy,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    tampilLogout = true
                }
            ) {

                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Logout",
                    tint = Burgundy
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(14.dp),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            item(
                span = { GridItemSpan(maxLineSpan) }
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.logosalon
                    ),
                    contentDescription = "Logo Mahkota Salon",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF60052F))
                )
            }

            item(
                span = { GridItemSpan(maxLineSpan) }
            ) {

                Column {

                    Text(
                        text = "Selamat datang!",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Burgundy
                    )

                    Text(
                        text = "Temukan perawatan terbaik untukmu.",
                        color = Color.DarkGray,
                        fontSize = 14.sp
                    )
                }
            }

            item(
                span = { GridItemSpan(maxLineSpan) }
            ) {

                OutlinedTextField(
                    value = layananViewModel.pencarian,

                    onValueChange = {
                        layananViewModel.ubahPencarian(it)
                    },

                    placeholder = {
                        Text("Cari layanan...")
                    },

                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = Burgundy
                        )
                    },

                    isError =
                        layananViewModel.errorPencarian
                            .isNotEmpty(),

                    supportingText = {

                        if (
                            layananViewModel.errorPencarian
                                .isNotEmpty()
                        ) {

                            Text(
                                layananViewModel.errorPencarian
                            )
                        }
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Burgundy,
                        unfocusedBorderColor = Gold,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            item(
                span = { GridItemSpan(maxLineSpan) }
            ) {

                Text(
                    text = "Layanan Kami",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Burgundy
                )
            }

            when {

                layananViewModel.isLoading -> {

                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment =
                                Alignment.Center
                        ) {

                            CircularProgressIndicator(
                                color = Burgundy
                            )
                        }
                    }
                }

                layananViewModel.errorMessage
                    .isNotEmpty() -> {

                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text =
                                    layananViewModel.errorMessage,
                                color = Color.Red
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    layananViewModel
                                        .ambilLayanan()
                                },
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = Burgundy
                                    )
                            ) {

                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                layananViewModel.hasilPencarian
                    .isEmpty() -> {

                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {

                        Text(
                            text = if (
                                layananViewModel.pencarian
                                    .isBlank()
                            ) {
                                "Belum ada layanan tersedia"
                            } else {
                                "Layanan tidak ditemukan"
                            },
                            color = Color.Gray
                        )
                    }
                }

                else -> {

                    items(
                        items =
                            layananViewModel.hasilPencarian,
                        key = { it.id_layanan }
                    ) { layanan ->

                        CardLayanan(
                            layanan = layanan,
                            harga = rupiah.format(
                                layanan.harga
                            ),
                            onDetail = {
                                layananTerpilih = layanan
                            },
                            onPesan = {
                                pesanLayanan(layanan)
                            }
                        )
                    }
                }
            }
        }
    }

    layananTerpilih?.let { layanan ->

        AlertDialog(
            onDismissRequest = {
                layananTerpilih = null
            },

            containerColor = Color.White,

            title = {

                Text(
                    text = layanan.nama_layanan,
                    color = Burgundy,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Image(
                        painter = painterResource(
                            gambarLayanan(layanan)
                        ),
                        contentDescription =
                            layanan.nama_layanan,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(
                                RoundedCornerShape(16.dp)
                            )
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Tentang Layanan",
                        fontWeight = FontWeight.Bold,
                        color = Burgundy
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        layanan.deskripsi
                            ?.takeIf { it.isNotBlank() }
                            ?: "Deskripsi belum tersedia"
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Durasi: " +
                                (
                                        layanan.durasi_menit
                                            ?.let { "$it menit" }
                                            ?: "Belum tersedia"
                                        )
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Rp " +
                                rupiah.format(layanan.harga),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Pink
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = {
                        pesanLayanan(layanan)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Burgundy
                    )
                ) {

                    Text("Pesan")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        layananTerpilih = null
                    }
                ) {

                    Text(
                        text = "Tutup",
                        color = Burgundy
                    )
                }
            }
        )
    }

    if (tampilLogout) {

        AlertDialog(
            onDismissRequest = {
                tampilLogout = false
            },

            title = {
                Text("Konfirmasi Logout")
            },

            text = {
                Text("Apakah kamu yakin ingin keluar?")
            },

            confirmButton = {

                Button(
                    onClick = {
                        tampilLogout = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Burgundy
                    )
                ) {

                    Text("Keluar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        tampilLogout = false
                    }
                ) {

                    Text("Batal")
                }
            }
        )
    }

    if (pesanError.isNotEmpty()) {

        AlertDialog(
            onDismissRequest = {
                pesanError = ""
            },
            title = {
                Text("Peringatan")
            },
            text = {
                Text(pesanError)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pesanError = ""
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun CardLayanan(
    layanan: Layanan,
    harga: String,
    onDetail: () -> Unit,
    onPesan: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Image(
            painter = painterResource(
                gambarLayanan(layanan)
            ),
            contentDescription = layanan.nama_layanan,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        )

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = layanan.nama_layanan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Burgundy,
                minLines = 2
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Rp $harga",
                color = Pink,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(10.dp))

            // TOMBOL DETAIL DI ATAS
            OutlinedButton(
                onClick = onDetail,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Burgundy
                )
            ) {

                Text(
                    text = "Lihat Detail",
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(4.dp))

            // TOMBOL PESAN DI BAWAH
            Button(
                onClick = onPesan,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Burgundy
                )
            ) {

                Text(
                    text = "Pesan",
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun gambarLayanan(
    layanan: Layanan
): Int {

    return when (
        layanan.nama_layanan
            .trim()
            .lowercase(Locale.ROOT)
    ) {

        "hair styling" -> R.drawable.hairstyling

        "blow dry" -> R.drawable.blowdry

        "potong rambut" -> R.drawable.potongrambut

        "hair spa" -> R.drawable.hairspa

        "keramas" -> R.drawable.keramas

        "pewarnaan rambut" ->
            R.drawable.pewarnaanrambut

        "rebonding" -> R.drawable.rebonding

        else -> R.drawable.logosalon
    }
}