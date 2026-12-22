package com.example.lilpokedex.data.compare

import com.example.lilpokedex.data.model.PokemonDetail

data class PokemonBattleData(
    val name: String,
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val spAttack: Int,
    val spDefense: Int,
    val speed: Int,
    val types: List<String>,
    val abilities: List<String>,
)

fun PokemonDetail.toBattleData(): PokemonBattleData {
    val statsMap = stats.associate { stat -> stat.name to stat.value }
    return PokemonBattleData(
        name = name,
        hp = statsMap[STAT_HP] ?: 0,
        attack = statsMap[STAT_ATTACK] ?: 0,
        defense = statsMap[STAT_DEFENSE] ?: 0,
        spAttack = statsMap[STAT_SPECIAL_ATTACK] ?: 0,
        spDefense = statsMap[STAT_SPECIAL_DEFENSE] ?: 0,
        speed = statsMap[STAT_SPEED] ?: 0,
        types = types,
        abilities = abilities,
    )
}

private const val STAT_HP = "hp"
private const val STAT_ATTACK = "attack"
private const val STAT_DEFENSE = "defense"
private const val STAT_SPECIAL_ATTACK = "special-attack"
private const val STAT_SPECIAL_DEFENSE = "special-defense"
private const val STAT_SPEED = "speed"
