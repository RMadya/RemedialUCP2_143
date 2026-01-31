package com.remed.pamucp2.modeldata.entitas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity untuk data Buku dengan relasi ke Kategori
 */
@Entity(
    tableName = "buku",
    foreignKeys = [
        ForeignKey(
            entity = Kategori::class,
            parentColumns = ["id_kategori"],
            childColumns = ["id_kategori"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["id_kategori"])]
)
data class Buku(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_buku")
    val idBuku: Long = 0,
    
    @ColumnInfo(name = "judul_buku")
    val judulBuku: String,
    
    @ColumnInfo(name = "isbn")
    val isbn: String? = null,
    
    @ColumnInfo(name = "tahun_terbit")
    val tahunTerbit: Int? = null,
    
    @ColumnInfo(name = "penerbit")
    val penerbit: String? = null,
    
    @ColumnInfo(name = "jumlah_halaman")
    val jumlahHalaman: Int? = null,
    
    @ColumnInfo(name = "bahasa")
    val bahasa: String = "Indonesia",
    
    @ColumnInfo(name = "sinopsis")
    val sinopsis: String? = null,
    
    @ColumnInfo(name = "id_kategori")
    val idKategori: Long? = null,
    
    @ColumnInfo(name = "total_eksemplar")
    val totalEksemplar: Int = 0,
    
    @ColumnInfo(name = "eksemplar_tersedia")
    val eksemplarTersedia: Int = 0,
    
    // Soft Delete Fields
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false,
    
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null,
    
    // Audit Fields
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "created_by")
    val createdBy: String? = null,
    
    @ColumnInfo(name = "updated_by")
    val updatedBy: String? = null
)

/**
 * Data class untuk menampilkan buku dengan informasi lengkap
 */
data class BukuDenganDetail(
    val buku: Buku,
    val namaKategori: String? = null,
    val daftarPengarang: List<Pengarang> = emptyList(),
    val statusKetersediaan: String = "Tersedia"
)
