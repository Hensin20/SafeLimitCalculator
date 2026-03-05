package com.safelimit.app.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.ui.res.stringResource
import org.koin.androidx.compose.koinViewModel
import com.safelimit.app.R // Твій файл ресурсів
import com.safelimit.app.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var amountInput by remember { mutableStateOf("") }

    Scaffold(
        // ВИКОРИСТОВУЄМО КОЛІР З ТЕМИ!
        containerColor = AppTheme.colors.background,
        topBar = {
            TopAppBar(
                // БЕРЕМО НАЗВУ З STRINGS.XML!
                title = { Text(stringResource(R.string.app_name), fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppTheme.colors.background,
                    titleContentColor = AppTheme.colors.textPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 24.dp).verticalScroll(rememberScrollState())
        ) {
            // ТЕКСТ ТА КОЛІР З РЕСУРСІВ ТА ТЕМИ
            Text(text = stringResource(R.string.your_balance), fontSize = 13.sp, color = AppTheme.colors.textSecondary)
            Text(
                text = String.format("%,.2f ₴", state.balance),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.textPrimary
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AppTheme.colors.surface, // Замість Color(0xFF23282C)
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = stringResource(R.string.remaining_today), fontSize = 13.sp, color = AppTheme.colors.textSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = String.format("%.2f ₴", state.remainingToday),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (state.remainingToday > 0) AppTheme.colors.success else AppTheme.colors.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoCard(label = "Дохід через", value = "${state.daysUntilIncome} днів", modifier = Modifier.weight(1f))
                InfoCard(label = "Мін. резерв", value = String.format("%,.0f ₴", state.minReserve), modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            InfoCard(
                label = "Обов'язкові платежі",
                value = String.format("%,.2f ₴", state.mandatoryPayments),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF17D96E)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(text = "+ Додати витрату", fontSize = 16.sp, color = Color(0xFF181C1F), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                amountInput = ""
            },
            containerColor = Color(0xFF23282C),
            title = { Text("Нова витрата", color = Color.White) },
            text = {
                Column {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() || it == '.' }) {
                                amountInput = input
                            }
                        },
                        label = { Text("Сума (грн)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF17D96E),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = Color(0xFF17D96E)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = amountInput.toDoubleOrNull() ?: 0.0
                    if (amount > 0) {
                        viewModel.addExpense(amount)
                        amountInput = ""
                        showDialog = false
                    }
                }) {
                    Text("Додати", color = Color(0xFF17D96E), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    amountInput = ""
                }) {
                    Text("Скасувати", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun InfoCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Color(0xFF23282C), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = label, fontSize = 11.sp, color = Color(0xFFA7B8B4), lineHeight = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, color = Color(0xFFF4F8F7), fontWeight = FontWeight.SemiBold)
        }
    }
}