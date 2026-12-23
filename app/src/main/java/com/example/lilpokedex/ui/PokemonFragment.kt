package com.example.lilpokedex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.lilpokedex.R
import com.example.lilpokedex.data.api.PokeApiClient
import com.example.lilpokedex.data.model.PokemonDetail
import com.example.lilpokedex.data.model.PokemonPreview
import com.example.lilpokedex.databinding.FragmentPokemonBinding
import com.example.lilpokedex.databinding.ViewStatRowBinding
import com.example.lilpokedex.ui.design.TypeColors
import com.example.lilpokedex.ui.design.applyArtworkRing
import com.example.lilpokedex.ui.design.applyTypeChip
import com.example.lilpokedex.viewmodel.FavoritesViewModel
import com.example.lilpokedex.viewmodel.PokemonUiState
import com.example.lilpokedex.viewmodel.PokemonViewModel

class PokemonFragment : Fragment() {

    private var _binding: FragmentPokemonBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PokemonViewModel by viewModels()
    private val favoritesViewModel: FavoritesViewModel by activityViewModels()

    private var currentPokemon: PokemonDetail? = null

    private val pokemonId: Int
        get() = requireArguments().getInt(ARG_POKEMON_ID)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPokemonBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.retryButton.setOnClickListener { viewModel.retry() }
        binding.favoriteButton.setOnClickListener {
            val pokemon = currentPokemon ?: return@setOnClickListener
            val preview = PokemonPreview(id = pokemon.id, name = pokemon.name)
            val adding = !favoritesViewModel.isFavorite(preview.id)
            favoritesViewModel.toggle(preview)
            FavoriteCoinAnimator.play(requireActivity(), binding.favoriteButton, adding)
        }

        viewModel.state.observe(viewLifecycleOwner) { state -> render(state) }
        favoritesViewModel.favorites.observe(viewLifecycleOwner) { updateFavoriteButton() }
        viewModel.loadPokemon(pokemonId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        currentPokemon = null
        _binding = null
    }

    private fun render(state: PokemonUiState) {
        binding.progress.isVisible = state is PokemonUiState.Loading
        binding.errorGroup.isVisible = state is PokemonUiState.Error
        binding.contentGroup.isVisible = state is PokemonUiState.Success

        when (state) {
            is PokemonUiState.Success -> bindPokemon(state.pokemon)
            is PokemonUiState.Error -> binding.errorMessage.text = buildErrorMessage(state.message)
            PokemonUiState.Loading -> Unit
        }
    }

    private fun bindPokemon(pokemon: PokemonDetail) {
        currentPokemon = pokemon
        val displayName = formatPokemonName(pokemon.name)
        val primaryType = pokemon.types.firstOrNull()
        val typeColor = TypeColors.color(requireContext(), primaryType)

        updateFavoriteButton()
        binding.heroCard.strokeColor = typeColor
        binding.pokemonImage.applyArtworkRing(typeColor)
        binding.pokemonImage.load(pokemon.imageUrl ?: PokeApiClient.artworkUrl(pokemon.id)) {
            crossfade(true)
            placeholder(R.drawable.ic_pokeball)
            error(R.drawable.ic_pokeball)
        }
        binding.pokemonNumber.text = formatPokemonNumber(pokemon.id)
        binding.pokemonName.text = displayName
        bindTypeChip(binding.pokemonTypes, pokemon.types.getOrNull(0))
        bindTypeChip(binding.pokemonTypesSecond, pokemon.types.getOrNull(1))
        binding.pokemonHeight.text = getString(R.string.pokemon_height_format, pokemon.heightMeters)
        binding.pokemonWeight.text = getString(R.string.pokemon_weight_format, pokemon.weightKg)
        binding.pokemonAbilities.text = pokemon.abilities
            .joinToString(ABILITY_SEPARATOR) { ability -> formatPokemonName(ability) }
            .ifEmpty { getString(R.string.value_unknown) }

        val stats = pokemon.stats.associate { it.name to it.value }
        bindStatRow(binding.statHp, R.string.stat_hp, stats[STAT_HP], typeColor)
        bindStatRow(binding.statAttack, R.string.stat_attack, stats[STAT_ATTACK], typeColor)
        bindStatRow(binding.statDefense, R.string.stat_defense, stats[STAT_DEFENSE], typeColor)
        bindStatRow(
            binding.statSpecialAttack,
            R.string.stat_special_attack,
            stats[STAT_SPECIAL_ATTACK],
            typeColor,
        )
        bindStatRow(
            binding.statSpecialDefense,
            R.string.stat_special_defense,
            stats[STAT_SPECIAL_DEFENSE],
            typeColor,
        )
        bindStatRow(binding.statSpeed, R.string.stat_speed, stats[STAT_SPEED], typeColor)
    }

    private fun bindTypeChip(view: android.widget.TextView, type: String?) {
        if (type == null) {
            view.isVisible = false
            return
        }
        view.isVisible = true
        view.applyTypeChip(type)
    }

    private fun bindStatRow(
        row: ViewStatRowBinding,
        @StringRes labelRes: Int,
        value: Int?,
        typeColor: Int,
    ) {
        row.statLabel.setText(labelRes)
        val valueText = value?.toString() ?: getString(R.string.value_unknown)
        row.statValue.text = valueText
        row.statBar.setStat(value ?: 0, typeColor)
        row.statBar.contentDescription = getString(labelRes) + ": " + valueText
    }

    private fun updateFavoriteButton() {
        val isFavorite = favoritesViewModel.isFavorite(pokemonId)
        binding.favoriteButton.setImageResource(
            if (isFavorite) R.drawable.ic_favorite_on else R.drawable.ic_favorite_off,
        )
        binding.favoriteButton.contentDescription = getString(
            if (isFavorite) R.string.favorite_remove else R.string.favorite_add,
        )
    }

    private fun buildErrorMessage(details: String?): String =
        if (details.isNullOrBlank()) {
            getString(R.string.pokemon_load_error)
        } else {
            getString(R.string.pokemon_load_error_with_details, details)
        }

    companion object {
        const val ARG_POKEMON_ID = "pokemonId"
        private const val ABILITY_SEPARATOR = ", "

        private const val STAT_HP = "hp"
        private const val STAT_ATTACK = "attack"
        private const val STAT_DEFENSE = "defense"
        private const val STAT_SPECIAL_ATTACK = "special-attack"
        private const val STAT_SPECIAL_DEFENSE = "special-defense"
        private const val STAT_SPEED = "speed"
    }
}
