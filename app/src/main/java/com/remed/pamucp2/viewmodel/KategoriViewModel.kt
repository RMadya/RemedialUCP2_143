package com.remed.pamucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.asLiveData
import com.remed.pamucp2.modeldata.entitas.Kategori
import com.remed.pamucp2.repository.KategoriRepository
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Manajemen Kategori
 */
class KategoriViewModel(
    private val repository: KategoriRepository
) : ViewModel() {
    
    // LiveData untuk observasi dari UI
    val allKategori = repository.allKategori.asLiveData()
    val kategoriRoot = repository.kategoriRoot.asLiveData()
    
    fun getKategoriById(id: Long) = repository.getKategoriById(id).asLiveData()
    
    fun getSubKategori(parentId: Long) = repository.getSubKategori(parentId).asLiveData()
    
    /**
     * Insert kategori
     */
    fun insertKategori(
        kategori: Kategori,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.insertKategori(kategori)
            onResult(result)
        }
    }
    
    /**
     * Update kategori
     */
    fun updateKategori(
        kategori: Kategori,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.updateKategori(kategori)
            onResult(result)
        }
    }
    
    /**
     * Delete kategori dengan transaction
     */
    fun deleteKategori(
        kategoriId: Long,
        hapusBuku: Boolean,
        onResult: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.deleteKategoriWithTransaction(kategoriId, hapusBuku)
            onResult(result)
        }
    }
    
    /**
     * Cek apakah kategori memiliki sub-kategori
     */
    fun hasSubKategori(
        parentId: Long,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.hasSubKategori(parentId)
            onResult(result)
        }
    }
}

/**
 * Factory untuk KategoriViewModel
 */
class KategoriViewModelFactory(
    private val repository: KategoriRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(KategoriViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return KategoriViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
