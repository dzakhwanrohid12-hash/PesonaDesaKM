package com.example.pesonadesakm.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.pesonadesakm.R
import com.example.pesonadesakm.data.remote.RemotePlaceRepository
import com.example.pesonadesakm.databinding.FragmentDetailFacilitiesBinding
import com.google.android.material.chip.Chip

class FacilityTabFragment : Fragment() {

    private var _binding: FragmentDetailFacilitiesBinding? = null
    private val binding get() = _binding!!
    // Satu sumber data dengan PlaceDetailActivity/Home/Maps/Kategori (cache SharedPlaceData).
    private val repo = RemotePlaceRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailFacilitiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val placeId = arguments?.getString(ARG_PLACE_ID) ?: return
        val place = repo.getById(placeId) ?: return

        binding.cgFacilities.removeAllViews()

        if (place.facilities.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.cgFacilities.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.cgFacilities.visibility = View.VISIBLE

            place.facilities.forEach { facility ->
                val chip = Chip(requireContext()).apply {
                    text = facility
                    setChipBackgroundColorResource(R.color.surface_low)
                    setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
                    setTextAppearance(R.style.TextAppearance_Pesona_LabelMd)
                    chipStrokeWidth = 0f
                    isClickable = false
                    isCheckable = false
                }
                binding.cgFacilities.addView(chip)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PLACE_ID = "place_id"
        fun newInstance(placeId: String) = FacilityTabFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_PLACE_ID, placeId)
            }
        }
    }
}