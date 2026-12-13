package com.example.catatankuliah.ui

import com.example.catatankuliah.data.CatatanDenganMataKuliah

/**
 * Semua tindakan pengguna. UI mengirim event, ViewModel yang memutuskan
 * apakah yang berubah itu state layar, baris Room, atau kunci DataStore.
 */
sealed interface CatatanEvent {
    data class JudulBerubah(val nilai: String) : CatatanEvent
    data class IsiBerubah(val nilai: String) : CatatanEvent
    data class MataKuliahIdBerubah(val id: Long) : CatatanEvent
    data class TambahMataKuliahBaru(val nama: String) : CatatanEvent
    data object Simpan : CatatanEvent
    data class Hapus(val id: Long) : CatatanEvent
    data class MulaiUbah(val item: CatatanDenganMataKuliah) : CatatanEvent
    data object BatalUbah : CatatanEvent
    data class NamaBerubah(val nilai: String) : CatatanEvent
    data object SimpanNama : CatatanEvent
    data class TampilkanIsiBerubah(val nilai: Boolean) : CatatanEvent
}
