package com.remed.pamucp2.modeldata.entitas

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.ColumnInfo

/**
 * Junction table untuk relasi many-to-many antara Buku dan Pengarang
 * Satu buku bisa ditulis oleh banyak pengarang
 * Satu pengarang bisa menulis banyak buku
 */
@Entity(
    tableName = "buku_pengarang",
    primaryKeys = ["id_buku", "id_pengarang"],
    foreignKeys = [
        ForeignKey(
            entity = Buku::class,
            parentColumns = ["id_buku"],
            childColumns = ["id_buku"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Pengarang::class,
            parentColumns = ["id_pengarang"],
            childColumns = ["id_pengarang"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id_buku"]),
        Index(value = ["id_pengarang"])
    ]
)
data class BukuPengarang(
    @ColumnInfo(name = "id_buku")
    val idBuku: Long,
    
    @ColumnInfo(name = "id_pengarang")
    val idPengarang: Long,
    
    @ColumnInfo(name = "urutan_pengarang")
    val urutanPengarang: Int = 1,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
