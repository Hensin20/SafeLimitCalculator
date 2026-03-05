package com.safelimit.app.ui.screens.expenses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safelimit.app.data.ExpenseEntity
import com.safelimit.app.ui.screens.home.HomeViewModel
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    viewModel: HomeViewModel = koinViewModel()
) {
    // Отримуємо список витрат (автоматично оновлюється при додаванні нових)
    val expenses by viewModel.getAllExpenses().collectAsState(initial = emptyList())

    Scaffold(
        containerColor = Color(0xFF181C1F)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "Історія витрат",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Показуємо повідомлення, якщо витрат ще немає
            if (expenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Ви ще нічого не витратили 🎉", color = Color.Gray)
                    }
                }
            } else {
                items(expenses) { expense ->
                    ExpenseItem(expense)
                }
            }
        }
    }
}

@Composable
fun ExpenseItem(expense: ExpenseEntity) {
    // Перетворюємо timestamp у читабельний формат дати
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("uk", "UA"))
    val dateString = sdf.format(Date(expense.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF23282C))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = expense.category,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateString,
                    color = Color(0xFFA7B8B4), // Світло-сірий для дати
                    fontSize = 12.sp
                )
            }

            Text(
                text = "- ${expense.amount} ₴",
                color = Color(0xFFF44336), // Червоний колір для витрат, щоб візуально відрізняти від доходів
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}