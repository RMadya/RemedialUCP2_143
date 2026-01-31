package com.remed.pamucp2.repository

import androidx.room.withTransaction
import com.remed.pamucp2.modeldata.AppDatabase
import com.remed.pamucp2.modeldata.dao.*
import com.remed.pamucp2.modeldata.entitas.*
import com.remed.pamucp2.util.ValidasiInput
import kotlinx.coroutines.flow.Flow
import com.google.gson.Gson

/**
 * Repository untuk operasi Buku dengan relasi many-to-many ke Pengarang
 */
class BukuRepository(
    private val bukuDao: BukuDao,
    private val pengarangDao: PengarangDao,
    private val bukuPengarangDao: BukuPengarangDao,
    private val eksemplarBukuDao: EksemplarBukuDao,
    private val auditLogDao: AuditLogDao,
    private val database: AppDatabase
) {
    
    private val gson = Gson()
    
    // Flow untuk observasi data
    val allBuku: Flow<List<Buku>> = bukuDao.getAllBuku()
    
    fun getBukuById(id: Long): Flow<Buku?> {
        return bukuDao.getBukuByIdFlow(id)
    }
    
    fun getBukuByKategori(kategoriId: Long): Flow<List<Buku>> {
        return bukuDao.getBukuByKategori(kategoriId)
    }
    
    fun getBukuByKategoriRecursive(kategoriId: Long): Flow<List<Buku>> {
        return bukuDao.getBukuByKategoriRecursive(kategoriId)
    }
    
    fun getBukuTanpaKategori(): Flow<List<Buku>> {
        return bukuDao.getBukuTanpaKategori()
    }
    
    fun searchBuku(query: String): Flow<List<Buku>> {
        return bukuDao.searchBuku(query)
    }
    
    fun getBukuByPengarang(pengarangId: Long): Flow<List<Buku>> {
        return bukuDao.getBukuByPengarang(pengarangId)
    }
    
    fun getBukuTersedia(): Flow<List<Buku>> {
        return bukuDao.getBukuTersedia()
    }
    
    /**
     * Insert buku dengan pengarang (transaction)
     */
    suspend fun insertBukuWithPengarang(
        buku: Buku,
        pengarangIds: List<Long>,
        userId: String? = null
    ): Result<Long> {
        return try {
            database.withTransaction {
                // Validasi input
                val validasiJudul = ValidasiInput.validasiJudulBuku(buku.judulBuku)
                if (!validasiJudul.isValid) {
                    throw Exception(validasiJudul.pesanError)
                }
                
                val validasiISBN = ValidasiInput.validasiISBN(buku.isbn)
                if (!validasiISBN.isValid) {
                    throw Exception(validasiISBN.pesanError)
                }
                
                val validasiTahun = ValidasiInput.validasiTahunTerbit(buku.tahunTerbit)
                if (!validasiTahun.isValid) {
                    throw Exception(validasiTahun.pesanError)
                }
                
                val validasiHalaman = ValidasiInput.validasiJumlahHalaman(buku.jumlahHalaman)
                if (!validasiHalaman.isValid) {
                    throw Exception(validasiHalaman.pesanError)
                }
                
                // Validasi minimal 1 pengarang
                if (pengarangIds.isEmpty()) {
                    throw Exception("Buku harus memiliki minimal 1 pengarang")
                }
                
                // Insert buku
                val bukuId = bukuDao.insertBuku(buku)
                
                // Insert relasi buku-pengarang
                pengarangIds.forEachIndexed { index, pengarangId ->
                    val relasi = BukuPengarang(
                        idBuku = bukuId,
                        idPengarang = pengarangId,
                        urutanPengarang = index + 1
                    )
                    bukuPengarangDao.insertRelasi(relasi)
                }
                
                // Audit log
                val auditLog = AuditLog(
                    namaTabel = "buku",
                    idRecord = bukuId,
                    jenisOperasi = JenisOperasi.INSERT,
                    dataSebelum = null,
                    dataSesudah = gson.toJson(buku.copy(idBuku = bukuId)),
                    userId = userId,
                    keterangan = "Buku baru ditambahkan: ${buku.judulBuku}"
                )
                auditLogDao.insertLog(auditLog)
                
                bukuId
            }
            
            Result.success(database.withTransaction { 
                val id = bukuDao.insertBuku(buku)
                id
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update buku dengan validasi
     */
    suspend fun updateBuku(
        buku: Buku,
        userId: String? = null
    ): Result<Unit> {
        return try {
            // Validasi input
            val validasiJudul = ValidasiInput.validasiJudulBuku(buku.judulBuku)
            if (!validasiJudul.isValid) {
                return Result.failure(Exception(validasiJudul.pesanError))
            }
            
            // Get data lama untuk audit
            val dataLama = bukuDao.getBukuById(buku.idBuku)
            
            // Update buku
            val updatedBuku = buku.copy(updatedAt = System.currentTimeMillis())
            bukuDao.updateBuku(updatedBuku)
            
            // Audit log
            val auditLog = AuditLog(
                namaTabel = "buku",
                idRecord = buku.idBuku,
                jenisOperasi = JenisOperasi.UPDATE,
                dataSebelum = gson.toJson(dataLama),
                dataSesudah = gson.toJson(updatedBuku),
                userId = userId,
                keterangan = "Buku diupdate: ${buku.judulBuku}"
            )
            auditLogDao.insertLog(auditLog)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update pengarang buku (transaction)
     */
    suspend fun updatePengarangBuku(
        bukuId: Long,
        pengarangIds: List<Long>,
        userId: String? = null
    ): Result<Unit> {
        return try {
            database.withTransaction {
                // Validasi minimal 1 pengarang
                if (pengarangIds.isEmpty()) {
                    throw Exception("Buku harus memiliki minimal 1 pengarang")
                }
                
                // Hapus relasi lama
                bukuPengarangDao.deleteRelasiBuku(bukuId)
                
                // Insert relasi baru
                pengarangIds.forEachIndexed { index, pengarangId ->
                    val relasi = BukuPengarang(
                        idBuku = bukuId,
                        idPengarang = pengarangId,
                        urutanPengarang = index + 1
                    )
                    bukuPengarangDao.insertRelasi(relasi)
                }
                
                // Audit log
                val auditLog = AuditLog(
                    namaTabel = "buku_pengarang",
                    idRecord = bukuId,
                    jenisOperasi = JenisOperasi.UPDATE,
                    dataSebelum = null,
                    dataSesudah = gson.toJson(pengarangIds),
                    userId = userId,
                    keterangan = "Pengarang buku diupdate"
                )
                auditLogDao.insertLog(auditLog)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Soft delete buku
     */
    suspend fun softDeleteBuku(
        id: Long,
        userId: String? = null
    ): Result<Unit> {
        return try {
            // Get data untuk audit
            val buku = bukuDao.getBukuById(id)
                ?: return Result.failure(Exception("Buku tidak ditemukan"))
            
            // Soft delete
            val timestamp = System.currentTimeMillis()
            bukuDao.softDeleteBuku(id, timestamp)
            
            // Audit log
            val auditLog = AuditLog(
                namaTabel = "buku",
                idRecord = id,
                jenisOperasi = JenisOperasi.SOFT_DELETE,
                dataSebelum = gson.toJson(buku),
                dataSesudah = gson.toJson(buku.copy(isDeleted = true, deletedAt = timestamp)),
                userId = userId,
                keterangan = "Buku dihapus (soft delete): ${buku.judulBuku}"
            )
            auditLogDao.insertLog(auditLog)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getTotalBuku(): Int {
        return bukuDao.getTotalBuku()
    }
}
