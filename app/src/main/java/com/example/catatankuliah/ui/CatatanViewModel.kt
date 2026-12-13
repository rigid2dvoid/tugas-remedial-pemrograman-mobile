package com.example.catatankuliah.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.data.CatatanDatabase
import com.example.catatankuliah.data.CatatanRepository
import com.example.catatankuliah.data.MataKuliah
import com.example.catatankuliah.data.PengaturanDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik state layar. Database dibuat di sini karena butuh Context aplikasi.
 */
class CatatanViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CatatanDatabase.getInstance(application)
    private val repository = CatatanRepository(
        catatanDao = db.catatanDao(),
        mataKuliahDao = db.mataKuliahDao(),
        pengaturan = PengaturanDataStore(application)
    )

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    private var namaInputSudahDisiapkan = false

    init {
        viewModelScope.launch {
            combine(
                repository.catatanDenganMataKuliah,
                repository.daftarMataKuliah,
                repository.namaPengguna,
                repository.tampilkanIsi,
                repository.mataKuliahTerakhirId
            ) { daftarCatatan, daftarMataKuliah, nama, tampilkan, mataKuliahId ->
                val listMataKuliah = if (daftarMataKuliah.isEmpty()) {
                    listOf(
                        MataKuliah(id = 1, nama = "Pemrograman Mobile"),
                        MataKuliah(id = 2, nama = "Basis Data"),
                        MataKuliah(id = 3, nama = "Algoritma & Pemrograman"),
                        MataKuliah(id = 4, nama = "Jaringan Komputer")
                    )
                } else {
                    daftarMataKuliah
                }

                val activeMataKuliahId = if (listMataKuliah.any { it.id == mataKuliahId }) {
                    mataKuliahId
                } else {
                    listMataKuliah.firstOrNull()?.id ?: 1L
                }

                StateBundle(daftarCatatan, listMataKuliah, nama, tampilkan, activeMataKuliahId)
            }.collect { (catatanList, mataKuliahList, nama, tampilkan, activeMataKuliahId) ->
                _uiState.update { state ->
                    val namaInput = if (namaInputSudahDisiapkan) state.namaInput else nama
                    namaInputSudahDisiapkan = true
                    state.copy(
                        daftarCatatan = catatanList,
                        daftarMataKuliah = mataKuliahList,
                        selectedMataKuliahId = if (state.sedangMengedit) state.selectedMataKuliahId else activeMataKuliahId,
                        namaTersimpan = nama,
                        namaInput = namaInput,
                        tampilkanIsi = tampilkan,
                        sedangMemuat = false
                    )
                }
            }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.JudulBerubah ->
                _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            is CatatanEvent.IsiBerubah ->
                _uiState.update { it.copy(isiInput = event.nilai, pesan = null) }
            is CatatanEvent.MataKuliahIdBerubah -> {
                _uiState.update { it.copy(selectedMataKuliahId = event.id) }
                viewModelScope.launch {
                    repository.simpanMataKuliahTerakhirId(event.id)
                }
            }
            is CatatanEvent.TambahMataKuliahBaru -> tambahMataKuliah(event.nama)
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.Hapus -> hapus(event.id)
            is CatatanEvent.MulaiUbah -> _uiState.update {
                it.copy(
                    catatanYangDiedit = event.item,
                    judulInput = event.item.catatan.judul,
                    isiInput = event.item.catatan.isi,
                    selectedMataKuliahId = event.item.catatan.mataKuliahId,
                    pesan = null
                )
            }
            CatatanEvent.BatalUbah -> bersihkanForm()
            is CatatanEvent.NamaBerubah ->
                _uiState.update { it.copy(namaInput = event.nilai) }
            CatatanEvent.SimpanNama -> simpanNama()
            is CatatanEvent.TampilkanIsiBerubah -> ubahTampilanIsi(event.nilai)
        }
    }

    private fun tambahMataKuliah(nama: String) {
        if (nama.isBlank()) return
        viewModelScope.launch {
            val idBaru = repository.tambahMataKuliah(nama.trim())
            _uiState.update {
                it.copy(
                    selectedMataKuliahId = idBaru,
                    pesan = "Mata kuliah '$nama' ditambahkan"
                )
            }
            repository.simpanMataKuliahTerakhirId(idBaru)
        }
    }

    private fun simpan() {
        val sekarang = _uiState.value
        if (sekarang.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul tidak boleh kosong") }
            return
        }
        val judul = sekarang.judulInput.trim()
        val isi = sekarang.isiInput.trim()
        val mataKuliahId = sekarang.selectedMataKuliahId
        val yangDiedit = sekarang.catatanYangDiedit

        viewModelScope.launch {
            if (yangDiedit == null) {
                repository.tambah(judul, isi, mataKuliahId)
                _uiState.update {
                    it.copy(judulInput = "", isiInput = "", pesan = "Catatan tersimpan di perangkat")
                }
            } else {
                repository.ubah(yangDiedit.catatan.copy(judul = judul, isi = isi, mataKuliahId = mataKuliahId))
                _uiState.update {
                    it.copy(
                        judulInput = "",
                        isiInput = "",
                        catatanYangDiedit = null,
                        pesan = "Catatan diperbarui"
                    )
                }
            }
        }
    }

    private fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapus(id)
            _uiState.update { state ->
                val sedangMengeditIni = state.catatanYangDiedit?.catatan?.id == id
                if (sedangMengeditIni) {
                    state.copy(
                        catatanYangDiedit = null,
                        judulInput = "",
                        isiInput = "",
                        pesan = "Catatan dihapus"
                    )
                } else {
                    state.copy(pesan = "Catatan dihapus")
                }
            }
        }
    }

    private fun simpanNama() {
        val nama = _uiState.value.namaInput
        viewModelScope.launch {
            repository.simpanNama(nama)
        }
    }

    private fun ubahTampilanIsi(tampilkan: Boolean) {
        viewModelScope.launch {
            repository.simpanTampilkanIsi(tampilkan)
        }
    }

    private fun bersihkanForm() {
        _uiState.update {
            it.copy(judulInput = "", isiInput = "", catatanYangDiedit = null, pesan = null)
        }
    }

    private data class StateBundle<T1, T2, T3, T4, T5>(
        val first: T1,
        val second: T2,
        val third: T3,
        val fourth: T4,
        val fifth: T5
    )
}
