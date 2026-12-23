package com.example.lilpokedex.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class PokemonFormatTest {

    @Test
    fun formatPokemonName_lowercaseName_returnsCapitalizedName() {
        assertEquals("Pikachu", formatPokemonName("pikachu"))
    }

    @Test
    fun formatPokemonNumber_twoDigitId_returnsPaddedNumber() {
        assertEquals("#025", formatPokemonNumber(25))
    }
}
