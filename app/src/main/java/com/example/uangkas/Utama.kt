package com.example.uangkas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.example.uangkas.ui.theme.UangKasTheme
import java.text.NumberFormat
import java.util.Locale


// Cetakan data untuk satu catatan transaksi kas
data class CatatanKas(
    val judul: String,          // Nama transaksi, misal: "Iuran Kas Mingguan"
    val kategori: String,       // Kelompok transaksi, misal: "Kas Rutin"
    val nominal: Long,          // Jumlah uang (pakai Long agar muat angka besar)
    val pemasukan: Boolean // true = uang masuk, false = uang keluar
)

// Halaman utama yang pertama kali dibuka saat aplikasi dijalankan
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UangKasTheme {
                HalamanUangKas()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanUangKas() {
    // Contoh data awal (sementara masih statis, belum bisa ditambah/dihapus langsung)
    val daftarTransaksi = listOf(
        CatatanKas("Iuran Kas Mingguan", "Kas Rutin", 150_000, true),
        CatatanKas("Beli Spidol & Kertas", "Perlengkapan", 35_000, false),
        CatatanKas("Konsumsi Rapat", "Konsumsi", 75_000, false),
        CatatanKas("Kas Tambahan Acara", "Kas Rutin", 200_000, true),
        CatatanKas("Iuran Kas Mingguan", "Kas Rutin", 150_000, true),
        CatatanKas("Beli Spidol & Kertas", "Perlengkapan", 35_000, false),
        CatatanKas("Konsumsi Rapat", "Konsumsi", 75_000, false),
        CatatanKas("Kas Tambahan Acara", "Kas Rutin", 200_000, true)
    )

    // Hitung total uang masuk, total uang keluar, dan sisa saldo
    val totalMasuk = daftarTransaksi.filter { it.pemasukan }.sumOf { it.nominal }
    val totalKeluar = daftarTransaksi.filter { !it.pemasukan }.sumOf { it.nominal }
    val sisaSaldo = totalMasuk - totalKeluar

    // Kerangka dasar layar (ada bar atas, tombol tambah, dan isi utama)
    Scaffold(
        containerColor = Color(0xFFFFFFFF),
        floatingActionButtonPosition = FabPosition.Center,
        topBar = {
            TopAppBar(
                title = {
                    Column() {
                        Text(
                            "Halo Bendahara",
                            fontSize = 16.sp,
                            color =  Color.Black,)
                        Text(
                            "Uang Kas Kelas XI RPL 2",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 22.sp,
                            color = Color.Black,)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(onClick = {}, containerColor = Color(0xFFFFFFFF)) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_edit_24),
                        contentDescription = "Edit",
                        modifier = Modifier.size(24.dp),
                    )
                }
                FloatingActionButton(onClick = {}, containerColor = Color(0xFFFFFFFF)) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_home_24),
                        contentDescription = "Utama",
                        modifier = Modifier.size(24.dp)
                    )
                }
                FloatingActionButton(onClick = {}, containerColor = Color(0xFFFFFFFF)) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_note_24),
                        contentDescription = "Note",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },

    ) { jarakAman ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(jarakAman) // Menghindari konten tertutup bar atas/bawah layar
                .padding(16.dp),   // Jarak pinggir layar
            verticalArrangement = Arrangement.spacedBy(16.dp) // Jarak antar bagian ke bawah
        ) {
            // --- BAGIAN 1: KARTU RINGKASAN SALDO ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF8693EE))
//                0xFF94A1F6)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Saldo Kas Saat Ini",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White)
                    Text(
                        text = ubahKeRupiah(sisaSaldo),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 65.sp,
                        color = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card Pemasukan (Kiri)
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Pemasukan",
                            fontSize = 13.sp,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = ubahKeRupiah(angka = totalMasuk),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }

                // Card Pengeluaran (Kanan)
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFDECEA)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Pengeluaran",
                            fontSize = 13.sp,
                            color = Color(0xFFC62828)
                        )
                        Text(
                            text = ubahKeRupiah(angka = totalKeluar),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB71C1C)
                        )
                    }
                }
            }

            // Judul daftar riwayat
            Text(
                text = "Riwayat Transaksi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            // --- BAGIAN 2: DAFTAR TRANSAKSI YANG BISA DI-SCROLL ---
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(daftarTransaksi) { transaksi ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(
                        0xFFFAF9F9
                    )
                    )) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Sisi kiri: judul dan kategori
                            Column {
                                Text(transaksi.judul,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Black)
                                Text(
                                    text = transaksi.kategori,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Black)
                            }
                            // Sisi kanan: nominal (+ hijau untuk masuk, - merah untuk keluar)
                            Text(
                                text = (if (transaksi.pemasukan) "+ " else "- ") + ubahKeRupiah(transaksi.nominal),
                                fontWeight = FontWeight.Bold,
                                color = if (transaksi.pemasukan) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Fungsi bantuan untuk mengubah angka biasa (misal: 150000) menjadi format "Rp150.000"
fun ubahKeRupiah(angka: Long): String {
    val formatIndonesia = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatIndonesia.maximumFractionDigits = 0 // Menghilangkan ",00" di belakang
    return formatIndonesia.format(angka)
}