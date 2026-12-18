package com.contoh.reminder

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : Activity() {

    private val indo: Locale = Locale.forLanguageTag("id-ID")
    private val formatWaktu = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy 'pukul' HH.mm", indo)
    private val formatTanggal = DateTimeFormatter.ofPattern("d MMM yyyy", indo)

    private lateinit var wadah: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifikasi.buatChannel(this)

        wadah = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }
        val scroll = ScrollView(this).apply {
            fitsSystemWindows = true
            setBackgroundColor(Color.parseColor("#F5F5F7"))
            addView(wadah)
        }
        setContentView(scroll)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        Penjadwal.jadwalkanSemua(this)
        tampilkanLayar()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        tampilkanLayar()
    }

    private fun tampilkanLayar() {
        wadah.removeAllViews()

        wadah.addView(teks("Absen Maganghub", 26f, bold = true))
        wadah.addView(teks("${DaftarReminder.semua.size} reminder terjadwal", 14f, warna = "#666666"))
        wadah.addView(jarak(12))

        // --- Peringatan izin ---
        val notifAktif = getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        if (!notifAktif) {
            wadah.addView(peringatan(
                "Notifikasi dimatikan. Reminder tidak akan muncul.",
                "Aktifkan notifikasi"
            ) {
                startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                )
            })
        }
        if (!Penjadwal.bolehAlarmTepat(this) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            wadah.addView(peringatan(
                "Izin alarm tepat waktu belum aktif. Reminder bisa telat beberapa menit.",
                "Izinkan alarm tepat waktu"
            ) {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName"))
                )
            })
        }

        // --- Daftar reminder ---
        DaftarReminder.semua
            .sortedBy { Penjadwal.waktuBerikutnya(it)?.toInstant()?.toEpochMilli() ?: Long.MAX_VALUE }
            .forEach { r -> wadah.addView(kartu(r)) }

        wadah.addView(jarak(8))
        wadah.addView(Button(this).apply {
            text = "Tes notifikasi sekarang"
            setOnClickListener {
                val contoh = DaftarReminder.semua.firstOrNull()
                    ?: Reminder(0, "Tes", "Notifikasi berhasil.", 0, 0, Ulangi.SetiapHari)
                Notifikasi.tampilkan(this@MainActivity, contoh)
                Toast.makeText(this@MainActivity, "Notifikasi tes dikirim", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun kartu(r: Reminder): View {
        val berikutnya = Penjadwal.waktuBerikutnya(r)
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(12).toFloat()
            }
            alpha = if (berikutnya == null) 0.5f else 1f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }

            addView(teks(r.judul, 18f, bold = true))
            addView(teks(r.pesan, 14f, warna = "#444444"))
            addView(jarak(6))
            addView(teks("%s · %02d.%02d".format(keteranganUlangi(r.ulangi), r.jam, r.menit), 13f, warna = "#666666"))
            addView(teks(
                if (berikutnya != null) "Berikutnya: ${berikutnya.format(formatWaktu)}" else "Sudah lewat",
                13f, warna = if (berikutnya != null) "#1A73E8" else "#999999"
            ))
            r.urlUntuk()?.let { link ->
                addView(Button(this@MainActivity).apply {
                    text = "Buka halaman absen hari ini"
                    setOnClickListener { bukaLink(link) }
                })
            }
        }
    }

    private fun bukaLink(link: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Tidak ada browser untuk membuka link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun keteranganUlangi(u: Ulangi): String = when (u) {
        is Ulangi.Sekali -> "Sekali, ${u.tanggal.format(formatTanggal)}"
        is Ulangi.SetiapHari -> "Setiap hari"
        is Ulangi.SetiapMinggu -> "Setiap " + u.hari.sorted()
            .joinToString(", ") { it.getDisplayName(TextStyle.FULL, indo) }
    }

    private fun peringatan(pesan: String, tombol: String, aksi: () -> Unit): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FFF4E5"))
                cornerRadius = dp(12).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            addView(teks(pesan, 14f, warna = "#8A4B00"))
            addView(Button(this@MainActivity).apply {
                text = tombol
                setOnClickListener { aksi() }
            })
        }

    private fun teks(isi: String, ukuran: Float, bold: Boolean = false, warna: String = "#111111") =
        TextView(this).apply {
            text = isi
            textSize = ukuran
            setTextColor(Color.parseColor(warna))
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun jarak(tinggi: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(tinggi))
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
