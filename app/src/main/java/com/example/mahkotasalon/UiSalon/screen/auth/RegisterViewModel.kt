package com.example.mahkotasalon.uiSalon.screen.auth

import android.util.Patterns
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahkotasalon.data.user.RegisterRequest
import com.example.mahkotasalon.remote.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException
import java.util.Locale

class RegisterViewModel : ViewModel() {

    private val apiService =
        ApiClient.instance

    var nama by mutableStateOf("")

    var username by mutableStateOf("")

    var email by mutableStateOf("")

    var password by mutableStateOf("")

    var noTelepon by mutableStateOf("")

    var isLoading by mutableStateOf(false)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    private fun validasiRegister(): Boolean {

        val namaBersih = nama.trim()
            .replace(Regex("\\s+"), " ")

        val usernameBersih = username.trim()

        val emailBersih = email.trim()

        val teleponBersih = noTelepon.trim()

        // VALIDASI NAMA

        if (namaBersih.isBlank()) {

            errorMessage =
                "Nama lengkap wajib diisi"

            return false
        }

        if (namaBersih.length > 100) {

            errorMessage =
                "Nama maksimal 100 karakter"

            return false
        }

        if (!namaBersih.matches(
                Regex("^[\\p{L}][\\p{L} .'-]*$")
            )
        ) {

            errorMessage =
                "Nama tidak boleh mengandung angka " +
                        "atau simbol yang tidak valid"

            return false
        }

        // VALIDASI USERNAME

        if (usernameBersih.isBlank()) {

            errorMessage =
                "Username wajib diisi"

            return false
        }

        if (usernameBersih.length > 50) {

            errorMessage =
                "Username maksimal 50 karakter"

            return false
        }

        if (!usernameBersih.matches(
                Regex("^[a-zA-Z0-9_]+$")
            )
        ) {

            errorMessage =
                "Username hanya boleh berisi huruf, " +
                        "angka, dan underscore"

            return false
        }

        // VALIDASI EMAIL

        if (emailBersih.isBlank()) {

            errorMessage =
                "Email wajib diisi"

            return false
        }

        if (
            emailBersih.length > 100 ||
            !Patterns.EMAIL_ADDRESS
                .matcher(emailBersih).matches()
        ) {

            errorMessage =
                "Format email tidak valid"

            return false
        }

        // VALIDASI PASSWORD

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

        // BATAS INPUT BCRYPT

        if (
            password.toByteArray(
                Charsets.UTF_8
            ).size > 72
        ) {

            errorMessage =
                "Password terlalu panjang"

            return false
        }

        // VALIDASI NOMOR TELEPON OPSIONAL

        if (
            teleponBersih.isNotBlank() &&
            !teleponBersih.matches(
                Regex("^\\+?[0-9]{8,15}$")
            )
        ) {

            errorMessage =
                "Format nomor telepon tidak valid"

            return false
        }

        return true
    }

    fun register() {

        if (isLoading || isSuccess) return

        errorMessage = ""

        if (!validasiRegister()) return

        val request = RegisterRequest(

            nama = nama.trim()
                .replace(Regex("\\s+"), " "),

            username = username.trim(),

            email = email.trim()
                .lowercase(Locale.ROOT),

            password = password,

            no_telepon = noTelepon.trim()
                .ifBlank { null }
        )

        isLoading = true

        viewModelScope.launch {

            try {

                val response =
                    apiService.register(request)

                if (response.isSuccessful) {

                    password = ""

                    isSuccess = true

                } else {

                    val pesanBackend = runCatching {

                        JSONObject(
                            response.errorBody()
                                ?.string() ?: "{}"
                        ).optString("message")

                    }.getOrNull()

                    errorMessage = when (
                        response.code()
                    ) {

                        400, 422 ->
                            pesanBackend
                                ?.takeIf { it.isNotBlank() }
                                ?: "Data registrasi tidak valid"

                        409 ->
                            pesanBackend
                                ?.takeIf { it.isNotBlank() }
                                ?: "Email atau username sudah digunakan"

                        429 ->
                            "Terlalu banyak percobaan registrasi"

                        else ->
                            "Registrasi gagal. Silakan coba kembali"
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                errorMessage =
                    "Gagal terhubung ke server"

            } catch (e: Exception) {

                errorMessage =
                    "Terjadi kesalahan saat registrasi"

            } finally {

                isLoading = false
            }
        }
    }
}