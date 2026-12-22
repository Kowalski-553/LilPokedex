package com.example.lilpokedex.data.favorites

import android.content.Context
import androidx.core.content.edit
import com.example.lilpokedex.data.model.PokemonPreview
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

class FavoritesStore(context: Context) {

    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )
    private val gson = Gson()

    fun load(): List<PokemonPreview> {
        val json = preferences.getString(KEY_FAVORITES, null) ?: return emptyList()
        return try {
            gson.fromJson(json, Array<PokemonPreview>::class.java)
                ?.toList()
                ?.distinctBy { pokemon -> pokemon.id }
                .orEmpty()
        } catch (exception: JsonSyntaxException) {
            emptyList()
        }
    }

    fun save(pokemons: List<PokemonPreview>) {
        preferences.edit {
            putString(KEY_FAVORITES, gson.toJson(pokemons))
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "favorites_prefs"
        const val KEY_FAVORITES = "favorites"
    }
}
