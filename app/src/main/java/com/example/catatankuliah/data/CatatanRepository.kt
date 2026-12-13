package com.example.catatankuliah.data

import kotlinx.coroutines.flow.Flow

/**
 * Satu-satunya pintu data bagi ViewModel.
 */
class CatatanRepository(
    private val catatanDao: CatatanDao,
    private val mataKuliahDao: MataKuliahDao,
    private val pengaturan: PengaturanDataStore
) {
    val catatanDenganMataKuliah: Flow<List<CatatanDenganMataKuliah>> =
        catatanDao.amatiCatatanDenganMataKuliah()
    val catatan: Flow<List<Catatan>> = catatanDao.amatiSemua()
    val daftarMataKuliah: Flow<List<MataKuliah>> = mataKuliahDao.amatiSemua()
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val tampilkanIsi: Flow<Boolean> = pengaturan.tampilkanIsi
    val mataKuliahTerakhirId: Flow<Long> = pengaturan.mataKuliahTerakhirId

    suspend fun tambah(judul: String, isi: String, mataKuliahId: Long) {
        catatanDao.sisipkan(Catatan(judul = judul, isi = isi, mataKuliahId = mataKuliahId))
    }

    suspend fun ubah(catatan: Catatan) {
        catatanDao.perbarui(catatan)
    }

    suspend fun hapus(id: Long) {
        catatanDao.hapusById(id)
    }

    suspend fun tambahMataKuliah(nama: String): Long {
        return mataKuliahDao.sisipkan(MataKuliah(nama = nama))
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }

    suspend fun simpanMataKuliahTerakhirId(id: Long) {
        pengaturan.simpanMataKuliahTerakhirId(id)
    }
}
