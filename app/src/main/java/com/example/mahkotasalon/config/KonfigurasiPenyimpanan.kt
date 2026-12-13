package com.example.mahkotasalon.config

import android.content.Context
import com.example.mahkotasalon.data.penyimpanan.TokenDataStore

object KonfigurasiPenyimpanan {
    lateinit var tokenDataStore: TokenDataStore
        private set

    fun inisialisasi(context: Context) {
        tokenDataStore = TokenDataStore(context.applicationContext)
    }
}