package com.example.lilpokedex.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.lilpokedex.data.PokedexRepository
import com.example.lilpokedex.data.model.PokemonPreview

sealed interface PokedexUiState {
    data object Loading : PokedexUiState
    data class Success(val pokemons: List<PokemonPreview>) : PokedexUiState
    data class Error(val message: String?) : PokedexUiState
}

class PokedexViewModel(
    private val repository: PokedexRepository = PokedexRepository(),
) : ViewModel() {

    private val _state = MutableLiveData<PokedexUiState>(PokedexUiState.Loading)
    val state: LiveData<PokedexUiState> = _state

    private var loadStarted = false

    fun loadPokedex() {
        if (loadStarted) return
        loadStarted = true
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        _state.value = PokedexUiState.Loading
        repository.loadPokedex(
            onSuccess = { pokemons -> _state.value = PokedexUiState.Success(pokemons) },
            onError = { error -> _state.value = PokedexUiState.Error(error?.message) },
        )
    }
}
