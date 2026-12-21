package com.example.lilpokedex.data.model

data class PokemonDetail(
    val id: Int,
    val name: String,
    val heightMeters: Double,
    val weightKg: Double,
    val imageUrl: String?,
    val types: List<String>,
    val stats: List<PokemonStat>,
    val abilities: List<String>,
)

data class PokemonStat(
    val name: String,
    val value: Int,
)
