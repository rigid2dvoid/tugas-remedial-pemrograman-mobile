package com.example.catatankuliah.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room untuk tabel `mata_kuliah` (Tabel 2).
 * Berisi daftar mata kuliah yang dapat dikaitkan dengan [Catatan].
 */
@Entity(tableName = "mata_kuliah")
data class MataKuliah(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nama: String
)
