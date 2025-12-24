package com.example.sqlite

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val dbHelper by lazy { DatabaseHelper(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LayarPendaftaranPengguna(dbHelper)
            }
        }
    }
}

private fun simpanPengguna(dbHelper: DatabaseHelper, nama: String, umur: Int, jenisKelamin: String, password: String): Boolean {
    if (nama.isBlank() || umur <= 0 || jenisKelamin.isBlank() || password.isBlank()) return false
    val db = dbHelper.writableDatabase
    val values = ContentValues().apply {
        put(DatabaseHelper.PENGGUNA_NAMA, nama)
        put(DatabaseHelper.PENGGUNA_UMUR, umur)
        put(DatabaseHelper.PENGGUNA_GENDER, jenisKelamin)
        put(DatabaseHelper.PENGGUNA_PASSWORD, password)
    }
    val id = db.insert(DatabaseHelper.TABLE_PENGGUNA, null, values)
    db.close()
    return id != -1L
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarPendaftaranPengguna(dbHelper: DatabaseHelper) {
    var nama by remember { mutableStateOf("") }
    var umur by remember { mutableStateOf("") }
    var jenisKelamin by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val isFormValid = nama.isNotBlank() && umur.isNotBlank() && jenisKelamin.isNotBlank() && password.length >= 6
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Buat Akun Baru", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Pengguna") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password (min. 6 karakter)") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = umur, onValueChange = { umur = it.filter(Char::isDigit) }, label = { Text("Umur") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        GenderDropdown(selectedGender = jenisKelamin, onGenderSelected = { jenisKelamin = it })
        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                val berhasil = simpanPengguna(dbHelper, nama, umur.toIntOrNull() ?: 0, jenisKelamin, password)
                if (berhasil) {
                    context.startActivity(Intent(context, PenjualanActivity::class.java))
                }
            },
            enabled = isFormValid,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Daftar & Lanjut")
            Spacer(Modifier.width(8.dp))
            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Lanjut")
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenderDropdown(selectedGender: String, onGenderSelected: (String) -> Unit) {
    val genderOptions = listOf("Laki-laki", "Perempuan")
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedGender,
            onValueChange = {},
            readOnly = true,
            label = { Text("Jenis Kelamin") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            // PERBAIKAN UTAMA ADA DI SINI:
            modifier = Modifier
                .menuAnchor() // Ini memberitahu menu untuk "menempel" pada TextField ini
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            genderOptions.forEach { gender ->
                DropdownMenuItem(
                    text = { Text(gender) },
                    onClick = {
                        onGenderSelected(gender)
                        expanded = false
                    }
                )
            }
        }
    }
}



@Preview(showBackground = true, name = "Pratinjau Layar Daftar")
@Composable
fun LayarDaftarPreview() {
    MaterialTheme {

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Buat Akun Baru", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(32.dp))

            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Nama Pengguna") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Password (min. 6 karakter)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Umur") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            GenderDropdown(selectedGender = "", onGenderSelected = {})
            Spacer(Modifier.height(32.dp))
            Button(onClick = { /* no-op */ }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Daftar & Lanjut")
                Spacer(Modifier.width(8.dp))
                Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Lanjut")
            }
        }
    }
}
