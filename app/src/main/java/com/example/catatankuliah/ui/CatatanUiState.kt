package com.example.catatankuliah.ui

import com.example.catatankuliah.data.Catatan

/**
 * State UI untuk Catatan Keuangan Harian, mencakup input nominal dan kategori baru.
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val nominalInput: String = "",
    val kategoriInput: String = "Makanan",
    val isiInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
)
