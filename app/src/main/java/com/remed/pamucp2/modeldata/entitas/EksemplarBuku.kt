package com.remed.pamucp2.modeldata.entitas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity untuk tracking eksemplar fisik buku
 * Setiap eksemplar memiliki ID unik dan status ketersediaan
 */
@Entity(
    tableName = "eksemplar_buku",
    foreignKeys = [
        ForeignKey(
            entity = Buku::class,
            parentColumns = ["id_buku"],
            childColumns = ["id_buku"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id_buku"]),
        Index(value = ["kode_eksemplar"], unique = true)
    ]
)
data class EksemplarBuku(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_eksemplar")
    val idEksemplar: Long = 0,
    
    @ColumnInfo(name = "id_buku")
    val idBuku: Long,
    
    @ColumnInfo(name = "kode_eksemplar")
    val kodeEksemplar: String,
    
    @ColumnInfo(name = "status_eksemplar")
    val statusEksemplar: StatusEksemplar = StatusEksemplar.TERSEDIA,
    
    @ColumnInfo(name = "kondisi_fisik")
    val kondisiFisik: KondisiFisik = KondisiFisik.BAIK,
    
    @ColumnInfo(name = "lokasi_rak")
    val lokasiRak: String? = null,
    
    @ColumnInfo(name = "tanggal_akuisisi")
    val tanggalAkuisisi: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "harga_akuisisi")
    val hargaAkuisisi: Double? = null,
    
    // Soft Delete Fields
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false,
    
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null,
    
    // Audit Fields
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Enum untuk status ketersediaan eksemplar
 */
enum class StatusEksemplar {
    TERSEDIA,
    DIPINJAM,
    DALAM_PERBAIKAN,
    HILANG,
    RUSAK
}

/**
 * Enum untuk kondisi fisik eksemplar
 */
enum class KondisiFisik {
    SANGAT_BAIK,
    BAIK,
    CUKUP,
    BURUK
}
