package com.safelimit.app.ui.screens.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource // ОБОВ'ЯЗКОВИЙ ІМПОРТ
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safelimit.app.R // Твій ресурсний файл
import com.safelimit.app.ui.screens.home.HomeViewModel
import com.safelimit.app.ui.theme.AppTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun AnalyticsScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(containerColor = AppTheme.colors.background) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text(
                text = stringResource(R.string.title_analytics),
                style = AppTheme.typography.headline1,
                color = AppTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))

            AnalyticsCard(
                title = stringResource(R.string.spent_today),
                spent = state.spentToday,
                limit = state.dailyLimit
            )

            Spacer(modifier = Modifier.height(24.dp))

            InfoRow(label = stringResource(R.string.total_balance), value = String.format("%,.2f ₴", state.balance))
            InfoRow(label = stringResource(R.string.remaining_today), value = String.format("%,.2f ₴", state.remainingToday))
            InfoRow(label = stringResource(R.string.mandatory_payments), value = String.format("%,.2f ₴", state.mandatoryPayments))
            InfoRow(label = stringResource(R.string.min_reserve_label), value = String.format("%,.0f ₴", state.minReserve))
        }
    }
}

@Composable
fun AnalyticsCard(title: String, spent: Double, limit: Double) {
    val progress = if (limit > 0) (spent / limit).toFloat().coerceIn(0f, 1f) else 0f
    val progressColor = if (progress >= 1f) AppTheme.colors.error else AppTheme.colors.success

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = AppTheme.colors.textSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(String.format("%.2f ₴", spent), color = AppTheme.colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("з ${String.format("%.2f", limit)} ₴", color = AppTheme.colors.textSecondary, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = progressColor,
                trackColor = AppTheme.colors.background
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = AppTheme.colors.textSecondary, fontSize = 16.sp)
        Text(value, color = AppTheme.colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}