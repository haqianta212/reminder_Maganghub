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
 *    url    : (opsional) link yang terbuka saat notifikasi diketuk.
 *             Tulis {tanggal} di dalam link, maka otomatis diganti
 *             dengan tanggal hari itu (format 2026-12-19).
 *
 *  Nama hari: MONDAY (Senin), TUESDAY (Selasa), WEDNESDAY (Rabu),
 *  THURSDAY (Kamis), FRIDAY (Jumat), SATURDAY (Sabtu), SUNDAY (Minggu).
 * =====================================================================
 */
object DaftarReminder {

    val semua: List<Reminder> = listOf(

        Reminder(
            id = 1,
            judul = "Isi Absen Maganghub",
            pesan = "Waktunya isi absen Maganghub hari ini. Ketuk untuk membuka halaman absen.",
            jam = 15, menit = 30,
            ulangi = Ulangi.SetiapMinggu(
                setOf(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY
                )
            ),
            url = "https://monev.maganghub.kemnaker.go.id/dashboard/riwayat?date={tanggal}&view=detail"
        ),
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
    val ulangi: Ulangi,
    val url: String? = null
) {
    /** Link dengan {tanggal} diganti tanggal yang diberikan (default: hari ini). */
    fun urlUntuk(tanggal: LocalDate = LocalDate.now()): String? =
        url?.replace("{tanggal}", tanggal.toString())
}
