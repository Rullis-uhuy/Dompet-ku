# Dompetku

Aplikasi Android yang mencatat pengeluaran/pemasukan **otomatis dari notifikasi** aplikasi bank & e-wallet
(tanpa API bank berbayar). Setiap transaksi menyimpan nama aplikasi sumbernya, mis.
`- Rp 512.000 · BCA mobile`, `- Rp 3.000 · DANA`.

## Cara build
1. Install **Android Studio** (Ladybug atau lebih baru) — sudah termasuk JDK & Android SDK.
2. `File > Open` → pilih folder `dompet-notif`. Tunggu Gradle sync (otomatis unduh Gradle 8.9).
3. Sambungkan HP (USB debugging aktif) → tombol **Run**. Atau `Build > Build APK(s)` lalu salin APK ke HP.

## Cara pakai
1. Buka aplikasi → **Buka Pengaturan** → aktifkan *Pencatat Transaksi Dompetku* di akses notifikasi.
2. Pastikan notifikasi aplikasi bank/e-wallet Anda **aktif** (di app bank, aktifkan notifikasi transaksi / push notification).
3. Lakukan transaksi → transaksi muncul di daftar. Ketuk transaksi untuk mengoreksi jenisnya atau menghapus.

Jenis: **Pengeluaran**, **Pemasukan**, **Top up/pindah dana** (tidak dihitung sebagai pengeluaran,
agar BCA → DANA tidak tercatat dua kali).

## Aplikasi yang dikenali
BCA mobile, myBCA, BRImo, Livin' by Mandiri, BNI Mobile, wondr, BSI Mobile, Jenius, Bank Jago, SeaBank,
OCTO, DANA, GoPay, OVO, ShopeePay, LinkAja, plus SMS banking (Google Messages / Samsung Messages).
Hanya aplikasi di daftar ini yang dibaca (demi keamanan). Daftar ada di `NotifListener.kt` (`AplikasiDikenal`).

## Catatan
- Hanya notifikasi yang muncul **setelah** izin aktif yang tercatat.
- Beberapa HP (Xiaomi, Oppo, Vivo) mematikan layanan latar: izinkan *Autostart* dan matikan optimasi baterai untuk aplikasi ini.
- Kata kunci & format nominal ada di `Parser.kt`; uji dengan `gradlew test` / klik kanan `ParserTest` → Run.
- Data tersimpan lokal di HP (SQLite), tidak dikirim ke mana pun.

## Keamanan & privasi
- Tanpa izin internet, tanpa iklan/analitik/SDK pihak ketiga. Data hanya di SQLite lokal.
- Backup cloud & transfer antar perangkat dimatikan (`data_extraction_rules.xml`).
- Tidak ada logging isi notifikasi. Layar persetujuan wajib sebelum pencatatan dimulai.
- Kebijakan privasi: `PRIVACY.md` (isi email kontak, lalu host di URL publik untuk Play Console).

## Build rilis
`gradlew assembleRelease bundleRelease` (pakai JDK 21) menghasilkan:
- `app/build/outputs/apk/release/app-release.apk` untuk dipasang langsung
- `app/build/outputs/bundle/release/app-release.aab` untuk diunggah ke Google Play

Kunci rilis: `dompetnotif-release.jks` + `keystore.properties`. **Backup kedua file ini di tempat aman
dan jangan dibagikan.** Tanpa kunci ini, aplikasi tidak bisa diperbarui.

Logo: `branding/logo.svg` dan `branding/logo-512.png` (ikon Play Store 512×512).

---

**Hak Cipta © 2026 Rullis.** Lihat [LICENSE](LICENSE). Nama & logo "Dompetku" milik Rullis.
