package com.contoh.reminder

import java.time.DayOfWeek
import java.time.LocalDate

/*
 * =====================================================================
 *  ISI REMINDER ANDA DI SINI
 * =====================================================================
 *
 *  Setiap reminder punya:
 *    id     : angka unik (jangan ada yang sama, jangan diubah setelah dipakai)
 *    judul  : judul notifikasi
 *    pesan  : isi notifikasi
 *    jam    : 0–23
 *    menit  : 0–59
 *    ulangi : salah satu dari
 *               Ulangi.Sekali(LocalDate.of(tahun, bulan, tanggal))
 *               Ulangi.SetiapHari
 *               Ulangi.SetiapMinggu(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
 *
 *  Nama hari: MONDAY (Senin), TUESDAY (Selasa), WEDNESDAY (Rabu),
 *  THURSDAY (Kamis), FRIDAY (Jumat), SATURDAY (Sabtu), SUNDAY (Minggu).
 *
 *  Setelah mengubah daftar ini, jalankan ulang aplikasi (tombol Run)
 *  lalu buka aplikasinya sekali agar jadwal baru terpasang.
 * =====================================================================
 */
object DaftarReminder {

    val semua: List<Reminder> = listOf(

        Reminder(
            id = 1,
            judul = "Minum air",
            pesan = "Jangan lupa minum segelas air putih.",
            jam = 9, menit = 0,
            ulangi = Ulangi.SetiapHari
        ),

        Reminder(
            id = 2,
            judul = "Olahraga",
            pesan = "Waktunya olahraga 30 menit.",
            jam = 6, menit = 30,
            ulangi = Ulangi.SetiapMinggu(
                setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
            )
        ),

        Reminder(
            id = 3,
            judul = "Bayar tagihan listrik",
            pesan = "Tagihan listrik jatuh tempo hari ini.",
            jam = 10, menit = 0,
            ulangi = Ulangi.Sekali(LocalDate.of(2026, 12, 20))
        ),

        // Tambahkan reminder lain di sini, contoh:
        // Reminder(
        //     id = 4,
        //     judul = "Judul reminder",
        //     pesan = "Isi pesan",
        //     jam = 20, menit = 0,
        //     ulangi = Ulangi.SetiapHari
        // ),
    )
}

/* ---- Bagian di bawah ini tidak perlu diubah ---- */

sealed class Ulangi {
    data class Sekali(val tanggal: LocalDate) : Ulangi()
    object SetiapHari : Ulangi()
    data class SetiapMinggu(val hari: Set<DayOfWeek>) : Ulangi()
}

data class Reminder(
    val id: Int,
    val judul: String,
    val pesan: String,
    val jam: Int,
    val menit: Int,
    val ulangi: Ulangi
)
