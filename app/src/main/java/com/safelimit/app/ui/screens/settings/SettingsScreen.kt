package com.safelimit.app.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.safelimit.app.R
import com.safelimit.app.ui.navigation.Screen
import com.safelimit.app.ui.theme.AppTheme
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

    var showResetDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AppTheme.colors.background // ВИПРАВЛЕНО
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text(
                text = stringResource(R.string.title_settings), // ВИПРАВЛЕНО
                style = AppTheme.typography.headline1,
                color = AppTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.section_budget), // ВИПРАВЛЕНО
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            val currentReserve = limitData?.reserve ?: 0.0
            val reserveText = "${stringResource(R.string.setting_change_reserve)}: ${String.format("%.0f", currentReserve)} ₴"
            SettingsItem(reserveText, "💰", AppTheme.colors.textPrimary) {
                reserveInput = currentReserve.toString()
                showReserveDialog = true
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.section_app), // ВИПРАВЛЕНО
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsSwitchItem(stringResource(R.string.setting_notifications), notificationsEnabled) { notificationsEnabled = it }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.section_data), // ВИПРАВЛЕНО
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            SettingsItem(stringResource(R.string.setting_reset), "🔄", AppTheme.colors.error) { showResetDialog = true }
            SettingsItem(stringResource(R.string.setting_clear_all), "🗑️", AppTheme.colors.error) { showClearDialog = true }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.version_text), // ВИПРАВЛЕНО
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.textSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Діалог для зміни резерву
    if (showReserveDialog) {
        AlertDialog(
            onDismissRequest = { showReserveDialog = false },
            containerColor = AppTheme.colors.surface,
            title = { Text(stringResource(R.string.dialog_change_reserve_title), color = AppTheme.colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = reserveInput,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) reserveInput = it },
                    label = { Text(stringResource(R.string.dialog_change_reserve_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppTheme.colors.textPrimary,
                        unfocusedTextColor = AppTheme.colors.textPrimary,
                        focusedBorderColor = AppTheme.colors.primaryAccent,
                        unfocusedBorderColor = AppTheme.colors.textSecondary
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val newReserve = reserveInput.toDoubleOrNull() ?: 0.0
                    viewModel.updateReserve(newReserve)
                    showReserveDialog = false
                }) {
                    Text(stringResource(R.string.btn_save), color = AppTheme.colors.primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReserveDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = AppTheme.colors.textSecondary)
                }
            }
        )
    }

    // Діалог для скидання налаштувань
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = AppTheme.colors.surface,
            title = { Text(stringResource(R.string.dialog_reset_title), color = AppTheme.colors.textPrimary) },
            text = { Text(stringResource(R.string.dialog_reset_desc), color = AppTheme.colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetSettings()
                    showResetDialog = false
                }) { Text(stringResource(R.string.btn_reset), color = AppTheme.colors.error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = AppTheme.colors.textSecondary)
                }
            }
        )
    }

    // Діалог для очищення ВСІХ даних
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = AppTheme.colors.surface,
            title = { Text(stringResource(R.string.dialog_clear_title), color = AppTheme.colors.textPrimary) },
            text = { Text(stringResource(R.string.dialog_clear_desc), color = AppTheme.colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllData {
                        showClearDialog = false
                        navController.navigate(Screen.Setup.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }) { Text(stringResource(R.string.btn_delete), color = AppTheme.colors.error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = AppTheme.colors.textSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsItem(title: String, icon: String, textColor: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        color = AppTheme.colors.surface,
        shape = MaterialTheme.shapes.medium,
        onClick = onClick
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = textColor, style = AppTheme.typography.body, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun SettingsSwitchItem(title: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        color = AppTheme.colors.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔔", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(title, color = AppTheme.colors.textPrimary, style = AppTheme.typography.body, fontWeight = FontWeight.Medium)
            }
            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AppTheme.colors.primaryAccent
                )
            )
        }
    }
}