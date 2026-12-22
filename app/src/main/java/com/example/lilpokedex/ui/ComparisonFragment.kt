package com.example.lilpokedex.ui

import android.os.Bundle
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import coil.load
import com.example.lilpokedex.R
import com.example.lilpokedex.data.api.PokeApiClient
import com.example.lilpokedex.data.compare.ComparisonResult
import com.example.lilpokedex.data.model.PokemonDetail
import com.example.lilpokedex.data.model.PokemonPreview
import com.example.lilpokedex.databinding.DialogPokemonPickerBinding
import com.example.lilpokedex.databinding.FragmentComparisonBinding
import com.example.lilpokedex.databinding.ViewCompareStatRowBinding
import com.example.lilpokedex.viewmodel.ComparisonResultState
import com.example.lilpokedex.viewmodel.ComparisonUiState
import com.example.lilpokedex.viewmodel.ComparisonViewModel
import com.example.lilpokedex.viewmodel.FavoritesViewModel
import com.example.lilpokedex.viewmodel.PokedexUiState
import com.example.lilpokedex.viewmodel.PokedexViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ComparisonFragment : Fragment() {

    private var _binding: FragmentComparisonBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ComparisonViewModel by viewModels()
    private val pokedexViewModel: PokedexViewModel by viewModels()
    private val favoritesViewModel: FavoritesViewModel by activityViewModels()

    private var pickerDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentComparisonBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.pickFirstButton.setOnClickListener { showPicker(Slot.FIRST) }
        binding.pickSecondButton.setOnClickListener { showPicker(Slot.SECOND) }
        binding.swapButton.setOnClickListener {
            viewModel.swap()
            animateSwapButton()
        }
        binding.compareButton.setOnClickListener { viewModel.compare() }
        binding.comparisonRetryButton.setOnClickListener { viewModel.retry() }

        viewModel.state.observe(viewLifecycleOwner) { state -> render(state) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        pickerDialog?.dismiss()
        pickerDialog = null
        _binding = null
    }

    private fun render(state: ComparisonUiState) {
        TransitionManager.beginDelayedTransition(binding.comparisonContent, AutoTransition())

        bindSlot(
            image = binding.firstImage,
            name = binding.firstName,
            button = binding.pickFirstButton,
            pokemon = state.first,
        )
        bindSlot(
            image = binding.secondImage,
            name = binding.secondName,
            button = binding.pickSecondButton,
            pokemon = state.second,
        )

        val isLoading = state.resultState is ComparisonResultState.Loading
        val canCompare = state.first != null &&
            state.second != null &&
            state.first?.id != state.second?.id
        binding.compareButton.isEnabled = canCompare && !isLoading
        binding.swapButton.isEnabled = !isLoading

        when (val resultState = state.resultState) {
            ComparisonResultState.Idle -> {
                binding.comparisonProgress.isVisible = false
                binding.comparisonErrorGroup.isVisible = false
                binding.resultGroup.isVisible = false
            }

            ComparisonResultState.Loading -> {
                binding.comparisonProgress.isVisible = true
                binding.comparisonErrorGroup.isVisible = false
                binding.resultGroup.isVisible = false
            }

            is ComparisonResultState.Error -> {
                binding.comparisonProgress.isVisible = false
                binding.comparisonErrorGroup.isVisible = true
                binding.comparisonErrorMessage.text = buildErrorMessage(resultState.message)
                binding.resultGroup.isVisible = false
            }

            is ComparisonResultState.Success -> {
                binding.comparisonProgress.isVisible = false
                binding.comparisonErrorGroup.isVisible = false
                bindResult(
                    first = resultState.first,
                    second = resultState.second,
                    result = resultState.result,
                )
                binding.resultGroup.isVisible = true
            }
        }
    }

    private fun bindSlot(
        image: ImageView,
        name: TextView,
        button: MaterialButton,
        pokemon: PokemonPreview?,
    ) {
        if (pokemon == null) {
            image.setImageResource(R.drawable.ic_pokeball)
            image.contentDescription = null
            name.text = getString(R.string.comparison_not_selected)
            button.setText(R.string.comparison_pick)
            return
        }

        val displayName = formatPokemonName(pokemon.name)
        image.load(PokeApiClient.artworkUrl(pokemon.id)) {
            crossfade(true)
            placeholder(R.drawable.ic_pokeball)
            error(R.drawable.ic_pokeball)
        }
        image.contentDescription = displayName
        name.text = displayName
        button.setText(R.string.comparison_change)
    }

    private fun bindResult(
        first: PokemonDetail,
        second: PokemonDetail,
        result: ComparisonResult,
    ) {
        val firstName = formatPokemonName(first.name)
        val secondName = formatPokemonName(second.name)

        binding.winnerName.text = formatPokemonName(result.winnerName)
        binding.winChances.text = getString(
            R.string.comparison_chances_format,
            firstName,
            result.pokemonAWinChance,
            secondName,
            result.pokemonBWinChance,
        )
        binding.turnsToWin.text = getString(
            R.string.comparison_turns_format,
            firstName,
            formatTurns(result.turnsToWinA),
            secondName,
            formatTurns(result.turnsToWinB),
        )
        binding.firstStatHeader.text = firstName
        binding.secondStatHeader.text = secondName

        val firstStats = first.stats.associate { stat -> stat.name to stat.value }
        val secondStats = second.stats.associate { stat -> stat.name to stat.value }
        bindStatRow(binding.compareHp, R.string.stat_hp, firstStats[STAT_HP], secondStats[STAT_HP])
        bindStatRow(
            binding.compareAttack,
            R.string.stat_attack,
            firstStats[STAT_ATTACK],
            secondStats[STAT_ATTACK],
        )
        bindStatRow(
            binding.compareDefense,
            R.string.stat_defense,
            firstStats[STAT_DEFENSE],
            secondStats[STAT_DEFENSE],
        )
        bindStatRow(
            binding.compareSpecialAttack,
            R.string.stat_special_attack,
            firstStats[STAT_SPECIAL_ATTACK],
            secondStats[STAT_SPECIAL_ATTACK],
        )
        bindStatRow(
            binding.compareSpecialDefense,
            R.string.stat_special_defense,
            firstStats[STAT_SPECIAL_DEFENSE],
            secondStats[STAT_SPECIAL_DEFENSE],
        )
        bindStatRow(
            binding.compareSpeed,
            R.string.stat_speed,
            firstStats[STAT_SPEED],
            secondStats[STAT_SPEED],
        )
    }

    private fun bindStatRow(
        row: ViewCompareStatRowBinding,
        @StringRes labelRes: Int,
        firstValue: Int?,
        secondValue: Int?,
    ) {
        row.compareLabel.setText(labelRes)
        row.compareFirstValue.text = formatStatValue(firstValue)
        row.compareSecondValue.text = formatStatValue(secondValue)
    }

    private fun formatStatValue(value: Int?): String =
        value?.toString() ?: getString(R.string.value_unknown)

    private fun formatTurns(turns: Int): String =
        if (turns >= INFINITE_TURNS) {
            getString(R.string.comparison_turns_infinite)
        } else {
            turns.toString()
        }

    private fun buildErrorMessage(details: String?): String =
        if (details.isNullOrBlank()) {
            getString(R.string.comparison_load_error)
        } else {
            getString(R.string.comparison_load_error_with_details, details)
        }

    private fun animateSwapButton() {
        binding.swapButton.animate()
            .rotationBy(180f)
            .setDuration(SWAP_ANIMATION_DURATION_MS)
            .start()
    }

    private fun showPicker(slot: Slot) {
        pickerDialog?.dismiss()

        val dialogBinding = DialogPokemonPickerBinding.inflate(layoutInflater)
        val adapter = PokemonAdapter(
            onPokemonClick = { pokemon ->
                pickerDialog?.dismiss()
                when (slot) {
                    Slot.FIRST -> viewModel.selectFirst(pokemon)
                    Slot.SECOND -> viewModel.selectSecond(pokemon)
                }
            },
            onFavoriteClick = null,
        )
        var pokedexState: PokedexUiState = PokedexUiState.Loading
        var favoriteIds: Set<Int> = emptySet()

        fun updateContent() {
            when (val state = pokedexState) {
                PokedexUiState.Loading -> {
                    dialogBinding.pickerProgress.isVisible = true
                    dialogBinding.pickerErrorGroup.isVisible = false
                    dialogBinding.pickerList.isVisible = false
                    dialogBinding.pickerEmpty.isVisible = false
                }

                is PokedexUiState.Error -> {
                    dialogBinding.pickerProgress.isVisible = false
                    dialogBinding.pickerErrorGroup.isVisible = true
                    dialogBinding.pickerList.isVisible = false
                    dialogBinding.pickerEmpty.isVisible = false
                    dialogBinding.pickerErrorMessage.text = buildPokedexErrorMessage(state.message)
                }

                is PokedexUiState.Success -> {
                    dialogBinding.pickerProgress.isVisible = false
                    dialogBinding.pickerErrorGroup.isVisible = false
                    val favoritesOnly = dialogBinding.favoritesFilter.isChecked
                    val filtered = if (favoritesOnly) {
                        state.pokemons.filter { pokemon -> pokemon.id in favoriteIds }
                    } else {
                        state.pokemons
                    }
                    adapter.submitList(
                        filtered.map { pokemon ->
                            PokemonCardItem(
                                pokemon = pokemon,
                                isFavorite = pokemon.id in favoriteIds,
                            )
                        },
                    )
                    val isEmpty = filtered.isEmpty()
                    dialogBinding.pickerList.isVisible = !isEmpty
                    dialogBinding.pickerEmpty.isVisible = isEmpty
                    dialogBinding.pickerEmpty.setText(
                        if (favoritesOnly && favoriteIds.isEmpty()) {
                            R.string.picker_favorites_empty
                        } else {
                            R.string.picker_empty
                        },
                    )
                }
            }
        }

        dialogBinding.pickerList.layoutManager = GridLayoutManager(requireContext(), PICKER_COLUMNS)
        dialogBinding.pickerList.adapter = adapter
        dialogBinding.pickerList.itemAnimator = null
        dialogBinding.favoritesFilter.setOnCheckedChangeListener { _, _ -> updateContent() }
        dialogBinding.pickerRetryButton.setOnClickListener { pokedexViewModel.retry() }

        val pokedexObserver = Observer<PokedexUiState> { state ->
            pokedexState = state
            updateContent()
        }
        val favoritesObserver = Observer<List<PokemonPreview>> { favorites ->
            favoriteIds = favorites.map { pokemon -> pokemon.id }.toSet()
            updateContent()
        }
        pokedexViewModel.state.observe(viewLifecycleOwner, pokedexObserver)
        favoritesViewModel.favorites.observe(viewLifecycleOwner, favoritesObserver)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.picker_title)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.setOnDismissListener {
            pokedexViewModel.state.removeObserver(pokedexObserver)
            favoritesViewModel.favorites.removeObserver(favoritesObserver)
            dialogBinding.favoritesFilter.setOnCheckedChangeListener(null)
            dialogBinding.pickerList.adapter = null
            if (pickerDialog === dialog) {
                pickerDialog = null
            }
        }

        pickerDialog = dialog
        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * DIALOG_WIDTH_FRACTION).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        pokedexViewModel.loadPokedex()
    }

    private fun buildPokedexErrorMessage(details: String?): String =
        if (details.isNullOrBlank()) {
            getString(R.string.pokedex_load_error)
        } else {
            getString(R.string.pokedex_load_error_with_details, details)
        }

    private enum class Slot {
        FIRST,
        SECOND,
    }

    private companion object {
        const val PICKER_COLUMNS = 2
        const val DIALOG_WIDTH_FRACTION = 0.92f
        const val SWAP_ANIMATION_DURATION_MS = 250L
        const val INFINITE_TURNS = 999

        const val STAT_HP = "hp"
        const val STAT_ATTACK = "attack"
        const val STAT_DEFENSE = "defense"
        const val STAT_SPECIAL_ATTACK = "special-attack"
        const val STAT_SPECIAL_DEFENSE = "special-defense"
        const val STAT_SPEED = "speed"
    }
}
