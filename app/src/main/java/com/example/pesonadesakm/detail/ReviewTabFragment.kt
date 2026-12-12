package com.example.pesonadesakm.detail

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pesonadesakm.data.api.RetrofitClient
import com.example.pesonadesakm.data.model.Ulasan
import com.example.pesonadesakm.databinding.FragmentDetailReviewsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ReviewTabFragment : Fragment() {

    private var _binding: FragmentDetailReviewsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: UlasanAdapter
    private lateinit var placeId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailReviewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        placeId = arguments?.getString(ARG_PLACE_ID) ?: return

        adapter = UlasanAdapter(
            onEdit = { ulasan -> openForm(ulasan) },
            onDelete = { ulasan -> confirmDelete(ulasan) }
        )
        binding.rvUlasan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUlasan.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadUlasan()
    }

    private fun openForm(ulasan: Ulasan? = null) {
        val intent = Intent(requireContext(), UlasanFormActivity::class.java).apply {
            putExtra(UlasanFormActivity.EXTRA_PLACE_ID, placeId)
        }
        if (ulasan != null) {
            intent.putExtra(UlasanFormActivity.EXTRA_ID, ulasan.id)
            intent.putExtra(UlasanFormActivity.EXTRA_NAMA, ulasan.nama)
            intent.putExtra(UlasanFormActivity.EXTRA_KOMENTAR, ulasan.komentar)
        }
        startActivity(intent)
    }

    private fun loadUlasan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val ulasan = RetrofitClient.ulasanService.getUlasan(
                    RetrofitClient.API_KEY, "eq.$placeId"
                )
                if (_binding == null) return@launch
                adapter.updateData(ulasan)
                binding.emptyState.isVisible = ulasan.isEmpty()
                binding.rvUlasan.isVisible = ulasan.isNotEmpty()
                (activity as? DetailTabsHost)?.onUlasanCountChanged(ulasan.size)
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat ulasan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun confirmDelete(ulasan: Ulasan) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus ulasan")
            .setMessage("Hapus ulasan dari '${ulasan.nama}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.ulasanService.deleteUlasan(
                            RetrofitClient.API_KEY, "eq.${ulasan.id}"
                        )
                        if (response.isSuccessful) {
                            loadUlasan()
                        } else {
                            Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    override fun onDestroyView() {
        binding.rvUlasan.adapter = null
        _binding = null
        super.onDestroyView()
    }

    interface DetailTabsHost {
        fun onUlasanCountChanged(count: Int)
    }

    companion object {
        private const val ARG_PLACE_ID = "place_id"
        fun newInstance(placeId: String) = ReviewTabFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_PLACE_ID, placeId)
            }
        }
    }
}
