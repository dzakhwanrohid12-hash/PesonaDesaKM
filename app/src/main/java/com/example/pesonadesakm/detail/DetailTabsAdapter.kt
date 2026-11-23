package com.example.pesonadesakm.detail

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class DetailTabsAdapter(
    activity: FragmentActivity,
    private val placeId: String
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> InfoTabFragment.newInstance(placeId)
            1 -> FacilityTabFragment.newInstance(placeId)
            2 -> ReviewTabFragment.newInstance(placeId)
            else -> throw IllegalArgumentException("Invalid position $position")
        }
    }
}