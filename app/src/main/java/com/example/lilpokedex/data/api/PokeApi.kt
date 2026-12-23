package com.example.lilpokedex.data.api

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApi {

    @GET("pokemon")
    fun getPokemonList(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
    ): Call<PokemonListResponse>

    @GET("pokemon/{id}")
    fun getPokemon(@Path("id") id: Int): Call<PokemonResponse>

    @GET("type/{name}")
    fun getType(@Path("name") name: String): Call<TypeResponse>
}
