package com.safelimit.app.ui.screens.payments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    viewModel: PaymentsViewModel = koinViewModel()
) {
    val paymentsList by viewModel.payments.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color(0xFF181C1F),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Color(0xFF17D96E)
            ) {
                Text("+", color = Color(0xFF181C1F), fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)
        ) {
            item {
                Text("Обов'язкові платежі", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(paymentsList) { payment ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF23282C))) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(payment.name, color = Color.White)
                        Text("${payment.amount} ₴", color = Color(0xFF17D96E), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Color(0xFF23282C),
            title = { Text("Новий платіж", color = Color.White) },
            text = {
                Column {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Назва (напр. Оренда)") },
                        // ДОДАЄМО КОЛЬОРИ СЮДИ:
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF17D96E),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = Color(0xFF17D96E),
                            focusedLabelColor = Color(0xFF17D96E),
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amountInput = it },
                        label = { Text("Сума") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        // І СЮДИ:
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF17D96E),
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = Color(0xFF17D96E),
                            focusedLabelColor = Color(0xFF17D96E),
                            unfocusedLabelColor = Color.Gray
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = amountInput.toDoubleOrNull() ?: 0.0
                    if (nameInput.isNotBlank() && amount > 0) {
                        viewModel.addPayment(nameInput, amount)
                        nameInput = ""; amountInput = ""; showDialog = false
                    }
                }) { Text("Додати", color = Color(0xFF17D96E)) }
            }
        )
    }
}