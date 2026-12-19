# Panduan Menerbitkan Dompetku ke Google Play

Semua bahan ada di folder `playstore/`. Ikuti urutan ini.

## 0. Yang sudah siap
- Berkas aplikasi: `app/build/outputs/bundle/release/app-release.aab` (ditandatangani kunci rilis).
- Ikon 512×512: `playstore/icon-512.png`
- Feature graphic 1024×500: `playstore/feature-graphic-1024x500.png`
- Screenshot: `playstore/screenshots/ss1.png`, `ss2.png`, `ss3.png`
- Teks listing: `playstore/STORE_LISTING.md`
- Jawaban form: `playstore/DATA_SAFETY.md`, `playstore/CONTENT_RATING.md`
- Kebijakan privasi: `PRIVACY.md` (online lewat GitHub Pages, lihat langkah 1)

## 1. Hostkan kebijakan privasi (GitHub Pages)
1. Buka repo di github.com/Rullis-uhuy/Dompet-ku › Settings › Pages.
2. Source: pilih branch `main`, folder `/docs` › Save.
3. Tunggu 1–2 menit. URL jadi: https://rullis-uhuy.github.io/Dompet-ku/
4. Buka URL itu untuk memastikan halaman kebijakan privasi tampil. Simpan URL-nya.

## 2. Daftar akun Google Play Console
1. Buka play.google.com/console › daftar sebagai pengembang.
2. Pilih tipe akun Pribadi, bayar biaya sekali ~US$25.
3. Lengkapi verifikasi identitas (KTP) — bisa makan waktu beberapa hari.

## 3. Buat aplikasi
1. Create app › Nama: Dompetku › Bahasa default: Indonesia › Jenis: Aplikasi › Gratis.
2. Setujui pernyataan yang diminta.

## 4. Isi Listing Toko (Main store listing)
- Nama, deskripsi singkat, deskripsi lengkap: salin dari `STORE_LISTING.md`.
- Ikon: unggah `icon-512.png`. Feature graphic: `feature-graphic-1024x500.png`.
- Screenshot telepon: unggah ketiga file di `screenshots/` (minimal 2).
- Kategori: Keuangan. Email kontak: isi email Anda.

## 5. Isi kebijakan konten
- Kebijakan Privasi: tempel URL dari langkah 1.
- Keamanan Data (Data safety): jawab sesuai `DATA_SAFETY.md`.
- Rating konten: jawab sesuai `CONTENT_RATING.md`.
- Iklan: pilih "Tidak ada iklan".
- Audiens sasaran: usia 18+ (atau sesuai pilihan Anda; aplikasi keuangan).

## 6. Unggah aplikasi & rilis
1. Mulai dari jalur aman: Rilis › Pengujian › Pengujian internal › Create release.
2. Unggah `app-release.aab`.
3. Karena penandatanganan: setujui Play App Signing (Google kelola kunci distribusi;
   kunci unggah Anda tetap `dompetnotif-release.jks`).
4. Isi catatan rilis (What's new) dari `STORE_LISTING.md`.
5. Review › Start rollout. Tambahkan email Anda sebagai penguji, pasang dari tautan uji.

## 7. Naik ke Produksi
Setelah yakin, buat rilis di Produksi dengan .aab yang sama, lalu kirim untuk ditinjau
Google. Peninjauan biasanya beberapa hari. Setelah disetujui, aplikasi tayang publik.

## Setiap update berikutnya
Naikkan versi aplikasi, build .aab baru dengan kunci rilis YANG SAMA, unggah sebagai
rilis baru. Jangan sampai kehilangan `dompetnotif-release.jks` dan kata sandinya.
