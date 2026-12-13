package com.example.mahkotasalon.navigation

import android.net.Uri

sealed class Rute(val route: String) {

    object Login : Rute("login")

    object Register : Rute("register")

    object Layanan : Rute("layanan")

    object DetailLayanan :
        Rute("detail_layanan/{idLayanan}") {

        fun buatRute(idLayanan: String): String {

            return "detail_layanan/${Uri.encode(idLayanan)}"
        }
    }

    object Jadwal : Rute("jadwal/{idLayanan}") {

        fun buatRute(idLayanan: String): String {

            return "jadwal/${Uri.encode(idLayanan)}"
        }
    }

    object Keranjang : Rute("keranjang")

    object Checkout : Rute("checkout")

    object Riwayat : Rute("riwayat")

    object DetailPemesanan :
        Rute("detail_pemesanan/{kode}") {

        fun buatRute(kode: String): String {

            return "detail_pemesanan/${Uri.encode(kode)}"
        }
    }

    object Status : Rute("status?kode={kode}") {

        fun buatRute(kode: String = ""): String {

            return "status?kode=${Uri.encode(kode)}"
        }
    }
}