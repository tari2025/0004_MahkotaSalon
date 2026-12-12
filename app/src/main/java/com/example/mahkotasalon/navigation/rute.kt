
package com.example.mahkotasalon.navigation

sealed class Rute(val route: String) {

    object Login : Rute("login")

    object Register : Rute("register")

    object Layanan : Rute("layanan")

    object Keranjang : Rute("keranjang")

    object Jadwal : Rute("jadwal")

    object DetailPemesanan : Rute("detail_pemesanan")

    object Status : Rute("status/{kode}") {

        fun buatRute(kode: String): String {
            return "status/$kode"
        }
    }

    object Riwayat : Rute("riwayat")
}
