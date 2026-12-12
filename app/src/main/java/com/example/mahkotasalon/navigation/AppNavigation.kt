
package com.example.mahkotasalon.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.mahkotasalon.uiSalon.screen.auth.LoginScreen
import com.example.mahkotasalon.uiSalon.screen.auth.RegisterScreen
import com.example.mahkotasalon.uiSalon.screen.layanan.LayananScreen
import com.example.mahkotasalon.uiSalon.screen.keranjang.KeranjangScreen
import com.example.mahkotasalon.uiSalon.screen.keranjang.KeranjangViewModel
import com.example.mahkotasalon.uiSalon.screen.jadwal.JadwalScreen
import com.example.mahkotasalon.uiSalon.screen.jadwal.JadwalViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val keranjangViewModel: KeranjangViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Rute.Login.route
    ) {

        // =========================
        // HALAMAN LOGIN
        // =========================
        composable(Rute.Login.route) {

            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Rute.Layanan.route) {
                        popUpTo(Rute.Login.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },

                onNavigateToRegister = {
                    navController.navigate(Rute.Register.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // =========================
        // HALAMAN REGISTER
        // =========================
        composable(Rute.Register.route) {

            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack()
                },

                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // =========================
        // HALAMAN BERANDA / LAYANAN
        // =========================
        composable(Rute.Layanan.route) {

            LayananScreen(
                keranjangViewModel = keranjangViewModel,

                onBukaKeranjang = {
                    navController.navigate(Rute.Keranjang.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // =========================
        // HALAMAN KERANJANG
        // =========================
        composable(Rute.Keranjang.route) {

            KeranjangScreen(
                keranjangViewModel = keranjangViewModel,

                onKembali = {
                    navController.popBackStack()
                },

                onPesanSekarang = {

                    if (keranjangViewModel.keranjang.isNotEmpty()) {

                        navController.navigate(Rute.Jadwal.route) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        // =========================
        // HALAMAN PILIH JADWAL
        // =========================
        composable(Rute.Jadwal.route) {

            val jadwalViewModel: JadwalViewModel = viewModel()

            JadwalScreen(
                jadwalViewModel = jadwalViewModel,

                onKembali = {
                    navController.popBackStack()
                }
            )
        }
    }
}
