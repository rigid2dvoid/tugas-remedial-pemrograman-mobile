package com.example.catatankuliah.ui

/**
 * Sealed interface untuk interaksi UI pada aplikasi Catatan Keuangan Harian.
 */
sealed interface CatatanEvent {
    data class JudulBerubah(val nilai: String) : CatatanEvent
    data class NominalBerubah(val nilai: String) : CatatanEvent
    data class KategoriBerubah(val nilai: String) : CatatanEvent
    data class IsiBerubah(val nilai: String) : CatatanEvent
    data object Simpan : CatatanEvent
    data class Hapus(val id: Int) : CatatanEvent
    data object GantiTema : CatatanEvent
}
