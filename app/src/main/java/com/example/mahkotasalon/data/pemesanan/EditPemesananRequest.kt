package com.example.mahkotasalon.data.pemesanan

data class EditPemesananRequest(

    val id_jadwal: String,

    val id_layanan: List<String>,

    val catatan: String? = null
)