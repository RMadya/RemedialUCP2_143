package com.remed.pamucp2.util

/**
 * Utility class untuk validasi input berdasarkan tipe data
 */
object ValidasiInput {
    
    /**
     * Result class untuk validasi
     */
    data class HasilValidasi(
        val isValid: Boolean,
        val pesanError: String? = null
    )
    
    /**
     * Validasi string tidak boleh kosong
     */
    fun validasiStringTidakKosong(value: String?, namaField: String): HasilValidasi {
        return when {
            value.isNullOrBlank() -> HasilValidasi(false, "$namaField tidak boleh kosong")
            value.trim().isEmpty() -> HasilValidasi(false, "$namaField tidak boleh hanya berisi spasi")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi panjang string
     */
    fun validasiPanjangString(
        value: String?,
        namaField: String,
        minLength: Int? = null,
        maxLength: Int? = null
    ): HasilValidasi {
        if (value == null) return HasilValidasi(false, "$namaField tidak boleh null")
        
        return when {
            minLength != null && value.length < minLength -> 
                HasilValidasi(false, "$namaField minimal $minLength karakter")
            maxLength != null && value.length > maxLength -> 
                HasilValidasi(false, "$namaField maksimal $maxLength karakter")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi angka positif
     */
    fun validasiAngkaPositif(value: Int?, namaField: String): HasilValidasi {
        return when {
            value == null -> HasilValidasi(false, "$namaField tidak boleh kosong")
            value < 0 -> HasilValidasi(false, "$namaField harus berupa angka positif")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi angka dalam range
     */
    fun validasiAngkaRange(
        value: Int?,
        namaField: String,
        min: Int? = null,
        max: Int? = null
    ): HasilValidasi {
        if (value == null) return HasilValidasi(false, "$namaField tidak boleh kosong")
        
        return when {
            min != null && value < min -> 
                HasilValidasi(false, "$namaField minimal $min")
            max != null && value > max -> 
                HasilValidasi(false, "$namaField maksimal $max")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi tahun terbit
     */
    fun validasiTahunTerbit(tahun: Int?): HasilValidasi {
        if (tahun == null) return HasilValidasi(true) // Optional field
        
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return when {
            tahun < 1000 -> HasilValidasi(false, "Tahun terbit tidak valid")
            tahun > currentYear -> HasilValidasi(false, "Tahun terbit tidak boleh melebihi tahun sekarang")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi ISBN
     */
    fun validasiISBN(isbn: String?): HasilValidasi {
        if (isbn.isNullOrBlank()) return HasilValidasi(true) // Optional field
        
        val cleanISBN = isbn.replace("-", "").replace(" ", "")
        return when {
            cleanISBN.length != 10 && cleanISBN.length != 13 -> 
                HasilValidasi(false, "ISBN harus 10 atau 13 digit")
            !cleanISBN.all { it.isDigit() || it == 'X' } -> 
                HasilValidasi(false, "ISBN hanya boleh berisi angka")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi jumlah halaman
     */
    fun validasiJumlahHalaman(jumlah: Int?): HasilValidasi {
        if (jumlah == null) return HasilValidasi(true) // Optional field
        
        return when {
            jumlah <= 0 -> HasilValidasi(false, "Jumlah halaman harus lebih dari 0")
            jumlah > 10000 -> HasilValidasi(false, "Jumlah halaman terlalu besar")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi harga
     */
    fun validasiHarga(harga: Double?): HasilValidasi {
        if (harga == null) return HasilValidasi(true) // Optional field
        
        return when {
            harga < 0 -> HasilValidasi(false, "Harga tidak boleh negatif")
            harga > 1_000_000_000 -> HasilValidasi(false, "Harga terlalu besar")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi kode eksemplar
     */
    fun validasiKodeEksemplar(kode: String?): HasilValidasi {
        if (kode.isNullOrBlank()) return HasilValidasi(false, "Kode eksemplar tidak boleh kosong")
        
        return when {
            kode.length < 3 -> HasilValidasi(false, "Kode eksemplar minimal 3 karakter")
            kode.length > 50 -> HasilValidasi(false, "Kode eksemplar maksimal 50 karakter")
            !kode.matches(Regex("^[A-Za-z0-9-_]+$")) -> 
                HasilValidasi(false, "Kode eksemplar hanya boleh berisi huruf, angka, dash, dan underscore")
            else -> HasilValidasi(true)
        }
    }
    
    /**
     * Validasi nama kategori
     */
    fun validasiNamaKategori(nama: String?): HasilValidasi {
        val validasiKosong = validasiStringTidakKosong(nama, "Nama kategori")
        if (!validasiKosong.isValid) return validasiKosong
        
        return validasiPanjangString(nama, "Nama kategori", 2, 100)
    }
    
    /**
     * Validasi nama pengarang
     */
    fun validasiNamaPengarang(nama: String?): HasilValidasi {
        val validasiKosong = validasiStringTidakKosong(nama, "Nama pengarang")
        if (!validasiKosong.isValid) return validasiKosong
        
        return validasiPanjangString(nama, "Nama pengarang", 2, 200)
    }
    
    /**
     * Validasi judul buku
     */
    fun validasiJudulBuku(judul: String?): HasilValidasi {
        val validasiKosong = validasiStringTidakKosong(judul, "Judul buku")
        if (!validasiKosong.isValid) return validasiKosong
        
        return validasiPanjangString(judul, "Judul buku", 1, 500)
    }
}
