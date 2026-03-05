package com.safelimit.app.di
import ExpenseRepository
import androidx.room.Room
import com.safelimit.app.data.AppDatabase
import com.safelimit.app.ui.screens.home.HomeViewModel
import com.safelimit.app.ui.screens.payments.PaymentsViewModel
import com.safelimit.app.ui.screens.settings.SettingsViewModel
import com.safelimit.app.ui.screens.splash.SplashViewModel
import com.safelimit.app.ui.utils.NotificationHelper
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // 1. База даних (single — створюється один раз на весь час роботи)
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "safelimit_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // 2. DAOs
    single { get<AppDatabase>().safeLimitDao() }
    single { get<AppDatabase>().paymentDao() }

    // 3. Репозиторій
    single { ExpenseRepository(get(), get()) }

    // 4. Utils
    single { NotificationHelper(androidContext()) }

    // 5. ViewModels (viewModel — створюється та очищується разом з екраном)
    viewModel { HomeViewModel(get(), get()) }
    viewModel { PaymentsViewModel(get()) }
    viewModel { SplashViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
}