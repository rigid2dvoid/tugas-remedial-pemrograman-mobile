package com.example.catatankuliah.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) untuk operasi CRUD pada tabel `catatan`.
 */
@Dao
interface CatatanDao {
    @Transaction
    @Query("SELECT * FROM catatan ORDER BY dibuat_pada DESC")
    fun amatiCatatanDenganMataKuliah(): Flow<List<CatatanDenganMataKuliah>>

    @Query("SELECT * FROM catatan ORDER BY dibuat_pada DESC")
    fun amatiSemua(): Flow<List<Catatan>>

    @Query("SELECT * FROM catatan WHERE mata_kuliah_id = :mataKuliahId ORDER BY dibuat_pada DESC")
    fun amatiBerdasarkanMataKuliah(mataKuliahId: Long): Flow<List<Catatan>>

    @Query("SELECT * FROM catatan WHERE id = :id")
    suspend fun cariById(id: Long): Catatan?

    @Insert
    suspend fun sisipkan(catatan: Catatan): Long

    @Update
    suspend fun perbarui(catatan: Catatan)

    @Delete
    suspend fun hapus(catatan: Catatan)

    @Query("DELETE FROM catatan WHERE id = :id")
    suspend fun hapusById(id: Long)
}
