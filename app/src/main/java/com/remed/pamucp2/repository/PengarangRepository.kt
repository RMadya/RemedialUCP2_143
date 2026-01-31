package com.remed.pamucp2.repository

import com.remed.pamucp2.modeldata.AppDatabase
import com.remed.pamucp2.modeldata.dao.PengarangDao
import com.remed.pamucp2.modeldata.dao.AuditLogDao
import com.remed.pamucp2.modeldata.entitas.Pengarang
import com.remed.pamucp2.modeldata.entitas.AuditLog
import com.remed.pamucp2.modeldata.entitas.JenisOperasi
import com.remed.pamucp2.util.ValidasiInput
import kotlinx.coroutines.flow.Flow
import com.google.gson.Gson

/**
 * Repository untuk operasi Pengarang dengan validasi dan audit logging
 */
class PengarangRepository(
    private val pengarangDao: PengarangDao,
    private val auditLogDao: AuditLogDao,
    private val database: AppDatabase
) {
    
    private val gson = Gson()
    
    // Flow untuk observasi data
    val allPengarang: Flow<List<Pengarang>> = pengarangDao.getAllPengarang()
    
    fun getPengarangById(id: Long): Flow<Pengarang?> {
        return pengarangDao.getPengarangByIdFlow(id)
    }
    
    fun getPengarangByBukuId(idBuku: Long): Flow<List<Pengarang>> {
        return pengarangDao.getPengarangByBukuId(idBuku)
    }
    
    fun searchPengarang(query: String): Flow<List<Pengarang>> {
        return pengarangDao.searchPengarang(query)
    }
    
    /**
     * Insert pengarang dengan validasi dan audit log
     */
    suspend fun insertPengarang(
        pengarang: Pengarang,
        userId: String? = null
    ): Result<Long> {
        return try {
            // Validasi input
            val validasiNama = ValidasiInput.validasiNamaPengarang(pengarang.namaPengarang)
            if (!validasiNama.isValid) {
                return Result.failure(Exception(validasiNama.pesanError))
            }
            
            // Insert pengarang
            val id = pengarangDao.insertPengarang(pengarang)
            
            // Audit log
            val auditLog = AuditLog(
                namaTabel = "pengarang",
                idRecord = id,
                jenisOperasi = JenisOperasi.INSERT,
                dataSebelum = null,
                dataSesudah = gson.toJson(pengarang.copy(idPengarang = id)),
                userId = userId,
                keterangan = "Pengarang baru ditambahkan: ${pengarang.namaPengarang}"
            )
            auditLogDao.insertLog(auditLog)
            
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update pengarang dengan validasi dan audit log
     */
    suspend fun updatePengarang(
        pengarang: Pengarang,
        userId: String? = null
    ): Result<Unit> {
        return try {
            // Validasi input
            val validasiNama = ValidasiInput.validasiNamaPengarang(pengarang.namaPengarang)
            if (!validasiNama.isValid) {
                return Result.failure(Exception(validasiNama.pesanError))
            }
            
            // Get data lama untuk audit
            val dataLama = pengarangDao.getPengarangById(pengarang.idPengarang)
            
            // Update pengarang
            val updatedPengarang = pengarang.copy(updatedAt = System.currentTimeMillis())
            pengarangDao.updatePengarang(updatedPengarang)
            
            // Audit log
            val auditLog = AuditLog(
                namaTabel = "pengarang",
                idRecord = pengarang.idPengarang,
                jenisOperasi = JenisOperasi.UPDATE,
                dataSebelum = gson.toJson(dataLama),
                dataSesudah = gson.toJson(updatedPengarang),
                userId = userId,
                keterangan = "Pengarang diupdate: ${pengarang.namaPengarang}"
            )
            auditLogDao.insertLog(auditLog)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Soft delete pengarang dengan audit log
     */
    suspend fun softDeletePengarang(
        id: Long,
        userId: String? = null
    ): Result<Unit> {
        return try {
            // Get data untuk audit
            val pengarang = pengarangDao.getPengarangById(id)
                ?: return Result.failure(Exception("Pengarang tidak ditemukan"))
            
            // Soft delete
            val timestamp = System.currentTimeMillis()
            pengarangDao.softDeletePengarang(id, timestamp)
            
            // Audit log
            val auditLog = AuditLog(
                namaTabel = "pengarang",
                idRecord = id,
                jenisOperasi = JenisOperasi.SOFT_DELETE,
                dataSebelum = gson.toJson(pengarang),
                dataSesudah = gson.toJson(pengarang.copy(isDeleted = true, deletedAt = timestamp)),
                userId = userId,
                keterangan = "Pengarang dihapus (soft delete): ${pengarang.namaPengarang}"
            )
            auditLogDao.insertLog(auditLog)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getTotalPengarang(): Int {
        return pengarangDao.getTotalPengarang()
    }
}
