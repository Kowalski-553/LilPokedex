package com.example.lilpokedex.data.compare

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.round

// честно - эту хрень мне сгенерировал гугл, я просто скопировал. В итоге вроде расчеты похожи на правду,
// хоть и выглядят как записки сумасшедшее
object PokemonBattleCalculator {

    // Матрица эффективности: атака -> (защита -> множитель).
    private val typeChart: Map<String, Map<String, Double>> = mapOf(
        "normal" to mapOf("rock" to 0.5, "ghost" to 0.0, "steel" to 0.5),
        "fire" to mapOf("fire" to 0.5, "water" to 0.5, "grass" to 2.0, "ice" to 2.0, "bug" to 2.0, "rock" to 0.5, "dragon" to 0.5, "steel" to 2.0),
        "water" to mapOf("fire" to 2.0, "water" to 0.5, "grass" to 0.5, "ground" to 2.0, "rock" to 2.0, "dragon" to 0.5),
        "electric" to mapOf("water" to 2.0, "electric" to 0.5, "grass" to 0.5, "ground" to 0.0, "flying" to 2.0, "dragon" to 0.5),
        "grass" to mapOf("fire" to 0.5, "water" to 2.0, "grass" to 0.5, "poison" to 0.5, "ground" to 2.0, "flying" to 0.5, "bug" to 0.5, "rock" to 2.0, "dragon" to 0.5, "steel" to 0.5),
        "ice" to mapOf("fire" to 0.5, "water" to 0.5, "grass" to 2.0, "ice" to 0.5, "ground" to 2.0, "flying" to 2.0, "dragon" to 2.0, "steel" to 0.5),
        "fighting" to mapOf("normal" to 2.0, "ice" to 2.0, "poison" to 0.5, "flying" to 0.5, "psychic" to 0.5, "bug" to 0.5, "rock" to 2.0, "ghost" to 0.0, "dark" to 2.0, "steel" to 2.0, "fairy" to 0.5),
        "poison" to mapOf("grass" to 2.0, "poison" to 0.5, "ground" to 0.5, "rock" to 0.5, "ghost" to 0.5, "steel" to 0.0, "fairy" to 2.0),
        "ground" to mapOf("fire" to 2.0, "electric" to 2.0, "grass" to 0.5, "poison" to 2.0, "flying" to 0.0, "bug" to 0.5, "rock" to 2.0, "steel" to 2.0),
        "flying" to mapOf("electric" to 0.5, "grass" to 2.0, "fighting" to 2.0, "bug" to 2.0, "rock" to 0.5, "steel" to 0.5),
        "psychic" to mapOf("fighting" to 2.0, "poison" to 2.0, "psychic" to 0.5, "dark" to 0.0, "steel" to 0.5),
        "bug" to mapOf("fire" to 0.5, "grass" to 2.0, "fighting" to 0.5, "poison" to 0.5, "flying" to 0.5, "psychic" to 2.0, "ghost" to 0.5, "dark" to 2.0, "steel" to 0.5, "fairy" to 0.5),
        "rock" to mapOf("fire" to 2.0, "ice" to 2.0, "fighting" to 0.5, "ground" to 0.5, "flying" to 2.0, "bug" to 2.0, "steel" to 0.5),
        "ghost" to mapOf("normal" to 0.0, "psychic" to 2.0, "ghost" to 2.0, "dark" to 0.5),
        "dragon" to mapOf("dragon" to 2.0, "steel" to 0.5, "fairy" to 0.0),
        "dark" to mapOf("fighting" to 0.5, "psychic" to 2.0, "ghost" to 2.0, "dark" to 0.5, "fairy" to 0.5),
        "steel" to mapOf("fire" to 0.5, "water" to 0.5, "electric" to 0.5, "ice" to 2.0, "rock" to 2.0, "steel" to 0.5, "fairy" to 2.0),
        "fairy" to mapOf("fire" to 0.5, "fighting" to 2.0, "poison" to 0.5, "dragon" to 2.0, "dark" to 2.0, "steel" to 0.5),
    )

