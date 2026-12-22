package com.example.lilpokedex.data.compare

data class ComparisonResult(
    val winnerName: String,
    val pokemonAWinChance: Double,
    val pokemonBWinChance: Double,
    val turnsToWinA: Int,
    val turnsToWinB: Int,
)
