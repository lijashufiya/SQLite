package com.example.sqlite

import android.content.ContentValues
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

data class Penjualan(val id: Int, val namaProduk: String, val jumlah: Int, val harga: Double)

class PenjualanActivity : ComponentActivity() {
    private val dbHelper by lazy { DatabaseHelper(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LayarManajemenPenjualan(dbHelper)
            }
        }
    }
}

private fun tambahPenjualan(dbHelper: DatabaseHelper, namaProduk: String, jumlah: Int, harga: Double) {
    if (namaProduk.isBlank() || jumlah <= 0 || harga <= 0.0) return
    val db = dbHelper.writableDatabase
    val values = ContentValues().apply {
        put(DatabaseHelper.PENJUALAN_PRODUK, namaProduk)
        put(DatabaseHelper.PENJUALAN_JUMLAH, jumlah)
        put(DatabaseHelper.PENJUALAN_HARGA, harga)
    }
    db.insert(DatabaseHelper.TABLE_PENJUALAN, null, values)
    db.close()
}

private fun ambilSemuaPenjualan(dbHelper: DatabaseHelper): List<Penjualan> {
    val list = mutableListOf<Penjualan>()
    val db = dbHelper.readableDatabase
    val cursor = db.query(DatabaseHelper.TABLE_PENJUALAN, null, null, null, null, null, "${DatabaseHelper.PENJUALAN_ID} DESC")
    with(cursor) {
        while (moveToNext()) {
            list.add(
                Penjualan(
                    id = getInt(getColumnIndexOrThrow(DatabaseHelper.PENJUALAN_ID)),
                    namaProduk = getString(getColumnIndexOrThrow(DatabaseHelper.PENJUALAN_PRODUK)),
                    jumlah = getInt(getColumnIndexOrThrow(DatabaseHelper.PENJUALAN_JUMLAH)),
                    harga = getDouble(getColumnIndexOrThrow(DatabaseHelper.PENJUALAN_HARGA))
                )
            )
        }
    }
    cursor.close()
    db.close()
    return list
}

private fun updatePenjualan(dbHelper: DatabaseHelper, penjualan: Penjualan) {
    val db = dbHelper.writableDatabase
    val values = ContentValues().apply {
        put(DatabaseHelper.PENJUALAN_PRODUK, penjualan.namaProduk)
        put(DatabaseHelper.PENJUALAN_JUMLAH, penjualan.jumlah)
        put(DatabaseHelper.PENJUALAN_HARGA, penjualan.harga)
    }
    db.update(DatabaseHelper.TABLE_PENJUALAN, values, "${DatabaseHelper.PENJUALAN_ID} = ?", arrayOf(penjualan.id.toString()))
    db.close()
}

private fun hapusPenjualan(dbHelper: DatabaseHelper, id: Int) {
    val db = dbHelper.writableDatabase
    db.delete(DatabaseHelper.TABLE_PENJUALAN, "${DatabaseHelper.PENJUALAN_ID} = ?", arrayOf(id.toString()))
    db.close()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarManajemenPenjualan(dbHelper: DatabaseHelper) {
    var daftarPenjualan by remember { mutableStateOf(listOf<Penjualan>()) }
    var itemUntukDiedit by remember { mutableStateOf<Penjualan?>(null) }
    var itemUntukDihapus by remember { mutableStateOf<Penjualan?>(null) }
    var tampilkanFormTambah by remember { mutableStateOf(false) }

    val refreshData = { daftarPenjualan = ambilSemuaPenjualan(dbHelper) }

    LaunchedEffect(Unit) { refreshData() }

    itemUntukDiedit?.let { item ->
        FormPenjualanDialog(
            judul = "Ubah Data",
            penjualan = item,
            onDismiss = { itemUntukDiedit = null },
            onConfirm = { penjualanDiubah ->
                updatePenjualan(dbHelper, penjualanDiubah)
                refreshData()
                itemUntukDiedit = null
            }
        )
    }

    if (tampilkanFormTambah) {
        FormPenjualanDialog(
            judul = "Tambah Data Baru",
            onDismiss = { tampilkanFormTambah = false },
            onConfirm = { penjualanBaru ->
                tambahPenjualan(dbHelper, penjualanBaru.namaProduk, penjualanBaru.jumlah, penjualanBaru.harga)
                refreshData()
                tampilkanFormTambah = false
            }
        )
    }

    itemUntukDihapus?.let { item ->
        KonfirmasiDialog(onDismiss = { itemUntukDihapus = null }, onConfirm = {
            hapusPenjualan(dbHelper, item.id)
            refreshData()
            itemUntukDihapus = null
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Penjualan") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { tampilkanFormTambah = true }) {
                Icon(Icons.Default.Add, "Tambah")
            }
        }
    ) { padding ->
        if (daftarPenjualan.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Belum ada data. Tekan '+' untuk menambah.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(daftarPenjualan, key = { it.id }) { item ->
                    ItemPenjualanCard(
                        penjualan = item,
                        onEditClick = { itemUntukDiedit = item },
                        onDeleteClick = { itemUntukDihapus = item }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemPenjualanCard(penjualan: Penjualan, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
    val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(penjualan.namaProduk, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text("${penjualan.jumlah} pcs @ ${formatRupiah.format(penjualan.harga)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(formatRupiah.format(penjualan.harga * penjualan.jumlah), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onEditClick) { Icon(Icons.Default.Edit, "Edit") }
                IconButton(onClick = onDeleteClick) { Icon(Icons.Default.Delete, "Hapus", tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
fun FormPenjualanDialog(judul: String, penjualan: Penjualan? = null, onDismiss: () -> Unit, onConfirm: (Penjualan) -> Unit) {
    var namaProduk by remember { mutableStateOf(penjualan?.namaProduk ?: "") }
    var jumlah by remember { mutableStateOf(penjualan?.jumlah?.toString() ?: "") }
    var harga by remember { mutableStateOf(penjualan?.harga?.toString() ?: "") }
    val isFormValid = namaProduk.isNotBlank() && jumlah.isNotBlank() && harga.isNotBlank()

    AlertDialog(onDismissRequest = onDismiss, title = { Text(judul) }, text = {
        Column {
            OutlinedTextField(value = namaProduk, onValueChange = { namaProduk = it }, label = { Text("Nama Produk") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = jumlah, onValueChange = { jumlah = it.filter(Char::isDigit) }, label = { Text("Jumlah") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = harga, onValueChange = { harga = it.filter(Char::isDigit) }, label = { Text("Harga") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        }
    }, confirmButton = {
        Button(
            enabled = isFormValid,
            onClick = { onConfirm(Penjualan(penjualan?.id ?: 0, namaProduk, jumlah.toIntOrNull() ?: 0, harga.toDoubleOrNull() ?: 0.0)) }
        ) { Text("Simpan") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } })
}

@Composable
fun KonfirmasiDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Hapus Data") }, text = { Text("Yakin ingin menghapus item ini?") }, confirmButton = {
        Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Hapus") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } })
}

@Preview(showBackground = true, name="Pratinjau Item Penjualan")
@Composable
fun ItemPenjualanCardPreview(){
    MaterialTheme {
        ItemPenjualanCard(
            penjualan = Penjualan(1, "Kopi Latte", 2, 22000.0),
            onEditClick = {},
            onDeleteClick = {}
        )
    }
}
