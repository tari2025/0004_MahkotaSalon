
package com.example.mahkotasalon.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

import com.example.mahkotasalon.data.penyimpanan.TokenDataStore
import com.example.mahkotasalon.data.user.RefreshRequest
import com.example.mahkotasalon.remote.ApiClient

import com.example.mahkotasalon.uiSalon.screen.auth.LoginScreen
import com.example.mahkotasalon.uiSalon.screen.auth.RegisterScreen
import com.example.mahkotasalon.uiSalon.screen.layanan.LayananScreen
import com.example.mahkotasalon.uiSalon.screen.jadwal.JadwalScreen
import com.example.mahkotasalon.uiSalon.screen.keranjang.KeranjangScreen
import com.example.mahkotasalon.uiSalon.screen.checkout.CheckoutScreen
import com.example.mahkotasalon.uiSalon.screen.riwayat.RiwayatScreen
import com.example.mahkotasalon.uiSalon.screen.status.StatusPemesananScreen
import com.example.mahkotasalon.uiSalon.screen.detailpemesanan.DetailPemesananScreen

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import java.util.UUID

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    val tokenDataStore = remember {
        TokenDataStore(context.applicationContext)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route

    var sesiSiap by remember {
        mutableStateOf(false)
    }

    var startDestination by remember {
        mutableStateOf(Rute.Login.route)
    }

    var tampilDialogLogout by remember {
        mutableStateOf(false)
    }

    var isLogout by remember {
        mutableStateOf(false)
    }

    val accessToken by
    tokenDataStore.getToken.collectAsState(
        initial = null
    )

    val halamanPublik = setOf(
        Rute.Login.route,
        Rute.Register.route
    )

    val halamanBottomBar = setOf(
        Rute.Layanan.route,
        Rute.Keranjang.route,
        Rute.Riwayat.route
    )

    // =====================================
    // MEMERIKSA SESI LOGIN
    // =====================================

    LaunchedEffect(Unit) {

        val token = tokenDataStore.getToken.first()

        startDestination =
            if (token.isNullOrBlank()) {
                Rute.Login.route
            } else {
                Rute.Layanan.route
            }

        sesiSiap = true
    }

    // =====================================
    // PENGALIHAN KETIKA SESI HABIS
    // =====================================

    LaunchedEffect(
        sesiSiap,
        accessToken,
        currentRoute,
        isLogout
    ) {

        if (
            sesiSiap &&
            accessToken.isNullOrBlank() &&
            currentRoute != null &&
            currentRoute !in halamanPublik &&
            !isLogout
        ) {

            navController.navigate(Rute.Login.route) {

                popUpTo(navController.graph.id) {
                    inclusive = true
                }

                launchSingleTop = true
            }
        }
    }

    // =====================================
    // FUNGSI KEMBALI
    // =====================================

    fun kembali() {
        navController.popBackStack()
    }

    // =====================================
    // FUNGSI KEMBALI KE HOME
    // =====================================

    fun bukaHome() {

        val berhasilKembali = navController.popBackStack(
            Rute.Layanan.route,
            inclusive = false
        )

        if (!berhasilKembali) {
            navController.navigate(Rute.Layanan.route) {
                launchSingleTop = true
            }
        }
    }

    // =====================================
    // FUNGSI DETAIL PEMESANAN
    // =====================================

    fun bukaDetailPemesanan(kode: String) {

        if (kodeValid(kode)) {

            navController.navigate(
                Rute.DetailPemesanan.buatRute(kode)
            )

        } else {

            scope.launch {
                snackbarHostState.showSnackbar(
                    "Kode pemesanan tidak valid"
                )
            }
        }
    }

    // =====================================
    // LOADING PEMERIKSAAN SESI
    // =====================================

    if (!sesiSiap) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator(
                color = Color(0xFF800035)
            )
        }

        return
    }

    // =====================================
    // SCAFFOLD
    // =====================================

    Scaffold(

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        bottomBar = {

            if (currentRoute in halamanBottomBar) {

                BottomNavigationBar(
                    navController = navController,
                    onHomeClick = {
                        bukaHome()
                    }
                )
            }
        }

    ) { paddingValues ->

        NavHost(

            navController = navController,

            startDestination = startDestination,

            modifier = Modifier.padding(paddingValues)

        ) {

            // =====================================
            // LOGIN
            // =====================================

            composable(Rute.Login.route) {

                LoginScreen(

                    onLoginSuccess = {

                        navController.navigate(
                            Rute.Layanan.route
                        ) {

                            popUpTo(Rute.Login.route) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    },

                    onNavigateToRegister = {

                        navController.navigate(
                            Rute.Register.route
                        )
                    }
                )
            }

            // =====================================
            // REGISTER
            // =====================================

            composable(Rute.Register.route) {

                RegisterScreen(

                    onRegisterSuccess = {

                        navController.popBackStack(
                            Rute.Login.route,
                            inclusive = false
                        )

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Registrasi berhasil. Silakan login."
                            )
                        }
                    },

                    onNavigateBackToLogin = {
                        kembali()
                    }
                )
            }

            // =====================================
            // HOME / LAYANAN
            // =====================================

            composable(Rute.Layanan.route) {

                LayananScreen(

                    onPesan = { idLayanan ->

                        if (uuidValid(idLayanan)) {

                            navController.navigate(
                                Rute.Jadwal.buatRute(idLayanan)
                            )

                        } else {

                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "ID layanan tidak valid"
                                )
                            }
                        }
                    },

                    onLogout = {
                        tampilDialogLogout = true
                    }
                )
            }

            // =====================================
            // JADWAL
            // =====================================

            composable(

                route = Rute.Jadwal.route,

                arguments = listOf(
                    navArgument("idLayanan") {
                        type = NavType.StringType
                    }
                )

            ) { entry ->

                val idLayanan =
                    entry.arguments
                        ?.getString("idLayanan")
                        .orEmpty()

                if (uuidValid(idLayanan)) {

                    JadwalScreen(

                        idLayanan = idLayanan,

                        onBack = {
                            kembali()
                        },

                        onSuccess = {

                            navController.navigate(
                                Rute.Keranjang.route
                            ) {

                                popUpTo(Rute.Layanan.route) {
                                    inclusive = false
                                }

                                launchSingleTop = true
                            }
                        }
                    )

                } else {

                    HalamanTidakValid(
                        onKembali = {
                            kembali()
                        }
                    )
                }
            }

            // =====================================
            // KERANJANG
            // =====================================

            composable(Rute.Keranjang.route) {

                KeranjangScreen(

                    onKembaliHome = {
                        bukaHome()
                    },

                    onCheckout = {

                        navController.navigate(
                            Rute.Checkout.route
                        )
                    }
                )
            }

            // =====================================
            // CHECKOUT
            // =====================================

            composable(Rute.Checkout.route) {

                CheckoutScreen(

                    onBack = {
                        kembali()
                    },

                    onRiwayat = {

                        navController.navigate(
                            Rute.Riwayat.route
                        ) {

                            popUpTo(Rute.Layanan.route) {
                                inclusive = false
                            }

                            launchSingleTop = true
                        }
                    },

                    onHome = {
                        bukaHome()
                    }
                )
            }

            // =====================================
            // RIWAYAT PEMESANAN
            // =====================================

            composable(Rute.Riwayat.route) {

                RiwayatScreen(

                    onDetail = { kode ->

                        bukaDetailPemesanan(kode)
                    }
                )
            }

            // =====================================
            // DETAIL PEMESANAN
            // =====================================

            composable(

                route = Rute.DetailPemesanan.route,

                arguments = listOf(
                    navArgument("kode") {
                        type = NavType.StringType
                    }
                )

            ) { entry ->

                val kode =
                    entry.arguments
                        ?.getString("kode")
                        .orEmpty()

                if (kodeValid(kode)) {

                    DetailPemesananScreen(

                        kode = kode,

                        onBack = {
                            kembali()
                        }
                    )

                } else {

                    HalamanTidakValid(
                        onKembali = {
                            kembali()
                        }
                    )
                }
            }

            // =====================================
            // STATUS PEMESANAN
            // =====================================

            composable(

                route = Rute.Status.route,

                arguments = listOf(
                    navArgument("kode") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )

            ) { entry ->

                val kode =
                    entry.arguments
                        ?.getString("kode")
                        .orEmpty()

                if (
                    kode.isBlank() ||
                    kodeValid(kode)
                ) {

                    StatusPemesananScreen(

                        kode = kode,

                        onBack = {
                            kembali()
                        },

                        onDetail = { kodePesanan ->

                            bukaDetailPemesanan(
                                kodePesanan
                            )
                        }
                    )

                } else {

                    HalamanTidakValid(
                        onKembali = {
                            kembali()
                        }
                    )
                }
            }
        }
    }

    // =====================================
    // DIALOG KONFIRMASI LOGOUT
    // =====================================

    if (tampilDialogLogout) {

        AlertDialog(

            onDismissRequest = {

                if (!isLogout) {
                    tampilDialogLogout = false
                }
            },

            title = {
                Text("Keluar Akun")
            },

            text = {
                Text(
                    "Apakah Anda yakin ingin keluar " +
                            "dari akun MahkotaSalon?"
                )
            },

            confirmButton = {

                TextButton(

                    enabled = !isLogout,

                    onClick = {

                        if (!isLogout) {

                            isLogout = true

                            scope.launch {

                                var pesanLogout = ""

                                try {

                                    val refreshToken =
                                        tokenDataStore
                                            .getRefreshToken
                                            .first()

                                    if (!refreshToken.isNullOrBlank()) {

                                        val response =
                                            ApiClient.instance.logout(

                                                RefreshRequest(
                                                    refresh_token =
                                                        refreshToken
                                                )
                                            )

                                        if (!response.isSuccessful) {

                                            pesanLogout =
                                                "Logout server gagal. " +
                                                        "Sesi lokal dihapus."
                                        }
                                    }

                                } catch (e: CancellationException) {

                                    throw e

                                } catch (e: Exception) {

                                    pesanLogout =
                                        "Server tidak dapat dihubungi. " +
                                                "Sesi lokal dihapus."
                                }

                                try {

                                    tokenDataStore.clearTokens()

                                    tampilDialogLogout = false

                                    navController.navigate(
                                        Rute.Login.route
                                    ) {

                                        popUpTo(navController.graph.id) {
                                            inclusive = true
                                        }

                                        launchSingleTop = true
                                    }

                                    if (pesanLogout.isNotBlank()) {

                                        snackbarHostState.showSnackbar(
                                            pesanLogout
                                        )
                                    }

                                } catch (e: CancellationException) {

                                    throw e

                                } catch (e: Exception) {

                                    snackbarHostState.showSnackbar(
                                        "Gagal menghapus sesi login"
                                    )

                                } finally {

                                    isLogout = false
                                }
                            }
                        }
                    }

                ) {

                    Text(
                        text = if (isLogout) {
                            "Memproses..."
                        } else {
                            "Keluar"
                        },
                        color = Color.Red
                    )
                }
            },

            dismissButton = {

                TextButton(

                    enabled = !isLogout,

                    onClick = {
                        tampilDialogLogout = false
                    }

                ) {
                    Text("Batal")
                }
            }
        )
    }
}

// =====================================
// VALIDASI UUID
// =====================================

private fun uuidValid(id: String): Boolean {

    return try {

        UUID.fromString(id)
            .toString()
            .equals(id, ignoreCase = true)

    } catch (e: IllegalArgumentException) {

        false
    }
}

// =====================================
// VALIDASI KODE PEMESANAN
// =====================================

private fun kodeValid(kode: String): Boolean {

    return kode.isNotBlank() &&
            kode.length <= 20 &&
            kode.matches(
                Regex("^[a-zA-Z0-9-]+$")
            ) &&
            kode.any {
                it.isLetterOrDigit()
            }
}

// =====================================
// HALAMAN DATA TIDAK VALID
// =====================================

@Composable
private fun HalamanTidakValid(
    onKembali: () -> Unit
) {

    Column(

        modifier = Modifier.fillMaxSize(),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center

    ) {

        Text(
            text = "Data atau alamat halaman tidak valid",
            color = Color.Red
        )

        TextButton(
            onClick = onKembali
        ) {

            Text("Kembali")
        }
    }
}
