package com.dompet.notif

enum class Jenis { KELUAR, MASUK, TOPUP }

data class HasilParse(val jenis: Jenis, val jumlah: Long)

/**
 * Mengubah teks notifikasi bank / e-wallet menjadi transaksi.
 * Murni Kotlin (tanpa Android API) supaya mudah di-unit-test.
 */
object Parser {

    // "Rp 5.000", "Rp5.000,00", "Rp. 3.500", "IDR 5,000.00"
    private val rgxNominal = Regex("""(?i)(?:\brp\.?|\bidr)\s*([0-9][0-9.,]*)""")

    // Notifikasi yang tidak boleh dicatat sama sekali
    private val kataAbaikan = listOf(
        "promo", "diskon", "voucher", "hemat", "gratis", "penawaran",
        "otp", "kode verifikasi", "jangan berikan", "jatuh tempo", "pengingat",
        "minimal transaksi", "min. transaksi", "s.d.", "s/d", "hingga rp", "berlaku",
        "menunggu pembayaran", "segera bayar", "gagal", "dibatalkan", "ditolak", "pending"
    )

    private val kataTopup = listOf("top up", "topup", "top-up", "isi saldo", "isi ulang saldo")

    private val kataMasuk = listOf(
        "pemasukan", "menerima", "diterima", "dana masuk", "uang masuk", "saldo masuk", "transfer masuk",
        "dikreditkan", "cashback", "refund", "pengembalian dana", "received",
        "incoming"
    )

    private val kataKeluar = listOf(
        "pembayaran", "bayar", "membayar", "dibayar", "transfer ke", "transfer keluar",
        "kirim uang", "mengirim", "terkirim", "debit", "didebet", "pengeluaran", "pembelian",
        "beli", "tarik tunai", "penarikan", "qris", "payment", "paid", "purchase",
        "transaksi berhasil", "transaksi sukses", "berhasil", "sukses"
    )

    /** Kata sebelum nominal yang menandakan nominal itu BUKAN jumlah transaksi. */
    private val awalanBukanNominal = listOf("saldo", "limit", "sisa", "biaya admin", "admin")

    fun parse(teks: String): HasilParse? {
        val t = teks.lowercase()
        if (kataAbaikan.any { it in t }) return null

        val jumlah = cariNominal(teks) ?: return null

        val jenis = when {
            kataTopup.any { it in t } -> Jenis.TOPUP
            kataMasuk.any { it in t } -> Jenis.MASUK
            kataKeluar.any { it in t } -> Jenis.KELUAR
            else -> return null
        }
        return HasilParse(jenis, jumlah)
    }

    /** Ambil nominal pertama yang bukan saldo/limit/biaya admin. */
    fun cariNominal(teks: String): Long? {
        val lower = teks.lowercase()
        for (m in rgxNominal.findAll(teks)) {
            val awal = lower.substring(maxOf(0, m.range.first - 15), m.range.first)
            if (awalanBukanNominal.any { it in awal }) continue
            val nilai = keRupiah(m.groupValues[1]) ?: continue
            return nilai
        }
        return null
    }

    /**
     * "5.000" -> 5000, "5.000,00" -> 5000, "5,000.00" -> 5000, "1.250.000" -> 1250000.
     * Separator terakhir yang diikuti 1-2 digit dianggap desimal dan dibuang.
     */
    fun keRupiah(mentah: String): Long? {
        var s = mentah.trimEnd('.', ',')
        val sep = maxOf(s.lastIndexOf('.'), s.lastIndexOf(','))
        if (sep >= 0 && (s.length - sep - 1) in 1..2) s = s.substring(0, sep)
        return s.filter { it.isDigit() }.toLongOrNull()?.takeIf { it > 0 }
    }
}
