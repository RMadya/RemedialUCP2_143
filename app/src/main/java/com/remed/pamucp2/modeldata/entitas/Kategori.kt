package com.remed.pamucp2.modeldata.entitas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity untuk Kategori dengan struktur hierarkis (self-referencing)
 * Mendukung unlimited depth untuk sub-kategori
 */
@Entity(
    tableName = "kategori",
    foreignKeys = [
        ForeignKey(
            entity = Kategori::class,
            parentColumns = ["id_kategori"],
            childColumns = ["id_parent_kategori"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["id_parent_kategori"])]
)
data class Kategori(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_kategori")
    val idKategori: Long = 0,
    
    @ColumnInfo(name = "nama_kategori")
    val namaKategori: String,
    
    @ColumnInfo(name = "deskripsi")
    val deskripsi: String? = null,
    
    @ColumnInfo(name = "id_parent_kategori")
    val idParentKategori: Long? = null,
    
    @ColumnInfo(name = "level_hierarki")
    val levelHierarki: Int = 0,
    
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
 * Data class untuk menampilkan kategori dengan informasi hierarki
 */
data class KategoriDenganHierarki(
    val kategori: Kategori,
    val namaParent: String? = null,
    val jumlahSubKategori: Int = 0,
    val jumlahBuku: Int = 0,
    val pathHierarki: String = ""
)
