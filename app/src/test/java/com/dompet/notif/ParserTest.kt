package com.dompet.notif

import org.junit.Test
import org.junit.Assert.*

class ParserTest {

    @Test
    fun testBcaTransferKeluar() {
        val result = Parser.parse("m-Transfer: Transfer ke BUDI berhasil. IDR 512,000.00")
        assertNotNull(result)
        assertEquals(Jenis.KELUAR, result?.jenis)
        assertEquals(512000L, result?.jumlah)
    }

    @Test
    fun testDanaPembayaranKeluar() {
        val result = Parser.parse("Pembayaran berhasil. Pembayaran Rp3.000 ke Warung Kopi berhasil")
        assertNotNull(result)
        assertEquals(Jenis.KELUAR, result?.jenis)
        assertEquals(3000L, result?.jumlah)
    }

    @Test
    fun testGopayBayarKeluar() {
        val result = Parser.parse("Kamu bayar Rp25.500 ke Kopi Kenangan")
        assertNotNull(result)
        assertEquals(Jenis.KELUAR, result?.jenis)
        assertEquals(25500L, result?.jumlah)
    }

    @Test
    fun testOvoMasuk() {
        val result = Parser.parse("Kamu menerima Rp100.000 dari Andi")
        assertNotNull(result)
        assertEquals(Jenis.MASUK, result?.jenis)
        assertEquals(100000L, result?.jumlah)
    }

    @Test
    fun testTopUpDana() {
        val result = Parser.parse("Top Up Rp50.000 berhasil")
        assertNotNull(result)
        assertEquals(Jenis.TOPUP, result?.jenis)
        assertEquals(50000L, result?.jumlah)
    }

    @Test
    fun testSaldoIgnored() {
        val result = Parser.parse("Saldo Anda Rp 1.000.000. Pembayaran Rp 20.000 berhasil")
        assertNotNull(result)
        assertEquals(Jenis.KELUAR, result?.jenis)
        assertEquals(20000L, result?.jumlah)
    }

    @Test
    fun testPromoIgnored() {
        val result = Parser.parse("Diskon 50% hingga Rp20.000 untuk pembayaran QRIS")
        assertNull(result)
    }

    @Test
    fun testOtpIgnored() {
        val result = Parser.parse("Kode verifikasi OTP Anda adalah Rp 5.000 jangan berikan ke siapa pun")
        assertNull(result)
    }

    @Test
    fun testGagalIgnored() {
        val result = Parser.parse("Pembayaran Rp10.000 gagal")
        assertNull(result)
    }

    @Test
    fun testNoAmount() {
        val result = Parser.parse("Transfer ke Budi berhasil")
        assertNull(result)
    }

    @Test
    fun testAmountWithoutKeyword() {
        val result = Parser.parse("Rp 5.000 alone")
        assertNull(result)
    }

    @Test
    fun testKeRupiahFormats() {
        assertEquals(5000L, Parser.keRupiah("5.000"))
        assertEquals(5000L, Parser.keRupiah("5.000,00"))
        assertEquals(5000L, Parser.keRupiah("5,000.00"))
        assertEquals(1250000L, Parser.keRupiah("1.250.000"))
        assertEquals(5000L, Parser.keRupiah("5.000,-"))
        assertNull(Parser.keRupiah("0"))
    }

    @Test
    fun testCashbackMasuk() {
        val result = Parser.parse("Anda mendapatkan cashback Rp15.000 dari transaksi QRIS")
        assertNotNull(result)
        assertEquals(Jenis.MASUK, result?.jenis)
        assertEquals(15000L, result?.jumlah)
    }

    @Test
    fun testBiayaAdminIgnored() {
        val result = Parser.parse("Biaya admin Rp 2.500 berhasil dibebankan")
        assertNull(result)
    }

    @Test
    fun testMyBcaCatatanFinansialMasuk() {
        val r = Parser.parse("Catatan Finansial. Pemasukan sebesar IDR 30,000.00 dari BUDI di kategori Transfer Rekening.")
        assertEquals(Jenis.MASUK, r?.jenis)
        assertEquals(30000L, r?.jumlah)
    }

    @Test
    fun testMyBcaCatatanFinansialKeluar() {
        val r = Parser.parse("Catatan Finansial. Pengeluaran sebesar IDR 512,000.00 ke BUDI di kategori Transfer Rekening.")
        assertEquals(Jenis.KELUAR, r?.jenis)
        assertEquals(512000L, r?.jumlah)
    }
}
