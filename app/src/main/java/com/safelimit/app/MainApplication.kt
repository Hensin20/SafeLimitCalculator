import android.app.Application
import com.safelimit.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger() // Логування помилок Koin
            androidContext(this@MainApplication) // Передаємо контекст для Room
            modules(appModule) // Підключаємо ваш AppModule.kt
        }
    }
}