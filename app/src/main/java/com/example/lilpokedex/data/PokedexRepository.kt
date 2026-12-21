package com.example.lilpokedex.data

import com.example.lilpokedex.data.api.PokeApi
import com.example.lilpokedex.data.api.PokeApiClient
import com.example.lilpokedex.data.api.PokemonListResponse
import com.example.lilpokedex.data.api.PokemonResponse
import com.example.lilpokedex.data.api.toDetail
import com.example.lilpokedex.data.model.PokemonDetail
import com.example.lilpokedex.data.model.PokemonPreview
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PokedexRepository(
    private val api: PokeApi = PokeApiClient.api,
) {

    fun loadPokedex(
        onSuccess: (List<PokemonPreview>) -> Unit,
        onError: (Throwable?) -> Unit,
    ) {
        api.getPokemonList(POKEDEX_LIMIT, 0).enqueue(object : Callback<PokemonListResponse> {
            override fun onResponse(
                call: Call<PokemonListResponse>,
                response: Response<PokemonListResponse>,
            ) {
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val pokemons = body.results.map { item ->
                        PokemonPreview(
                            id = PokeApiClient.idFromUrl(item.url),
                            name = item.name,
                        )
                    }
                    onSuccess(pokemons)
                } else {
                    onError(null)
                }
            }

            override fun onFailure(call: Call<PokemonListResponse>, t: Throwable) {
                onError(t)
            }
        })
    }

    fun loadPokemon(
        id: Int,
        onSuccess: (PokemonDetail) -> Unit,
        onError: (Throwable?) -> Unit,
    ) {
        api.getPokemon(id).enqueue(object : Callback<PokemonResponse> {
            override fun onResponse(
                call: Call<PokemonResponse>,
                response: Response<PokemonResponse>,
            ) {
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    onSuccess(body.toDetail())
                } else {
                    onError(null)
                }
            }

            override fun onFailure(call: Call<PokemonResponse>, t: Throwable) {
                onError(t)
            }
        })
    }

    private companion object {
        const val POKEDEX_LIMIT = 150
    }
}
