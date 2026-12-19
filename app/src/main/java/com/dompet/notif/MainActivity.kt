// Dompetku — Hak Cipta © 2026 Rullis. Seluruh hak dilindungi.
package com.dompet.notif

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Layar()
            }
        }
    }
}

fun izinAktif(ctx: android.content.Context): Boolean {
    return NotificationManagerCompat.getEnabledListenerPackages(ctx).contains(ctx.packageName)
}

fun rupiah(n: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(n)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Layar() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var isIzinAktif by remember { mutableStateOf(izinAktif(context)) }
    
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isIzinAktif = izinAktif(context)
                // Pastikan layanan pembaca notifikasi hidup lagi setiap aplikasi dibuka
                if (isIzinAktif) NotifListener.mintaSambungUlang(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    val versi by Db.versi.collectAsState()
    var periode by remember { mutableStateOf(PeriodeUtil.bulanIni()) }
    
    val transaksiState = produceState(initialValue = emptyList<Transaksi>(), versi, periode) {
        value = withContext(Dispatchers.IO) {
            Db.get(context).dalamPeriode(periode.dari, periode.sampai)
        }
    }
    
    val totalState = produceState(initialValue = emptyMap<Jenis, Long>(), versi, periode) {
        value = withContext(Dispatchers.IO) {
            Db.get(context).total(periode.dari, periode.sampai)
        }
    }
    
    val transaksiList = transaksiState.value
    val totals = totalState.value
    
    var panduanSelesai by remember { mutableStateOf(Pengaturan.panduanSelesai(context)) }
    var setuju by remember { mutableStateOf(Pengaturan.sudahSetuju(context)) }
    var selectedTransaksi by remember { mutableStateOf<Transaksi?>(null) }
    val coroutineScope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dompetku") }
            )
        }
    ) { innerPadding ->
        if (!setuju) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Pengungkapan(onSetuju = {
                    Pengaturan.setSetuju(context)
                    setuju = true
                })
            }
        } else Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isIzinAktif && !panduanSelesai) {
                PanduanLatar(onSelesai = {
                    Pengaturan.setPanduanSelesai(context)
                    panduanSelesai = true
                })
            }
            if (!isIzinAktif) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Izin akses notifikasi belum aktif. Aktifkan agar transaksi tercatat otomatis.",
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Button(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            }
                        ) {
                            Text("1. Buka Akses Notifikasi")
                        }
                        Text(
                            text = "Jika tidak bisa dinyalakan (\"setelan terbatas\" / membahayakan info pribadi): " +
                                "buka Info Aplikasi, ketuk ⋮ di kanan atas, pilih \"Izinkan setelan terbatas\", " +
                                "lalu ulangi langkah 1.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        OutlinedButton(
                            onClick = {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        android.net.Uri.fromParts("package", context.packageName, null)
                                    )
                                )
                            }
                        ) {
                            Text("2. Buka Info Aplikasi")
                        }
                    }
                }
            }
            
            FilterPeriode(periode = periode, onUbah = { periode = it })

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ringkasan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    val keluar = totals[Jenis.KELUAR] ?: 0L
                    val masuk = totals[Jenis.MASUK] ?: 0L
                    val topup = totals[Jenis.TOPUP] ?: 0L
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Pengeluaran", color = Color(0xFFC62828))
                        Text(rupiah(keluar), color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Pemasukan", color = Color(0xFF2E7D32))
                        Text(rupiah(masuk), color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Top up / pindah dana", color = Color.Gray)
                        Text(rupiah(topup), color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Top up tidak dihitung sebagai pengeluaran",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
            
            if (isIzinAktif) TombolUji()

            if (transaksiList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (periode == PeriodeUtil.bulanIni())
                            "Belum ada transaksi. Lakukan pembayaran dengan aplikasi bank/e-wallet, notifikasinya akan tercatat di sini."
                        else "Tidak ada transaksi pada periode ini.",
                        color = Color.Gray,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transaksiList, key = { it.id }) { item ->
                        val (prefix, color) = when (item.jenis) {
                            Jenis.KELUAR -> "- " to Color(0xFFC62828)
                            Jenis.MASUK -> "+ " to Color(0xFF2E7D32)
                            Jenis.TOPUP -> "⇄ " to Color.Gray
                        }
                        val formattedAmount = prefix + rupiah(item.jumlah)
                        
                        val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID"))
                        val dateString = sdf.format(Date(item.waktu))
                        
                        Card(
                            onClick = { selectedTransaksi = item },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.namaApp,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = formattedAmount,
                                        color = color,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = dateString,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = item.paket,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }
                                if (item.keterangan.isNotBlank()) {
                                    Text(
                                        text = item.keterangan,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.DarkGray,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "© 2026 Rullis · Dompetku",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
        }
    }

    selectedTransaksi?.let { tx ->
        fun ubah(j: Jenis) {
            coroutineScope.launch(Dispatchers.IO) { Db.get(context).ubahJenis(tx.id, j) }
            selectedTransaksi = null
        }
        AlertDialog(
            onDismissRequest = { selectedTransaksi = null },
            title = { Text(tx.namaApp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(rupiah(tx.jumlah), fontWeight = FontWeight.Bold)
                    Text(tx.keterangan)
                    Text("Tandai sebagai:", style = MaterialTheme.typography.labelMedium)
                    OutlinedButton(onClick = { ubah(Jenis.KELUAR) }, modifier = Modifier.fillMaxWidth()) { Text("Pengeluaran") }
                    OutlinedButton(onClick = { ubah(Jenis.MASUK) }, modifier = Modifier.fillMaxWidth()) { Text("Pemasukan") }
                    OutlinedButton(onClick = { ubah(Jenis.TOPUP) }, modifier = Modifier.fillMaxWidth()) { Text("Top up / pindah dana") }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTransaksi = null }) { Text("Tutup") }
            },
            dismissButton = {
                TextButton(onClick = {
                    coroutineScope.launch(Dispatchers.IO) { Db.get(context).hapus(tx.id) }
                    selectedTransaksi = null
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            }
        )
    }
}

/** Pengungkapan jelas (prominent disclosure) sesuai kebijakan Data Pengguna Google Play. */
@Composable
fun Pengungkapan(onSetuju: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Sebelum mulai", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Dompetku membutuhkan izin Akses Notifikasi untuk mencatat transaksi Anda secara otomatis."
            )
            Text("• Yang dibaca: hanya notifikasi dari aplikasi bank & dompet digital (mis. myBCA, BRImo, DANA, GoPay, OVO, ShopeePay, SeaBank) dan SMS banking.")
            Text("• Yang disimpan: nominal, jenis transaksi, nama aplikasi, waktu, dan teks notifikasi transaksi. Promo, OTP, dan notifikasi lain diabaikan.")
            Text("• Semua data hanya tersimpan di HP ini. Aplikasi tidak memiliki akses internet dan tidak mengirim data ke mana pun.")
            Text("• Izin dapat dicabut kapan saja di Setelan.")
            Button(onClick = onSetuju, modifier = Modifier.fillMaxWidth()) {
                Text("Saya Mengerti & Setuju")
            }
        }
    }
}

/** Banyak merek (Xiaomi, Oppo, Vivo, Samsung) mematikan aplikasi di latar. */
@Composable
fun PanduanLatar(onSelesai: () -> Unit) {
    val context = LocalContext.current
    fun buka(vararg intents: Intent) {
        for (i in intents) {
            try {
                context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return
            } catch (_: Exception) { }
        }
    }
    val infoApp = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        android.net.Uri.fromParts("package", context.packageName, null)
    )
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Agar pencatatan tidak berhenti", fontWeight = FontWeight.Bold)
            Text(
                "HP Anda bisa mematikan Dompetku saat tidak dibuka, sehingga transaksi terlewat. " +
                    "Nyalakan \"Mulai otomatis\" (Autostart) dan pilih \"Tanpa pembatasan\" pada penghemat baterai. " +
                    "Hindari menutup aplikasi ini dengan swipe dari daftar aplikasi terbaru.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = {
                buka(
                    Intent().setComponent(android.content.ComponentName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity")),
                    Intent().setComponent(android.content.ComponentName(
                        "com.coloros.safecenter",
                        "com.coloros.safecenter.permission.startup.StartupAppListActivity")),
                    Intent().setComponent(android.content.ComponentName(
                        "com.vivo.permissionmanager",
                        "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
                    infoApp
                )
            }, modifier = Modifier.fillMaxWidth()) { Text("Buka pengaturan Mulai otomatis") }
            OutlinedButton(onClick = {
                buka(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS), infoApp)
            }, modifier = Modifier.fillMaxWidth()) { Text("Buka pengaturan baterai") }
            TextButton(onClick = onSelesai) { Text("Sudah, sembunyikan") }
        }
    }
}

