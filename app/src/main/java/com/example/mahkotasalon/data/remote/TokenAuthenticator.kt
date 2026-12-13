package com.example.mahkotasalon.remote

import com.example.mahkotasalon.data.penyimpanan.TokenDataStore
import com.example.mahkotasalon.data.user.RefreshRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(

    private val tokenDataStore: TokenDataStore,

    private val refreshApiService: ApiService

) : Authenticator {

    private val refreshLock = Any()

    override fun authenticate(

        route: Route?,

        response: Response

    ): Request? {

        val path = response.request.url
            .encodedPath.trimEnd('/')

        val endpointDikecualikan = setOf(
            "/api/login",
            "/api/register",
            "/api/refresh",
            "/api/logout"
        )

        // Jangan refresh token pada endpoint autentikasi

        if (path in endpointDikecualikan) {

            return null
        }

        // Mencegah refresh token berulang tanpa batas

        if (jumlahResponse(response) >= 2) {

            return null
        }

        val tokenLama = response.request
            .header("Authorization")
            ?.removePrefix("Bearer ")
            ?.trim()

        if (tokenLama.isNullOrBlank()) {

            return null
        }

        return synchronized(refreshLock) {

            runBlocking<Request?> {

                try {

                    val accessTokenSaatIni =
                        tokenDataStore.getToken.first()

                    // Sesi sudah tidak tersedia

                    if (accessTokenSaatIni.isNullOrBlank()) {

                        return@runBlocking null
                    }

                    // Jika request lain sudah memperbarui token

                    if (accessTokenSaatIni != tokenLama) {

                        return@runBlocking response.request
                            .newBuilder()
                            .header(
                                "Authorization",
                                "Bearer $accessTokenSaatIni"
                            )
                            .build()
                    }

                    val refreshToken =
                        tokenDataStore.getRefreshToken.first()

                    if (refreshToken.isNullOrBlank()) {

                        tokenDataStore.clearTokens()

                        return@runBlocking null
                    }

                    val hasilRefresh =
                        refreshApiService.refresh(

                            RefreshRequest(
                                refresh_token = refreshToken
                            )
                        )

                    // Pastikan sesi belum berubah selama refresh

                    if (
                        tokenDataStore.getToken.first()
                        != accessTokenSaatIni ||
                        tokenDataStore.getRefreshToken.first()
                        != refreshToken
                    ) {

                        return@runBlocking null
                    }

                    if (!hasilRefresh.isSuccessful) {

                        if (
                            hasilRefresh.code() in
                            listOf(400, 401, 403)
                        ) {

                            tokenDataStore.clearTokens()
                        }

                        return@runBlocking null
                    }

                    val body = hasilRefresh.body()

                    val accessTokenBaru =
                        body?.access_token

                    val refreshTokenBaru =
                        body?.refresh_token

                    if (
                        accessTokenBaru.isNullOrBlank() ||
                        refreshTokenBaru.isNullOrBlank()
                    ) {

                        return@runBlocking null
                    }

                    tokenDataStore.saveTokens(
                        accessTokenBaru,
                        refreshTokenBaru
                    )

                    // Ulangi request dengan access token baru

                    response.request
                        .newBuilder()
                        .header(
                            "Authorization",
                            "Bearer $accessTokenBaru"
                        )
                        .build()

                } catch (e: Exception) {

                    // Gangguan jaringan tidak langsung
                    // menghapus sesi pengguna

                    null
                }
            }
        }
    }

    private fun jumlahResponse(
        response: Response
    ): Int {

        var jumlah = 1

        var sebelumnya = response.priorResponse

        while (sebelumnya != null) {

            jumlah++

            sebelumnya = sebelumnya.priorResponse
        }

        return jumlah
    }
}