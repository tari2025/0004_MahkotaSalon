
package com.example.mahkotasalon.data.pemesanan

data class Pemesanan(

    val id_pemesanan: String = "",

    val kode_pemesanan: String = "",

    val id_user: String = "",

    val id_jadwal: String = "",

    val tanggal: String = "",

    val jam_mulai: String = "",

    val jam_selesai: String = "",

    val status: String = "",

    val total_harga: Double = 0.0,

    val catatan: String? = null,

    val created_at: String? = null,

    val detail: List<DetailPesanan> = emptyList(),

    val updated_at: String? = null
)

class PemesananRequest

data class PemesananResponse(

    val message: String = "",

    val jumlah_pemesanan: Int = 0,

    val data: List<Pemesanan> = emptyList()
)