@Composable
fun TombolUji() {
    val context = LocalContext.current
    var pesan by remember { mutableStateOf<String?>(null) }
    val kirim = {
        pesan = if (NotifUji.kirim(context))
            "Notifikasi uji terkirim. Transaksi \"${NotifUji.NAMA_APP}\" akan muncul di daftar (bisa dihapus)."
        else "Izinkan notifikasi untuk Dompetku agar bisa mengirim notifikasi uji."
    }
    val mintaIzin = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { kirim() }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(onClick = {
            if (android.os.Build.VERSION.SDK_INT >= 33 &&
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) mintaIzin.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            else kirim()
        }, modifier = Modifier.fillMaxWidth()) { Text("Kirim notifikasi uji") }
        OutlinedButton(onClick = {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                if (android.os.Build.VERSION.SDK_INT >= 33)
                    mintaIzin.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                NotifUji.jadwalkan(context)
                pesan = "Uji dijadwalkan. TUTUP aplikasi sekarang (boleh di-swipe). " +
                    "Dalam ±30-45 detik notifikasi uji muncul. Setelah itu buka lagi aplikasi: " +
                    "jika transaksi \"${NotifUji.NAMA_APP}\" tercatat, pencatatan berjalan walau aplikasi ditutup."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Uji saat aplikasi ditutup (30 detik)") }
        pesan?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Color.Gray) }
    }
}