    fun compare(pokemonA: PokemonBattleData, pokemonB: PokemonBattleData): ComparisonResult {
        val dmgAtoB = calculateDamagePerTurn(attacker = pokemonA, defender = pokemonB)
        val dmgBtoA = calculateDamagePerTurn(attacker = pokemonB, defender = pokemonA)

        // Реальное HP на 50-м уровне
        val realHpA = pokemonA.hp + 75.0
        val realHpB = pokemonB.hp + 75.0

        // Защита от деления на ноль (если у соперника полный иммунитет ко всем типам)
        val turnsAtoWin = if (dmgAtoB > 0.0) ceil(realHpB / dmgAtoB).toInt() else NO_DAMAGE_TURNS
        val turnsBtoWin = if (dmgBtoA > 0.0) ceil(realHpA / dmgBtoA).toInt() else NO_DAMAGE_TURNS

        // Расчет справедливого индекса живучести с поправкой на скорость
        val survivalTimeA = if (dmgBtoA > 0.0) realHpA / dmgBtoA else MAX_SURVIVAL_TIME
        val survivalTimeB = if (dmgAtoB > 0.0) realHpB / dmgAtoB else MAX_SURVIVAL_TIME

        val speedFactorA = 1.0 + ((pokemonA.speed - pokemonB.speed) / 1000.0)
        val speedFactorB = 1.0 + ((pokemonB.speed - pokemonA.speed) / 1000.0)

        val scoreA = max(0.01, survivalTimeA * speedFactorA)
        val scoreB = max(0.01, survivalTimeB * speedFactorB)

        val chanceA = (scoreA / (scoreA + scoreB)) * 100.0
        val chanceB = 100.0 - chanceA

        // Определяем победителя дуэли по ходам и скорости
        val winner = when {
            turnsAtoWin < turnsBtoWin -> pokemonA.name
            turnsBtoWin < turnsAtoWin -> pokemonB.name
            pokemonA.speed > pokemonB.speed -> pokemonA.name
            pokemonB.speed > pokemonA.speed -> pokemonB.name
            else -> if (chanceA >= 50.0) pokemonA.name else pokemonB.name
        }

        // Округляем без String.format, чтобы результат не зависел от локали
        val roundedChanceA = round(chanceA * 10.0) / 10.0
        val roundedChanceB = round((100.0 - roundedChanceA) * 10.0) / 10.0

        return ComparisonResult(
            winnerName = winner,
            pokemonAWinChance = roundedChanceA,
            pokemonBWinChance = roundedChanceB,
            turnsToWinA = turnsAtoWin,
            turnsToWinB = turnsBtoWin,
        )
    }

    private fun calculateDamagePerTurn(attacker: PokemonBattleData, defender: PokemonBattleData): Double {
        // 1. Выбираем сильнейший тип атаки (физический или специальный)
        val (atkStat, defStat) = if (attacker.attack >= attacker.spAttack) {
            attacker.attack.toDouble() to defender.defense.toDouble().coerceAtLeast(1.0)
        } else {
            attacker.spAttack.toDouble() to defender.spDefense.toDouble().coerceAtLeast(1.0)
        }

        // 2. Ищем лучший STAB-множитель среди типов атакующего
        var bestTypeMultiplier = 0.0
        for (atkType in attacker.types) {
            val cleanAtkType = atkType.lowercase()
            var currentMult = getAbilityImmunityMultiplier(cleanAtkType, defender.abilities)

            if (currentMult > 0.0) {
                for (defType in defender.types) {
                    val effectiveness = typeChart[cleanAtkType]?.get(defType.lowercase()) ?: 1.0
                    currentMult *= effectiveness
                }
            }

            // Проверка на Wonder Guard (урон проходит только если суперэффективно >= 2.0)
            if (defender.abilities.any { ability -> ability.equals("wonder-guard", ignoreCase = true) } && currentMult < 2.0) {
                currentMult = 0.0
            }

            if (currentMult > bestTypeMultiplier) {
                bestTypeMultiplier = currentMult
            }
        }

        // Применяем STAB-бонус (1.5x), так как атакующий бьет своим родным типом
        val finalMultiplier = bestTypeMultiplier * STAB_MULTIPLIER

        if (finalMultiplier == 0.0) return 0.0

        // 3. Базовая формула урона на 50 уровне (при средней силе приема 80)
        val baseDamage = ((22.0 * 80.0 * (atkStat / defStat)) / 50.0) + 2.0
        return baseDamage * finalMultiplier
    }

    private fun getAbilityImmunityMultiplier(attackType: String, defenderAbilities: List<String>): Double {
        val lowerAbilities = defenderAbilities.map { ability -> ability.lowercase() }
        return when {
            attackType == "ground" && "levitate" in lowerAbilities -> 0.0
            attackType == "water" && lowerAbilities.any { it in WATER_IMMUNITY_ABILITIES } -> 0.0
            attackType == "fire" && "flash-fire" in lowerAbilities -> 0.0
            attackType == "electric" && lowerAbilities.any { it in ELECTRIC_IMMUNITY_ABILITIES } -> 0.0
            attackType == "grass" && "sap-sipper" in lowerAbilities -> 0.0
            else -> 1.0
        }
    }

    private const val STAB_MULTIPLIER = 1.5
    private const val MAX_SURVIVAL_TIME = 9999.0
    private const val NO_DAMAGE_TURNS = 999

    private val WATER_IMMUNITY_ABILITIES = listOf("water-absorb", "storm-drain", "dry-skin")
    private val ELECTRIC_IMMUNITY_ABILITIES = listOf("lightning-rod", "volt-absorb", "motor-drive")
}
