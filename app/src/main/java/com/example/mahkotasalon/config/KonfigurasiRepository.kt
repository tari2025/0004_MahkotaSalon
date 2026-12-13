package com.example.mahkotasalon.config

import com.example.mahkotasalon.remote.ApiClient
import com.example.mahkotasalon.data.user.UserRepository
import com.example.mahkotasalon.data.layanan.LayananRepository
import com.example.mahkotasalon.data.jadwal.JadwalRepository
import com.example.mahkotasalon.data.keranjang.KeranjangRepository
import com.example.mahkotasalon.data.pemesanan.PemesananRepository

object KonfigurasiRepository {

    val userRepository: UserRepository
        get() = UserRepository()

    val layananRepository: LayananRepository
        get() = LayananRepository(ApiClient.instance)

    val jadwalRepository: JadwalRepository
        get() = JadwalRepository(ApiClient.instance)

    val keranjangRepository: KeranjangRepository
        get() = KeranjangRepository(ApiClient.instance)

    val pemesananRepository: PemesananRepository
        get() = PemesananRepository(ApiClient.instance)
}