/** Filter periode: default bulan berjalan; bisa geser bulan atau pilih rentang tanggal bebas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterPeriode(periode: Periode, onUbah: (Periode) -> Unit) {
    var pilihRentang by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = { onUbah(PeriodeUtil.geserBulan(periode, -1)) },
                enabled = periode.bulanPenuh
            ) { Text("◀") }
            Text(
                PeriodeUtil.label(periode),
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = { onUbah(PeriodeUtil.geserBulan(periode, 1)) },
                enabled = periode.bulanPenuh
            ) { Text("▶") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = periode == PeriodeUtil.bulanIni(),
                onClick = { onUbah(PeriodeUtil.bulanIni()) },
                label = { Text("Bulan ini") }
            )
            FilterChip(
                selected = periode.bulanPenuh && periode != PeriodeUtil.bulanIni(),
                onClick = { if (!periode.bulanPenuh) onUbah(PeriodeUtil.bulanIni()) },
                label = { Text("Per bulan") }
            )
            FilterChip(
                selected = !periode.bulanPenuh,
                onClick = { pilihRentang = true },
                label = { Text("Rentang tanggal") }
            )
        }
    }
    if (pilihRentang) {
        val state = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { pilihRentang = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedStartDateMillis != null,
                    onClick = {
                        val a = state.selectedStartDateMillis!!
                        onUbah(PeriodeUtil.rentangDariPicker(a, state.selectedEndDateMillis ?: a))
                        pilihRentang = false
                    }
                ) { Text("Terapkan") }
            },
            dismissButton = { TextButton(onClick = { pilihRentang = false }) { Text("Batal") } }
        ) {
            DateRangePicker(
                state = state,
                modifier = Modifier.weight(1f),
                title = { Text("Pilih tanggal awal lalu tanggal akhir", modifier = Modifier.padding(16.dp)) }
            )
        }
    }
}
