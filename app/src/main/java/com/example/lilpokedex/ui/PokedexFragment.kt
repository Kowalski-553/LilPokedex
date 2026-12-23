package com.example.lilpokedex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.lilpokedex.R
import com.example.lilpokedex.data.model.PokemonPreview
import com.example.lilpokedex.databinding.FragmentPokedexBinding
import com.example.lilpokedex.viewmodel.FavoritesViewModel
import com.example.lilpokedex.viewmodel.PokedexUiState
import com.example.lilpokedex.viewmodel.PokedexViewModel

class PokedexFragment : Fragment() {

    private var _binding: FragmentPokedexBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PokedexViewModel by viewModels()
    private val favoritesViewModel: FavoritesViewModel by activityViewModels()

    private val adapter = PokemonAdapter(
        onPokemonClick = { pokemon -> openPokemon(pokemon) },
        onFavoriteClick = { pokemon, anchor -> toggleFavorite(pokemon, anchor) },
    )

    private var allPokemons: List<PokemonPreview> = emptyList()
    private var favoriteIds: Set<Int> = emptySet()
    private var typeMap: Map<Int, String> = emptyMap()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPokedexBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.pokemonList.layoutManager = GridLayoutManager(requireContext(), GRID_COLUMNS)
        binding.pokemonList.adapter = adapter
        binding.pokemonList.itemAnimator = null

        binding.retryButton.setOnClickListener { viewModel.retry() }

        viewModel.state.observe(viewLifecycleOwner) { state -> render(state) }
        favoritesViewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            favoriteIds = favorites.map { pokemon -> pokemon.id }.toSet()
            submitItems()
        }
        viewModel.typeMap.observe(viewLifecycleOwner) { types ->
            typeMap = types
            submitItems()
        }
        viewModel.loadPokedex()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.pokemonList.adapter = null
        _binding = null
    }

    private fun render(state: PokedexUiState) {
        binding.progress.isVisible = state is PokedexUiState.Loading
        binding.pokemonList.isVisible = state is PokedexUiState.Success
        binding.errorGroup.isVisible = state is PokedexUiState.Error

        when (state) {
            is PokedexUiState.Success -> {
                allPokemons = state.pokemons
                submitItems()
            }

            is PokedexUiState.Error -> binding.errorMessage.text = buildErrorMessage(state.message)
            PokedexUiState.Loading -> Unit
        }
    }

    private fun submitItems() {
        adapter.submitList(
            allPokemons.map { pokemon ->
                PokemonCardItem(
                    pokemon = pokemon,
                    isFavorite = pokemon.id in favoriteIds,
                    primaryType = typeMap[pokemon.id],
                )
            },
        )
    }

    private fun toggleFavorite(pokemon: PokemonPreview, anchor: View) {
        val adding = !favoritesViewModel.isFavorite(pokemon.id)
        favoritesViewModel.toggle(pokemon)
        FavoriteCoinAnimator.play(requireActivity(), anchor, adding)
    }

    private fun buildErrorMessage(details: String?): String =
        if (details.isNullOrBlank()) {
            getString(R.string.pokedex_load_error)
        } else {
            getString(R.string.pokedex_load_error_with_details, details)
        }

    private fun openPokemon(pokemon: PokemonPreview) {
        findNavController().navigate(
            R.id.action_pokedexFragment_to_pokemonFragment,
            Bundle().apply { putInt(PokemonFragment.ARG_POKEMON_ID, pokemon.id) },
        )
    }

    private companion object {
        const val GRID_COLUMNS = 2
    }
}
