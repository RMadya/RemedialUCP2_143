package com.remed.pamucp2.modeldata.dao

import androidx.room.*
import com.remed.pamucp2.modeldata.entitas.EksemplarBuku
import com.remed.pamucp2.modeldata.entitas.StatusEksemplar
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi CRUD EksemplarBuku
 */
@Dao
interface EksemplarBukuDao {
    
    @Query("SELECT * FROM eksemplar_buku WHERE is_deleted = 0 ORDER BY kode_eksemplar ASC")
    fun getAllEksemplar(): Flow<List<EksemplarBuku>>
    
    @Query("SELECT * FROM eksemplar_buku WHERE id_eksemplar = :id AND is_deleted = 0")
    suspend fun getEksemplarById(id: Long): EksemplarBuku?
    
    @Query("SELECT * FROM eksemplar_buku WHERE kode_eksemplar = :kode AND is_deleted = 0")
    suspend fun getEksemplarByKode(kode: String): EksemplarBuku?
    
    @Query("SELECT * FROM eksemplar_buku WHERE id_buku = :idBuku AND is_deleted = 0 ORDER BY kode_eksemplar ASC")
    fun getEksemplarByBuku(idBuku: Long): Flow<List<EksemplarBuku>>
    
    @Query("SELECT * FROM eksemplar_buku WHERE id_buku = :idBuku AND status_eksemplar = :status AND is_deleted = 0")
    fun getEksemplarByStatus(idBuku: Long, status: StatusEksemplar): Flow<List<EksemplarBuku>>
    
    @Query("SELECT * FROM eksemplar_buku WHERE status_eksemplar = 'TERSEDIA' AND is_deleted = 0")
    fun getEksemplarTersedia(): Flow<List<EksemplarBuku>>
    
    @Query("SELECT * FROM eksemplar_buku WHERE status_eksemplar = 'DIPINJAM' AND is_deleted = 0")
    fun getEksemplarDipinjam(): Flow<List<EksemplarBuku>>
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEksemplar(eksemplar: EksemplarBuku): Long
    
    @Update
    suspend fun updateEksemplar(eksemplar: EksemplarBuku)
    
    @Query("UPDATE eksemplar_buku SET status_eksemplar = :status, updated_at = :timestamp WHERE id_eksemplar = :id")
    suspend fun updateStatusEksemplar(id: Long, status: StatusEksemplar, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE eksemplar_buku SET is_deleted = 1, deleted_at = :timestamp WHERE id_eksemplar = :id")
    suspend fun softDeleteEksemplar(id: Long, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun deleteEksemplar(eksemplar: EksemplarBuku)
    
    @Query("SELECT COUNT(*) FROM eksemplar_buku WHERE id_buku = :idBuku AND is_deleted = 0")
    suspend fun countEksemplarBuku(idBuku: Long): Int
    
    @Query("SELECT COUNT(*) FROM eksemplar_buku WHERE id_buku = :idBuku AND status_eksemplar = 'TERSEDIA' AND is_deleted = 0")
    suspend fun countEksemplarTersedia(idBuku: Long): Int
    
    @Query("SELECT COUNT(*) FROM eksemplar_buku WHERE id_buku = :idBuku AND status_eksemplar = 'DIPINJAM' AND is_deleted = 0")
    suspend fun countEksemplarDipinjam(idBuku: Long): Int
}
