package com.example.mahkotasalon.uiSalon.screen.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahkotasalon.R

@Composable
fun RegisterScreen(
    registerViewModel: RegisterViewModel = viewModel(),
    onRegisterSuccess: () -> Unit,
    onNavigateBackToLogin: () -> Unit
) {

    val maroon = Color(0xFF800035)
    val gold = Color(0xFFF5D76E)

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var konfirmasiVisible by remember {
        mutableStateOf(false)
    }

    var konfirmasiPassword by remember {
        mutableStateOf("")
    }

    var errorKonfirmasi by remember {
        mutableStateOf("")
    }

    LaunchedEffect(registerViewModel.isSuccess) {

        if (registerViewModel.isSuccess) {

            onRegisterSuccess()
        }
    }

    val warnaInput = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = maroon,
        unfocusedBorderColor = gold,
        focusedLabelColor = maroon
    )

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally

    ) {

        Image(
            painter = painterResource(R.drawable.logosalon),
            contentDescription = "Logo MahkotaSalon",
            modifier = Modifier.size(150.dp)
        )

        Text(
            "Buat Akun",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = maroon
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Daftar akun MahkotaSalon",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(24.dp))

        // NAMA LENGKAP

        OutlinedTextField(
            value = registerViewModel.nama,

            onValueChange = {
                registerViewModel.nama = it
            },

            label = {
                Text("Nama Lengkap")
            },

            singleLine = true,

            enabled = !registerViewModel.isLoading,

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = warnaInput
        )

        Spacer(Modifier.height(12.dp))

        // USERNAME

        OutlinedTextField(
            value = registerViewModel.username,

            onValueChange = {
                registerViewModel.username = it
            },

            label = {
                Text("Username")
            },

            singleLine = true,

            enabled = !registerViewModel.isLoading,

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = warnaInput
        )

        Spacer(Modifier.height(12.dp))

        // EMAIL

        OutlinedTextField(
            value = registerViewModel.email,

            onValueChange = {
                registerViewModel.email = it
            },

            label = {
                Text("Email")
            },

            singleLine = true,

            enabled = !registerViewModel.isLoading,

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = warnaInput
        )

        Spacer(Modifier.height(12.dp))

        // NOMOR TELEPON

        OutlinedTextField(
            value = registerViewModel.noTelepon,

            onValueChange = {
                registerViewModel.noTelepon = it
            },

            label = {
                Text("Nomor Telepon (Opsional)")
            },

            singleLine = true,

            enabled = !registerViewModel.isLoading,

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = warnaInput
        )

        Spacer(Modifier.height(12.dp))

        // PASSWORD

        OutlinedTextField(
            value = registerViewModel.password,

            onValueChange = {

                registerViewModel.password = it

                errorKonfirmasi = ""
            },

            label = {
                Text("Password")
            },

            supportingText = {
                Text("Minimal 6 karakter")
            },

            singleLine = true,

            enabled = !registerViewModel.isLoading,

            visualTransformation =
                if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),

            trailingIcon = {

                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {

                    Icon(
                        imageVector =
                            if (passwordVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },

                        contentDescription =
                            "Ubah visibilitas password"
                    )
                }
            },

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = warnaInput
        )

        Spacer(Modifier.height(8.dp))

        // KONFIRMASI PASSWORD

        OutlinedTextField(
            value = konfirmasiPassword,

            onValueChange = {

                konfirmasiPassword = it

                errorKonfirmasi = ""
            },

            label = {
                Text("Konfirmasi Password")
            },

            singleLine = true,

            enabled = !registerViewModel.isLoading,

            isError = errorKonfirmasi.isNotBlank(),

            visualTransformation =
                if (konfirmasiVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),

            trailingIcon = {

                IconButton(
                    onClick = {
                        konfirmasiVisible = !konfirmasiVisible
                    }
                ) {

                    Icon(
                        imageVector =
                            if (konfirmasiVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },

                        contentDescription =
                            "Ubah visibilitas konfirmasi password"
                    )
                }
            },

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = warnaInput
        )

        if (errorKonfirmasi.isNotBlank()) {

            Spacer(Modifier.height(6.dp))

            Text(
                text = errorKonfirmasi,
                color = Color.Red,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (registerViewModel.errorMessage.isNotBlank()) {

            Spacer(Modifier.height(12.dp))

            Text(
                text = registerViewModel.errorMessage,
                color = Color.Red,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(

            onClick = {

                errorKonfirmasi = ""

                when {

                    konfirmasiPassword.isBlank() -> {

                        errorKonfirmasi =
                            "Konfirmasi password wajib diisi"
                    }

                    registerViewModel.password !=
                            konfirmasiPassword -> {

                        errorKonfirmasi =
                            "Konfirmasi password tidak sesuai"
                    }

                    else -> {

                        registerViewModel.register()
                    }
                }
            },

            enabled = !registerViewModel.isLoading,

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(12.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = maroon
            )

        ) {

            if (registerViewModel.isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    "Daftar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                "Sudah memiliki akun?",
                color = Color.Gray,
                fontSize = 13.sp
            )

            TextButton(
                onClick = onNavigateBackToLogin,
                enabled = !registerViewModel.isLoading
            ) {

                Text(
                    "Masuk",
                    color = maroon,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}