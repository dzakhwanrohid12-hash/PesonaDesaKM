package com.example.pesonadesakm.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.pesonadesakm.data.local.LocalPlaceRepository
import com.example.pesonadesakm.databinding.FragmentDetailInfoBinding

class InfoTabFragment : Fragment() {

    private var _binding: FragmentDetailInfoBinding? = null
    private val binding get() = _binding!!
    private val repo = LocalPlaceRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val placeId = arguments?.getString(ARG_PLACE_ID) ?: return
        val place = repo.getById(placeId) ?: return

        binding.tvDesc.text = place.description
        binding.tvOpenInfo.text = place.openInfo
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PLACE_ID = "place_id"
        fun newInstance(placeId: String) = InfoTabFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_PLACE_ID, placeId)
            }
        }
    }
}