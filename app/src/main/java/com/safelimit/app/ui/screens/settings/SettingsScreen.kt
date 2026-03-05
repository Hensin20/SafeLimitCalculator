package com.safelimit.app.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.safelimit.app.ui.navigation.Screen
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val limitData by viewModel.safeLimit.collectAsState()
    var notificationsEnabled by remember { mutableStateOf(true) }

    var showReserveDialog by remember { mutableStateOf(false) }
    var reserveInput by remember { mutableStateOf("") }

    // Стан для діалогу скидання налаштувань (НОВИЙ)
    var showResetDialog by remember { mutableStateOf(false) }

    // Стан для діалогу очищення бази
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(containerColor = Color(0xFF181C1F)) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text("Налаштування", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            Text("Бюджет", color = Color(0xFFA7B8B4), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            val currentReserve = limitData?.reserve ?: 0.0
            SettingsItem("Мінімальний резерв: ${String.format("%.0f", currentReserve)} ₴", "💰") {
                reserveInput = currentReserve.toString()
                showReserveDialog = true
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Додаток", color = Color(0xFFA7B8B4), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            SettingsSwitchItem("Сповіщення про ліміти", notificationsEnabled) { notificationsEnabled = it }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Дані", color = Color(0xFFA7B8B4), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // ТЕПЕР ЦЯ КНОПКА ВИКЛИКАЄ ДІАЛОГ
            SettingsItem("Скинути налаштування", "🔄", Color(0xFFF44336)) { showResetDialog = true }
            SettingsItem("Очистити всі дані", "🗑️", Color(0xFFF44336)) { showClearDialog = true }

            Spacer(modifier = Modifier.weight(1f))
            Text("Версія 1.0.0", color = Color(0xFFA7B8B4), modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Діалог для зміни резерву
    if (showReserveDialog) {
        AlertDialog(
            onDismissRequest = { showReserveDialog = false },
            containerColor = Color(0xFF23282C),
            title = { Text("Змінити резерв", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = reserveInput,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) reserveInput = it },
                    label = { Text("Нова сума резерву") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF17D96E), unfocusedBorderColor = Color.Gray
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val newReserve = reserveInput.toDoubleOrNull() ?: 0.0
                    viewModel.updateReserve(newReserve)
                    showReserveDialog = false
                }) { Text("Зберегти", color = Color(0xFF17D96E), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showReserveDialog = false }) { Text("Скасувати", color = Color.Gray) } }
        )
    }

    // НОВИЙ ДІАЛОГ ДЛЯ СКИДАННЯ НАЛАШТУВАНЬ
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = Color(0xFF23282C),
            title = { Text("Скинути налаштування?", color = Color.White) },
            text = { Text("Ваш мінімальний резерв буде скинуто до нуля, але історія витрат залишиться. Продовжити?", color = Color(0xFFA7B8B4)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetSettings()
                    showResetDialog = false
                }) { Text("Скинути", color = Color(0xFFF44336), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("Скасувати", color = Color.Gray) } }
        )
    }

    // Діалог для очищення ВСІХ даних
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Color(0xFF23282C),
            title = { Text("Очистити дані?", color = Color.White) },
            text = { Text("Усі ваші витрати, платежі та налаштування ліміту будуть назавжди видалені. Ви впевнені?", color = Color(0xFFA7B8B4)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllData {
                        showClearDialog = false
                        navController.navigate(Screen.Setup.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }) { Text("Видалити", color = Color(0xFFF44336), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("Скасувати", color = Color.Gray) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsItem(title: String, icon: String, textColor: Color = Color.White, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), color = Color(0xFF23282C), shape = MaterialTheme.shapes.medium, onClick = onClick) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun SettingsSwitchItem(title: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), color = Color(0xFF23282C), shape = MaterialTheme.shapes.medium) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔔", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
            Switch(checked = isChecked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF17D96E)))
        }
    }
}