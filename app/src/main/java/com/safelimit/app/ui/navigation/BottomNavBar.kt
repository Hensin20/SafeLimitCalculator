package com.safelimit.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun BottomNavBar(
    navController: NavController
) {

    NavigationBar {

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate(Screen.Home.route)
            },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate(Screen.Expenses.route)
            },
            icon = { Icon(Icons.Default.List, null) },
            label = { Text("Expenses") }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate(Screen.Settings.route)
            },
            icon = { Icon(Icons.Default.Settings, null) },
            label = { Text("Settings") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(Screen.Payments.route) },
            icon = { Icon(Icons.Default.List, null) }, // Можеш змінити іконку потім
            label = { Text("Payments") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate(Screen.Analytics.route) },
            icon = { Icon(Icons.Default.Info, null) },
            label = { Text("Analytics") }
        )
    }
}