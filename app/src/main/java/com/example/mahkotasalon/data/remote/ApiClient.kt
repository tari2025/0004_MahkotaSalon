package com.example.mahkotasalon.remote

import android.content.Context
import com.example.mahkotasalon.data.penyimpanan.TokenDataStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    private const val BASE_URL =
        "http://10.0.2.2:3000/"

    @Volatile
    private var apiService: ApiService? = null

    @Synchronized
    fun init(context: Context) {

        if (apiService != null) return

        val tokenDataStore =
            TokenDataStore(context.applicationContext)

        // CLIENT KHUSUS REFRESH TOKEN

        val refreshClient = OkHttpClient.Builder()

            .connectTimeout(
                30,
                TimeUnit.SECONDS
            )

            .readTimeout(
                30,
                TimeUnit.SECONDS
            )

            .writeTimeout(
                30,
                TimeUnit.SECONDS
            )

            .build()

        val refreshApiService = Retrofit.Builder()

            .baseUrl(BASE_URL)

            .client(refreshClient)

            .addConverterFactory(
                GsonConverterFactory.create()
            )

            .build()

            .create(ApiService::class.java)

        // CLIENT UTAMA

        val client = OkHttpClient.Builder()

            .connectTimeout(
                30,
                TimeUnit.SECONDS
            )

            .readTimeout(
                30,
                TimeUnit.SECONDS
            )

            .writeTimeout(
                30,
                TimeUnit.SECONDS
            )

            .addInterceptor(
                AuInterceptor(tokenDataStore)
            )

            .authenticator(
                TokenAuthenticator(
                    tokenDataStore,
                    refreshApiService
                )
            )

            .build()

        apiService = Retrofit.Builder()

            .baseUrl(BASE_URL)

            .client(client)

            .addConverterFactory(
                GsonConverterFactory.create()
            )

            .build()

            .create(ApiService::class.java)
    }

    val instance: ApiService

        get() = checkNotNull(apiService) {

            "ApiClient belum diinisialisasi"
        }
}