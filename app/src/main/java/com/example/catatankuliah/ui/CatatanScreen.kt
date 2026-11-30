package com.example.catatankuliah.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatankuliah.data.Catatan
import com.example.catatankuliah.ui.theme.AppThemeVariant
import com.example.catatankuliah.ui.theme.CatatanKuliahTheme
import java.text.NumberFormat
import java.util.Locale

private fun formatRupiah(value: String): String {
    val doubleVal = value.toDoubleOrNull() ?: 0.0
    val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
    val formatter = NumberFormat.getCurrencyInstance(localeId)
    return formatter.format(doubleVal).replace(",00", "")
}

@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CatatanKuliahTheme(themeVariant = state.themeVariant) {
        CatatanContent(state = state, onEvent = viewModel::onEvent)
    }
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row dengan Judul dan Tombol Ganti Tema Warna di Pojok Kanan Atas (tanpa teks tema lebay)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Catatan Keuangan",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onEvent(CatatanEvent.GantiTema) },
                modifier = Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = "Ganti Tema Warna",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Deskripsi penjelas
        Text(
            "Pencatatan keuangan harian dengan penyimpanan lokal persisten.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Input text untuk Judul Transaksi
        OutlinedTextField(
            value = state.judulInput,
            onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
            label = { Text("Nama Transaksi (Contoh: Gaji, Makan Siang)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Input text untuk Nominal
        OutlinedTextField(
            value = state.nominalInput,
            onValueChange = { onEvent(CatatanEvent.NominalBerubah(it)) },
            label = { Text("Nominal (Rp)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Input text untuk Kategori
        OutlinedTextField(
            value = state.kategoriInput,
            onValueChange = { onEvent(CatatanEvent.KategoriBerubah(it)) },
            label = { Text("Kategori (Contoh: Makanan, Transport, Pemasukan)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Input text untuk Keterangan
        OutlinedTextField(
            value = state.isiInput,
            onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
            label = { Text("Keterangan / Catatan Tambahan") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        // Tombol Simpan Transaksi
        Button(
            onClick = { onEvent(CatatanEvent.Simpan) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simpan Transaksi")
        }

        // Pesan status/error
        state.pesan?.let { pesan ->
            val gagal = pesan.contains("kosong", ignoreCase = true) || pesan.contains("valid", ignoreCase = true)
            Text(
                text = pesan,
                color = if (gagal) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Daftar Transaksi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        // Daftar transaksi
        DaftarCatatan(state = state, onEvent = onEvent)
    }
}

@Composable
private fun DaftarCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator()
        state.daftar.isEmpty() -> Text("Belum ada catatan keuangan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else -> state.daftar.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.judul, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = item.kategori,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatRupiah(item.nominal),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (item.isi.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(item.isi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    TextButton(onClick = { onEvent(CatatanEvent.Hapus(item.id)) }) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CatatanScreenPreview() {
    CatatanKuliahTheme(themeVariant = AppThemeVariant.TEAL) {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = listOf(
                    Catatan(id = 1, judul = "Makan Siang", nominal = "25000", kategori = "Makanan", isi = "Nasi Padang"),
                    Catatan(id = 2, judul = "Gaji Bulanan", nominal = "5000000", kategori = "Pemasukan", isi = "Bulan Ini")
                )
            ),
            onEvent = {}
        )
    }
}
