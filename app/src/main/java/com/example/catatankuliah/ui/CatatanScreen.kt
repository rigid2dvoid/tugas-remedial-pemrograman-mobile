package com.example.catatankuliah.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatankuliah.data.Catatan
import com.example.catatankuliah.data.CatatanDenganMataKuliah
import com.example.catatankuliah.data.MataKuliah
import com.example.catatankuliah.ui.theme.CatatanKuliahTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layar utama aplikasi Catatan Kuliah.
 */
@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Catatan Kuliah", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Catatan disimpan di Room (2 Tabel + Foreign Key). Nama dan saklar disimpan di DataStore.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        KartuPengaturan(state = state, onEvent = onEvent)
        FormCatatan(state = state, onEvent = onEvent)

        state.pesan?.let { pesan ->
            val gagal = pesan.contains("kosong", ignoreCase = true)
            Text(
                text = pesan,
                color = if (gagal) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider()
        Text(
            if (state.sedangMemuat) "Memuat..." else "${state.daftarCatatan.size} catatan di perangkat",
            style = MaterialTheme.typography.titleMedium
        )
        DaftarCatatan(state = state, onEvent = onEvent)
    }
}

@Composable
private fun KartuPengaturan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val nama = state.namaTersimpan.ifBlank { "belum diatur" }
            Text("Nama tersimpan: $nama", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = state.namaInput,
                onValueChange = { onEvent(CatatanEvent.NamaBerubah(it)) },
                label = { Text("Nama mahasiswa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onEvent(CatatanEvent.SimpanNama) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan nama")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tampilkan isi catatan", modifier = Modifier.weight(1f))
                Switch(
                    checked = state.tampilkanIsi,
                    onCheckedChange = { onEvent(CatatanEvent.TampilkanIsiBerubah(it)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (state.sedangMengedit) "Mengubah catatan" else "Catatan baru",
            style = MaterialTheme.typography.titleMedium
        )

        var dropdownExpanded by remember { mutableStateOf(false) }
        val selectedMataKuliah = state.daftarMataKuliah.find { it.id == state.selectedMataKuliahId }
            ?: state.daftarMataKuliah.firstOrNull()

        ExposedDropdownMenuBox(
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = !dropdownExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedMataKuliah?.nama ?: "Pilih Mata Kuliah",
                onValueChange = {},
                readOnly = true,
                label = { Text("Mata Kuliah") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                state.daftarMataKuliah.forEach { mk ->
                    DropdownMenuItem(
                        text = { Text(mk.nama) },
                        onClick = {
                            onEvent(CatatanEvent.MataKuliahIdBerubah(mk.id))
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.judulInput,
            onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
            label = { Text("Judul") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = state.isiInput,
            onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
            label = { Text("Isi catatan") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onEvent(CatatanEvent.Simpan) },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (state.sedangMengedit) "Perbarui" else "Simpan")
            }
            if (state.sedangMengedit) {
                TextButton(onClick = { onEvent(CatatanEvent.BatalUbah) }) {
                    Text("Batal")
                }
            }
        }
    }
}

@Composable
private fun DaftarCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator()
        state.daftarCatatan.isEmpty() -> Text("Belum ada catatan. Simpan satu, lalu tutup aplikasinya.")
        else -> state.daftarCatatan.forEach { item ->
            KartuCatatan(
                item = item,
                tampilkanIsi = state.tampilkanIsi,
                onEvent = onEvent
            )
        }
    }
}

@Composable
private fun KartuCatatan(
    item: CatatanDenganMataKuliah,
    tampilkanIsi: Boolean,
    onEvent: (CatatanEvent) -> Unit
) {
    val catatan = item.catatan
    val namaMk = item.mataKuliah?.nama ?: "Umum"

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = catatan.judul,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = namaMk,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                formatWaktu(catatan.dibuatPada),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (tampilkanIsi && catatan.isi.isNotBlank()) {
                Text(catatan.isi, modifier = Modifier.padding(top = 4.dp))
            }
            Row {
                TextButton(onClick = { onEvent(CatatanEvent.MulaiUbah(item)) }) {
                    Text("Ubah")
                }
                TextButton(onClick = { onEvent(CatatanEvent.Hapus(catatan.id)) }) {
                    Text("Hapus")
                }
            }
        }
    }
}

private fun formatWaktu(epochMillis: Long): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date(epochMillis))
}

@Preview(showBackground = true, name = "Ada catatan")
@Composable
private fun CatatanContentPreview() {
    val mk = MataKuliah(id = 1, nama = "Pemrograman Mobile")
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                namaTersimpan = "Fauzan",
                namaInput = "Fauzan",
                daftarMataKuliah = listOf(mk),
                daftarCatatan = listOf(
                    CatatanDenganMataKuliah(
                        catatan = Catatan(
                            id = 1,
                            mataKuliahId = 1,
                            judul = "Room Database",
                            isi = "Entity, DAO, dan Foreign Key Database",
                            dibuatPada = 1_764_000_000_000
                        ),
                        mataKuliah = mk
                    )
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Sedang mengubah")
@Composable
private fun CatatanEditPreview() {
    val mk = MataKuliah(id = 1, nama = "Pemrograman Mobile")
    val item = CatatanDenganMataKuliah(
        catatan = Catatan(id = 2, mataKuliahId = 1, judul = "DataStore", isi = "Preferensi nama", dibuatPada = 1_764_000_000_000),
        mataKuliah = mk
    )
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                catatanYangDiedit = item,
                judulInput = item.catatan.judul,
                isiInput = item.catatan.isi,
                daftarMataKuliah = listOf(mk),
                daftarCatatan = listOf(item)
            ),
            onEvent = {}
        )
    }
}
