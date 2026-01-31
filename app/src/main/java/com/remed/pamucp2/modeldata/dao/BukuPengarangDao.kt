package com.remed.pamucp2.modeldata.dao

import androidx.room.*
import com.remed.pamucp2.modeldata.entitas.BukuPengarang
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk junction table BukuPengarang
 */
@Dao
interface BukuPengarangDao {
    
    @Query("SELECT * FROM buku_pengarang WHERE id_buku = :idBuku ORDER BY urutan_pengarang ASC")
    fun getRelasiBuku(idBuku: Long): Flow<List<BukuPengarang>>
    
    @Query("SELECT * FROM buku_pengarang WHERE id_pengarang = :idPengarang")
    fun getRelasiPengarang(idPengarang: Long): Flow<List<BukuPengarang>>
    
    @Query("SELECT * FROM buku_pengarang WHERE id_buku = :idBuku AND id_pengarang = :idPengarang")
    suspend fun getRelasi(idBuku: Long, idPengarang: Long): BukuPengarang?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelasi(bukuPengarang: BukuPengarang)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelasiList(bukuPengarangList: List<BukuPengarang>)
    
    @Delete
    suspend fun deleteRelasi(bukuPengarang: BukuPengarang)
    
    @Query("DELETE FROM buku_pengarang WHERE id_buku = :idBuku")
    suspend fun deleteRelasiBuku(idBuku: Long)
    
    @Query("DELETE FROM buku_pengarang WHERE id_pengarang = :idPengarang")
    suspend fun deleteRelasiPengarang(idPengarang: Long)
    
    @Query("DELETE FROM buku_pengarang WHERE id_buku = :idBuku AND id_pengarang = :idPengarang")
    suspend fun deleteRelasiSpesifik(idBuku: Long, idPengarang: Long)
    
    @Query("SELECT COUNT(*) FROM buku_pengarang WHERE id_buku = :idBuku")
    suspend fun countPengarangBuku(idBuku: Long): Int
    
    @Query("SELECT COUNT(*) FROM buku_pengarang WHERE id_pengarang = :idPengarang")
    suspend fun countBukuPengarang(idPengarang: Long): Int
}
