package com.example.catatankuliah.ui

import com.example.catatankuliah.data.Catatan
import com.example.catatankuliah.ui.theme.AppThemeVariant

/**
 * State UI untuk Catatan Keuangan Harian, mencakup pilihan [themeVariant].
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val nominalInput: String = "",
    val kategoriInput: String = "Makanan",
    val isiInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val themeVariant: AppThemeVariant = AppThemeVariant.TEAL
)
