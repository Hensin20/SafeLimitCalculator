package com.safelimit.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.safelimit.app.ui.navigation.BottomNavBar

// 1. ДОДАЙ правильний імпорт своєї функції (назва може відрізнятися, якщо ти її перейменував)
import com.safelimit.app.ui.navigation.SetupNavGraph
// ВИДАЛЕНО: import androidx.navigation.NavGraph

@Composable
fun MainScreen() {

    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavBar(navController)
        }
    ) { padding ->

        Box(
            modifier = Modifier.padding(padding)
        ) {
            // 2. Використовуй свою Composable-функцію замість системного класу
            SetupNavGraph(navController = navController)

            // Якщо у файлі NavGraph.kt твоя функція називається NavGraph,
            // то викликай її, але переконайся, що імпортував її зі свого пакета com.safelimit.app.ui.navigation
        }
    }
}