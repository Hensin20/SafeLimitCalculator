package com.safelimit.app.ui.screens.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safelimit.app.ui.screens.home.HomeViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AnalyticsScreen(
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Color(0xFF181C1F)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Аналітика",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Картка з прогрес-баром витрат
            AnalyticsCard(
                title = "Витрати за сьогодні",
                spent = state.spentToday,
                limit = state.dailyLimit
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Список загальних показників
            InfoRow(label = "Загальний баланс", value = String.format("%,.2f ₴", state.balance))
            InfoRow(label = "Залишок на сьогодні", value = String.format("%,.2f ₴", state.remainingToday))
            InfoRow(label = "Обов'язкові платежі", value = String.format("%,.2f ₴", state.mandatoryPayments))
            InfoRow(label = "Недоторканий резерв", value = String.format("%,.2f ₴", state.minReserve))
        }
    }
}

@Composable
fun AnalyticsCard(title: String, spent: Double, limit: Double) {
    // Рахуємо відсоток витрат (від 0.0 до 1.0)
    val progress = if (limit > 0) (spent / limit).toFloat().coerceIn(0f, 1f) else 0f
    // Якщо витратили більше ліміту — смужка стає червоною, інакше зелена
    val progressColor = if (progress >= 1f) Color(0xFFF44336) else Color(0xFF17D96E)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF23282C))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color(0xFFA7B8B4), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(String.format("%.2f ₴", spent), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("з ${String.format("%.2f", limit)} ₴", color = Color(0xFFA7B8B4), fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Наш графічний індикатор
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = progressColor,
                trackColor = Color(0xFF181C1F), // Темний фон під смужкою
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color(0xFFA7B8B4), fontSize = 16.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}