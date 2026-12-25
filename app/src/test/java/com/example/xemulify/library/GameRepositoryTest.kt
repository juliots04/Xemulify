package com.example.xemulify.library

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class GameRepositoryTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test
    fun deletingGameRemovesAllTracksAndCoverButPreservesOtherGamesAndSaves() {
        val games = temporary.newFolder("games")
        val selected = File(games, "Crash").apply { mkdirs() }
        val cue = File(selected, "Crash.cue").apply { writeText("game") }
        File(selected, "Crash.bin").writeText("track")
        File(selected, "cover.png").writeText("cover")
        val otherGame = File(games, "CTR/CTR.chd").apply {
            requireNotNull(parentFile).mkdirs()
            writeText("other game")
        }
        val save = temporary.newFile("save.srm")

        assertTrue(GameRepository.deleteGame(games, Game("Crash", cue)))

        assertFalse(selected.exists())
        assertTrue(otherGame.exists())
        assertTrue(save.exists())
        assertTrue(games.exists())
    }

    @Test
    fun deletingGameOutsideLibraryIsRejected() {
        val games = temporary.newFolder("games")
        val original = temporary.newFile("original.chd")

        assertThrows(IllegalArgumentException::class.java) {
            GameRepository.deleteGame(games, Game("Original", original))
        }

        assertTrue(original.exists())
        assertTrue(games.exists())
    }

    @Test
    fun deletingLibraryRootIsRejected() {
        val games = temporary.newFolder("games")
        val directFile = File(games, "game.chd").apply { writeText("game") }

        assertThrows(IllegalArgumentException::class.java) {
            GameRepository.deleteGame(games, Game("Invalid", directFile))
        }

        assertTrue(directFile.exists())
    }
}
