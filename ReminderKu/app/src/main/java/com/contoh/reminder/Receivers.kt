package com.contoh.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.ZonedDateTime

/** Dipanggil oleh alarm: tampilkan notifikasi lalu jadwalkan kemunculan berikutnya. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(Penjadwal.EXTRA_ID, -1)
        val r = DaftarReminder.semua.firstOrNull { it.id == id } ?: return

        Notifikasi.tampilkan(context, r)

        // +30 detik supaya alarm yang bunyi sedikit lebih awal tidak terjadwal dua kali.
        Penjadwal.jadwalkan(context, r, ZonedDateTime.now().plusSeconds(30))
    }
}

/** Alarm hilang saat HP restart atau jam/zona waktu diubah, jadi pasang ulang semuanya. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Penjadwal.jadwalkanSemua(context)
    }
}
