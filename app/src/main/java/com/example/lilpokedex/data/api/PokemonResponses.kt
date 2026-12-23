package com.example.lilpokedex.data.api

import com.example.lilpokedex.data.model.PokemonDetail
import com.example.lilpokedex.data.model.PokemonStat
import com.google.gson.annotations.SerializedName

data class PokemonListResponse(
    val count: Int,
    val results: List<PokemonListItemResponse>,
)

data class PokemonListItemResponse(
    val name: String,
    val url: String,
)

data class PokemonResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: SpritesResponse,
    val types: List<TypeSlotResponse>,
    val stats: List<StatSlotResponse>,
    val abilities: List<AbilitySlotResponse>,
)

data class SpritesResponse(
    @SerializedName("front_default")
    val frontDefault: String?,
    val other: OtherSpritesResponse?,
)

data class OtherSpritesResponse(
    @SerializedName("official-artwork")
    val officialArtwork: OfficialArtworkResponse?,
)

data class OfficialArtworkResponse(
    @SerializedName("front_default")
    val frontDefault: String?,
)

data class TypeSlotResponse(
    val slot: Int,
    val type: NamedResourceResponse,
)

data class StatSlotResponse(
    @SerializedName("base_stat")
    val baseStat: Int,
    val stat: NamedResourceResponse,
)

data class AbilitySlotResponse(
    val slot: Int,
    val ability: NamedResourceResponse,
)

data class NamedResourceResponse(
    val name: String,
    val url: String,
)

data class TypeResponse(
    val pokemon: List<TypePokemonSlotResponse>,
)

data class TypePokemonSlotResponse(
    val slot: Int,
    val pokemon: NamedResourceResponse,
)

private const val DECIMETERS_PER_METER = 10.0
private const val HECTOGRAMS_PER_KILOGRAM = 10.0

fun PokemonResponse.toDetail(): PokemonDetail = PokemonDetail(
    id = id,
    name = name,
    heightMeters = height / DECIMETERS_PER_METER,
    weightKg = weight / HECTOGRAMS_PER_KILOGRAM,
    imageUrl = sprites.other?.officialArtwork?.frontDefault ?: sprites.frontDefault,
    types = types.sortedBy { it.slot }.map { it.type.name },
    stats = stats.map { PokemonStat(name = it.stat.name, value = it.baseStat) },
    abilities = abilities.sortedBy { it.slot }.map { it.ability.name },
)
