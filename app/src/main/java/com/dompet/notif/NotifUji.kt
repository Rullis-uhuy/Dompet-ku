package com.dompet.notif

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Intent
import android.os.SystemClock
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Notifikasi uji: dikirim oleh aplikasi ini sendiri lewat kanal khusus,
 * lalu dibaca kembali oleh NotifListener lewat jalur yang sama dengan notifikasi bank asli.
 */
object NotifUji {
    const val KANAL = "uji_pencatatan"
    const val NAMA_APP = "Uji Dompetku"

    private val contoh = listOf(
        "Pembayaran Berhasil" to "Pembayaran QRIS Rp1.000 ke WARUNG UJI berhasil. (notifikasi uji)",
        "Catatan Finansial" to "Pengeluaran sebesar IDR 2,500.00 ke TOKO UJI di kategori Makanan. (notifikasi uji)",
        "Transfer Berhasil" to "Transfer ke BUDI UJI Rp1.500 berhasil. (notifikasi uji)",
        "Uang Masuk" to "Kamu menerima Rp3.000 dari ANDI UJI. (notifikasi uji)",
    )
    private var urutan = 0

    /** @return false jika izin notifikasi belum diberikan. */
    fun kirim(ctx: Context): Boolean {
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return false
        ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(KANAL, "Notifikasi uji", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val (judul, isiDasar) = contoh[urutan++ % contoh.size]
        // Jam unik agar tidak dianggap duplikat oleh pencegah catat-ganda
        val jam = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.ROOT).format(java.util.Date())
        val isi = isiDasar.replace("(notifikasi uji)", "(notifikasi uji $jam)")
        val n = NotificationCompat.Builder(ctx, KANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
            .setAutoCancel(true)
            .build()
        return try {
            nm.notify(System.currentTimeMillis().toInt(), n); true
        } catch (_: SecurityException) { false }
    }

    /** Jadwalkan notifikasi uji ~30 detik lagi lewat AlarmManager, agar bisa diuji saat aplikasi ditutup. */
    fun jadwalkan(ctx: Context) {
        val pi = PendingIntent.getBroadcast(
            ctx, 1, Intent(ctx, UjiReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val am = ctx.getSystemService(AlarmManager::class.java)
        val nanti = SystemClock.elapsedRealtime() + 30_000
        am.setWindow(AlarmManager.ELAPSED_REALTIME_WAKEUP, nanti, 15_000, pi)
    }
}

class UjiReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotifUji.kirim(context)
    }
}
