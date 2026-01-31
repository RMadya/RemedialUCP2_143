package com.remed.pamucp2.view

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.search.SearchBar
import com.remed.pamucp2.R
import com.remed.pamucp2.modeldata.AppDatabase
import com.remed.pamucp2.repository.BukuRepository
import com.remed.pamucp2.view.adapter.BukuAdapter
import com.remed.pamucp2.viewmodel.BukuViewModel
import com.remed.pamucp2.viewmodel.BukuViewModelFactory

/**
 * Activity untuk Manajemen Buku
 */
class ManajemenBukuActivity : AppCompatActivity() {
    
    private lateinit var viewModel: BukuViewModel
    private lateinit var adapter: BukuAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var fabTambah: FloatingActionButton
    private lateinit var searchBar: SearchBar
    private lateinit var layoutEmptyState: View
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manajemen_buku)
        
        setupViewModel()
        setupViews()
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }
    
    private fun setupViewModel() {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = BukuRepository(
            bukuDao = database.bukuDao(),
            pengarangDao = database.pengarangDao(),
            bukuPengarangDao = database.bukuPengarangDao(),
            eksemplarBukuDao = database.eksemplarBukuDao(),
            auditLogDao = database.auditLogDao(),
            database = database
        )
        
        val factory = BukuViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[BukuViewModel::class.java]
    }
    
    private fun setupViews() {
        recyclerView = findViewById(R.id.recyclerViewBuku)
        fabTambah = findViewById(R.id.fabTambahBuku)
        searchBar = findViewById(R.id.searchBar)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        
        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
    
    private fun setupRecyclerView() {
        adapter = BukuAdapter(
            onItemClick = { buku ->
                // Handle item click - navigate to detail
                Toast.makeText(this, "Detail: ${buku.judulBuku}", Toast.LENGTH_SHORT).show()
            },
            onMenuClick = { buku, view ->
                // Handle menu click - show popup menu
                showPopupMenu(buku, view)
            }
        )
        
        recyclerView.apply {
            this.adapter = this@ManajemenBukuActivity.adapter
            layoutManager = LinearLayoutManager(this@ManajemenBukuActivity)
            setHasFixedSize(true)
        }
    }
    
    private fun setupObservers() {
        viewModel.allBuku.observe(this) { bukuList ->
            if (bukuList.isEmpty()) {
                recyclerView.visibility = View.GONE
                layoutEmptyState.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                layoutEmptyState.visibility = View.GONE
                adapter.submitList(bukuList)
            }
        }
    }
    
    private fun setupListeners() {
        fabTambah.setOnClickListener {
            // Navigate to add buku activity
            Toast.makeText(this, "Tambah Buku", Toast.LENGTH_SHORT).show()
        }
        
        // Filter chips
        findViewById<View>(R.id.chipSemua).setOnClickListener {
            viewModel.allBuku.observe(this) { adapter.submitList(it) }
        }
        
        findViewById<View>(R.id.chipTersedia).setOnClickListener {
            viewModel.bukuTersedia.observe(this) { adapter.submitList(it) }
        }
        
        findViewById<View>(R.id.chipTanpaKategori).setOnClickListener {
            viewModel.getBukuTanpaKategori().observe(this) { adapter.submitList(it) }
        }
    }
    
    private fun showPopupMenu(buku: com.remed.pamucp2.modeldata.entitas.Buku, view: View) {
        val popup = androidx.appcompat.widget.PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.menu_item_buku, popup.menu)
        
        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    Toast.makeText(this, "Edit: ${buku.judulBuku}", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_delete -> {
                    showDeleteConfirmation(buku)
                    true
                }
                else -> false
            }
        }
        
        popup.show()
    }
    
    private fun showDeleteConfirmation(buku: com.remed.pamucp2.modeldata.entitas.Buku) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.dialog_hapus_title)
            .setMessage(getString(R.string.dialog_hapus_message))
            .setPositiveButton(R.string.action_hapus) { _, _ ->
                viewModel.deleteBuku(buku.idBuku) { result ->
                    result.onSuccess {
                        Toast.makeText(this, R.string.msg_berhasil_hapus, Toast.LENGTH_SHORT).show()
                    }.onFailure { error ->
                        Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton(R.string.action_batal, null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
