package com.example.pesonadesakm.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pesonadesakm.data.model.Ulasan
import com.example.pesonadesakm.databinding.ItemUlasanBinding

class UlasanAdapter(
    private val onEdit: (Ulasan) -> Unit,
    private val onDelete: (Ulasan) -> Unit
) : RecyclerView.Adapter<UlasanAdapter.ViewHolder>() {

    private val items = mutableListOf<Ulasan>()

    class ViewHolder(val binding: ItemUlasanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUlasanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ulasan = items[position]
        holder.binding.tvNama.text = ulasan.nama
        holder.binding.tvKomentar.text = ulasan.komentar
        holder.binding.tvTanggal.text = ulasan.createdAt?.substringBefore("T") ?: ""
        holder.binding.btnEdit.setOnClickListener { onEdit(ulasan) }
        holder.binding.btnDelete.setOnClickListener { onDelete(ulasan) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Ulasan>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
