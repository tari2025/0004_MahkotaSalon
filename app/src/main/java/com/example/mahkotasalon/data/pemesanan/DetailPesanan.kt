package com.example.mahkotasalon.data.pemesanan

data class DetailPesanan(
    val id_detail: String = "",
    val id_pemesanan: String = "",
    val id_layanan: String = "",
    val nama_layanan: String = "",
    val harga: Double = 0.0
)