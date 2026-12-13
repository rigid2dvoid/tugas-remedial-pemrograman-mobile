package com.example.catatankuliah.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pengaturanDataStore by preferencesDataStore(name = "pengaturan_catatan")

private object KunciPengaturan {
    val NAMA_PENGGUNA = stringPreferencesKey("nama_pengguna")
    val TAMPILKAN_ISI = booleanPreferencesKey("tampilkan_isi")
    val MATA_KULIAH_TERAKHIR_ID = longPreferencesKey("mata_kuliah_terakhir_id")
}

/**
 * Menyimpan pengaturan kecil berbentuk kunci-nilai menggunakan DataStore Preferences.
 */
class PengaturanDataStore(private val context: Context) {
    val namaPengguna: Flow<String> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.NAMA_PENGGUNA] ?: ""
    }

    val tampilkanIsi: Flow<Boolean> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.TAMPILKAN_ISI] ?: true
    }

    val mataKuliahTerakhirId: Flow<Long> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.MATA_KULIAH_TERAKHIR_ID] ?: 1L
    }

    suspend fun simpanNama(nama: String) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.NAMA_PENGGUNA] = nama.trim()
        }
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.TAMPILKAN_ISI] = tampilkan
        }
    }

    suspend fun simpanMataKuliahTerakhirId(id: Long) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.MATA_KULIAH_TERAKHIR_ID] = id
        }
    }
}
