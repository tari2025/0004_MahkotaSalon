
package com.example.mahkotasalon.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(
    navController: NavController,
    onHomeClick: () -> Unit
) {
    val maroon = Color(0xFF800035)
    val gold = Color(0xFFF5D76E)

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route

    val menu = listOf(
        Triple(
            "Home",
            Rute.Layanan.route,
            Icons.Default.Home
        ),
        Triple(
            "Keranjang",
            Rute.Keranjang.route,
            Icons.Default.ShoppingCart
        ),
        Triple(
            "Riwayat",
            Rute.Riwayat.route,
            Icons.Default.History
        )
    )

    NavigationBar(
        containerColor = Color.White
    ) {
        menu.forEach { item ->

            NavigationBarItem(
                selected = currentRoute == item.second,

                onClick = {
                    when (item.second) {

                        Rute.Layanan.route -> {
                            onHomeClick()
                        }

                        else -> {
                            if (currentRoute != item.second) {
                                navController.navigate(item.second) {
                                    popUpTo(Rute.Layanan.route) {
                                        saveState = true
                                    }

                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                },

                icon = {
                    Icon(
                        imageVector = item.third,
                        contentDescription = item.first
                    )
                },

                label = {
                    Text(item.first)
                },

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = maroon,
                    selectedTextColor = maroon,
                    indicatorColor = gold,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}
