package com.example.lilpokedex.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.lilpokedex.data.PokedexRepository
import com.example.lilpokedex.data.model.PokemonDetail

sealed interface PokemonUiState {
    data object Loading : PokemonUiState
    data class Success(val pokemon: PokemonDetail) : PokemonUiState
    data class Error(val message: String?) : PokemonUiState
}

class PokemonViewModel(
    private val repository: PokedexRepository = PokedexRepository(),
) : ViewModel() {

    private val _state = MutableLiveData<PokemonUiState>(PokemonUiState.Loading)
    val state: LiveData<PokemonUiState> = _state

    private var loadedPokemonId: Int? = null

    fun loadPokemon(id: Int) {
        if (loadedPokemonId == id) return
        loadedPokemonId = id
        load(id)
    }

    fun retry() {
        loadedPokemonId?.let { load(it) }
    }

    private fun load(id: Int) {
        _state.value = PokemonUiState.Loading
        repository.loadPokemon(
            id = id,
            onSuccess = { pokemon -> _state.value = PokemonUiState.Success(pokemon) },
            onError = { error -> _state.value = PokemonUiState.Error(error?.message) },
        )
    }
}
