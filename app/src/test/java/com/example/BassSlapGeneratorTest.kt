package com.example

import com.example.domain.BassSlapGenerator
import com.example.model.BassSlapStyle
import com.example.model.BassSubdivision
import com.example.model.SlapAction
import com.example.model.SlapDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BassSlapGeneratorTest {

  @Test
  fun generateExercise_allDifficultiesAndStylesProduceValidBassTabs() {
    for (difficulty in SlapDifficulty.entries) {
      for (style in BassSlapStyle.entries) {
        for (subdivision in BassSubdivision.entries) {
          val bars =
            BassSlapGenerator.generateExercise(
              barCount = 3,
              difficulty = difficulty,
              style = style,
              subdivision = subdivision,
            )
          assertEquals(3, bars.size)
          bars.forEachIndexed { idx, bar ->
            assertEquals(idx + 1, bar.barNumber)
            assertEquals(difficulty, bar.difficulty)
            assertEquals(subdivision, bar.subdivision)
            assertEquals(subdivision.notesPerBeat * 4, bar.notes.size)
            bar.notes.forEach { note ->
              assertTrue("String index ${note.stringIndex} out of 0..3", note.stringIndex in 0..3)
              if (!note.isRest && !note.isMuted) {
                assertTrue("Fret ${note.fret} out of playable range 0..20", note.fret in 0..20)
              }
            }
          }
        }
      }
    }
  }

  @Test
  fun generateExercise_beginnerHasNoMutedGhostMachineGuns() {
    repeat(20) {
      val bars =
        BassSlapGenerator.generateExercise(
          barCount = 2,
          difficulty = SlapDifficulty.BEGINNER,
          style = BassSlapStyle.ALL,
          subdivision = BassSubdivision.SIXTEENTHS,
        )
      bars.forEach { bar ->
        val hasMuted = bar.notes.any { it.isMuted }
        assertTrue("Beginner patterns should avoid muted ghost notes", !hasMuted)
      }
    }
  }

  @Test
  fun generateExercise_intermediateAndAdvancedIncludeSlapArticulations() {
    val advBars =
      (1..10).flatMap {
        BassSlapGenerator.generateExercise(
          barCount = 2,
          difficulty = SlapDifficulty.ADVANCED,
          style = BassSlapStyle.ALL,
          subdivision = BassSubdivision.SIXTEENTHS,
        )
      }
    assertTrue(
      "Advanced patterns should include muted ghost notes",
      advBars.any { bar -> bar.notes.any { it.isMuted } },
    )
    assertTrue(
      "Advanced patterns should include pops",
      advBars.any { bar -> bar.notes.any { it.slapAction == SlapAction.POP } },
    )
  }

  @Test
  fun generateExercise_preservesLockedBassBars() {
    val initial =
      BassSlapGenerator.generateExercise(
        barCount = 2,
        difficulty = SlapDifficulty.INTERMEDIATE,
        style = BassSlapStyle.FUNK,
        subdivision = BassSubdivision.SIXTEENTHS,
      )
    val locked = listOf(initial[0].copy(isLocked = true), initial[1])

    val regenerated =
      BassSlapGenerator.generateExercise(
        barCount = 2,
        difficulty = SlapDifficulty.ADVANCED,
        style = BassSlapStyle.ROCK_SLAP,
        subdivision = BassSubdivision.TRIPLETS,
        existingBars = locked,
      )

    assertEquals(initial[0].id, regenerated[0].id)
    assertEquals(initial[0].notes, regenerated[0].notes)
  }
}
