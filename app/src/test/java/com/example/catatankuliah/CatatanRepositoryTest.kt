package com.example.catatankuliah

import com.example.catatankuliah.data.Catatan
import com.example.catatankuliah.data.CatatanDenganMataKuliah
import com.example.catatankuliah.data.MataKuliah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Unit test untuk memverifikasi model data dan relasi Catatan & MataKuliah.
 */
class CatatanRepositoryTest {

    @Test
    fun testCatatanModelValidation() {
        val mataKuliah = MataKuliah(id = 1, nama = "Pemrograman Mobile")
        val catatan = Catatan(
            id = 10,
            mataKuliahId = 1,
            judul = "Catatan Jetpack Compose",
            isi = "StateFlow dan Room Database Integration"
        )
        val relasi = CatatanDenganMataKuliah(catatan = catatan, mataKuliah = mataKuliah)

        assertEquals(10L, relasi.catatan.id)
        assertEquals("Catatan Jetpack Compose", relasi.catatan.judul)
        assertEquals("Pemrograman Mobile", relasi.mataKuliah?.nama)
        assertNotNull(relasi.catatan.dibuatPada)
    }

    @Test
    fun testMataKuliahModel() {
        val mk = MataKuliah(id = 2, nama = "Basis Data")
        assertEquals(2L, mk.id)
        assertEquals("Basis Data", mk.nama)
    }
}
