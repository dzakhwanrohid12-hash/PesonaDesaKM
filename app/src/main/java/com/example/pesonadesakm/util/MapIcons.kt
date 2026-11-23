package com.example.pesonadesakm.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import androidx.core.content.ContextCompat
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.model.PlaceCategory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory

object MapIcons {

    fun getMarkerIcon(context: Context, category: PlaceCategory, isSelected: Boolean = false): BitmapDescriptor {
        val size = context.resources.getDimensionPixelSize(R.dimen.marker_size)
        val padding = context.resources.getDimensionPixelSize(R.dimen.marker_padding)

        val bgDrawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(ContextCompat.getColor(context, if (isSelected) R.color.primary else R.color.white))
            if (!isSelected) {
                setStroke(context.resources.getDimensionPixelSize(R.dimen.marker_stroke), ContextCompat.getColor(context, R.color.primary))
            }
        }

        val iconRes = when (category) {
            PlaceCategory.DESTINASI -> R.drawable.ic_landscape
            PlaceCategory.KULINER -> R.drawable.ic_restaurant
            PlaceCategory.HOMESTAY -> R.drawable.ic_cabin
            PlaceCategory.OLEH_OLEH -> R.drawable.ic_local_mall
        }
        val iconDrawable = ContextCompat.getDrawable(context, iconRes)?.apply {
            setTint(ContextCompat.getColor(context, if (isSelected) R.color.white else R.color.primary))
        }

        val layerDrawable = LayerDrawable(arrayOf<Drawable>(bgDrawable, iconDrawable!!))
        layerDrawable.setLayerInset(1, padding, padding, padding, padding)
        layerDrawable.setBounds(0, 0, size, size)

        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        layerDrawable.draw(canvas)

        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }
}