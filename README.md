# Analisis Aplikasi Catatan Keuangan Harian

Aplikasi Android untuk mencatat transaksi keuangan harian. Pengguna dapat memasukkan nama transaksi, nominal, kategori, dan keterangan, kemudian menyimpan serta menghapus data secara lokal.

## Ringkasan Versi

Versi saat ini menyempurnakan aplikasi catatan menjadi pencatatan keuangan harian yang lebih terstruktur daripada versi sebelumnya.

| Aspek | Versi Sebelumnya | Versi Saat Ini |
|---|---|---|
| Tema aplikasi | Implementasi tema dasar | Mendukung beberapa variasi tema yang dapat diganti |
| Data keuangan | Memuat dan menampilkan catatan | Menambah nominal dan kategori transaksi |
| Penyimpanan | Penyimpanan lokal | Tetap persisten melalui `SharedPreferences` |
| Validasi | Validasi dasar | Validasi nama dan nominal yang lebih jelas |
| Struktur UI | Berbasis Compose | Menggunakan state terpisah dan event UI |

## Analisis Perubahan

### 1. Pemodelan Data yang Lebih Lengkap

Versi sebelumnya berfokus pada catatan dengan informasi umum. Versi saat ini menggunakan model `Catatan` yang mencakup:

- `id`
- `judul`
- `nominal`
- `kategori`
- `isi`

Penambahan `nominal` dan `kategori` membuat aplikasi lebih relevan sebagai pencatat keuangan, bukan sekadar aplikasi catatan teks.

### 2. Pengelompokan Transaksi

Setiap transaksi dapat diberi kategori, misalnya:

- Makanan
- Transport
- Pemasukan
- Umum

Kategori ditampilkan sebagai badge pada daftar transaksi sehingga informasi dapat dibaca dengan lebih cepat.

### 3. Pemisahan UI dan Logika Bisnis

Versi saat ini menggunakan pola yang lebih terstruktur:

- `CatatanUiState` menyimpan kondisi tampilan.
- `CatatanEvent` meneruskan aksi pengguna.
- `CatatanViewModel` mengelola perubahan state dan memanggil repository.
- `CatatanRepository` mengelola penyimpanan data.
- `CatatanScreen` bertanggung jawab untuk merender UI.

Pemisahan ini mempermudah pengujian, pemeliharaan, dan pengembangan fitur lanjutan.

### 4. Fitur Penggantian Tema

Aplikasi menyediakan beberapa variasi tema warna menggunakan Material 3:

- Teal
- Blue
- Purple
- Orange

Pengguna dapat mengubah tema melalui tombol ikon palet pada bagian atas aplikasi.

### 5. Validasi dan Umpan Balik Pengguna

ViewModel memvalidasi input sebelum data disimpan:

- Nama transaksi tidak boleh kosong.
- Nominal harus berupa angka valid.
- Kategori kosong akan menggunakan nilai default `"Umum"`.

Pesan berhasil atau gagal ditampilkan pada UI dengan warna yang berbeda sesuai konteks.

### 6. Penyimpanan Persisten

Data disimpan dalam `SharedPreferences` dengan format JSON. Saat aplikasi dibuka kembali:

- Data lama dimuat dari key `saved_list`.
- Nominal dan kategori lama diberikan nilai default apabila tidak tersedia.
- ID terbesar digunakan untuk menentukan ID transaksi berikutnya.

Pendekatan ini cocok untuk aplikasi berskala kecil, tetapi kurang ideal untuk relasi data, pencarian kompleks, atau volume besar.

## Alur Kerja Aplikasi

```text
Pengguna memasukkan data
        ↓
CatatanScreen menghasilkan CatatanEvent
        ↓
CatatanViewModel memperbarui UI State
        ↓
CatatanRepository menyimpan data
        ↓
StateFlow mengirim daftar terbaru
        ↓
CatatanScreen memperbarui tampilan
```

## Teknologi yang Digunakan

- Kotlin
- Android SDK
- Jetpack Compose
- Material 3
- Kotlin Coroutines
- Kotlin Flow
- `StateFlow`
- Android ViewModel
- `SharedPreferences`
- Gradle Kotlin DSL
- JUnit dan AndroidX Test

## Struktur Kode Utama

```text
app/src/main/java/com/example/catatankuliah/
├── MainActivity.kt
├── data/
│   ├── Catatan.kt
│   └── CatatanRepository.kt
└── ui/
    ├── CatatanEvent.kt
    ├── CatatanScreen.kt
    ├── CatatanUiState.kt
    ├── CatatanViewModel.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Analisis Kelebihan Versi Saat Ini

- Data lebih spesifik untuk pencatatan keuangan.
- Ada pemisahan antara data, state, UI, dan logika aplikasi.
- Perubahan UI diterapkan secara reaktif melalui `StateFlow`.
- Mendukung variasi tema dengan implementasi terpusat.
- Data tetap tersimpan setelah aplikasi ditutup.
- Validasi input lebih informatif bagi pengguna.
- Nominal ditampilkan dalam format mata uang Indonesia.

## Analisis Kekurangan dan Pengembangan

- Penyimpanan masih menggunakan `SharedPreferences`, bukan database terstruktur.
- Nominal disimpan sebagai `String`, sehingga perhitungan statistik berisiko.
- Belum ada ringkasan pemasukan dan pengeluaran.
- Belum ada filter berdasarkan kategori atau rentang tanggal.
- Tema belum disimpan secara permanen.
- Belum ada konfirmasi sebelum transaksi dihapus.
- Belum ada unit test untuk repository atau ViewModel.
- Penggunaan `delay()` pada repository merupakan simulasi asynchronous, bukan kebutuhan produksi.
- Model belum menyimpan tanggal atau tipe transaksi secara terpisah.

## Perbandingan Singkat

Versi sebelumnya berfungsi sebagai dasar aplikasi catatan dengan penyimpanan lokal. Versi saat ini mengembangkannya menjadi aplikasi pencatatan keuangan yang lebih terstruktur, dengan:

- atribut nominal,
- kategori transaksi,
- format mata uang,
- variasi tema,
- validasi yang lebih jelas,
- pemisahan state, event, dan repository.

Fokus utama perkembangan versi ini adalah perubahan dari sekadar **aplikasi catatan** menjadi **aplikasi pencatatan keuangan harian**.

## Cara Menjalankan

1. Buka proyek menggunakan Android Studio.
2. Sinkronkan Gradle.
3. Pastikan Android SDK API 24 atau lebih tinggi tersedia.
4. Jalankan module `app` pada emulator atau perangkat Android.
5. Tambahkan transaksi melalui form yang tersedia.

## Konfigurasi Build

- `compileSdk`: 37
- `targetSdk`: 37
- `minSdk`: 24
- Java compatibility: 11
- Kotlin: 2.2.10
- Android Gradle Plugin: 9.5.3
- Compose BOM: 2026.02.01
