package com.safelimit.app.di // Перевір, чи співпадає пакет з твоїм (може бути просто com.safelimit.app, залежить від того, де лежить файл)

import ExpenseRepository
import androidx.room.Room
import com.safelimit.app.data.AppDatabase
import com.safelimit.app.ui.screens.home.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // 1. Ініціалізація бази даних Room
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "safelimit_db"
        )
            // Дозволяє Room перестворити таблиці без крашу, якщо ми змінили їх структуру
            .fallbackToDestructiveMigration()
            .build()
    }

    // 2. DAOs (Інтерфейси доступу до даних)
    single { get<AppDatabase>().safeLimitDao() }
    single { get<AppDatabase>().paymentDao() } // Наш новий DAO для обов'язкових платежів

    // 3. Репозиторій
    // get(), get() означає, що Koin автоматично знайде і підставить сюди SafeLimitDao та PaymentDao
    single { ExpenseRepository(get(), get()) }

    // 4. ViewModels
    viewModel { HomeViewModel(get()) }
    viewModel { com.safelimit.app.ui.screens.payments.PaymentsViewModel(get()) }
    viewModel { com.safelimit.app.ui.screens.splash.SplashViewModel(get()) }
    viewModel { com.safelimit.app.ui.screens.settings.SettingsViewModel(get()) }
}