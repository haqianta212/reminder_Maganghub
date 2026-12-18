package com.contoh.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri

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

        val link = r.urlUntuk()

        // Jika reminder punya link: ketuk notifikasi = buka link di browser.
        // Jika tidak: ketuk notifikasi = buka aplikasi.
        val intentKetuk = if (link != null) {
            Intent(Intent.ACTION_VIEW, Uri.parse(link))
        } else {
            Intent(context, MainActivity::class.java)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

        val piKetuk = PendingIntent.getActivity(
            context, r.id, intentKetuk,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val teksPanjang = if (link != null) "${r.pesan}\n$link" else r.pesan

        val builder = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(r.judul)
            .setContentText(r.pesan)
            .setStyle(Notification.BigTextStyle().bigText(teksPanjang))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(piKetuk)
            .setAutoCancel(true)

        if (link != null) {
            builder.addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(context, android.R.drawable.ic_menu_view),
                    "Buka halaman absen",
                    piKetuk
                ).build()
            )
        }

        // Jika izin notifikasi belum diberikan, Android akan mengabaikan ini tanpa error.
        context.getSystemService(NotificationManager::class.java).notify(r.id, builder.build())
    }
}
