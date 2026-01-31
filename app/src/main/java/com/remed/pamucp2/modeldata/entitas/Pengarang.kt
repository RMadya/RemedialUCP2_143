package com.remed.pamucp2.modeldata.entitas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import java.util.Date

/**
 * Entity untuk data Pengarang dengan soft delete
 */
@Entity(tableName = "pengarang")
data class Pengarang(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_pengarang")
    val idPengarang: Long = 0,
    
    @ColumnInfo(name = "nama_pengarang")
    val namaPengarang: String,
    
    @ColumnInfo(name = "biografi")
    val biografi: String? = null,
    
    @ColumnInfo(name = "negara_asal")
    val negaraAsal: String? = null,
    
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
