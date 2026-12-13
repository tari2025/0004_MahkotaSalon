package com.example.mahkotasalon.data.jadwal

import com.google.gson.annotations.SerializedName

data class Jadwal(

    @SerializedName("id_jadwal")
    val id_jadwal: String = "",

    @SerializedName("tanggal")
    val tanggal: String = "",

    @SerializedName("jam_mulai")
    val jam_mulai: String = "",

    @SerializedName("jam_selesai")
    val jam_selesai: String = "",

    @SerializedName("kuota")
    val kuota: Int = 0,

    @SerializedName("tersedia")
    val tersedia: Boolean = false
)