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
fun LoginScreen(
    loginViewModel: LoginViewModel = viewModel(),
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {

    val maroon = Color(0xFF800035)
    val gold = Color(0xFFF5D76E)

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(loginViewModel.isSuccess) {

        if (loginViewModel.isSuccess) {

            onLoginSuccess()
        }
    }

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

        Spacer(Modifier.height(35.dp))

        Image(
            painter = painterResource(R.drawable.logosalon),
            contentDescription = "Logo MahkotaSalon",
            modifier = Modifier.size(170.dp)
        )

        Text(
            text = "Selamat Datang",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = maroon
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Masuk ke akun MahkotaSalon",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = loginViewModel.email,

            onValueChange = {
                loginViewModel.email = it
            },

            label = {
                Text("Email atau Username")
            },

            singleLine = true,

            enabled = !loginViewModel.isLoading,

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = maroon,
                unfocusedBorderColor = gold,
                focusedLabelColor = maroon
            )
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = loginViewModel.password,

            onValueChange = {
                loginViewModel.password = it
            },

            label = {
                Text("Password")
            },

            singleLine = true,

            enabled = !loginViewModel.isLoading,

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
                            if (passwordVisible) {
                                "Sembunyikan password"
                            } else {
                                "Tampilkan password"
                            }
                    )
                }
            },

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = maroon,
                unfocusedBorderColor = gold,
                focusedLabelColor = maroon
            )
        )

        if (loginViewModel.errorMessage.isNotBlank()) {

            Spacer(Modifier.height(12.dp))

            Text(
                text = loginViewModel.errorMessage,
                color = Color.Red,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                loginViewModel.loginUser()
            },

            enabled = !loginViewModel.isLoading,

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(12.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = maroon
            )
        ) {

            if (loginViewModel.isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    "Masuk",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                "Belum memiliki akun?",
                color = Color.Gray,
                fontSize = 13.sp
            )

            TextButton(
                onClick = onNavigateToRegister,
                enabled = !loginViewModel.isLoading
            ) {

                Text(
                    "Daftar",
                    color = maroon,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}