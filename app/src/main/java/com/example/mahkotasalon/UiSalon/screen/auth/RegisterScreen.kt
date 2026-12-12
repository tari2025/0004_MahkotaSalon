
package com.example.mahkotasalon.uiSalon.screen.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
    val putih = Color.White
    val abuAbu = Color(0xFF757575)

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(registerViewModel.isSuccess) {
        if (registerViewModel.isSuccess) {
            onRegisterSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(putih)
            .safeDrawingPadding()
            .imePadding()
    ) {

        // TOMBOL KEMBALI
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onNavigateBackToLogin
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = maroon
                )
            }

            Text(
                text = "Kembali",
                color = maroon,
                fontWeight = FontWeight.Medium
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 28.dp,
                    vertical = 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // LOGO MAHKOTA SALON
            Image(
                painter = painterResource(
                    id = R.drawable.logosalon
                ),
                contentDescription = "Logo Mahkota Salon",
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(20.dp))

            // JUDUL REGISTER
            Text(
                text = "Daftar Akun Baru",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = maroon,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Buat akun untuk menikmati layanan kami",
                fontSize = 14.sp,
                color = abuAbu,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // WARNA INPUT
            val inputColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = maroon,
                unfocusedBorderColor = gold,
                cursorColor = maroon,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )

            // INPUT NAMA LENGKAP
            Text(
                text = "Nama Lengkap",
                color = maroon,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = registerViewModel.nama,
                onValueChange = {
                    registerViewModel.nama = it
                },
                placeholder = {
                    Text("Masukkan nama lengkap")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Nama Lengkap",
                        tint = maroon
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = inputColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // INPUT EMAIL
            Text(
                text = "Email",
                color = maroon,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = registerViewModel.email,
                onValueChange = {
                    registerViewModel.email = it
                },
                placeholder = {
                    Text("Masukkan email Anda")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = maroon
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = inputColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // INPUT PASSWORD
            Text(
                text = "Password",
                color = maroon,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = registerViewModel.password,
                onValueChange = {
                    registerViewModel.password = it
                },
                placeholder = {
                    Text("Masukkan password Anda")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = maroon
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (passwordVisible)
                                Icons.Default.VisibilityOff
                            else
                                Icons.Default.Visibility,
                            contentDescription = if (passwordVisible)
                                "Sembunyikan password"
                            else
                                "Tampilkan password",
                            tint = maroon
                        )
                    }
                },
                visualTransformation = if (passwordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = inputColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(26.dp))

            // TOMBOL DAFTAR
            Button(
                onClick = {
                    registerViewModel.register()
                },
                enabled = !registerViewModel.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = maroon,
                    contentColor = putih,
                    disabledContainerColor = maroon.copy(
                        alpha = 0.6f
                    )
                )
            ) {

                if (registerViewModel.isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = putih,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = "Daftar",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // PESAN ERROR
            registerViewModel.errorMessage?.let { error ->

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = error,
                    color = Color(0xFFC62828),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // KEMBALI KE LOGIN
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Sudah punya akun?",
                    color = abuAbu,
                    fontSize = 14.sp
                )

                TextButton(
                    onClick = onNavigateBackToLogin
                ) {
                    Text(
                        text = "Login",
                        color = maroon,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(
                color = gold.copy(alpha = 0.5f),
                modifier = Modifier.width(100.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Mahkota Beauty Salon",
                color = maroon,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Your Beauty, Your Crown.",
                color = abuAbu,
                fontSize = 12.sp
            )
        }
    }
}
