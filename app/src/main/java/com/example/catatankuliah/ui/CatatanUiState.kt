package com.example.catatankuliah.ui

import com.example.catatankuliah.data.CatatanDenganMataKuliah
import com.example.catatankuliah.data.MataKuliah

/**
 * Foto seluruh layar pada satu waktu.
 * Daftar berasal dari Room. Nama dan saklar tampilkan isi berasal dari DataStore.
 */
data class CatatanUiState(
    val daftarCatatan: List<CatatanDenganMataKuliah> = emptyList(),
    val daftarMataKuliah: List<MataKuliah> = emptyList(),
    val selectedMataKuliahId: Long = 1L,
    val judulInput: String = "",
    val isiInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val catatanYangDiedit: CatatanDenganMataKuliah? = null,
    val namaInput: String = "",
    val namaTersimpan: String = "",
    val tampilkanIsi: Boolean = true
) {
    val sedangMengedit: Boolean get() = catatanYangDiedit != null
}
