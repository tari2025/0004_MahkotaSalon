package com.example.mahkotasalon

import android.app.Application
import com.example.mahkotasalon.config.KonfigurasiPenyimpanan

class MahkotaSalonApp : Application() {
    override fun onCreate() {
        super.onCreate()
        KonfigurasiPenyimpanan.inisialisasi(this)
    }
}