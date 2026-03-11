package com.safelimit.app.ui.screens.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.safelimit.app.R
import com.safelimit.app.ui.theme.AppTheme
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var amountInput by remember { mutableStateOf("") }

    // 1. Логіка запиту дозволу на сповіщення (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Дозвіл отримано або відхилено
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Scaffold(
        containerColor = AppTheme.colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = AppTheme.typography.headline1,
                        color = AppTheme.colors.textPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppTheme.colors.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.your_balance),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.textSecondary
            )
            Text(
                text = String.format("%,.2f ₴", state.balance),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.textPrimary
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AppTheme.colors.surface,
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.remaining_today),
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.textSecondary
                    )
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
                InfoCard(
                    label = stringResource(R.string.income_in_days),
                    value = "${state.daysUntilIncome} днів",
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    label = stringResource(R.string.min_reserve_label),
                    value = String.format("%,.0f ₴", state.minReserve),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            InfoCard(
                label = stringResource(R.string.mandatory_payments),
                value = String.format("%,.2f ₴", state.mandatoryPayments),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppTheme.colors.primaryAccent),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_add_expense),
                    fontSize = 16.sp,
                    color = AppTheme.colors.background,
                    fontWeight = FontWeight.Bold
                )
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
            containerColor = AppTheme.colors.surface,
            title = { Text(stringResource(R.string.dialog_new_expense), color = AppTheme.colors.textPrimary) },
            text = {
                Column {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { input ->
                            val maxLength = 9
                            // Дозволяємо лише цифри та одну крапку
                            val isValidInput = input.all { it.isDigit() || it == '.' } && input.count { it == '.' } <= 1

                            if (input.length <= maxLength && isValidInput) {
                                amountInput = input
                            }
                        },
                        label = { Text(stringResource(R.string.dialog_amount_uah)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AppTheme.colors.textPrimary,
                            unfocusedTextColor = AppTheme.colors.textPrimary,
                            focusedLabelColor = AppTheme.colors.primaryAccent,
                            unfocusedLabelColor = AppTheme.colors.textSecondary,
                            focusedBorderColor = AppTheme.colors.primaryAccent,
                            unfocusedBorderColor = Color.Gray,
                            cursorColor = AppTheme.colors.primaryAccent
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
                    Text(stringResource(R.string.btn_add), color = AppTheme.colors.primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    amountInput = ""
                }) {
                    Text(stringResource(R.string.btn_cancel), color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun InfoCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = AppTheme.colors.surface,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = label, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}