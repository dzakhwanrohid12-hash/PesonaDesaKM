package com.example.pesonadesakm.tutorial

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.pesonadesakm.databinding.FragmentTutorial1Binding
import com.example.pesonadesakm.util.Prefs

class Tutorial1Fragment : Fragment() {

    private var _binding: FragmentTutorial1Binding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTutorial1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnSkip.setOnClickListener {
            val prefs = Prefs(requireContext())
            prefs.tutorialSeen = true
            requireActivity().finish()
            // The activity will handle routing if it was opened from Splash
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}