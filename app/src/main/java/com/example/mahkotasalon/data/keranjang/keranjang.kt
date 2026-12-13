package com.example.mahkotasalon.data.keranjang

import com.google.gson.annotations.SerializedName

data class Keranjang(

    val id_keranjang: String = "",

    val id_user: String = "",

    val id_layanan: String = "",

    val id_jadwal: String = "",

    val nama_layanan: String = "",

    val harga: Double = 0.0,

    val tanggal: String = "",

    val jam_mulai: String = "",

    val jam_selesai: String = "",

    val gambar: String? = null,

    val created_at: String? = null
)

data class KeranjangResponse(

    @SerializedName(
        value = "data",
        alternate = ["keranjang", "items"]
    )
    val data: List<Keranjang> = emptyList(),

    val total_harga: Double? = null,

    val jumlah_layanan: Int? = null
)