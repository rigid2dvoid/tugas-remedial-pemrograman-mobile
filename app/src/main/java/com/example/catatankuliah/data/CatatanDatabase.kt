package com.example.catatankuliah.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Database Room menyatukan entity [Catatan] dan [MataKuliah], serta DAO-nya.
 */
@Database(
    entities = [Catatan::class, MataKuliah::class],
    version = 2,
    exportSchema = false
)
abstract class CatatanDatabase : RoomDatabase() {
    abstract fun catatanDao(): CatatanDao
    abstract fun mataKuliahDao(): MataKuliahDao

    companion object {
        @Volatile
        private var INSTANCE: CatatanDatabase? = null

        fun getInstance(context: Context): CatatanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CatatanDatabase::class.java,
                    "catatan_kuliah.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        val database = INSTANCE ?: return
                        CoroutineScope(Dispatchers.IO).launch {
                            database.mataKuliahDao().sisipkanSemua(
                                listOf(
                                    MataKuliah(id = 1, nama = "Pemrograman Mobile"),
                                    MataKuliah(id = 2, nama = "Basis Data"),
                                    MataKuliah(id = 3, nama = "Algoritma & Pemrograman"),
                                    MataKuliah(id = 4, nama = "Jaringan Komputer")
                                )
                            )
                        }
                    }
                })
                .build().also { INSTANCE = it }
            }
        }
    }
}
