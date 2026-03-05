package com.safelimit.app

import android.app.Application
import com.safelimit.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class SafeLimitApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@SafeLimitApp)
            modules(appModule)
        }
    }
}