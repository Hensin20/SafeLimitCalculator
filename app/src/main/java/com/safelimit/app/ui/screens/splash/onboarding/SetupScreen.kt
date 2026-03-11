package com.safelimit.app.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.safelimit.app.data.SafeLimitEntity
import com.safelimit.app.ui.navigation.Screen
import com.safelimit.app.ui.screens.home.HomeViewModel
import com.safelimit.app.ui.theme.AppTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun SetupScreen(navController: NavHostController, viewModel: HomeViewModel = koinViewModel()) {
    var balance by remember { mutableStateOf("") }
    var incomeDays by remember { mutableStateOf("") }
    var mandatory by remember { mutableStateOf("") }
    var reserve by remember { mutableStateOf("0") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Налаштування бюджету",
            style = AppTheme.typography.headline1,
            color = AppTheme.colors.primaryAccent
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Поле: Поточний баланс
        SetupInputField(
            value = balance,
            onValueChange = { balance = it },
            label = "Скільки грошей у вас зараз?",
            placeholder = "Наприклад, 20000"
        )

        // Поле: Дні до зарплати
        SetupInputField(
            value = incomeDays,
            onValueChange = { incomeDays = it },
            label = "Через скільки днів дохід?",
            placeholder = "Наприклад, 14"
        )

        // Поле: Обов'язкові витрати
        SetupInputField(
            value = mandatory,
            onValueChange = { mandatory = it },
            label = "Сума обов'язкових платежів",
            placeholder = "Оренда, комуналка тощо"
        )

        // Поле: Резерв
        SetupInputField(
            value = reserve,
            onValueChange = { reserve = it },
            label = "Мінімальний резерв (недоторканий)",
            placeholder = "Наприклад, 2000"
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val b = balance.toDoubleOrNull() ?: 0.0
                val d = incomeDays.toIntOrNull() ?: 1
                val m = mandatory.toDoubleOrNull() ?: 0.0
                val r = reserve.toDoubleOrNull() ?: 0.0

                // Перетворюємо кількість днів у реальну дату (timestamp) для бази даних
                val nextIncomeTimestamp = System.currentTimeMillis() + (d * 24L * 60 * 60 * 1000)

                // Зберігаємо дані з правильними іменами параметрів
                viewModel.saveInitialSetup(
                    SafeLimitEntity(
                        id = 1, // Завжди оновлюємо один і той самий запис
                        balance = b,
                        nextIncomeDate = nextIncomeTimestamp, // Замість daysUntilIncome
                        mandatoryPayments = m,
                        reserve = r // Замість minReserve
                        // dailyLimit ми сюди НЕ передаємо, бо ViewModel рахує його сама!
                    )
                )

                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Setup.route) { inclusive = true }
                }
            },
            // ... решта коду кнопки,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = balance.isNotEmpty() && incomeDays.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = AppTheme.colors.primaryAccent)
        ) {
            Text("Зберегти та почати", color = AppTheme.colors.background)
        }
    }
}

@Composable
fun SetupInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = label,
            color = AppTheme.colors.textSecondary,
            style = AppTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { input ->
                // ФІКС БАГУ №4:
                // 1. Обмежуємо довжину до 9 символів
                // 2. Дозволяємо лише цифри та ОДНУ крапку
                val maxLength = 9
                val isValidInput = input.all { it.isDigit() || it == '.' } &&
                        input.count { it == '.' } <= 1

                if (input.length <= maxLength && isValidInput) {
                    onValueChange(input)
                }
            },
            placeholder = { Text(placeholder, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true, // Додано, щоб поле не розтягувалось вниз
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = AppTheme.colors.primaryAccent,
                unfocusedBorderColor = AppTheme.colors.textSecondary,
                cursorColor = AppTheme.colors.primaryAccent
            )
        )
    }
}