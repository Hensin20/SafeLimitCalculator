package com.safelimit.app.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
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
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val limitData by viewModel.safeLimit.collectAsState()
    val colors = AppTheme.colors

    // 1. СТАН СИСТЕМНОГО ДОЗВОЛУ
    var isSystemNotificationsEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }

    // 2. СЛУХАЧ ЖИТТЄВОГО ЦИКЛУ (ФІКС БАГУ №1)
    // Оновлює стан світчера щоразу, коли ви повертаєтесь у додаток з налаштувань
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isSystemNotificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // СТАН ДІАЛОГІВ
    var showReserveDialog by remember { mutableStateOf(false) }
    var reserveInput by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.title_settings),
                style = AppTheme.typography.headline1,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))

            // --- БЛОК БЮДЖЕТУ ---
            Text(
                text = stringResource(R.string.section_budget),
                color = colors.textSecondary,
                style = AppTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            val currentReserve = limitData?.reserve ?: 0.0
            SettingsItem(
                title = "${stringResource(R.string.setting_change_reserve)}: ${String.format("%.0f", currentReserve)} ₴",
                icon = "💰",
                textColor = colors.textPrimary
            ) {
                reserveInput = currentReserve.toString()
                showReserveDialog = true
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- БЛОК ДОДАТОК (РОЗУМНИЙ СВІТЧЕР) ---
            Text(
                text = stringResource(R.string.section_app),
                color = colors.textSecondary,
                style = AppTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            SettingsSwitchItem(
                title = stringResource(R.string.setting_notifications),
                isChecked = isSystemNotificationsEnabled,
                onCheckedChange = { _ ->
                    // Будь-яка зміна світчера веде в системні налаштування,
                    // бо тільки там можна реально змінити дозвіл на Android 13+
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- БЛОК ДАНІ ---
            Text(
                text = stringResource(R.string.section_data),
                color = colors.textSecondary,
                style = AppTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            SettingsItem(stringResource(R.string.setting_reset), "🔄", colors.error) { showResetDialog = true }
            SettingsItem(stringResource(R.string.setting_clear_all), "🗑️", colors.error) { showClearDialog = true }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.version_text),
                style = AppTheme.typography.bodySmall,
                color = colors.textSecondary,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp)
            )
        }
    }

    // --- ДІАЛОГИ ---

    if (showReserveDialog) {
        AlertDialog(
            onDismissRequest = { showReserveDialog = false },
            containerColor = colors.surface,
            title = { Text(stringResource(R.string.dialog_change_reserve_title), color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = reserveInput,
                    onValueChange = { input ->
                        val maxLength = 9
                        val isValid = input.all { it.isDigit() || it == '.' } && input.count { it == '.' } <= 1
                        if (input.length <= maxLength && isValid) {
                            reserveInput = input
                        }
                    },
                    label = { Text(stringResource(R.string.dialog_change_reserve_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedBorderColor = colors.primaryAccent
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val newReserve = reserveInput.toDoubleOrNull() ?: 0.0
                    viewModel.updateReserve(newReserve)
                    showReserveDialog = false
                    Toast.makeText(context, "Резерв оновлено", Toast.LENGTH_SHORT).show()
                }) {
                    Text(stringResource(R.string.btn_save), color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReserveDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = colors.textSecondary)
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = colors.surface,
            title = { Text(stringResource(R.string.dialog_reset_title), color = colors.textPrimary) },
            text = { Text(stringResource(R.string.dialog_reset_desc), color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetSettings()
                    showResetDialog = false
                }) { Text(stringResource(R.string.btn_reset), color = colors.error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = colors.textSecondary)
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = colors.surface,
            title = { Text(stringResource(R.string.dialog_clear_title), color = colors.textPrimary) },
            text = { Text(stringResource(R.string.dialog_clear_desc), color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllData {
                        showClearDialog = false
                        navController.navigate(Screen.Setup.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }) { Text(stringResource(R.string.btn_delete), color = colors.error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.btn_cancel), color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
fun SettingsItem(title: String, icon: String, textColor: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        color = AppTheme.colors.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .fillMaxWidth(),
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