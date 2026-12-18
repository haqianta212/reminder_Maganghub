package com.contoh.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object Notifikasi {

    private const val CHANNEL_ID = "reminder"

    fun buatChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID, "Reminder", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifikasi pengingat"
            enableVibration(true)
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    fun tampilkan(context: Context, r: Reminder) {
        buatChannel(context)

        val bukaApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(r.judul)
            .setContentText(r.pesan)
            .setStyle(Notification.BigTextStyle().bigText(r.pesan))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(bukaApp)
            .setAutoCancel(true)
            .build()

        // Jika izin notifikasi belum diberikan, Android akan mengabaikan ini tanpa error.
        context.getSystemService(NotificationManager::class.java).notify(r.id, notif)
    }
}
