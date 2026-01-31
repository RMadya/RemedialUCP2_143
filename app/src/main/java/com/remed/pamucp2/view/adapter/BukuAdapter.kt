package com.remed.pamucp2.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.remed.pamucp2.R
import com.remed.pamucp2.modeldata.entitas.Buku

/**
 * Adapter untuk RecyclerView Buku dengan ViewHolder pattern
 */
class BukuAdapter(
    private val onItemClick: (Buku) -> Unit,
    private val onMenuClick: (Buku, View) -> Unit
) : ListAdapter<Buku, BukuAdapter.BukuViewHolder>(BukuDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BukuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_buku, parent, false)
        return BukuViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: BukuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class BukuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvJudulBuku: TextView = itemView.findViewById(R.id.tvJudulBuku)
        private val tvPengarang: TextView = itemView.findViewById(R.id.tvPengarang)
        private val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        private val tvTahunTerbit: TextView = itemView.findViewById(R.id.tvTahunTerbit)
        private val tvKetersediaan: TextView = itemView.findViewById(R.id.tvKetersediaan)
        private val btnMenu: ImageButton = itemView.findViewById(R.id.btnMenu)
        
        fun bind(buku: Buku) {
            tvJudulBuku.text = buku.judulBuku
            tvPengarang.text = "Memuat pengarang..." // Will be loaded separately
            tvKategori.text = buku.idKategori?.toString() ?: "Tanpa Kategori"
            tvTahunTerbit.text = buku.tahunTerbit?.toString() ?: "-"
            tvKetersediaan.text = "${buku.eksemplarTersedia}/${buku.totalEksemplar}"
            
            // Set warna ketersediaan
            val context = itemView.context
            when {
                buku.eksemplarTersedia == 0 -> {
                    tvKetersediaan.setTextColor(context.getColor(android.R.color.holo_red_dark))
                }
                buku.eksemplarTersedia < buku.totalEksemplar / 2 -> {
                    tvKetersediaan.setTextColor(context.getColor(android.R.color.holo_orange_dark))
                }
                else -> {
                    tvKetersediaan.setTextColor(context.getColor(android.R.color.holo_green_dark))
                }
            }
            
            itemView.setOnClickListener { onItemClick(buku) }
            btnMenu.setOnClickListener { onMenuClick(buku, it) }
        }
    }
    
    class BukuDiffCallback : DiffUtil.ItemCallback<Buku>() {
        override fun areItemsTheSame(oldItem: Buku, newItem: Buku): Boolean {
            return oldItem.idBuku == newItem.idBuku
        }
        
        override fun areContentsTheSame(oldItem: Buku, newItem: Buku): Boolean {
            return oldItem == newItem
        }
    }
}
