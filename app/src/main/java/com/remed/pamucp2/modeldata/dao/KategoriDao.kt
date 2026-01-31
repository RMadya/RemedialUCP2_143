package com.remed.pamucp2.modeldata.dao

import androidx.room.*
import com.remed.pamucp2.modeldata.entitas.Kategori
import com.remed.pamucp2.modeldata.entitas.KategoriDenganHierarki
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi CRUD Kategori dengan recursive query
 */
@Dao
interface KategoriDao {
    
    @Query("SELECT * FROM kategori WHERE is_deleted = 0 ORDER BY nama_kategori ASC")
    fun getAllKategori(): Flow<List<Kategori>>
    
    @Query("SELECT * FROM kategori WHERE id_kategori = :id AND is_deleted = 0")
    suspend fun getKategoriById(id: Long): Kategori?
    
    @Query("SELECT * FROM kategori WHERE id_kategori = :id AND is_deleted = 0")
    fun getKategoriByIdFlow(id: Long): Flow<Kategori?>
    
    @Query("SELECT * FROM kategori WHERE id_parent_kategori IS NULL AND is_deleted = 0 ORDER BY nama_kategori ASC")
    fun getKategoriRoot(): Flow<List<Kategori>>
    
    @Query("SELECT * FROM kategori WHERE id_parent_kategori = :parentId AND is_deleted = 0 ORDER BY nama_kategori ASC")
    fun getSubKategori(parentId: Long): Flow<List<Kategori>>
    
    @Query("SELECT * FROM kategori WHERE id_parent_kategori = :parentId AND is_deleted = 0")
    suspend fun getSubKategoriList(parentId: Long): List<Kategori>
    
    /**
     * Recursive query untuk mendapatkan semua sub-kategori
     * Menggunakan WITH RECURSIVE untuk traversal hierarki
     */
    @Query("""
        WITH RECURSIVE sub_kategori AS (
            SELECT * FROM kategori WHERE id_kategori = :parentId AND is_deleted = 0
            UNION ALL
            SELECT k.* FROM kategori k
            INNER JOIN sub_kategori sk ON k.id_parent_kategori = sk.id_kategori
            WHERE k.is_deleted = 0
        )
        SELECT * FROM sub_kategori
    """)
    suspend fun getAllSubKategoriRecursive(parentId: Long): List<Kategori>
    
    /**
     * Query untuk mendapatkan path hierarki kategori
     */
    @Query("""
        WITH RECURSIVE kategori_path AS (
            SELECT id_kategori, nama_kategori, id_parent_kategori, 
                   nama_kategori as path, 0 as level
            FROM kategori 
            WHERE id_kategori = :kategoriId AND is_deleted = 0
            UNION ALL
            SELECT k.id_kategori, k.nama_kategori, k.id_parent_kategori,
                   k.nama_kategori || ' > ' || kp.path as path,
                   kp.level + 1 as level
            FROM kategori k
            INNER JOIN kategori_path kp ON k.id_kategori = kp.id_parent_kategori
            WHERE k.is_deleted = 0
        )
        SELECT path FROM kategori_path ORDER BY level DESC LIMIT 1
    """)
    suspend fun getKategoriPath(kategoriId: Long): String?
    
    /**
     * Cek apakah kategori memiliki sub-kategori
     */
    @Query("SELECT COUNT(*) FROM kategori WHERE id_parent_kategori = :parentId AND is_deleted = 0")
    suspend fun hasSubKategori(parentId: Long): Int
    
    /**
     * Cek apakah kategori memiliki buku
     */
    @Query("SELECT COUNT(*) FROM buku WHERE id_kategori = :kategoriId AND is_deleted = 0")
    suspend fun hasBuku(kategoriId: Long): Int
    
    /**
     * Cek cyclic reference - pastikan parent tidak ada di dalam sub-kategori
     */
    @Query("""
        WITH RECURSIVE sub_kategori AS (
            SELECT id_kategori FROM kategori WHERE id_kategori = :kategoriId AND is_deleted = 0
            UNION ALL
            SELECT k.id_kategori FROM kategori k
            INNER JOIN sub_kategori sk ON k.id_parent_kategori = sk.id_kategori
            WHERE k.is_deleted = 0
        )
        SELECT COUNT(*) FROM sub_kategori WHERE id_kategori = :newParentId
    """)
    suspend fun checkCyclicReference(kategoriId: Long, newParentId: Long): Int
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertKategori(kategori: Kategori): Long
    
    @Update
    suspend fun updateKategori(kategori: Kategori)
    
    @Query("UPDATE kategori SET is_deleted = 1, deleted_at = :timestamp WHERE id_kategori = :id")
    suspend fun softDeleteKategori(id: Long, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun deleteKategori(kategori: Kategori)
    
    @Query("UPDATE kategori SET is_deleted = 0, deleted_at = NULL WHERE id_kategori = :id")
    suspend fun restoreKategori(id: Long)
    
    @Query("UPDATE buku SET id_kategori = NULL WHERE id_kategori = :kategoriId")
    suspend fun setBukuTanpaKategori(kategoriId: Long)
    
    @Query("SELECT COUNT(*) FROM kategori WHERE is_deleted = 0")
    suspend fun getTotalKategori(): Int
}
