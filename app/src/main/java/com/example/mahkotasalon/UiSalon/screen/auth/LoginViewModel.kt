package com.example.mahkotasalon.uiSalon.screen.auth

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.user.LoginRequest
import com.example.mahkotasalon.data.penyimpanan.TokenDataStore
import com.example.mahkotasalon.remote.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

class LoginViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val apiService = ApiClient.instance

    private val tokenDataStore =
        TokenDataStore(application)

    var email by mutableStateOf("")

    var password by mutableStateOf("")

    var isLoading by mutableStateOf(false)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    private fun validasiLogin(): Boolean {

        val identitas = email.trim()

        if (identitas.isBlank()) {

            errorMessage =
                "Email atau username wajib diisi"

            return false
        }

        if (identitas.length > 100) {

            errorMessage =
                "Email atau username terlalu panjang"

            return false
        }

        if (identitas.contains("@")) {

            if (!Patterns.EMAIL_ADDRESS
                    .matcher(identitas).matches()
            ) {

                errorMessage =
                    "Format email tidak valid"

                return false
            }

        } else {

            if (!identitas.matches(
                    Regex("^[a-zA-Z0-9_]{1,50}$")
                )
            ) {

                errorMessage =
                    "Format username tidak valid"

                return false
            }
        }

        if (password.isBlank()) {

            errorMessage =
                "Password wajib diisi"

            return false
        }

        if (password.length < 6) {

            errorMessage =
                "Password minimal 6 karakter"

            return false
        }

        return true
    }

    fun loginUser() {

        if (isLoading || isSuccess) return

        errorMessage = ""

        if (!validasiLogin()) return

        val request = LoginRequest(
            email = email.trim(),
            password = password
        )

        isLoading = true

        viewModelScope.launch {

            try {

                val response =
                    apiService.login(request)

                if (response.isSuccessful) {

                    val body = response.body()

                    val accessToken =
                        body?.access_token

                    val refreshToken =
                        body?.refresh_token

                    if (
                        accessToken.isNullOrBlank() ||
                        refreshToken.isNullOrBlank()
                    ) {

                        errorMessage =
                            "Token autentikasi tidak valid"

                        return@launch
                    }

                    tokenDataStore.saveTokens(
                        accessToken,
                        refreshToken
                    )

                    password = ""

                    isSuccess = true

                } else {

                    errorMessage = when (
                        response.code()
                    ) {

                        400 ->
                            "Data login tidak valid"

                        401 ->
                            "Email, username, atau password salah"

                        403 ->
                            "Akses ditolak"

                        429 ->
                            "Terlalu banyak percobaan login"

                        else ->
                            "Login gagal. Silakan coba kembali"
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    "Terjadi kesalahan saat login"

            } finally {

                isLoading = false
            }
        }
    }
}