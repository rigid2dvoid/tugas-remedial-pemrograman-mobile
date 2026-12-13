# Aplikasi Catatan Kuliah 📝

Aplikasi Android berbasis **Jetpack Compose** dan **Room Database** yang dirancang untuk mencatat tugas dan materi perkuliahan. Aplikasi ini dibuat sebagai pemenuhan tugas kuliah Pemrograman Mobile dengan arsitektur modern Android (MVVM, Clean Data Layer, StateFlow, Room 2 Tabel dengan Foreign Key, dan Preferences DataStore).

---

## ✨ Fitur Utama

- **Penyimpanan Database Lokal (Room):**
  - **2 Tabel Berelasi:** Tabel `mata_kuliah` (Master) dan Tabel `catatan` (Detail) yang terhubung melalui *Foreign Key* dengan *Cascade Delete*.
  - **Relasi 1-to-N:** Menggunakan POJO `@Relation` (`CatatanDenganMataKuliah`) untuk menggabungkan data catatan dan nama mata kuliah.
- **Operasi CRUD Lengkap:**
  - **Create:** Menambahkan catatan baru sesuai mata kuliah yang dipilih.
  - **Read:** Menampilkan daftar catatan yang diamati secara *real-time* dari DAO.
  - **Update:** Mengubah/memperbarui judul, isi, dan mata kuliah catatan.
  - **Delete:** Menghapus catatan dari database SQLite.
- **Pengaturan & Preferensi (DataStore):**
  - Menyimpan nama mahasiswa/pengguna.
  - Saklar (*Switch*) untuk menampilkan/menyembunyikan isi catatan.
  - Mengingat mata kuliah terakhir yang dipilih.
- **Pengujian (Testing):**
  - Unit Test untuk validasi model data (`CatatanRepositoryTest.kt`).
  - Integration Test untuk *In-Memory Room Database* dan pengujian relasi Foreign Key (`CatatanDatabaseTest.kt`).

---

## 🛠️ Arsitektur & Teknologi

- **Bahasa:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) & Material 3
- **Database:** [Room Persistence Library](https://developer.android.com/training/data-storage/room) v2.6.1 (dengan [KSP](https://developer.android.com/build/migrate-to-ksp))
- **Preferences:** [Preferences DataStore](https://developer.android.com/topic/libraries/architecture/datastore) v1.1.1
- **State Management:** `StateFlow`, `Flow`, `combine`, ViewModel (MVVM)
- **Asynchronous:** Kotlin Coroutines

---

## 🗄️ Struktur Database (Room)

```
+-------------------+       1 : N       +-----------------------+
|    mata_kuliah    | <---------------- |        catatan        |
+-------------------+ (Foreign Key)     +-----------------------+
| id (PK, Auto)     |                   | id (PK, Auto)         |
| nama (String)     |                   | mata_kuliah_id (FK)   |
+-------------------+                   | judul (String)        |
                                        | isi (String)          |
                                        | dibuat_pada (Long)    |
                                        +-----------------------+
```

---

## 📂 Struktur Proyek

```
app/src/main/java/com/example/catatankuliah/
├── data/
│   ├── Catatan.kt                    # Entity Room (Tabel catatan)
│   ├── MataKuliah.kt                 # Entity Room (Tabel mata_kuliah)
│   ├── CatatanDenganMataKuliah.kt    # Relation POJO (Catatan + MataKuliah)
│   ├── CatatanDao.kt                 # DAO Operasi CRUD Catatan
│   ├── MataKuliahDao.kt              # DAO Master Mata Kuliah
│   ├── CatatanDatabase.kt           # RoomDatabase (Entities & Migration)
│   ├── CatatanRepository.kt         # Data Repository (Single Source of Truth)
│   └── PengaturanDataStore.kt        # Preferences DataStore
├── ui/
│   ├── CatatanEvent.kt               # Sealed interface UI Events
│   ├── CatatanUiState.kt             # Data class UI State
│   ├── CatatanViewModel.kt           # ViewModel penampung StateFlow
│   └── CatatanScreen.kt              # Composable UI Screen (Material 3)
└── MainActivity.kt                   # Entry Point Aplikasi
```

---

## 🚀 Cara Menjalankan Proyek

1. **Clone / Buka Proyek:** Buka folder proyek di **Android Studio (Ladybug / 2024.2.1+)**.
2. **Sync Gradle:** Jalankan *Sync Project with Gradle Files*.
3. **Run App:** Sambungkan perangkat Android / Emulator (Min SDK 24 / Android 7.0+), lalu tekan tombol **Run (Shift + F10)**.
4. **Jalankan Test:**
   - Unit Test: `./gradlew testDebugUnitTest`
   - Android Test: `./gradlew connectedAndroidTest`

---

## 📝 Lisensi & Catatan Tugas
Proyek ini dibuat untuk pemenuhan tugas mata kuliah Pemrograman Mobile.
