package com.example.pesonadesakm.gallery

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.model.Photo
import com.example.pesonadesakm.databinding.ItemPhotoBinding

class PhotoAdapter(
    private var photos: List<Photo>,
    private val onItemClick: (Photo) -> Unit
) : RecyclerView.Adapter<PhotoAdapter.ViewHolder>() {

    fun updateData(newPhotos: List<Photo>) {
        photos = newPhotos
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Photo) {
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
            binding.tvTag.text = item.tag
            binding.tvLikes.text = item.likes.toString()
            binding.tvViews.text = item.views.toString()
            
            // Lokasi atau placeId di sini disederhanakan dengan category
            binding.tvLocationName.text = item.category
            
            // Atur warna tag berdasarkan isinya agar dinamis
            val tagBg = when {
                item.tag.contains("Panorama", ignoreCase = true) || 
                item.tag.contains("Air", ignoreCase = true) -> R.color.secondary
                else -> R.color.primary
            }
            binding.tvTag.backgroundTintList = binding.root.context.getColorStateList(tagBg)

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .transform(CenterCrop())
                .placeholder(R.drawable.ic_photo_placeholder)
                .error(R.drawable.ic_photo_placeholder)
                .into(binding.ivPhoto)
                
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(photos[position])
    }

    override fun getItemCount(): Int = photos.size
}