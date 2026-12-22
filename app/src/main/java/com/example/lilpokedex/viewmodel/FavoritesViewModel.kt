package com.example.lilpokedex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.lilpokedex.data.PokedexRepository
import com.example.lilpokedex.data.favorites.FavoritesStore
import com.example.lilpokedex.data.model.PokemonDetail
import com.example.lilpokedex.data.model.PokemonPreview

sealed interface FavoriteDetailState {
    data object Loading : FavoriteDetailState
    data class Success(val detail: PokemonDetail) : FavoriteDetailState
    data class Error(val message: String?) : FavoriteDetailState
}

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val store = FavoritesStore(application)
    private val repository = PokedexRepository()

    private val _favorites = MutableLiveData<List<PokemonPreview>>(store.load())
    val favorites: LiveData<List<PokemonPreview>> = _favorites

    private val _details = MutableLiveData<Map<Int, FavoriteDetailState>>(emptyMap())
    val details: LiveData<Map<Int, FavoriteDetailState>> = _details

    fun isFavorite(id: Int): Boolean =
        _favorites.value.orEmpty().any { pokemon -> pokemon.id == id }

    fun toggle(pokemon: PokemonPreview) {
        val current = _favorites.value.orEmpty()
        val updated = if (current.any { item -> item.id == pokemon.id }) {
            current.filterNot { item -> item.id == pokemon.id }
        } else {
            current + pokemon
        }
        updateFavorites(updated)
    }

    fun remove(id: Int) {
        val current = _favorites.value.orEmpty()
        val updated = current.filterNot { pokemon -> pokemon.id == id }
        if (updated.size == current.size) return
        updateFavorites(updated)
    }

    fun loadDetail(id: Int) {
        loadDetail(id, force = false)
    }

    fun retryDetail(id: Int) {
        loadDetail(id, force = true)
    }

    private fun loadDetail(id: Int, force: Boolean) {
        val current = _details.value?.get(id)
        if (!force && (current is FavoriteDetailState.Loading || current is FavoriteDetailState.Success)) {
            return
        }
        updateDetail(id, FavoriteDetailState.Loading)
        repository.loadPokemon(
            id = id,
            onSuccess = { detail -> updateDetail(id, FavoriteDetailState.Success(detail)) },
            onError = { error -> updateDetail(id, FavoriteDetailState.Error(error?.message)) },
        )
    }

    private fun updateFavorites(pokemons: List<PokemonPreview>) {
        store.save(pokemons)
        _favorites.value = pokemons
    }

    private fun updateDetail(id: Int, state: FavoriteDetailState) {
        _details.value = _details.value.orEmpty() + (id to state)
    }
}
