package com.example.lilpokedex.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.lilpokedex.data.PokedexRepository
import com.example.lilpokedex.data.compare.ComparisonResult
import com.example.lilpokedex.data.compare.PokemonBattleCalculator
import com.example.lilpokedex.data.compare.toBattleData
import com.example.lilpokedex.data.model.PokemonDetail
import com.example.lilpokedex.data.model.PokemonPreview

sealed interface ComparisonResultState {
    data object Idle : ComparisonResultState
    data object Loading : ComparisonResultState
    data class Success(
        val first: PokemonDetail,
        val second: PokemonDetail,
        val result: ComparisonResult,
    ) : ComparisonResultState

    data class Error(val message: String?) : ComparisonResultState
}

data class ComparisonUiState(
    val first: PokemonPreview? = null,
    val second: PokemonPreview? = null,
    val resultState: ComparisonResultState = ComparisonResultState.Idle,
)

class ComparisonViewModel(
    private val repository: PokedexRepository = PokedexRepository(),
) : ViewModel() {

    private val _state = MutableLiveData(ComparisonUiState())
    val state: LiveData<ComparisonUiState> = _state

    private var requestId = 0

    fun selectFirst(pokemon: PokemonPreview) {
        val current = _state.value ?: return
        requestId++
        _state.value = current.copy(first = pokemon, resultState = ComparisonResultState.Idle)
    }

    fun selectSecond(pokemon: PokemonPreview) {
        val current = _state.value ?: return
        requestId++
        _state.value = current.copy(second = pokemon, resultState = ComparisonResultState.Idle)
    }

    fun swap() {
        val current = _state.value ?: return
        val swappedSelections = current.copy(
            first = current.second,
            second = current.first,
        )
        when (val resultState = current.resultState) {
            is ComparisonResultState.Success -> {
                val swappedResult = PokemonBattleCalculator.compare(
                    pokemonA = resultState.second.toBattleData(),
                    pokemonB = resultState.first.toBattleData(),
                )
                _state.value = swappedSelections.copy(
                    resultState = ComparisonResultState.Success(
                        first = resultState.second,
                        second = resultState.first,
                        result = swappedResult,
                    ),
                )
            }

            else -> {
                requestId++
                _state.value = swappedSelections.copy(resultState = ComparisonResultState.Idle)
            }
        }
    }

    fun compare() {
        val current = _state.value ?: return
        val first = current.first ?: return
        val second = current.second ?: return
        if (first.id == second.id) return
        val currentRequest = ++requestId
        _state.value = current.copy(resultState = ComparisonResultState.Loading)

        repository.loadPokemon(
            id = first.id,
            onSuccess = { firstDetail ->
                if (currentRequest != requestId) return@loadPokemon
                repository.loadPokemon(
                    id = second.id,
                    onSuccess = { secondDetail ->
                        if (currentRequest != requestId) return@loadPokemon
                        val result = PokemonBattleCalculator.compare(
                            pokemonA = firstDetail.toBattleData(),
                            pokemonB = secondDetail.toBattleData(),
                        )
                        val latest = _state.value ?: return@loadPokemon
                        if (latest.first?.id == first.id && latest.second?.id == second.id) {
                            _state.value = latest.copy(
                                resultState = ComparisonResultState.Success(
                                    first = firstDetail,
                                    second = secondDetail,
                                    result = result,
                                ),
                            )
                        }
                    },
                    onError = { error ->
                        if (currentRequest != requestId) return@loadPokemon
                        _state.value = _state.value?.copy(
                            resultState = ComparisonResultState.Error(error?.message),
                        )
                    },
                )
            },
            onError = { error ->
                if (currentRequest != requestId) return@loadPokemon
                _state.value = _state.value?.copy(
                    resultState = ComparisonResultState.Error(error?.message),
                )
            },
        )
    }

    fun retry() {
        val current = _state.value ?: return
        if (current.resultState is ComparisonResultState.Error) {
            compare()
        }
    }
}
