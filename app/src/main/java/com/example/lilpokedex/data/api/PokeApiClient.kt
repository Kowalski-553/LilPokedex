package com.example.lilpokedex.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object PokeApiClient {

    private const val BASE_URL = "https://pokeapi.co/api/v2/"
    private const val ARTWORK_URL_TEMPLATE =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/%d.png"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: PokeApi = retrofit.create(PokeApi::class.java)

    fun artworkUrl(id: Int): String = ARTWORK_URL_TEMPLATE.format(id)

    fun idFromUrl(url: String): Int = url.trimEnd('/').substringAfterLast('/').toInt()
}
