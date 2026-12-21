package com.example.lilpokedex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.lilpokedex.R
import com.example.lilpokedex.databinding.FragmentPlaceholderBinding

class CollectionFragment : Fragment() {

    private var _binding: FragmentPlaceholderBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPlaceholderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.placeholderTitle.text = getString(R.string.nav_collection)
        binding.placeholderDescription.text = getString(R.string.collection_stub)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
