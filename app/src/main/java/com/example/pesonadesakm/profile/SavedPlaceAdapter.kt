package com.example.pesonadesakm.profile

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.entity.FavoriteEntity
import com.example.pesonadesakm.databinding.ItemSavedPlaceBinding

class SavedPlaceAdapter(
    context: Context,
    private val places: List<FavoriteEntity>
) : ArrayAdapter<FavoriteEntity>(context, 0, places) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding: ItemSavedPlaceBinding
        val view: View
        
        if (convertView == null) {
            binding = ItemSavedPlaceBinding.inflate(LayoutInflater.from(context), parent, false)
            view = binding.root
            view.tag = binding
        } else {
            binding = convertView.tag as ItemSavedPlaceBinding
            view = convertView
        }

        val place = places[position]
        
        binding.tvTitle.text = place.name
        binding.tvCategoryLoc.text = "${place.categoryName.replace("_", " ")} • ${place.address}"
        binding.tvRating.text = place.rating.toString()

        Glide.with(context)
            .load(place.imageUrl)
            .transform(CenterCrop(), RoundedCorners(24))
            .placeholder(R.drawable.ic_photo_placeholder)
            .error(R.drawable.ic_photo_placeholder)
            .into(binding.ivCover)

        return view
    }
}