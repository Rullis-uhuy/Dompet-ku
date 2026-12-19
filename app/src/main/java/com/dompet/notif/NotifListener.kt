// Dompetku — Hak Cipta © 2026 Rullis. Seluruh hak dilindungi.
package com.dompet.notif

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Membaca notifikasi HANYA dari aplikasi keuangan di [AplikasiDikenal].
 * Tidak ada logging teks notifikasi, tidak ada jaringan: data hanya masuk ke database lokal.
 */
class NotifListener : NotificationListenerService() {

    /** Saat layanan (kembali) terhubung, proses notifikasi yang masih tampil agar tidak terlewat. */
    override fun onListenerConnected() {
        try {
            activeNotifications
                // notifikasi uji tidak diproses ulang: uji harus membuktikan layanan hidup saat aplikasi ditutup
                ?.filter { it.packageName != packageName }
                ?.forEach { onNotificationPosted(it) }
        } catch (_: Exception) {
            // diam: jangan pernah menulis isi notifikasi ke log
        }
    }

    /** HyperOS/ColorOS dsb. kadang memutus layanan: minta sistem menyambungkan lagi. */
    override fun onListenerDisconnected() {
        mintaSambungUlang(this)
    }

    companion object {
        fun mintaSambungUlang(ctx: Context) {
            try {
                requestRebind(ComponentName(ctx, NotifListener::class.java))
            } catch (_: Exception) {
                // izin belum diberikan: abaikan
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val paket = sbn.packageName
        val dariSms = paket in AplikasiDikenal.sms
        val dariUji = paket == packageName && sbn.notification?.channelId == NotifUji.KANAL
        if (paket !in AplikasiDikenal.daftar && !dariSms && !dariUji) return
        if (!Pengaturan.sudahSetuju(this)) return

        val n = sbn.notification ?: return
        if (n.flags and Notification.FLAG_ONGOING_EVENT != 0) return

        val ex = n.extras ?: return
        val judul = ex.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bagian = listOfNotNull(
            ex.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: ex.getCharSequence(Notification.EXTRA_TEXT),
            ex.getCharSequence(Notification.EXTRA_SUB_TEXT),
            ex.getCharSequence(Notification.EXTRA_SUMMARY_TEXT),
            ex.getCharSequence(Notification.EXTRA_INFO_TEXT),
        ).map { it.toString() } +
            (ex.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.map { it.toString() } ?: emptyList())
        val isi = bagian.filter { it.isNotBlank() }.distinct().joinToString(". ")
        val teks = "$judul. $isi".trim()

        val hasil = Parser.parse(teks) ?: return

        // Untuk SMS banking, nama "aplikasi" = nama pengirim SMS (mis. "BCA")
        val namaApp = when {
            dariUji -> NotifUji.NAMA_APP
            dariSms -> "SMS $judul"
            else -> AplikasiDikenal.daftar.getValue(paket)
        }

        Db.get(this).tambah(
            Transaksi(
                waktu = sbn.postTime,
                paket = paket,
                namaApp = namaApp,
                jenis = hasil.jenis,
                jumlah = hasil.jumlah,
                keterangan = teks.take(300),
            )
        )
    }
}

object AplikasiDikenal {
    val daftar = mapOf(
        "com.bca" to "BCA mobile",
        "com.bca.mybca.omni.android" to "myBCA",
        "id.co.bri.brimo" to "BRImo",
        "id.bmri.livin" to "Livin' by Mandiri",
        "src.com.bni" to "BNI Mobile",
        "id.bni.wondr" to "wondr by BNI",
        "com.bsm.activity2" to "BSI Mobile",
        "com.btpn.dc" to "Jenius",
        "com.jago.digitalBanking" to "Bank Jago",
        "id.co.bankbkemobile.digitalbank" to "SeaBank",
        "com.cimbniaga.mobile.cimbgo" to "OCTO Mobile",
        "id.dana" to "DANA",
        "com.gojek.app" to "GoPay (Gojek)",
        "com.gojek.gopay" to "GoPay",
        "ovo.id" to "OVO",
        "com.shopee.id" to "ShopeePay",
        "com.telkom.mwallet" to "LinkAja",
        "com.grabtaxi.passenger" to "OVO (Grab)",
    )

    /** Aplikasi SMS: untuk notifikasi SMS banking. */
    val sms = setOf(
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.mms",
    )
}

object Pengaturan {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("pengaturan", Context.MODE_PRIVATE)
    /** Pengguna sudah membaca & menyetujui pengungkapan akses notifikasi. */
    fun sudahSetuju(ctx: Context) = prefs(ctx).getBoolean("setuju_v1", false)
    fun setSetuju(ctx: Context) = prefs(ctx).edit().putBoolean("setuju_v1", true).apply()
    /** Pengguna sudah menutup panduan "agar tetap berjalan". */
    fun panduanSelesai(ctx: Context) = prefs(ctx).getBoolean("panduan_latar_v1", false)
    fun setPanduanSelesai(ctx: Context) = prefs(ctx).edit().putBoolean("panduan_latar_v1", true).apply()
}
