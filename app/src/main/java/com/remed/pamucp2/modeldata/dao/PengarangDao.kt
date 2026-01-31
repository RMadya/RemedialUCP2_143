package com.remed.pamucp2.modeldata.dao

import androidx.room.*
import com.remed.pamucp2.modeldata.entitas.Pengarang
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi CRUD Pengarang
 */
@Dao
interface PengarangDao {
    
    @Query("SELECT * FROM pengarang WHERE is_deleted = 0 ORDER BY nama_pengarang ASC")
    fun getAllPengarang(): Flow<List<Pengarang>>
    
    @Query("SELECT * FROM pengarang WHERE id_pengarang = :id AND is_deleted = 0")
    suspend fun getPengarangById(id: Long): Pengarang?
    
    @Query("SELECT * FROM pengarang WHERE id_pengarang = :id AND is_deleted = 0")
    fun getPengarangByIdFlow(id: Long): Flow<Pengarang?>
    
    @Query("""
        SELECT p.* FROM pengarang p
        INNER JOIN buku_pengarang bp ON p.id_pengarang = bp.id_pengarang
        WHERE bp.id_buku = :idBuku AND p.is_deleted = 0
        ORDER BY bp.urutan_pengarang ASC
    """)
    fun getPengarangByBukuId(idBuku: Long): Flow<List<Pengarang>>
    
    @Query("SELECT * FROM pengarang WHERE nama_pengarang LIKE '%' || :query || '%' AND is_deleted = 0")
    fun searchPengarang(query: String): Flow<List<Pengarang>>
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPengarang(pengarang: Pengarang): Long
    
    @Update
    suspend fun updatePengarang(pengarang: Pengarang)
    
    @Query("UPDATE pengarang SET is_deleted = 1, deleted_at = :timestamp WHERE id_pengarang = :id")
    suspend fun softDeletePengarang(id: Long, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun deletePengarang(pengarang: Pengarang)
    
    @Query("UPDATE pengarang SET is_deleted = 0, deleted_at = NULL WHERE id_pengarang = :id")
    suspend fun restorePengarang(id: Long)
    
    @Query("SELECT COUNT(*) FROM pengarang WHERE is_deleted = 0")
    suspend fun getTotalPengarang(): Int
}
