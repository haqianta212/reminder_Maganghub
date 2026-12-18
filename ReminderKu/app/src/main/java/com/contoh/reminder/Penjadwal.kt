package com.contoh.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalTime
import java.time.ZonedDateTime

/** Menghitung waktu berikutnya dan memasang alarm untuk setiap reminder. */
object Penjadwal {

    const val EXTRA_ID = "reminder_id"

    /** Waktu bunyi berikutnya setelah [setelah], atau null jika tidak akan bunyi lagi. */
    fun waktuBerikutnya(r: Reminder, setelah: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? {
        val zona = setelah.zone
        val jam = LocalTime.of(r.jam, r.menit)
        val hariIni = setelah.toLocalDate()

        return when (val u = r.ulangi) {
            is Ulangi.Sekali ->
                ZonedDateTime.of(u.tanggal, jam, zona).takeIf { it.isAfter(setelah) }

            is Ulangi.SetiapHari -> {
                val t = ZonedDateTime.of(hariIni, jam, zona)
                if (t.isAfter(setelah)) t else ZonedDateTime.of(hariIni.plusDays(1), jam, zona)
            }

            is Ulangi.SetiapMinggu ->
                (0L..7L)
                    .map { ZonedDateTime.of(hariIni.plusDays(it), jam, zona) }
                    .firstOrNull { it.isAfter(setelah) && it.dayOfWeek in u.hari }
        }
    }

    fun jadwalkanSemua(context: Context) {
        DaftarReminder.semua.forEach { jadwalkan(context, it) }
    }

    /** Memasang alarm untuk kemunculan berikutnya. Mengembalikan waktunya (atau null). */
    fun jadwalkan(
        context: Context,
        r: Reminder,
        setelah: ZonedDateTime = ZonedDateTime.now()
    ): ZonedDateTime? {
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context, r.id)
        val waktu = waktuBerikutnya(r, setelah)

        if (waktu == null) {
            am.cancel(pi)
            return null
        }

        val ms = waktu.toInstant().toEpochMilli()
        try {
            if (bolehAlarmTepat(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi)
            } else {
                // Tanpa izin alarm tepat waktu: tetap bunyi, tapi bisa telat beberapa menit.
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, pi)
        }
        return waktu
    }

    fun bolehAlarmTepat(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }

    private fun pendingIntent(context: Context, id: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_ID, id)
        return PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
