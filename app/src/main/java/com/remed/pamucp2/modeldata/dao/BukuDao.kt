package com.remed.pamucp2.modeldata.dao

import androidx.room.*
import com.remed.pamucp2.modeldata.entitas.Buku
import com.remed.pamucp2.modeldata.entitas.BukuDenganDetail
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi CRUD Buku
 */
@Dao
interface BukuDao {
    
    @Query("SELECT * FROM buku WHERE is_deleted = 0 ORDER BY judul_buku ASC")
    fun getAllBuku(): Flow<List<Buku>>
    
    @Query("SELECT * FROM buku WHERE id_buku = :id AND is_deleted = 0")
    suspend fun getBukuById(id: Long): Buku?
    
    @Query("SELECT * FROM buku WHERE id_buku = :id AND is_deleted = 0")
    fun getBukuByIdFlow(id: Long): Flow<Buku?>
    
    @Query("SELECT * FROM buku WHERE id_kategori = :kategoriId AND is_deleted = 0")
    fun getBukuByKategori(kategoriId: Long): Flow<List<Buku>>
    
    /**
     * Get buku by kategori dan semua sub-kategorinya (recursive)
     */
    @Query("""
        WITH RECURSIVE sub_kategori AS (
            SELECT id_kategori FROM kategori WHERE id_kategori = :kategoriId AND is_deleted = 0
            UNION ALL
            SELECT k.id_kategori FROM kategori k
            INNER JOIN sub_kategori sk ON k.id_parent_kategori = sk.id_kategori
            WHERE k.is_deleted = 0
        )
        SELECT b.* FROM buku b
        INNER JOIN sub_kategori sk ON b.id_kategori = sk.id_kategori
        WHERE b.is_deleted = 0
        ORDER BY b.judul_buku ASC
    """)
    fun getBukuByKategoriRecursive(kategoriId: Long): Flow<List<Buku>>
    
    @Query("SELECT * FROM buku WHERE id_kategori IS NULL AND is_deleted = 0")
    fun getBukuTanpaKategori(): Flow<List<Buku>>
    
    @Query("""
        SELECT * FROM buku 
        WHERE (judul_buku LIKE '%' || :query || '%' 
            OR isbn LIKE '%' || :query || '%'
            OR penerbit LIKE '%' || :query || '%')
        AND is_deleted = 0
        ORDER BY judul_buku ASC
    """)
    fun searchBuku(query: String): Flow<List<Buku>>
    
    @Query("""
        SELECT b.* FROM buku b
        INNER JOIN buku_pengarang bp ON b.id_buku = bp.id_buku
        WHERE bp.id_pengarang = :pengarangId AND b.is_deleted = 0
        ORDER BY b.judul_buku ASC
    """)
    fun getBukuByPengarang(pengarangId: Long): Flow<List<Buku>>
    
    @Query("SELECT * FROM buku WHERE eksemplar_tersedia > 0 AND is_deleted = 0")
    fun getBukuTersedia(): Flow<List<Buku>>
    
    @Query("SELECT * FROM buku WHERE eksemplar_tersedia = 0 AND total_eksemplar > 0 AND is_deleted = 0")
    fun getBukuHabisDipinjam(): Flow<List<Buku>>
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBuku(buku: Buku): Long
    
    @Update
    suspend fun updateBuku(buku: Buku)
    
    @Query("UPDATE buku SET is_deleted = 1, deleted_at = :timestamp WHERE id_buku = :id")
    suspend fun softDeleteBuku(id: Long, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun deleteBuku(buku: Buku)
    
    @Query("UPDATE buku SET is_deleted = 0, deleted_at = NULL WHERE id_buku = :id")
    suspend fun restoreBuku(id: Long)
    
    @Query("UPDATE buku SET total_eksemplar = total_eksemplar + 1, eksemplar_tersedia = eksemplar_tersedia + 1 WHERE id_buku = :idBuku")
    suspend fun incrementEksemplar(idBuku: Long)
    
    @Query("UPDATE buku SET total_eksemplar = total_eksemplar - 1, eksemplar_tersedia = eksemplar_tersedia - 1 WHERE id_buku = :idBuku AND total_eksemplar > 0")
    suspend fun decrementEksemplar(idBuku: Long)
    
    @Query("UPDATE buku SET eksemplar_tersedia = eksemplar_tersedia - 1 WHERE id_buku = :idBuku AND eksemplar_tersedia > 0")
    suspend fun decrementEksemplarTersedia(idBuku: Long)
    
    @Query("UPDATE buku SET eksemplar_tersedia = eksemplar_tersedia + 1 WHERE id_buku = :idBuku AND eksemplar_tersedia < total_eksemplar")
    suspend fun incrementEksemplarTersedia(idBuku: Long)
    
    @Query("SELECT COUNT(*) FROM buku WHERE is_deleted = 0")
    suspend fun getTotalBuku(): Int
    
    @Query("SELECT COUNT(*) FROM buku WHERE id_kategori = :kategoriId AND is_deleted = 0")
    suspend fun getTotalBukuByKategori(kategoriId: Long): Int
}
