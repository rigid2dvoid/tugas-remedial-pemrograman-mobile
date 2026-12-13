package com.example.catatankuliah

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.catatankuliah.data.Catatan
import com.example.catatankuliah.data.CatatanDao
import com.example.catatankuliah.data.CatatanDatabase
import com.example.catatankuliah.data.MataKuliah
import com.example.catatankuliah.data.MataKuliahDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * Instrumented test untuk pengujian integrasi Room in-memory database,
 * relasi 2 tabel (Foreign Key), dan operasi CRUD lengkap.
 */
@RunWith(AndroidJUnit4::class)
class CatatanDatabaseTest {
    private lateinit var catatanDao: CatatanDao
    private lateinit var mataKuliahDao: MataKuliahDao
    private lateinit var db: CatatanDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CatatanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        catatanDao = db.catatanDao()
        mataKuliahDao = db.mataKuliahDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun testCrudMataKuliahDanCatatan() = runBlocking {
        // 1. Insert MataKuliah (Tabel 2)
        val mkId = mataKuliahDao.sisipkan(MataKuliah(nama = "Pemrograman Mobile"))
        val mk = mataKuliahDao.cariById(mkId)
        assertNotNull(mk)
        assertEquals("Pemrograman Mobile", mk?.nama)

        // 2. Insert Catatan terkait (Tabel 1) dengan FK mkId
        val catatanId = catatanDao.sisipkan(
            Catatan(
                mataKuliahId = mkId,
                judul = "Room Database Test",
                isi = "Pengujian CRUD dan Foreign Key"
            )
        )

        // 3. Read (Amati catatan dengan mata kuliah relation)
        val daftarCatatanDenganMk = catatanDao.amatiCatatanDenganMataKuliah().first()
        assertEquals(1, daftarCatatanDenganMk.size)
        assertEquals("Room Database Test", daftarCatatanDenganMk[0].catatan.judul)
        assertEquals("Pemrograman Mobile", daftarCatatanDenganMk[0].mataKuliah?.nama)

        // 4. Update (Edit Catatan)
        val catatanLama = catatanDao.cariById(catatanId)
        assertNotNull(catatanLama)
        catatanDao.perbarui(catatanLama!!.copy(judul = "Room Database Updated"))

        val catatanDiperbarui = catatanDao.cariById(catatanId)
        assertEquals("Room Database Updated", catatanDiperbarui?.judul)

        // 5. Delete Catatan
        catatanDao.hapusById(catatanId)
        val setelahHapus = catatanDao.cariById(catatanId)
        assertNull(setelahHapus)
    }

    @Test
    fun testCascadeDeleteMataKuliah() = runBlocking {
        val mkId = mataKuliahDao.sisipkan(MataKuliah(nama = "Algoritma"))
        val catatanId = catatanDao.sisipkan(
            Catatan(
                mataKuliahId = mkId,
                judul = "Tugas Sorting",
                isi = "Quick sort & Merge sort"
            )
        )

        val mk = mataKuliahDao.cariById(mkId)
        assertNotNull(mk)
        // Hapus MataKuliah -> Harus menghapus Catatan secara cascade
        mataKuliahDao.hapus(mk!!)

        val catatanAfterCascade = catatanDao.cariById(catatanId)
        assertNull(catatanAfterCascade)
    }
}
