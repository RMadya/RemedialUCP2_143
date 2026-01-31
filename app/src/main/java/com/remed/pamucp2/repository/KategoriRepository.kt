package com.remed.pamucp2.repository

import androidx.room.withTransaction
import com.remed.pamucp2.modeldata.AppDatabase
import com.remed.pamucp2.modeldata.dao.KategoriDao
import com.remed.pamucp2.modeldata.dao.BukuDao
import com.remed.pamucp2.modeldata.dao.AuditLogDao
import com.remed.pamucp2.modeldata.dao.EksemplarBukuDao
import com.remed.pamucp2.modeldata.entitas.Kategori
import com.remed.pamucp2.modeldata.entitas.AuditLog
import com.remed.pamucp2.modeldata.entitas.JenisOperasi
import com.remed.pamucp2.modeldata.entitas.StatusEksemplar
import com.remed.pamucp2.util.ValidasiInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import com.google.gson.Gson

/**
 * Repository untuk operasi Kategori dengan recursive query dan transaction management
 */
class KategoriRepository(
    private val kategoriDao: KategoriDao,
    private val bukuDao: BukuDao,
    private val eksemplarBukuDao: EksemplarBukuDao,
    private val auditLogDao: AuditLogDao,
    private val database: AppDatabase
) {
    
    private val gson = Gson()
    
    // Flow untuk observasi data
    val allKategori: Flow<List<Kategori>> = kategoriDao.getAllKategori()
    val kategoriRoot: Flow<List<Kategori>> = kategoriDao.getKategoriRoot()
    
    fun getKategoriById(id: Long): Flow<Kategori?> {
        return kategoriDao.getKategoriByIdFlow(id)
    }
    
    fun getSubKategori(parentId: Long): Flow<List<Kategori>> {
        return kategoriDao.getSubKategori(parentId)
    }
    
    suspend fun getAllSubKategoriRecursive(parentId: Long): List<Kategori> {
        return kategoriDao.getAllSubKategoriRecursive(parentId)
    }
    
    suspend fun getKategoriPath(kategoriId: Long): String? {
        return kategoriDao.getKategoriPath(kategoriId)
    }
    
    /**
     * Insert kategori dengan validasi cyclic reference dan audit log
     */
    suspend fun insertKategori(
        kategori: Kategori,
        userId: String? = null
    ): Result<Long> {
        return try {
            // Validasi input
            val validasiNama = ValidasiInput.validasiNamaKategori(kategori.namaKategori)
            if (!validasiNama.isValid) {
                return Result.failure(Exception(validasiNama.pesanError))
            }
            
            // Validasi cyclic reference jika ada parent
            if (kategori.idParentKategori != null) {
                val parentExists = kategoriDao.getKategoriById(kategori.idParentKategori)
                if (parentExists == null) {
                    return Result.failure(Exception("Kategori parent tidak ditemukan"))
                }
            }
            
            // Insert kategori
            val id = kategoriDao.insertKategori(kategori)
            
            // Audit log
            val auditLog = AuditLog(
                namaTabel = "kategori",
                idRecord = id,
                jenisOperasi = JenisOperasi.INSERT,
                dataSebelum = null,
                dataSesudah = gson.toJson(kategori.copy(idKategori = id)),
                userId = userId,
                keterangan = "Kategori baru ditambahkan: ${kategori.namaKategori}"
            )
            auditLogDao.insertLog(auditLog)
            
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update kategori dengan validasi cyclic reference
     */
    suspend fun updateKategori(
        kategori: Kategori,
        userId: String? = null
    ): Result<Unit> {
        return try {
            // Validasi input
            val validasiNama = ValidasiInput.validasiNamaKategori(kategori.namaKategori)
            if (!validasiNama.isValid) {
                return Result.failure(Exception(validasiNama.pesanError))
            }
            
            // Validasi cyclic reference jika parent diubah
            if (kategori.idParentKategori != null) {
                val hasCycle = kategoriDao.checkCyclicReference(
                    kategori.idKategori,
                    kategori.idParentKategori
                )
                if (hasCycle > 0) {
                    return Result.failure(Exception(
                        "Tidak dapat mengubah parent kategori: Terdeteksi cyclic reference. " +
                        "Parent yang dipilih adalah sub-kategori dari kategori ini."
                    ))
                }
            }
            
            // Get data lama untuk audit
            val dataLama = kategoriDao.getKategoriById(kategori.idKategori)
            
            // Update kategori
            val updatedKategori = kategori.copy(updatedAt = System.currentTimeMillis())
            kategoriDao.updateKategori(updatedKategori)
            
            // Audit log
            val auditLog = AuditLog(
                namaTabel = "kategori",
                idRecord = kategori.idKategori,
                jenisOperasi = JenisOperasi.UPDATE,
                dataSebelum = gson.toJson(dataLama),
                dataSesudah = gson.toJson(updatedKategori),
                userId = userId,
                keterangan = "Kategori diupdate: ${kategori.namaKategori}"
            )
            auditLogDao.insertLog(auditLog)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Hapus kategori dengan transaction management dan rollback otomatis
     * Jika ada buku dipinjam, rollback otomatis
     * Jika tidak, berikan opsi untuk hapus buku atau pindah ke tanpa kategori
     */
    suspend fun deleteKategoriWithTransaction(
        kategoriId: Long,
        hapusBuku: Boolean = false,
        userId: String? = null
    ): Result<String> {
        return try {
            database.withTransaction {
                // Get kategori
                val kategori = kategoriDao.getKategoriById(kategoriId)
                    ?: throw Exception("Kategori tidak ditemukan")
                
                // Get semua sub-kategori (recursive)
                val allSubKategori = kategoriDao.getAllSubKategoriRecursive(kategoriId)
                val allKategoriIds = listOf(kategoriId) + allSubKategori.map { it.idKategori }
                
                // Cek apakah ada buku dalam kategori ini dan sub-kategorinya
                var totalBukuDipinjam = 0
                for (katId in allKategoriIds) {
                    val bukuList = bukuDao.getBukuByKategori(katId).first()
                    for (buku in bukuList) {
                        val jumlahDipinjam = eksemplarBukuDao.countEksemplarDipinjam(buku.idBuku)
                        totalBukuDipinjam += jumlahDipinjam
                    }
                }
                
                // ROLLBACK OTOMATIS jika ada buku dipinjam
                if (totalBukuDipinjam > 0) {
                    throw Exception(
                        "ROLLBACK: Tidak dapat menghapus kategori '${kategori.namaKategori}'. " +
                        "Terdapat $totalBukuDipinjam eksemplar buku yang sedang dipinjam. " +
                        "Kembalikan buku terlebih dahulu sebelum menghapus kategori."
                    )
                }
                
                // Jika tidak ada buku dipinjam, lanjutkan dengan opsi yang dipilih
                if (hapusBuku) {
                    // Opsi 1: Hapus semua buku dalam kategori (soft delete)
                    for (katId in allKategoriIds) {
                        val bukuList = bukuDao.getBukuByKategori(katId).first()
                        for (buku in bukuList) {
                            bukuDao.softDeleteBuku(buku.idBuku)
                            
                            // Audit log untuk buku
                            auditLogDao.insertLog(
                                AuditLog(
                                    namaTabel = "buku",
                                    idRecord = buku.idBuku,
                                    jenisOperasi = JenisOperasi.SOFT_DELETE,
                                    dataSebelum = gson.toJson(buku),
                                    dataSesudah = gson.toJson(buku.copy(isDeleted = true)),
                                    userId = userId,
                                    keterangan = "Buku dihapus karena kategori dihapus: ${kategori.namaKategori}"
                                )
                            )
                        }
                    }
                } else {
                    // Opsi 2: Pindahkan buku ke "Tanpa Kategori"
                    for (katId in allKategoriIds) {
                        kategoriDao.setBukuTanpaKategori(katId)
                    }
                }
                
                // Soft delete semua sub-kategori
                val timestamp = System.currentTimeMillis()
                for (subKat in allSubKategori) {
                    kategoriDao.softDeleteKategori(subKat.idKategori, timestamp)
                    
                    // Audit log
                    auditLogDao.insertLog(
                        AuditLog(
                            namaTabel = "kategori",
                            idRecord = subKat.idKategori,
                            jenisOperasi = JenisOperasi.SOFT_DELETE,
                            dataSebelum = gson.toJson(subKat),
                            dataSesudah = gson.toJson(subKat.copy(isDeleted = true)),
                            userId = userId,
                            keterangan = "Sub-kategori dihapus: ${subKat.namaKategori}"
                        )
                    )
                }
                
                // Soft delete kategori utama
                kategoriDao.softDeleteKategori(kategoriId, timestamp)
                
                // Audit log untuk kategori utama
                auditLogDao.insertLog(
                    AuditLog(
                        namaTabel = "kategori",
                        idRecord = kategoriId,
                        jenisOperasi = JenisOperasi.SOFT_DELETE,
                        dataSebelum = gson.toJson(kategori),
                        dataSesudah = gson.toJson(kategori.copy(isDeleted = true)),
                        userId = userId,
                        keterangan = "Kategori dihapus: ${kategori.namaKategori}"
                    )
                )
            }
            
            Result.success("Kategori berhasil dihapus")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun hasSubKategori(parentId: Long): Boolean {
        return kategoriDao.hasSubKategori(parentId) > 0
    }
    
    suspend fun hasBuku(kategoriId: Long): Boolean {
        return kategoriDao.hasBuku(kategoriId) > 0
    }
    
    suspend fun getTotalKategori(): Int {
        return kategoriDao.getTotalKategori()
    }
}
