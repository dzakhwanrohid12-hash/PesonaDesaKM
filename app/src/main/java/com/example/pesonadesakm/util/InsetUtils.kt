package com.example.pesonadesakm.util

import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun View.applyStatusBarPadding() {
    val initialPaddingTop = paddingTop
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.setPadding(view.paddingLeft, initialPaddingTop + insets.top, view.paddingRight, view.paddingBottom)
        windowInsets
    }
}

// Untuk elemen yang diposisikan pakai layout_marginTop (bukan Toolbar), misalnya pill
// pencarian atau FAB yang nempel di parent paling atas -- menambah PADDING di sini akan
// merusak tampilan internalnya, jadi inset ditambahkan ke MARGIN atas supaya seluruh
// elemen turun sebagai satu kesatuan, tidak tertimpa status bar/poni kamera.
fun View.applyStatusBarMargin() {
    val lp = layoutParams as? ViewGroup.MarginLayoutParams ?: return
    val initialMarginTop = lp.topMargin
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
        val params = view.layoutParams as ViewGroup.MarginLayoutParams
        params.topMargin = initialMarginTop + insets.top
        view.layoutParams = params
        windowInsets
    }
}
