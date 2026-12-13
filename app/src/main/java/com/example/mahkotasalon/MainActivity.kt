package com.example.mahkotasalon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.mahkotasalon.navigation.AppNavigation
import com.example.mahkotasalon.ui.theme.MahkotaSalonTheme
import com.example.mahkotasalon.config.KonfigurasiJaringan

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KonfigurasiJaringan.init(applicationContext)
        setContent {
            MahkotaSalonTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}