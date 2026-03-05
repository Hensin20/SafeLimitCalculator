package com.safelimit.app.ui.screens.expenses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource // ДОДАНО
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safelimit.app.R // ДОДАНО
import com.safelimit.app.data.ExpenseEntity
import com.safelimit.app.ui.screens.home.HomeViewModel
import com.safelimit.app.ui.theme.AppTheme // ДОДАНО
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    viewModel: HomeViewModel = koinViewModel()
) {
    val expenses by viewModel.getAllExpenses().collectAsState(initial = emptyList())

    Scaffold(
        containerColor = AppTheme.colors.background // ВИПРАВЛЕНО
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.title_expenses), // ВИПРАВЛЕНО
                    style = AppTheme.typography.headline1,
                    color = AppTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (expenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_expenses_yet), // ВИПРАВЛЕНО
                            color = AppTheme.colors.textSecondary
                        )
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
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("uk", "UA"))
    val dateString = sdf.format(Date(expense.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.colors.surface // ВИПРАВЛЕНО
        )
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
                    color = AppTheme.colors.textPrimary, // ВИПРАВЛЕНО
                    style = AppTheme.typography.body,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateString,
                    color = AppTheme.colors.textSecondary, // ВИПРАВЛЕНО
                    style = AppTheme.typography.bodySmall
                )
            }

            Text(
                text = "- ${String.format("%.2f", expense.amount)} ₴",
                color = AppTheme.colors.error, // ВИПРАВЛЕНО
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}