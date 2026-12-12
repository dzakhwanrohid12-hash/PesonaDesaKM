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

            if (item.reviewCount > 0) {
                binding.llRating.visibility = android.view.View.VISIBLE
                binding.tvRating.text = item.rating.toString()
                binding.tvReviews.text = "(${item.reviewCount} ulasan)"
            } else {
                binding.llRating.visibility = android.view.View.GONE
            }

            if (item.priceFrom != null) {
                val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                binding.tvPriceLabel.visibility = android.view.View.VISIBLE
                binding.tvPrice.visibility = android.view.View.VISIBLE
                binding.tvPrice.text = formatter.format(item.priceFrom).replace("Rp", "Rp ").substringBefore(",")
            } else {
                // Tanpa harga: sembunyikan teksnya ("Hubungi pengelola" dihapus), tapi pakai
                // INVISIBLE (bukan GONE) supaya ruangnya tetap dipakai -- semua kartu paket
                // jadi tetap sama tingginya, tidak ada yang lebih pendek dari yang lain.
                binding.tvPriceLabel.visibility = android.view.View.INVISIBLE
                binding.tvPrice.visibility = android.view.View.INVISIBLE
            }

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .transform(CenterCrop())
                .placeholder(R.drawable.ic_photo_placeholder)
                .error(R.drawable.ic_photo_placeholder)
                .into(binding.ivCover)
                
            val isFav = favoriteIds.contains("paket_${item.id}")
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