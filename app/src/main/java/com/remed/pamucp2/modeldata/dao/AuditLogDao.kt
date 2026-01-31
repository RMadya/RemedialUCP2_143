package com.remed.pamucp2.modeldata.dao

import androidx.room.*
import com.remed.pamucp2.modeldata.entitas.AuditLog
import com.remed.pamucp2.modeldata.entitas.JenisOperasi
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk AuditLog
 */
@Dao
interface AuditLogDao {
    
    @Query("SELECT * FROM audit_log ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLog>>
    
    @Query("SELECT * FROM audit_log WHERE nama_tabel = :tableName ORDER BY timestamp DESC")
    fun getLogsByTable(tableName: String): Flow<List<AuditLog>>
    
    @Query("SELECT * FROM audit_log WHERE id_record = :recordId AND nama_tabel = :tableName ORDER BY timestamp DESC")
    fun getLogsByRecord(recordId: Long, tableName: String): Flow<List<AuditLog>>
    
    @Query("SELECT * FROM audit_log WHERE jenis_operasi = :operationType ORDER BY timestamp DESC")
    fun getLogsByOperation(operationType: JenisOperasi): Flow<List<AuditLog>>
    
    @Query("SELECT * FROM audit_log WHERE user_id = :userId ORDER BY timestamp DESC")
    fun getLogsByUser(userId: String): Flow<List<AuditLog>>
    
    @Query("SELECT * FROM audit_log WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    fun getLogsByTimeRange(startTime: Long, endTime: Long): Flow<List<AuditLog>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLog): Long
    
    @Query("DELETE FROM audit_log WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOldLogs(beforeTimestamp: Long)
    
    @Query("SELECT COUNT(*) FROM audit_log")
    suspend fun getTotalLogs(): Int
    
    @Query("SELECT COUNT(*) FROM audit_log WHERE nama_tabel = :tableName")
    suspend fun getTotalLogsByTable(tableName: String): Int
}
