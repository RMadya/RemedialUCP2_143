package com.remed.pamucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.asLiveData
import com.remed.pamucp2.modeldata.entitas.Pengarang
import com.remed.pamucp2.repository.PengarangRepository
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Manajemen Pengarang
 */
class PengarangViewModel(
    private val repository: PengarangRepository
) : ViewModel() {
    
    // LiveData untuk observasi dari UI
    val allPengarang = repository.allPengarang.asLiveData()
    
    fun getPengarangById(id: Long) = repository.getPengarangById(id).asLiveData()
    
    fun getPengarangByBukuId(idBuku: Long) = repository.getPengarangByBukuId(idBuku).asLiveData()
    
    fun searchPengarang(query: String) = repository.searchPengarang(query).asLiveData()
    
    /**
     * Insert pengarang
     */
    fun insertPengarang(
        pengarang: Pengarang,
        onResult: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.insertPengarang(pengarang)
            onResult(result)
        }
    }
    
    /**
     * Update pengarang
     */
    fun updatePengarang(
        pengarang: Pengarang,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.updatePengarang(pengarang)
            onResult(result)
        }
    }
    
    /**
     * Soft delete pengarang
     */
    fun deletePengarang(
        id: Long,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.softDeletePengarang(id)
            onResult(result)
        }
    }
}

/**
 * Factory untuk PengarangViewModel
 */
class PengarangViewModelFactory(
    private val repository: PengarangRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PengarangViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PengarangViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
