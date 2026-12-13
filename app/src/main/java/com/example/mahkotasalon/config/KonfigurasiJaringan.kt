package com.example.mahkotasalon.config

import android.content.Context
import com.example.mahkotasalon.remote.ApiClient
import com.example.mahkotasalon.remote.ApiService

object KonfigurasiJaringan {

    fun init(context: Context) {

        ApiClient.init(
            context.applicationContext
        )
    }

    val apiService: ApiService

        get() = ApiClient.instance
}