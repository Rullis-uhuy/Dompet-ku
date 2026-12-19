# Dompetku

**Catat keuangan otomatis dari notifikasi bank & e-wallet — 100% di perangkat Anda.**
**Automatic expense tracking from bank & e-wallet notifications — 100% on your device.**

🌐 **[Bahasa Indonesia](#bahasa-indonesia) · [English](#english)**

<p align="center">
  <img src="screenshots/01-beranda.png" width="30%" alt="Beranda & ringkasan" />
  <img src="screenshots/02-filter-tanggal.png" width="30%" alt="Filter rentang tanggal" />
  <img src="screenshots/03-koreksi.png" width="30%" alt="Koreksi jenis transaksi" />
</p>

<p align="center"><sub>Beranda &amp; ringkasan · filter rentang tanggal · koreksi jenis transaksi · <i>angka hanya data contoh / sample data only</i></sub></p>

---

## Bahasa Indonesia

### Tentang
Dompetku mencatat pengeluaran dan pemasukan Anda **secara otomatis**. Setiap kali ada
notifikasi pembayaran atau transfer dari aplikasi bank atau dompet digital, Dompetku
langsung mencatatnya lengkap dengan nominal dan nama aplikasi sumbernya — tanpa perlu
mengetik manual. Semua data **hanya tersimpan di HP Anda**.

### Fitur
- **Pencatatan otomatis** dari notifikasi aplikasi keuangan.
- **Ringkasan** pengeluaran, pemasukan, dan pindah dana per periode.
- **Filter** per bulan (geser maju/mundur) atau **rentang tanggal bebas** (termasuk lintas bulan).
- Kategori **"Top up / pindah dana"** yang tidak dihitung sebagai pengeluaran.
- **Koreksi atau hapus** transaksi dengan sekali ketuk.
- **Tombol uji** untuk memastikan pencatatan berjalan — termasuk saat aplikasi ditutup.

### Cara kerja
1. Buka Dompetku dan setujui pengungkapan, lalu aktifkan izin **Akses Notifikasi**.
2. Lakukan pembayaran/transfer seperti biasa lewat aplikasi bank/e-wallet.
3. Transaksi otomatis muncul. Ketuk untuk mengoreksi jenis atau menghapus.

Dompetku hanya membaca notifikasi dari aplikasi keuangan yang dikenali. Notifikasi lain
(promo, OTP, pesan pribadi) diabaikan dan tidak disimpan.

### Aplikasi yang didukung
**Bank:** BCA, myBCA, BRImo, Livin' by Mandiri, BNI, wondr, BSI, Jenius, Bank Jago, SeaBank, OCTO/CIMB.
**Dompet digital:** DANA, GoPay, OVO, ShopeePay, LinkAja.
Serta notifikasi **SMS banking**. Daftar lengkap ada di `NotifListener.kt` (`AplikasiDikenal`).

### Privasi & keamanan
- **Tanpa izin internet** — data tidak pernah keluar dari perangkat.
- Tanpa iklan, tanpa analitik, tanpa SDK pihak ketiga.
- Backup cloud & transfer antar perangkat dimatikan (`data_extraction_rules.xml`).
- Tidak ada pencatatan isi notifikasi ke log sistem.
- Layar persetujuan wajib sebelum pencatatan dimulai.
- Data disimpan lokal (SQLite). Lihat [PRIVACY.md](PRIVACY.md).

### Pasang (pengguna)
Unduh `Dompetku.apk` dari halaman **Releases**, buka di HP, lalu izinkan pemasangan dari
sumber tak dikenal. Setelah terpasang, aktifkan Akses Notifikasi sesuai panduan di aplikasi.
Pada HP Xiaomi/Oppo/Vivo, nyalakan **Autostart** dan matikan pembatasan baterai agar
pencatatan tidak berhenti saat aplikasi ditutup.

### Build dari sumber (pengembang)
- Android Studio terbaru, atau Gradle wrapper + JDK 17/21.
- Debug: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/`.
- Uji: `./gradlew test` (meliputi parser notifikasi & logika periode).
- Rilis ditandatangani kunci milik pemilik; `keystore.properties` dan `*.jks` **tidak**
  disertakan di repo dan tidak boleh dibagikan.

### Teknologi
Kotlin · Jetpack Compose (Material 3) · NotificationListenerService · SQLite.
minSdk 26 (Android 8) · targetSdk 36 (Android 16).

### Lisensi
**Hak Cipta © 2026 Rullis. Seluruh hak dilindungi.** Lihat [LICENSE](LICENSE).
Nama dan logo "Dompetku" milik Rullis.

---

## English

### About
Dompetku records your expenses and income **automatically**. Whenever a payment or
transfer notification arrives from a bank or e-wallet app, Dompetku logs it instantly —
including the amount and the source app — with no manual typing. All data **stays on your
phone**.

### Features
- **Automatic tracking** from financial app notifications.
- **Summary** of expenses, income, and transfers per period.
- **Filter** by month (step back/forward) or a **free date range** (across months too).
- A **"Top up / move funds"** category that is excluded from spending totals.
- **Edit or delete** any transaction with one tap.
- A **test button** to confirm tracking works — even while the app is closed.

### How it works
1. Open Dompetku, accept the disclosure, then enable the **Notification Access** permission.
2. Make payments/transfers as usual through your bank/e-wallet app.
3. Transactions appear automatically. Tap one to correct its type or delete it.

Dompetku only reads notifications from recognized financial apps. Everything else
(promotions, OTPs, personal messages) is ignored and never stored.

### Supported apps
**Banks:** BCA, myBCA, BRImo, Livin' by Mandiri, BNI, wondr, BSI, Jenius, Bank Jago, SeaBank, OCTO/CIMB.
**E-wallets:** DANA, GoPay, OVO, ShopeePay, LinkAja.
Plus **SMS banking** notifications. The full list lives in `NotifListener.kt` (`AplikasiDikenal`).

### Privacy & security
- **No internet permission** — data never leaves the device.
- No ads, no analytics, no third-party SDKs.
- Cloud backup & device-to-device transfer are disabled (`data_extraction_rules.xml`).
- Notification content is never written to system logs.
- A consent screen is required before tracking starts.
- Data is stored locally (SQLite). See [PRIVACY.md](PRIVACY.md).

### Install (users)
Download `Dompetku.apk` from the **Releases** page, open it on your phone, and allow
installation from unknown sources. After installing, enable Notification Access as guided
in the app. On Xiaomi/Oppo/Vivo phones, turn on **Autostart** and remove battery
restrictions so tracking keeps running while the app is closed.

### Build from source (developers)
- Latest Android Studio, or the Gradle wrapper + JDK 17/21.
- Debug: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/`.
- Tests: `./gradlew test` (covers the notification parser & period logic).
- Release builds are signed with the owner's key; `keystore.properties` and `*.jks` are
  **not** included in the repo and must not be shared.

### Tech
Kotlin · Jetpack Compose (Material 3) · NotificationListenerService · SQLite.
minSdk 26 (Android 8) · targetSdk 36 (Android 16).

### License
**Copyright © 2026 Rullis. All rights reserved.** See [LICENSE](LICENSE).
The "Dompetku" name and logo belong to Rullis.
