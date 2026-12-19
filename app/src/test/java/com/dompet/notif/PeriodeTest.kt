package com.dompet.notif

import org.junit.Assert.*
import org.junit.Test
import java.util.TimeZone

class PeriodeTest {
    private val H = 24 * 3600_000L

    @Test fun bulanIniMulaiTanggal1() {
        val p = PeriodeUtil.bulanIni(PeriodeUtil.hari(2026, 11, 18) + 15 * 3600_000L)
        assertEquals(PeriodeUtil.hari(2026, 11, 1), p.dari)
        assertEquals(PeriodeUtil.hari(2027, 0, 1), p.sampai)
        assertTrue(p.bulanPenuh)
        assertEquals("Desember 2026", PeriodeUtil.label(p))
    }

    @Test fun geserBulanLintasTahun() {
        val des = PeriodeUtil.bulan(2026, 11)
        assertEquals(PeriodeUtil.bulan(2027, 0), PeriodeUtil.geserBulan(des, 1))
        assertEquals(PeriodeUtil.bulan(2026, 10), PeriodeUtil.geserBulan(des, -1))
        val feb = PeriodeUtil.bulan(2028, 1) // kabisat
        assertEquals(29 * H, feb.sampai - feb.dari)
    }

    @Test fun rentang4sampai7DesTermasukHariTerakhir() {
        val p = PeriodeUtil.rentangLokal(PeriodeUtil.hari(2026, 11, 4), PeriodeUtil.hari(2026, 11, 7))
        assertEquals(PeriodeUtil.hari(2026, 11, 4), p.dari)
        assertEquals(PeriodeUtil.hari(2026, 11, 8), p.sampai) // 7 Des 23:59 masih masuk
        assertFalse(p.bulanPenuh)
        assertEquals("4 – 7 Des 2026", PeriodeUtil.label(p))
    }

    @Test fun rentangTerbalikDitukar() {
        val p = PeriodeUtil.rentangLokal(PeriodeUtil.hari(2026, 11, 7), PeriodeUtil.hari(2026, 11, 4))
        assertEquals(PeriodeUtil.hari(2026, 11, 4), p.dari)
    }

    @Test fun labelLintasBulanDanTahun() {
        assertEquals("25 Nov – 5 Des 2026", PeriodeUtil.label(
            PeriodeUtil.rentangLokal(PeriodeUtil.hari(2026, 10, 25), PeriodeUtil.hari(2026, 11, 5))))
        assertEquals("28 Des 2026 – 3 Jan 2027", PeriodeUtil.label(
            PeriodeUtil.rentangLokal(PeriodeUtil.hari(2026, 11, 28), PeriodeUtil.hari(2027, 0, 3))))
        assertEquals("4 Des 2026", PeriodeUtil.label(
            PeriodeUtil.rentangLokal(PeriodeUtil.hari(2026, 11, 4), PeriodeUtil.hari(2026, 11, 4))))
    }

    @Test fun pickerUtcDiubahKeHariLokalWIB() {
        val asal = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Jakarta"))
            // DateRangePicker memberi 4 Des & 7 Des pukul 00:00 UTC
            val utc4 = 1796342400000L  // 2026-12-04T00:00Z
            val p = PeriodeUtil.rentangDariPicker(utc4, utc4 + 3 * H)
            assertEquals(PeriodeUtil.hari(2026, 11, 4), p.dari)
            assertEquals(PeriodeUtil.hari(2026, 11, 8), p.sampai)
        } finally { TimeZone.setDefault(asal) }
    }
}
