package com.example.catatankuliah.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatankuliah.data.CatatanRepository
import com.example.catatankuliah.ui.theme.AppThemeVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatatanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CatatanRepository(application)

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.muatAwal()
            repository.catatan.collect { daftar ->
                _uiState.update {
                    it.copy(daftar = daftar, sedangMemuat = false)
                }
            }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.JudulBerubah ->
                _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            is CatatanEvent.NominalBerubah ->
                _uiState.update { it.copy(nominalInput = event.nilai, pesan = null) }
            is CatatanEvent.KategoriBerubah ->
                _uiState.update { it.copy(kategoriInput = event.nilai, pesan = null) }
            is CatatanEvent.IsiBerubah ->
                _uiState.update { it.copy(isiInput = event.nilai, pesan = null) }
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.Hapus -> hapus(event.id)
            CatatanEvent.GantiTema -> gantiTema()
        }
    }

    private fun gantiTema() {
        _uiState.update { state ->
            val entries = AppThemeVariant.entries
            val nextIndex = (entries.indexOf(state.themeVariant) + 1) % entries.size
            state.copy(
                themeVariant = entries[nextIndex],
                pesan = "Tema diubah ke: ${entries[nextIndex].displayName}"
            )
        }
    }

    private fun simpan() {
        val state = _uiState.value
        if (state.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama transaksi tidak boleh kosong") }
            return
        }
        if (state.nominalInput.isBlank() || state.nominalInput.toDoubleOrNull() == null) {
            _uiState.update { it.copy(pesan = "Nominal harus berupa angka yang valid") }
            return
        }

        val judul = state.judulInput.trim()
        val nominal = state.nominalInput.trim()
        val kategori = state.kategoriInput.trim().ifBlank { "Umum" }
        val isi = state.isiInput.trim()

        viewModelScope.launch {
            repository.tambah(judul, nominal, kategori, isi)
            _uiState.update {
                it.copy(
                    judulInput = "",
                    nominalInput = "",
                    isiInput = "",
                    pesan = "Catatan keuangan berhasil disimpan"
                )
            }
        }
    }

    private fun hapus(id: Int) {
        viewModelScope.launch {
            repository.hapus(id)
        }
    }
}
