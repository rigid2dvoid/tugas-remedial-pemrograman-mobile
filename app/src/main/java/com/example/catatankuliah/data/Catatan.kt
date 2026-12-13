package com.example.catatankuliah.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity Room: satu objek [Catatan] sama dengan satu baris di tabel `catatan`.
 *
 * Terhubung dengan tabel `mata_kuliah` (Tabel 2) melalui foreign key [mataKuliahId].
 */
@Entity(
    tableName = "catatan",
    foreignKeys = [
        ForeignKey(
            entity = MataKuliah::class,
            parentColumns = ["id"],
            childColumns = ["mata_kuliah_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mata_kuliah_id")]
)
data class Catatan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "mata_kuliah_id")
    val mataKuliahId: Long = 1,
    val judul: String,
    val isi: String,
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)
