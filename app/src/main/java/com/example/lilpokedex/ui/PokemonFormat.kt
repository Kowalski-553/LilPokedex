package com.example.lilpokedex.ui

fun formatPokemonName(name: String): String = name.replaceFirstChar { it.uppercase() }

fun formatPokemonNumber(id: Int): String = "#%03d".format(id)
