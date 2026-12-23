package com.example.lilpokedex.data

import com.example.lilpokedex.data.api.PokeApi
import com.example.lilpokedex.data.api.PokeApiClient
import com.example.lilpokedex.data.api.PokemonListResponse
import com.example.lilpokedex.data.api.PokemonResponse
import com.example.lilpokedex.data.api.TypeResponse
import com.example.lilpokedex.data.api.toDetail
import com.example.lilpokedex.data.model.PokemonDetail
import com.example.lilpokedex.data.model.PokemonPreview
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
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

    /**
     * Параллельно загружает справочник типов и возвращает карту id -> основной тип (slot == 1).
     * Ошибки отдельных запросов не прерывают остальные: карта заполняется тем, что удалось получить.
     */
    fun loadTypeMap(onSuccess: (Map<Int, String>) -> Unit) {
        val typeMap = ConcurrentHashMap<Int, String>()
        val remaining = AtomicInteger(TYPE_NAMES.size)

        fun finishOne() {
            if (remaining.decrementAndGet() == 0) {
                onSuccess(typeMap.toMap())
            }
        }

        TYPE_NAMES.forEach { typeName ->
            api.getType(typeName).enqueue(object : Callback<TypeResponse> {
                override fun onResponse(
                    call: Call<TypeResponse>,
                    response: Response<TypeResponse>,
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body != null) {
                        body.pokemon
                            .filter { slot -> slot.slot == PRIMARY_TYPE_SLOT }
                            .forEach { slot ->
                                runCatching {
                                    PokeApiClient.idFromUrl(slot.pokemon.url)
                                }.getOrNull()?.let { id ->
                                    typeMap[id] = typeName
                                }
                            }
                    }
                    finishOne()
                }

                override fun onFailure(call: Call<TypeResponse>, t: Throwable) {
                    finishOne()
                }
            })
        }
    }

    private companion object {
        const val POKEDEX_LIMIT = 150
        const val PRIMARY_TYPE_SLOT = 1

        val TYPE_NAMES = listOf(
            "normal", "fire", "water", "electric", "grass", "ice",
            "fighting", "poison", "ground", "flying", "psychic", "bug",
            "rock", "ghost", "dragon", "dark", "steel", "fairy",
        )
    }
}
