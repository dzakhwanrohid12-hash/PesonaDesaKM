package com.example.pesonadesakm.home

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.model.Place
import com.example.pesonadesakm.databinding.ItemPlaceCardBinding
import com.google.android.material.chip.Chip
import java.text.NumberFormat
import java.util.Locale

class PlaceCardAdapter(
    private var places: List<Place>,
    private val onItemClick: (Place) -> Unit,
    private val onContactClick: (Place) -> Unit,
    private val onFavoriteClick: (Place) -> Unit,
    private val horizontal: Boolean = false
) : RecyclerView.Adapter<PlaceCardAdapter.ViewHolder>() {

    var favoriteIds: Set<String> = emptySet()

    fun updateData(newPlaces: List<Place>) {
        places = newPlaces
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemPlaceCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Place) {
            if (horizontal) {
                val density = binding.root.resources.displayMetrics.density
                binding.root.layoutParams = (binding.root.layoutParams as ViewGroup.MarginLayoutParams).apply {
                    width = (260 * density).toInt()
                    bottomMargin = 0
                    marginEnd = (12 * density).toInt()
                }
            }

            binding.tvTitle.text = item.name
            binding.tvDesc.text = item.description
            binding.tvCategoryLoc.text = "${item.category.name.replace("_", " ")} • ${item.address}"

            if (item.reviewCount > 0) {
                binding.llRating.visibility = android.view.View.VISIBLE
                binding.tvRating.text = "${item.rating} / 5.0"
            } else {
                binding.llRating.visibility = android.view.View.GONE
            }

            if (item.priceFrom != null) {
                val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                val priceStr = formatter.format(item.priceFrom).replace("Rp", "Rp ").substringBefore(",")
                binding.tvPrice.text = "Mulai dari $priceStr${item.priceUnit ?: ""}"
                binding.tvPrice.visibility = android.view.View.VISIBLE
            } else {
                // Tanpa harga: cukup tombol "Hubungi", tidak perlu teks "Hubungi pengelola" lagi.
                binding.tvPrice.visibility = android.view.View.GONE
            }

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .transform(CenterCrop())
                .placeholder(R.drawable.ic_photo_placeholder)
                .error(R.drawable.ic_photo_placeholder)
                .into(binding.ivCover)
                
            // Favorite Button Setup
            val isFav = favoriteIds.contains(item.id)
            binding.ivFavorite.setImageResource(if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border)
            binding.ivFavorite.setOnClickListener { onFavoriteClick(item) }
                
            // Dinamis tambahkan badge
            binding.llBadges.removeAllViews()
            item.badges.forEach { badgeText ->
                val chip = Chip(binding.root.context).apply {
                    text = badgeText
                    setChipBackgroundColorResource(R.color.surface_low)
                    setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
                    setTextAppearance(R.style.TextAppearance_Pesona_LabelSm)
                    chipStrokeWidth = 0f
                    isClickable = false
                    isCheckable = false
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = 8 }
                }
                binding.llBadges.addView(chip)
            }
                
            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnContact.setOnClickListener { onContactClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPlaceCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(places[position])
    }

    override fun getItemCount(): Int = places.size
}