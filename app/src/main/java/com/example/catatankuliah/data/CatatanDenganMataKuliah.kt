package com.example.catatankuliah.data

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Object relasi Room (1 to N) antara [MataKuliah] dan [Catatan].
 */
data class CatatanDenganMataKuliah(
    @Embedded
    val catatan: Catatan,

    @Relation(
        parentColumn = "mata_kuliah_id",
        entityColumn = "id"
    )
    val mataKuliah: MataKuliah?
)
