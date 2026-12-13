package com.example

import com.example.domain.SweepGenerator
import com.example.model.ArpeggioStyle
import com.example.model.StringSpan
import com.example.model.Subdivision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SweepGeneratorTest {

  @Test
  fun generateExercise_allCombinationsProduceValidPlayableFrets() {
    for (style in ArpeggioStyle.entries) {
      for (span in StringSpan.entries) {
        for (subdivision in Subdivision.entries) {
          val bars =
            SweepGenerator.generateExercise(
              barCount = 3,
              style = style,
              stringSpan = span,
              subdivision = subdivision,
            )
          assertEquals(3, bars.size)
          bars.forEachIndexed { idx, bar ->
            assertEquals(idx + 1, bar.barNumber)
            assertEquals(span.stringCount, bar.stringCount)
            assertTrue("Bar notes should not be empty", bar.notes.isNotEmpty())
            assertTrue(
              "Bar notes count (${bar.notes.size}) should be multiple of subdivision (${subdivision.notesPerBeat})",
              bar.notes.size % subdivision.notesPerBeat == 0,
            )
            bar.notes.forEach { note ->
              assertTrue("String index ${note.stringIndex} out of range", note.stringIndex in 0..5)
              assertTrue("Fret ${note.fret} out of playable range", note.fret in 1..22)
            }
          }
        }
      }
    }
  }

  @Test
  fun generateExercise_preservesLockedBars() {
    val initial =
      SweepGenerator.generateExercise(
        barCount = 2,
        style = ArpeggioStyle.MINOR,
        stringSpan = StringSpan.FOUR_STRINGS,
        subdivision = Subdivision.SIXTEENTHS,
      )
    val lockedFirst = listOf(initial[0].copy(isLocked = true), initial[1])

    val regenerated =
      SweepGenerator.generateExercise(
        barCount = 2,
        style = ArpeggioStyle.MAJOR,
        stringSpan = StringSpan.FIVE_STRINGS,
        subdivision = Subdivision.TRIPLETS,
        existingBars = lockedFirst,
      )

    assertEquals(initial[0].id, regenerated[0].id)
    assertEquals(initial[0].notes, regenerated[0].notes)
  }
}
