package com.dompet.notif

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Transaksi(
    val id: Long = 0,
    val waktu: Long,
    val paket: String,
    val namaApp: String,
    val jenis: Jenis,
    val jumlah: Long,
    val keterangan: String,
)

class Db private constructor(ctx: Context) :
    SQLiteOpenHelper(ctx.applicationContext, "dompet.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE transaksi(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                waktu INTEGER NOT NULL,
                paket TEXT NOT NULL,
                nama_app TEXT NOT NULL,
                jenis TEXT NOT NULL,
                jumlah INTEGER NOT NULL,
                keterangan TEXT NOT NULL)"""
        )
        db.execSQL("CREATE INDEX idx_waktu ON transaksi(waktu)")
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {}

    /** Simpan; false jika duplikat (notifikasi sama dikirim ulang dalam 10 menit). */
    @Synchronized
    fun tambah(t: Transaksi): Boolean {
        val db = writableDatabase
        db.rawQuery(
            "SELECT 1 FROM transaksi WHERE paket=? AND jumlah=? AND keterangan=? AND waktu>? LIMIT 1",
            arrayOf(t.paket, t.jumlah.toString(), t.keterangan, (t.waktu - 10 * 60_000).toString())
        ).use { if (it.moveToFirst()) return false }

        db.insert("transaksi", null, ContentValues().apply {
            put("waktu", t.waktu); put("paket", t.paket); put("nama_app", t.namaApp)
            put("jenis", t.jenis.name); put("jumlah", t.jumlah); put("keterangan", t.keterangan)
        })
        _versi.value++
        return true
    }

    /** Transaksi dalam rentang [dari, sampai), terbaru di atas. */
    fun dalamPeriode(dari: Long, sampai: Long, batas: Int = 5000): List<Transaksi> =
        readableDatabase.rawQuery(
            "SELECT id,waktu,paket,nama_app,jenis,jumlah,keterangan FROM transaksi " +
                "WHERE waktu>=? AND waktu<? ORDER BY waktu DESC LIMIT $batas",
            arrayOf(dari.toString(), sampai.toString())
        ).use { c ->
            buildList {
                while (c.moveToNext()) add(
                    Transaksi(
                        c.getLong(0), c.getLong(1), c.getString(2), c.getString(3),
                        Jenis.valueOf(c.getString(4)), c.getLong(5), c.getString(6)
                    )
                )
            }
        }

    fun hapus(id: Long) {
        writableDatabase.delete("transaksi", "id=?", arrayOf(id.toString()))
        _versi.value++
    }

    fun ubahJenis(id: Long, jenis: Jenis) {
        writableDatabase.update("transaksi", ContentValues().apply { put("jenis", jenis.name) },
            "id=?", arrayOf(id.toString()))
        _versi.value++
    }

    /** Total per jenis dalam rentang [dari, sampai). */
    fun total(dari: Long, sampai: Long): Map<Jenis, Long> =
        readableDatabase.rawQuery(
            "SELECT jenis, SUM(jumlah) FROM transaksi WHERE waktu>=? AND waktu<? GROUP BY jenis",
            arrayOf(dari.toString(), sampai.toString())
        ).use { c ->
            buildMap { while (c.moveToNext()) put(Jenis.valueOf(c.getString(0)), c.getLong(1)) }
        }

    companion object {
        @Volatile private var inst: Db? = null
        fun get(ctx: Context): Db = inst ?: synchronized(this) { inst ?: Db(ctx).also { inst = it } }

        private val _versi = MutableStateFlow(0)
        /** Naik setiap data berubah; UI cukup collect ini lalu baca ulang. */
        val versi: StateFlow<Int> = _versi
    }
}
