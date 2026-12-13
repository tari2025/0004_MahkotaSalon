package com.example.mahkotasalon.remote

import com.example.mahkotasalon.data.penyimpanan.TokenDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuInterceptor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val request = chain.request()

        val path = request.url.encodedPath.trimEnd('/')

        val endpointPublik = setOf(
            "/api/login",
            "/api/register",
            "/api/refresh"
        )

        // Endpoint publik tidak membutuhkan access token

        if (path in endpointPublik) {

            return chain.proceed(request)
        }

        val accessToken = runBlocking {

            tokenDataStore.getToken.first()
        }

        // Jangan mengirim token kosong

        if (accessToken.isNullOrBlank()) {

            return chain.proceed(request)
        }

        val requestBaru = request.newBuilder()

            .header(
                "Authorization",
                "Bearer $accessToken"
            )

            .build()

        return chain.proceed(requestBaru)
    }
}