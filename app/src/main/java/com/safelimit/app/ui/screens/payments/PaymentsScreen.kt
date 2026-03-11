package com.safelimit.app.ui.screens.payments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safelimit.app.R
import com.safelimit.app.ui.theme.AppTheme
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
        containerColor = AppTheme.colors.background, // ВИПРАВЛЕНО
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = AppTheme.colors.primaryAccent // ВИПРАВЛЕНО
            ) {
                Text(
                    text = "+",
                    color = AppTheme.colors.background,
                    style = AppTheme.typography.headline1
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.title_payments), // ВИПРАВЛЕНО
                    style = AppTheme.typography.headline1,
                    color = AppTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(paymentsList) { payment ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surface) // ВИПРАВЛЕНО
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = payment.name,
                            color = AppTheme.colors.textPrimary, // ВИПРАВЛЕНО
                            style = AppTheme.typography.body
                        )
                        Text(
                            text = "${String.format("%.2f", payment.amount)} ₴",
                            color = AppTheme.colors.primaryAccent, // ВИПРАВЛЕНО
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = AppTheme.colors.surface, // ВИПРАВЛЕНО
            title = {
                Text(
                    text = stringResource(R.string.dialog_new_payment),
                    color = AppTheme.colors.textPrimary
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 20) nameInput = it },
                        label = { Text(stringResource(R.string.payment_name_hint)) }, // ВИПРАВЛЕНО
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AppTheme.colors.textPrimary,
                            unfocusedTextColor = AppTheme.colors.textPrimary,
                            focusedBorderColor = AppTheme.colors.primaryAccent,
                            unfocusedBorderColor = AppTheme.colors.textSecondary,
                            cursorColor = AppTheme.colors.primaryAccent,
                            focusedLabelColor = AppTheme.colors.primaryAccent,
                            unfocusedLabelColor = AppTheme.colors.textSecondary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { input ->
                            val maxLength = 9
                            val isValid = input.all { it.isDigit() || it == '.' } && input.count { it == '.' } <= 1
                            if (input.length <= maxLength && isValid) amountInput = input
                        },
                        label = { Text(stringResource(R.string.dialog_amount_uah)) }, // ВИПРАВЛЕНО
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AppTheme.colors.textPrimary,
                            unfocusedTextColor = AppTheme.colors.textPrimary,
                            focusedBorderColor = AppTheme.colors.primaryAccent,
                            unfocusedBorderColor = AppTheme.colors.textSecondary,
                            cursorColor = AppTheme.colors.primaryAccent,
                            focusedLabelColor = AppTheme.colors.primaryAccent,
                            unfocusedLabelColor = AppTheme.colors.textSecondary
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
                }) {
                    Text(
                        text = stringResource(R.string.btn_add),
                        color = AppTheme.colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = AppTheme.colors.textSecondary)
                }
            }
        )
    }
}