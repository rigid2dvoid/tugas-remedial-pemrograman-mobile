package com.example.catatankuliah.data

/**
 * Data class yang merepresentasikan entitas Catatan Keuangan Harian.
 * Topik diperbarui dengan 2 kolom tambahan: [nominal] dan [kategori].
 */
data class Catatan(
    val id: Int,
    val judul: String,
    val nominal: String,
    val kategori: String,
    val isi: String
)
