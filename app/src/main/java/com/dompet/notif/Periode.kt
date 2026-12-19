package com.dompet.notif

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** Rentang waktu [dari, sampai) dalam millis zona waktu lokal. */
data class Periode(val dari: Long, val sampai: Long, val bulanPenuh: Boolean)

object PeriodeUtil {
    private val ID = Locale.forLanguageTag("id-ID")

    private fun awalHari(c: Calendar) = c.apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }

    /** Satu bulan penuh: tanggal 1 pukul 00:00 sampai tanggal 1 bulan berikutnya. */
    fun bulan(tahun: Int, bulan0: Int): Periode {
        val a = awalHari(Calendar.getInstance()).apply { set(tahun, bulan0, 1) }
        val b = (a.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
        return Periode(a.timeInMillis, b.timeInMillis, true)
    }

    /** Default: bulan berjalan per tanggal 1. */
    fun bulanIni(sekarang: Long = System.currentTimeMillis()): Periode {
        val c = Calendar.getInstance().apply { timeInMillis = sekarang }
        return bulan(c.get(Calendar.YEAR), c.get(Calendar.MONTH))
    }

    fun geserBulan(p: Periode, delta: Int): Periode {
        val c = Calendar.getInstance().apply { timeInMillis = p.dari; add(Calendar.MONTH, delta) }
        return bulan(c.get(Calendar.YEAR), c.get(Calendar.MONTH))
    }

    /** Hari lokal (tahun, bulan0, tanggal) -> millis awal hari. */
    fun hari(tahun: Int, bulan0: Int, tgl: Int): Long =
        awalHari(Calendar.getInstance()).apply { set(tahun, bulan0, tgl) }.timeInMillis

    /** Rentang tanggal inklusif (tanggal awal s.d. tanggal akhir, termasuk seluruh hari terakhir). */
    fun rentangLokal(awalHari: Long, akhirHari: Long): Periode {
        val (a, b) = if (awalHari <= akhirHari) awalHari to akhirHari else akhirHari to awalHari
        val sampai = Calendar.getInstance().apply { timeInMillis = b; add(Calendar.DAY_OF_MONTH, 1) }.timeInMillis
        return Periode(a, sampai, false)
    }

    /** Nilai dari DateRangePicker Material3 adalah tengah malam UTC; ubah ke hari lokal. */
    fun rentangDariPicker(awalUtc: Long, akhirUtc: Long): Periode {
        fun keLokal(utc: Long): Long {
            val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utc }
            return hari(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH))
        }
        return rentangLokal(keLokal(awalUtc), keLokal(akhirUtc))
    }

    /** "Desember 2026", "4 Des 2026", "4 – 7 Des 2026", "25 Nov – 5 Des 2026", "28 Des 2026 – 3 Jan 2027". */
    fun label(p: Periode): String {
        if (p.bulanPenuh) return SimpleDateFormat("MMMM yyyy", ID).format(p.dari)
        val a = Calendar.getInstance().apply { timeInMillis = p.dari }
        val b = Calendar.getInstance().apply { timeInMillis = p.sampai - 1 }
        val f = { pola: String, c: Calendar -> SimpleDateFormat(pola, ID).format(c.time) }
        val tahunSama = a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
        val bulanSama = tahunSama && a.get(Calendar.MONTH) == b.get(Calendar.MONTH)
        return when {
            bulanSama && a.get(Calendar.DAY_OF_MONTH) == b.get(Calendar.DAY_OF_MONTH) -> f("d MMM yyyy", a)
            bulanSama -> "${f("d", a)} – ${f("d MMM yyyy", b)}"
            tahunSama -> "${f("d MMM", a)} – ${f("d MMM yyyy", b)}"
            else -> "${f("d MMM yyyy", a)} – ${f("d MMM yyyy", b)}"
        }
    }
}
