package com.example.sqlite

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "aplikasi_v1.db"
        private const val DATABASE_VERSION = 1

        // --- Tabel Pengguna ---
        const val TABLE_PENGGUNA = "pengguna"
        const val PENGGUNA_ID = "id"
        const val PENGGUNA_NAMA = "nama"
        const val PENGGUNA_UMUR = "umur"
        const val PENGGUNA_GENDER = "jenis_kelamin"
        const val PENGGUNA_PASSWORD = "password"

        // --- Tabel Penjualan ---
        const val TABLE_PENJUALAN = "penjualan"
        const val PENJUALAN_ID = "id"
        const val PENJUALAN_PRODUK = "nama_produk"
        const val PENJUALAN_JUMLAH = "jumlah"
        const val PENJUALAN_HARGA = "harga"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createTablePengguna = """
            CREATE TABLE $TABLE_PENGGUNA (
                $PENGGUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $PENGGUNA_NAMA TEXT UNIQUE NOT NULL,
                $PENGGUNA_UMUR INTEGER,
                $PENGGUNA_GENDER TEXT,
                $PENGGUNA_PASSWORD TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTablePengguna)


        val createTablePenjualan = """
            CREATE TABLE $TABLE_PENJUALAN (
                $PENJUALAN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $PENJUALAN_PRODUK TEXT NOT NULL,
                $PENJUALAN_JUMLAH INTEGER NOT NULL,
                $PENJUALAN_HARGA REAL NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTablePenjualan)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {

        db.execSQL("DROP TABLE IF EXISTS $TABLE_PENGGUNA")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PENJUALAN")

        onCreate(db)
    }
}
