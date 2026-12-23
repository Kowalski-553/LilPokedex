package com.example.lilpokedex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lilpokedex.R
import com.example.lilpokedex.data.model.PokemonPreview
import com.example.lilpokedex.databinding.FragmentCollectionBinding
import com.example.lilpokedex.viewmodel.FavoriteDetailState
import com.example.lilpokedex.viewmodel.FavoritesViewModel

class CollectionFragment : Fragment() {

    private var _binding: FragmentCollectionBinding? = null
    private val binding get() = _binding!!

    private val favoritesViewModel: FavoritesViewModel by activityViewModels()

    private var favorites: List<PokemonPreview> = emptyList()
    private var detailStates: Map<Int, FavoriteDetailState> = emptyMap()
    private val expandedIds = mutableSetOf<Int>()
    private var messageHideRunnable: Runnable? = null

    private val adapter = FavoriteAdapter(
        onPokemonClick = { pokemon -> openPokemon(pokemon) },
        onRemoveAnimation = { anchor ->
            FavoriteCoinAnimator.play(requireActivity(), anchor, adding = false)
        },
        onRemoveClick = { pokemon -> removeFavorite(pokemon) },
        onToggleDetails = { pokemon -> toggleDetails(pokemon) },
        onRetryDetails = { pokemon -> favoritesViewModel.retryDetail(pokemon.id) },
        onDetailsNeeded = { pokemon ->
            if (_binding != null && detailStates[pokemon.id] == null) {
                favoritesViewModel.loadDetail(pokemon.id)
            }
        },
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentCollectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.favoritesList.layoutManager = LinearLayoutManager(requireContext())
        binding.favoritesList.itemAnimator = null
        binding.favoritesList.adapter = adapter

        favoritesViewModel.favorites.observe(viewLifecycleOwner) { favoritesList ->
            favorites = favoritesList
            val favoriteIds = favoritesList.map { pokemon -> pokemon.id }.toSet()
            expandedIds.retainAll(favoriteIds)
            render()
        }
        favoritesViewModel.details.observe(viewLifecycleOwner) { states ->
            detailStates = states
            submitItems()
        }
    }

    override fun onDestroyView() {
        val currentBinding = _binding
        currentBinding?.let { binding ->
            messageHideRunnable?.let { runnable -> binding.root.removeCallbacks(runnable) }
            binding.messageToast.animate().cancel()
            binding.favoritesList.adapter = null
        }
        messageHideRunnable = null
        _binding = null
        super.onDestroyView()
    }

    private fun render() {
        val isEmpty = favorites.isEmpty()
        binding.emptyIcon.isVisible = isEmpty
        binding.emptyText.isVisible = isEmpty
        binding.favoritesList.isVisible = !isEmpty
        submitItems()
    }

    private fun submitItems() {
        adapter.submitList(
            favorites.map { pokemon ->
                FavoriteCardItem(
                    pokemon = pokemon,
                    detailState = detailStates[pokemon.id],
                    isExpanded = pokemon.id in expandedIds,
                )
            },
        )
    }

    private fun toggleDetails(pokemon: PokemonPreview) {
        if (!expandedIds.remove(pokemon.id)) {
            expandedIds.add(pokemon.id)
            favoritesViewModel.loadDetail(pokemon.id)
        }
        submitItems()
    }

    private fun removeFavorite(pokemon: PokemonPreview) {
        favoritesViewModel.remove(pokemon.id)
        showRemovedMessage()
    }

    private fun showRemovedMessage() {
        val currentBinding = _binding ?: return
        messageHideRunnable?.let { runnable -> currentBinding.root.removeCallbacks(runnable) }
        currentBinding.messageToast.animate().cancel()
        currentBinding.messageToast.visibility = View.VISIBLE
        currentBinding.messageToast.alpha = 0f
        currentBinding.messageToast.animate()
            .alpha(1f)
            .setDuration(MESSAGE_FADE_DURATION_MS)
            .start()

        val hideRunnable = Runnable {
            val binding = _binding ?: return@Runnable
            binding.messageToast.animate()
                .alpha(0f)
                .setDuration(MESSAGE_FADE_DURATION_MS)
                .withEndAction { _binding?.messageToast?.visibility = View.GONE }
                .start()
        }
        messageHideRunnable = hideRunnable
        currentBinding.root.postDelayed(hideRunnable, MESSAGE_HOLD_DURATION_MS)
    }

    private fun openPokemon(pokemon: PokemonPreview) {
        findNavController().navigate(
            R.id.action_collectionFragment_to_pokemonFragment,
            Bundle().apply { putInt(PokemonFragment.ARG_POKEMON_ID, pokemon.id) },
        )
    }

    private companion object {
        const val MESSAGE_FADE_DURATION_MS = 200L
        const val MESSAGE_HOLD_DURATION_MS = 3000L
    }
}
