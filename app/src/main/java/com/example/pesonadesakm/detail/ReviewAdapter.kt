package com.example.pesonadesakm.detail

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.model.Review
import com.example.pesonadesakm.databinding.ItemReviewBinding

class ReviewAdapter(
    context: Context,
    private val reviews: List<Review>
) : ArrayAdapter<Review>(context, 0, reviews) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding: ItemReviewBinding
        val view: View
        
        if (convertView == null) {
            binding = ItemReviewBinding.inflate(LayoutInflater.from(context), parent, false)
            view = binding.root
            view.tag = binding
        } else {
            binding = convertView.tag as ItemReviewBinding
            view = convertView
        }

        val review = reviews[position]
        
        binding.tvName.text = review.author
        binding.tvDate.text = review.date
        binding.tvComment.text = review.comment

        Glide.with(context)
            .load(review.avatarUrl)
            .transform(CircleCrop())
            .placeholder(R.drawable.bg_icon_circle)
            .error(R.drawable.bg_icon_circle)
            .into(binding.ivAvatar)

        // Gambar bintang rating secara manual untuk simple array adapter
        binding.llStars.removeAllViews()
        for (i in 1..5) {
            val star = ImageView(context).apply {
                setImageResource(R.drawable.ic_star)
                val color = if (i <= review.rating) R.color.star else R.color.outline_variant
                setColorFilter(ContextCompat.getColor(context, color))
                layoutParams = ViewGroup.LayoutParams(
                    context.resources.getDimensionPixelSize(R.dimen.star_size),
                    context.resources.getDimensionPixelSize(R.dimen.star_size)
                )
            }
            binding.llStars.addView(star)
        }

        return view
    }
}