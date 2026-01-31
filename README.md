# Sistem Manajemen Data Buku - README

## 📚 Deskripsi Proyek

Sistem Manajemen Data Buku adalah aplikasi Android berbasis Kotlin yang dirancang untuk mengatasi masalah redundansi dan ketidakefisienan pelacakan aset buku di perpustakaan universitas. Aplikasi ini mengimplementasikan database schema yang kompleks dengan fitur-fitur canggih seperti:

- 🌳 Struktur kategori hierarkis dengan unlimited depth
- 🔄 Relasi many-to-many antara buku dan pengarang
- 📦 Tracking eksemplar fisik buku dengan ID unik
- 🔒 Validasi input yang ketat
- 🔁 Transaction management dengan rollback otomatis
- 📝 Audit logging untuk semua perubahan data
- 🗑️ Soft delete untuk data recovery

## 🏗️ Arsitektur

Aplikasi menggunakan **MVVM (Model-View-ViewModel)** architecture dengan komponen:

- **Model**: Room Database entities dan DAOs
- **Repository**: Business logic dan data operations
- **ViewModel**: UI logic dan state management
- **View**: Activities dan RecyclerView Adapters

## 🛠️ Teknologi Stack

- **Language**: Kotlin
- **Database**: Room Database 2.6.1
- **Async**: Kotlin Coroutines 1.7.3 + Flow
- **UI**: Material Design 3
- **Architecture**: MVVM + Repository Pattern
- **DI**: Manual dependency injection
- **JSON**: Gson 2.10.1

## 📁 Struktur Proyek

```
com.remed.pamucp2/
├── modeldata/
│   ├── entitas/          # Room entities
│   ├── dao/              # Data Access Objects
│   ├── AppDatabase.kt    # Room database instance
│   └── Converters.kt     # Type converters
├── repository/           # Business logic layer
├── viewmodel/            # ViewModel layer
├── view/                 # UI layer (Activities & Adapters)
└── util/                 # Utility classes (Validation)
```

## 🚀 Fitur Utama

### 1. Kategori Hierarkis
- Unlimited depth untuk sub-kategori
- Recursive query menggunakan SQL WITH RECURSIVE
- Deteksi cyclic reference otomatis
- Path breadcrumb navigation

### 2. Relasi Many-to-Many
- Satu buku bisa memiliki banyak pengarang
- Satu pengarang bisa menulis banyak buku
- Junction table dengan urutan pengarang

### 3. Tracking Eksemplar Fisik
- Setiap buku memiliki banyak eksemplar dengan kode unik
- Status: Tersedia, Dipinjam, Dalam Perbaikan, Hilang, Rusak
- Kondisi fisik: Sangat Baik, Baik, Cukup, Buruk

### 4. Validasi Input
- Validasi berdasarkan tipe data
- ISBN validation (10 atau 13 digit)
- Tahun terbit validation
- Kode eksemplar validation (alphanumeric + dash/underscore)

### 5. Transaction Management
- Database transaction untuk operasi kompleks
- Automatic rollback jika ada buku dipinjam
- Opsi dinamis: hapus buku atau pindah ke "Tanpa Kategori"

### 6. Audit Logging
- Rekaman semua perubahan data (INSERT, UPDATE, DELETE)
- Before/after state dalam JSON format
- User tracking dan timestamp

### 7. Soft Delete
- Data tidak dihapus permanen
- Bisa di-restore jika diperlukan
- Audit trail lengkap

## 📦 Dependencies

```kotlin
// Room Database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

// ViewModel and LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")

// Material Design
implementation("com.google.android.material:material:1.11.0")

// Gson
implementation("com.google.code.gson:gson:2.10.1")
```

## 🎨 UI Components

- Material Toolbar dengan SearchBar
- RecyclerView dengan ViewHolder pattern
- MaterialCardView untuk item list
- FloatingActionButton untuk add action
- Filter Chips untuk kategori
- Empty state dengan ilustrasi
- Popup menu untuk edit/delete

## 📝 Standardisasi

### Dimens.xml
Semua dimensi UI menggunakan standardisasi dari `dimens.xml`:
- Spacing: tiny (4dp) → xxlarge (48dp)
- Text size: tiny (10sp) → headline (32sp)
- Card corner radius: 12dp
- Button height: 48dp

### Strings.xml
Semua text dalam Bahasa Indonesia dengan naming convention yang jelas.

## 🔧 Setup & Installation

1. Clone repository
2. Open project di Android Studio
3. Sync Gradle
4. Run aplikasi

Database akan otomatis dibuat saat aplikasi pertama kali dijalankan.

## 💡 Contoh Penggunaan

### Menambah Buku dengan Pengarang

```kotlin
val buku = Buku(
    judulBuku = "Pemrograman Android dengan Kotlin",
    isbn = "9781234567890",
    tahunTerbit = 2024,
    penerbit = "Penerbit Teknologi",
    idKategori = 1
)

viewModel.insertBuku(buku, listOf(pengarangId1, pengarangId2)) { result ->
    result.onSuccess { id ->
        Toast.makeText(this, "Buku berhasil ditambahkan", Toast.LENGTH_SHORT).show()
    }.onFailure { error ->
        Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
    }
}
```

### Menghapus Kategori dengan Transaction

```kotlin
viewModel.deleteKategori(
    kategoriId = 1,
    hapusBuku = false  // false = pindah ke tanpa kategori, true = hapus buku
) { result ->
    result.onSuccess { message ->
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }.onFailure { error ->
        // Error jika ada buku dipinjam (rollback otomatis)
        Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
    }
}
```

## 🧪 Testing

Fitur yang perlu ditest:
- ✅ Validasi input untuk semua field
- ✅ Cyclic reference detection
- ✅ Transaction rollback saat buku dipinjam
- ✅ Recursive query untuk kategori
- ✅ Soft delete dan restore
- ✅ Audit log recording

## 📄 Lisensi

Project ini dibuat untuk keperluan akademik (Remedial UCP 2).

## 👨‍💻 Pengembangan Selanjutnya

Fitur yang bisa ditambahkan:
- [ ] Modul peminjaman buku
- [ ] Dashboard statistik
- [ ] Laporan dan export data
- [ ] Notifikasi jatuh tempo
- [ ] Barcode scanner untuk eksemplar
- [ ] Sync dengan server backend
- [ ] User authentication dan authorization
- [ ] Advanced search dengan filter
- [ ] Pagination untuk data besar

## 📞 Support

Untuk pertanyaan atau issue, silakan buat issue di repository ini.

---

**Dibuat dengan ❤️ menggunakan Kotlin & Material Design**
