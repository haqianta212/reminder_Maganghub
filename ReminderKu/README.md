# ReminderKu: Aplikasi Reminder Android

Aplikasi reminder sederhana dengan notifikasi terjadwal. Daftar reminder ditulis langsung di kode.
Proyek ini hanya memakai API bawaan Android, tanpa library tambahan.

## Cara A: Tanpa Android Studio (lewat GitHub, gratis)

GitHub akan membuat file APK secara otomatis. Semua langkah bisa dilakukan dari browser.

1. Buat akun di https://github.com, lalu buat repository baru
   (klik **+ > New repository**, beri nama `ReminderKu`, pilih **Private**).
2. Di halaman repository, klik **uploading an existing file**. Ekstrak zip ini, lalu seret
   **semua isi folder `ReminderKu`** ke halaman itu, termasuk folder `.github`.
   Kalau folder `.github` tidak ikut terunggah (karena tersembunyi), lihat catatan di bawah.
   Setelah itu klik **Commit changes**.
3. Buka tab **Actions**. Proses *Build APK* akan berjalan sekitar 3–6 menit.
4. Setelah muncul tanda centang hijau, klik nama proses tersebut, lalu unduh **ReminderKu-apk**
   di bagian *Artifacts*. Hasilnya berupa file zip yang berisi APK.
5. Pindahkan APK ke HP, buka filenya, lalu izinkan **"Instal aplikasi tidak dikenal"** jika diminta.
   Play Protect mungkin menampilkan peringatan karena aplikasi ini tidak berasal dari Play Store.
   Pilih **Tetap instal**.

**Mengubah reminder:** di GitHub, buka `app/src/main/java/com/contoh/reminder/DaftarReminder.kt`,
klik ikon pensil, edit, lalu klik **Commit changes**. APK baru akan dibuat otomatis di tab Actions.
Instal APK baru itu, dan aplikasi lama akan langsung tertimpa tanpa perlu uninstall.

**Kalau folder `.github` tidak ikut terunggah:** di repository klik **Add file > Create new file**,
ketik nama `.github/workflows/build-apk.yml`, salin isi file tersebut dari zip, lalu klik **Commit**.

## Cara B: Dengan Android Studio

1. Instal **Android Studio** (gratis): https://developer.android.com/studio
2. Ekstrak zip ini, lalu di Android Studio pilih **File > Open** dan pilih folder `ReminderKu`.
3. Tunggu proses *Gradle sync* selesai. Pertama kali bisa beberapa menit karena perlu mengunduh tools.
   Kalau Android Studio menawarkan upgrade versi plugin, boleh disetujui.
4. Sambungkan HP Android dengan kabel USB:
   - Aktifkan **Opsi Developer**: Setelan > Tentang ponsel > ketuk **Nomor build** 7 kali.
   - Aktifkan **USB debugging** di Setelan > Sistem > Opsi developer.
5. Pilih HP Anda di bagian atas Android Studio, lalu klik tombol **Run (▶)**.
6. Saat aplikasi terbuka, **izinkan notifikasi**.

Untuk membuat file APK yang bisa dibagikan: **Build > Build App Bundle(s) / APK(s) > Build APK(s)**.
File APK-nya ada di `app/build/outputs/apk/debug/`.

## Mengisi reminder

Buka `app/src/main/java/com/contoh/reminder/DaftarReminder.kt`. Panduan lengkap ada di komentar file itu.

```kotlin
Reminder(id = 4, judul = "Minum obat", pesan = "Obat malam", jam = 20, menit = 0,
         ulangi = Ulangi.SetiapHari)
```

Jenis pengulangan yang tersedia:
- `Ulangi.Sekali(LocalDate.of(2026, 12, 31))`: sekali saja pada tanggal tersebut
- `Ulangi.SetiapHari`: setiap hari
- `Ulangi.SetiapMinggu(setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY))`: pada hari tertentu setiap minggu

Setelah mengubah daftar, klik **Run** lagi lalu buka aplikasinya sekali.
Setiap `id` harus unik.

## Kalau notifikasi tidak muncul

- Pastikan notifikasi aplikasi aktif. Aplikasi akan menampilkan peringatan kalau masih mati.
- Di HP **Xiaomi/Redmi/POCO, Oppo, Vivo, Realme, Samsung**, sistem sering mematikan aplikasi yang berjalan di latar belakang.
  Buka Setelan > Aplikasi > ReminderKu, lalu:
  - Penghemat baterai: pilih **Tidak ada batasan**
  - Aktifkan **Mulai otomatis / Autostart** (Xiaomi, Oppo, Vivo)
- Pakai tombol **"Tes notifikasi sekarang"** di aplikasi untuk mengecek apakah notifikasi bisa muncul.

## Struktur file

| File | Fungsi |
|---|---|
| `DaftarReminder.kt` | **Daftar reminder Anda** |
| `Penjadwal.kt` | Menghitung waktu berikutnya dan memasang alarm |
| `Notifikasi.kt` | Menampilkan notifikasi |
| `Receivers.kt` | Menerima alarm dan memasang ulang jadwal setelah HP restart |
| `MainActivity.kt` | Tampilan daftar reminder dan pengecekan izin |
