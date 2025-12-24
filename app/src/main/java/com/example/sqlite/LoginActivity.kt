package com.example.sqlite

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

class LoginActivity : ComponentActivity() {
    private val dbHelper by lazy { DatabaseHelper(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LayarLogin(dbHelper)
            }
        }
    }
}

private fun cekLogin(dbHelper: DatabaseHelper, nama: String, password: String): Boolean {
    val db = dbHelper.readableDatabase
    var cursor: Cursor? = null
    try {
        cursor = db.query(
            DatabaseHelper.TABLE_PENGGUNA,
            arrayOf(DatabaseHelper.PENGGUNA_ID),
            "${DatabaseHelper.PENGGUNA_NAMA} = ? AND ${DatabaseHelper.PENGGUNA_PASSWORD} = ?",
            arrayOf(nama, password),
            null, null, null
        )
        return cursor.count > 0
    } finally {
        cursor?.close()
        db.close()
    }
}

@Composable
fun LayarLogin(dbHelper: DatabaseHelper) {
    var nama by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Selamat Datang!", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("Silakan masuk untuk melanjutkan", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(32.dp))

        errorMsg?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
        }

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama Pengguna") },
            leadingIcon = { Icon(Icons.Default.Person, null) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, null) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                if (cekLogin(dbHelper, nama, password)) {
                    // Jika login berhasil, pindah ke PenjualanActivity
                    context.startActivity(Intent(context, PenjualanActivity::class.java))
                } else {
                    errorMsg = "Nama Pengguna atau Password salah!"
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Login")
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Belum punya akun? Daftar di sini",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                // Pindah ke layar daftar (MainActivity)
                context.startActivity(Intent(context, MainActivity::class.java))
            }
        )
    }
}



@Preview(showBackground = true, name = "Pratinjau Layar Login")
@Composable
fun LayarLoginPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Selamat Datang!", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(8.dp))
            Text("Silakan masuk untuk melanjutkan", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(32.dp))

            // TextField dengan nilai statis untuk preview
            OutlinedTextField(
                value = "", // Beri nilai awal kosong
                onValueChange = {}, // Biarkan kosong, tidak perlu logika
                label = { Text("Nama Pengguna") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // TextField Password dengan nilai statis untuk preview
            OutlinedTextField(
                value = "", // Beri nilai awal kosong
                onValueChange = {}, // Biarkan kosong
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { /* no-op */ },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Login")
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Belum punya akun? Daftar di sini",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
