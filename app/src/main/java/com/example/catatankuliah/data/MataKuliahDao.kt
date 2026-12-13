package com.example.catatankuliah.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk mengelola data `mata_kuliah`.
 */
@Dao
interface MataKuliahDao {
    @Query("SELECT * FROM mata_kuliah ORDER BY nama ASC")
    fun amatiSemua(): Flow<List<MataKuliah>>

    @Query("SELECT * FROM mata_kuliah WHERE id = :id")
    suspend fun cariById(id: Long): MataKuliah?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sisipkan(mataKuliah: MataKuliah): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sisipkanSemua(mataKuliahList: List<MataKuliah>)

    @Update
    suspend fun perbarui(mataKuliah: MataKuliah)

    @Delete
    suspend fun hapus(mataKuliah: MataKuliah)

    @Query("SELECT COUNT(*) FROM mata_kuliah")
    suspend fun hitung(): Int
}
