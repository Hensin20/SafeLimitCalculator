package com.safelimit.app.ui.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.safelimit.app.R

class NotificationHelper(private val context: Context) {
    private val channelId = "limit_alerts"
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Сповіщення про ліміти",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Попередження про перевищення денного ліміту"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendLimitAlert(amount: Double) {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Потім заміниш на свою іконку
            .setContentTitle("Увага! Ліміт вичерпано")
            .setContentText("Ваша остання витрата (${amount} ₴) перевищила денний ліміт.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }
}