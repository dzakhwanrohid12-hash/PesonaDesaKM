package com.example.pesonadesakm.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.model.TourPackage
import com.example.pesonadesakm.databinding.ItemTourPackageBinding
import java.text.NumberFormat
import java.util.Locale

class PackageAdapter(
    private val packages: List<TourPackage>,
    private val onItemClick: (TourPackage) -> Unit,
    private val onContactClick: (TourPackage) -> Unit,
    private val onFavoriteClick: (TourPackage) -> Unit
) : RecyclerView.Adapter<PackageAdapter.ViewHolder>() {

    var favoriteIds: Set<String> = emptySet()

    inner class ViewHolder(private val binding: ItemTourPackageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TourPackage) {
            binding.tvTitle.text = item.title
            binding.tvDesc.text = item.subtitle
            binding.tvRating.text = item.rating.toString()
            binding.tvReviews.text = "(${item.reviewCount} ulasan)"
            
            val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            binding.tvPrice.text = formatter.format(item.priceFrom).replace("Rp", "Rp ").substringBefore(",")
            
            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .transform(CenterCrop())
                .into(binding.ivCover)
                
            val isFav = favoriteIds.contains(item.placeId)
            binding.ivFavorite.setImageResource(if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border)
            binding.ivFavorite.setOnClickListener { onFavoriteClick(item) }
                
            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnContact.setOnClickListener { onContactClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTourPackageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(packages[position])
    }

    override fun getItemCount(): Int = packages.size
}