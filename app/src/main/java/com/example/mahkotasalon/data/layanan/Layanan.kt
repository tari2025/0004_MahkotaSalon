package com.example.mahkotasalon.data.layanan

import com.google.gson.annotations.SerializedName

data class Layanan(

    @SerializedName(
        value = "id_layanan",
        alternate = ["id_service"]
    )
    val id_layanan: String = "",

    @SerializedName(
        value = "nama_layanan",
        alternate = ["name_service"]
    )
    val nama_layanan: String = "",

    @SerializedName(
        value = "deskripsi",
        alternate = ["description"]
    )
    val deskripsi: String? = null,

    @SerializedName(
        value = "harga",
        alternate = ["price"]
    )
    val harga: Double = 0.0,

    @SerializedName(
        value = "durasi_menit",
        alternate = ["duration_minute"]
    )
    val durasi_menit: Int? = null,

    @SerializedName(
        value = "gambar",
        alternate = ["pictures"]
    )
    val gambar: String? = null
)