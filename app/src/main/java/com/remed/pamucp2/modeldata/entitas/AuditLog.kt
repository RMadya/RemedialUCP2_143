package com.remed.pamucp2.modeldata.entitas

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

/**
 * Entity untuk Audit Log
 * Menyimpan rekaman perubahan data (before/after)
 */
@Entity(tableName = "audit_log")
data class AuditLog(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_log")
    val idLog: Long = 0,
    
    @ColumnInfo(name = "nama_tabel")
    val namaTabel: String,
    
    @ColumnInfo(name = "id_record")
    val idRecord: Long,
    
    @ColumnInfo(name = "jenis_operasi")
    val jenisOperasi: JenisOperasi,
    
    @ColumnInfo(name = "data_sebelum")
    val dataSebelum: String? = null,
    
    @ColumnInfo(name = "data_sesudah")
    val dataSesudah: String? = null,
    
    @ColumnInfo(name = "user_id")
    val userId: String? = null,
    
    @ColumnInfo(name = "username")
    val username: String? = null,
    
    @ColumnInfo(name = "ip_address")
    val ipAddress: String? = null,
    
    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "keterangan")
    val keterangan: String? = null
)

/**
 * Enum untuk jenis operasi audit
 */
enum class JenisOperasi {
    INSERT,
    UPDATE,
    DELETE,
    SOFT_DELETE,
    RESTORE
}
