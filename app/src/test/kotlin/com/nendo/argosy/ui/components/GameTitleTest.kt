package com.nendo.argosy.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class GameTitleTest {

    @Test
    fun `a colon separates the title from its subtitle`() {
        assertEquals(
            ParsedTitle("Adventure Academia", "The Fractured Continent"),
            parseGameTitle("Adventure Academia: The Fractured Continent")
        )
    }

    @Test
    fun `a title without a subtitle stays whole`() {
        listOf("Pokémon Alpha Sapphire", "Pokemon Red", "Tetris", "Trailing:", "Trailing -").forEach { title ->
            assertEquals(ParsedTitle(null, title), parseGameTitle(title))
        }
    }

    @Test
    fun `a dash or a tilde after a space separates the subtitle`() {
        mapOf(
            "Akumajou Dracula X - Chi no Rondo" to ParsedTitle("Akumajou Dracula X", "Chi no Rondo"),
            "Cannon Dancer – Osman" to ParsedTitle("Cannon Dancer", "Osman"),
            "Zero ~Lunar Eclipse Mask~" to ParsedTitle("Zero", "Lunar Eclipse Mask"),
            "Monkarufanta ~ Yuusha to Suishou no Shoujo ~" to
                ParsedTitle("Monkarufanta", "Yuusha to Suishou no Shoujo"),
            "BAROQUE -ORIGINAL VERSION-" to ParsedTitle("BAROQUE", "ORIGINAL VERSION"),
            "Princess Maker -Faery Tales Come True" to ParsedTitle("Princess Maker", "Faery Tales Come True"),
            "Langrisser Re - Incarnation -tensei-" to ParsedTitle("Langrisser Re", "Incarnation -tensei-"),
            "Cal 3 - Kanketsu-hen" to ParsedTitle("Cal 3", "Kanketsu-hen")
        ).forEach { (title, parsed) -> assertEquals(parsed, parseGameTitle(title)) }
    }

    @Test
    fun `the first separator wins`() {
        assertEquals(
            ParsedTitle("Prism of Eyes", "Night ~Aoi Meno Ryu~"),
            parseGameTitle("Prism of Eyes: Night ~Aoi Meno Ryu~")
        )
        assertEquals(
            ParsedTitle("The Idolmaster", "Shiny Festa: Funky Note"),
            parseGameTitle("The Idolmaster - Shiny Festa: Funky Note")
        )
    }

    @Test
    fun `marks inside a word or around the middle of a title leave it whole`() {
        listOf(
            "Spider-Man", "Puyo Puyo~n", "NieR:Automata", "XI -sai- Little",
            "CRISIS CORE –FINAL FANTASY VII– REUNION"
        ).forEach { title -> assertEquals(ParsedTitle(null, title), parseGameTitle(title)) }
    }

    @Test
    fun `the subtitle takes the lines the title leaves`() {
        assertEquals(2, titleEntryLines(maxLines = 2, seriesLines = 1))
        assertEquals(1, titleEntryLines(maxLines = 2, seriesLines = 2))
        assertEquals(1, titleEntryLines(maxLines = 1, seriesLines = 1))
    }
}
