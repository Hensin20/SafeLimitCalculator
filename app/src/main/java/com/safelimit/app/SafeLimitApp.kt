package com.safelimit.app

import android.app.Application
import com.safelimit.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class SafeLimitApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            // Вказуємо рівень ERROR, щоб Koin не перевантажував логами головний потік при старті
            androidLogger(Level.ERROR)

            // Передаємо контекст для Room та інших системних сервісів
            androidContext(this@SafeLimitApp)

            // Завантажуємо твої налаштування залежностей
            modules(appModule)
        }
    }
}