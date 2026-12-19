# Dompetku

Aplikasi Android yang mencatat pengeluaran/pemasukan **otomatis dari notifikasi** aplikasi bank & e-wallet
(tanpa API bank berbayar). Setiap transaksi menyimpan nama aplikasi sumbernya, mis.
`- Rp 512.000 · BCA mobile`, `- Rp 3.000 · DANA`.

## Tampilan aplikasi

<p align="center">
  <img src="screenshots/01-beranda.png" width="30%" alt="Beranda & ringkasan bulanan" />
  <img src="screenshots/02-filter-tanggal.png" width="30%" alt="Filter rentang tanggal" />
  <img src="screenshots/03-koreksi.png" width="30%" alt="Koreksi jenis transaksi" />
</p>

<p align="center"><sub>Dari kiri: beranda & ringkasan · filter rentang tanggal · koreksi jenis transaksi. Angka di atas hanya data contoh.</sub></p>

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



**Hak Cipta © 2026 Rullis.** Lihat [LICENSE](LICENSE). Nama & logo "Dompetku" milik Rullis.
