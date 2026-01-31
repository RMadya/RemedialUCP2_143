package com.remed.pamucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.asLiveData
import com.remed.pamucp2.modeldata.entitas.Buku
import com.remed.pamucp2.repository.BukuRepository
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Manajemen Buku
 */
class BukuViewModel(
    private val repository: BukuRepository
) : ViewModel() {
    
    // LiveData untuk observasi dari UI
    val allBuku = repository.allBuku.asLiveData()
    val bukuTersedia = repository.getBukuTersedia().asLiveData()
    
    fun getBukuById(id: Long) = repository.getBukuById(id).asLiveData()
    
    fun getBukuByKategori(kategoriId: Long) = repository.getBukuByKategori(kategoriId).asLiveData()
    
    fun getBukuByKategoriRecursive(kategoriId: Long) = repository.getBukuByKategoriRecursive(kategoriId).asLiveData()
    
    fun searchBuku(query: String) = repository.searchBuku(query).asLiveData()
    
    /**
     * Insert buku dengan pengarang
     */
    fun insertBuku(
        buku: Buku,
        pengarangIds: List<Long>,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.insertBukuWithPengarang(buku, pengarangIds)
            onResult(result)
        }
    }
    
    /**
     * Update buku
     */
    fun updateBuku(
        buku: Buku,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.updateBuku(buku)
            onResult(result)
        }
    }
    
    /**
     * Soft delete buku
     */
    fun deleteBuku(
        id: Long,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.softDeleteBuku(id)
            onResult(result)
        }
    }
}

/**
 * Factory untuk BukuViewModel
 */
class BukuViewModelFactory(
    private val repository: BukuRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BukuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BukuViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
