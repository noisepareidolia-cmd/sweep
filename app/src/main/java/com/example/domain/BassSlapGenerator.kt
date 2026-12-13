package com.example.domain

import com.example.model.BassSlapBar
import com.example.model.BassSlapStyle
import com.example.model.BassSubdivision
import com.example.model.BassTabNote
import com.example.model.SlapAction
import com.example.model.SlapDifficulty
import java.util.UUID
import kotlin.random.Random

object BassSlapGenerator {

  private data class RootAnchor(
    val keyName: String,
    val rootString: Int, // 3 = E, 2 = A
    val rootFret: Int,
  )

  private val ANCHORS =
    listOf(
      RootAnchor("Em", 3, 0),
      RootAnchor("Gm", 3, 3),
      RootAnchor("Am", 3, 5),
      RootAnchor("Bm", 3, 7),
      RootAnchor("Cm", 2, 3),
      RootAnchor("Dm", 2, 5),
      RootAnchor("Am", 2, 0),
      RootAnchor("Em", 2, 7),
    )

  private data class SlapPatternSpec(
    val style: BassSlapStyle,
    val difficulty: SlapDifficulty,
    val titleUa: String,
    val titleEn: String,
    val styleUa: String,
    val styleEn: String,
    val buildNotes: (RootAnchor, BassSubdivision) -> List<BassTabNote>,
  )

  fun generateExercise(
    barCount: Int,
    difficulty: SlapDifficulty,
    style: BassSlapStyle,
    subdivision: BassSubdivision,
    existingBars: List<BassSlapBar> = emptyList(),
  ): List<BassSlapBar> {
    return (0 until barCount).map { idx ->
      val existing = existingBars.getOrNull(idx)
      if (existing != null && existing.isLocked) {
        existing.copy(barNumber = idx + 1)
      } else {
        generateBar(
          barNumber = idx + 1,
          difficulty = difficulty,
          style = style,
          subdivision = subdivision,
          previousKey = existing?.keyLabel,
        )
      }
    }
  }

  fun generateBar(
    barNumber: Int,
    difficulty: SlapDifficulty,
    style: BassSlapStyle,
    subdivision: BassSubdivision,
    isLocked: Boolean = false,
    previousKey: String? = null,
  ): BassSlapBar {
    val candidates =
      PATTERNS.filter { spec ->
        spec.difficulty == difficulty && (style == BassSlapStyle.ALL || spec.style == style)
      }.ifEmpty {
        PATTERNS.filter { it.difficulty == difficulty }
      }

    val spec = candidates.random()
    var anchor =
      if (difficulty == SlapDifficulty.BEGINNER) {
        ANCHORS.filter { it.rootFret in listOf(0, 3, 5, 7) }.random()
      } else {
        ANCHORS.random()
      }
    if (previousKey != null && anchor.keyName == previousKey && Random.nextBoolean()) {
      anchor = ANCHORS.filter { it.keyName != previousKey }.random()
    }

    val rawNotes = spec.buildNotes(anchor, subdivision)
    val fittedNotes = fitNotesToBarLength(rawNotes, subdivision)

    return BassSlapBar(
      id = UUID.randomUUID().toString(),
      barNumber = barNumber,
      keyLabel = anchor.keyName,
      styleUa = spec.styleUa,
      styleEn = spec.styleEn,
      patternUa = spec.titleUa,
      patternEn = spec.titleEn,
      difficulty = difficulty,
      subdivision = subdivision,
      notes = fittedNotes,
      isLocked = isLocked,
    )
  }

  private fun fitNotesToBarLength(
    raw: List<BassTabNote>,
    subdivision: BassSubdivision,
  ): List<BassTabNote> {
    val notesPerBeat = subdivision.notesPerBeat
    val targetBeats =
      when (subdivision) {
        BassSubdivision.EIGHTHS -> 4 // 8 notes
        BassSubdivision.TRIPLETS -> 4 // 12 notes
        BassSubdivision.SIXTEENTHS -> 4 // 16 notes
      }
    val targetLen = notesPerBeat * targetBeats
    if (raw.size == targetLen) return raw
    return if (raw.size > targetLen) {
      raw.take(targetLen)
    } else {
      List(targetLen) { idx -> raw[idx % raw.size] }
    }
  }

  // Helper builders relative to RootAnchor (either E string=3 or A string=2)
  private fun rootNote(a: RootAnchor, action: SlapAction = SlapAction.THUMB) =
    BassTabNote(a.rootString, a.rootFret, action, isRoot = true)

  private fun octaveNote(a: RootAnchor, action: SlapAction = SlapAction.POP) =
    BassTabNote((a.rootString - 2).coerceIn(0, 1), a.rootFret + 2, action, isRoot = true)

  private fun flat7Note(a: RootAnchor, action: SlapAction = SlapAction.POP): BassTabNote {
    val octStr = (a.rootString - 2).coerceIn(0, 1)
    return BassTabNote(octStr, a.rootFret, action, isRoot = false)
  }

  private fun fifthNote(a: RootAnchor, action: SlapAction = SlapAction.THUMB): BassTabNote {
    val fifthStr = (a.rootString - 1).coerceIn(1, 2)
    return BassTabNote(fifthStr, a.rootFret + 2, action, isRoot = false)
  }

  private fun flat3High(a: RootAnchor, action: SlapAction = SlapAction.POP): BassTabNote {
    // Minor 3rd on top string relative to root
    return if (a.rootString == 3) {
      // E string root -> G string has b3 at rootFret (or +0 if open E -> G:0, Am E:5 -> G:5!)
      BassTabNote(0, a.rootFret, action, isRoot = false)
    } else {
      // A string root -> G string has b3 at rootFret + 5, or D string at rootFret + 3
      BassTabNote(1, a.rootFret + 3, action, isRoot = false)
    }
  }

  private fun fourthNote(a: RootAnchor, action: SlapAction = SlapAction.THUMB): BassTabNote {
    val str = (a.rootString - 1).coerceIn(1, 2)
    return BassTabNote(str, a.rootFret, action, isRoot = false)
  }

  private fun muteThumb(a: RootAnchor) =
    BassTabNote(a.rootString, -1, SlapAction.MUTE_THUMB, isRoot = false)

  private fun mutePop(a: RootAnchor) =
    BassTabNote((a.rootString - 2).coerceIn(0, 1), -1, SlapAction.MUTE_POP, isRoot = false)

  private fun rest() = BassTabNote(3, -1, SlapAction.REST, isRoot = false)

  private val PATTERNS =
    listOf(
      // ==================== BEGINNER ====================
      SlapPatternSpec(
        style = BassSlapStyle.DISCO_OCTAVE,
        difficulty = SlapDifficulty.BEGINNER,
        titleUa = "Базові октави (T-P)",
        titleEn = "Basic Octaves (T-P)",
        styleUa = "Диско-октави",
        styleEn = "Disco Octaves",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, o, r, o, r, o, r, o)
          BassSubdivision.TRIPLETS -> listOf(r, r, o, r, r, o, r, r, o, r, o, r)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, rest(), o, rest(), r, rest(), o, rest(), r, r, o, rest(), r, rest(), o, rest())
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.ROCK_SLAP,
        difficulty = SlapDifficulty.BEGINNER,
        titleUa = "Пульс тоніки та октави",
        titleEn = "Root & Octave Pulse",
        styleUa = "Рок-слеп",
        styleEn = "Rock Slap",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val f5 = fifthNote(a, SlapAction.THUMB)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, r, o, r, r, f5, o, r)
          BassSubdivision.TRIPLETS -> listOf(r, r, o, r, f5, o, r, r, o, f5, o, r)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, rest(), r, o, rest(), r, o, rest(), r, rest(), f5, rest(), o, rest(), r, rest())
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.FUNK,
        difficulty = SlapDifficulty.BEGINNER,
        titleUa = "Простий фанк-грув",
        titleEn = "Starter Funk Groove",
        styleUa = "Фанк",
        styleEn = "Funk",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val b7 = flat7Note(a, SlapAction.POP)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, rest(), o, r, rest(), b7, o, rest())
          BassSubdivision.TRIPLETS -> listOf(r, rest(), o, r, rest(), b7, r, rest(), o, r, b7, o)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, rest(), r, rest(), o, rest(), r, b7, rest(), o, rest(), r, rest(), o, b7, rest())
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.FUSION,
        difficulty = SlapDifficulty.BEGINNER,
        titleUa = "Відскок великим пальцем",
        titleEn = "Thumb Bounce Foundation",
        styleUa = "Ф'южн",
        styleEn = "Fusion",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val f4 = fourthNote(a, SlapAction.THUMB)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, r, f4, o, r, r, o, f4)
          BassSubdivision.TRIPLETS -> listOf(r, f4, o, r, r, o, r, f4, o, r, o, r)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, rest(), r, f4, o, rest(), r, rest(), r, f4, o, rest(), r, o, rest(), f4)
        }
      },

      // ==================== INTERMEDIATE ====================
      SlapPatternSpec(
        style = BassSlapStyle.FUNK,
        difficulty = SlapDifficulty.INTERMEDIATE,
        titleUa = "Глухі ноти + хаммер (b7→R)",
        titleEn = "Ghost Slaps + b7 Hammer",
        styleUa = "Фанк",
        styleEn = "Funk",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val oHammer = octaveNote(a, SlapAction.HAMMER_ON)
        val b7Pop = flat7Note(a, SlapAction.POP)
        val b7Thumb = flat7Note(a, SlapAction.THUMB)
        val mt = muteThumb(a)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, mt, b7Pop, oHammer, r, mt, o, b7Thumb)
          BassSubdivision.TRIPLETS -> listOf(r, mt, o, r, b7Pop, oHammer, r, mt, o, b7Pop, oHammer, mt)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, mt, r, o, mt, r, b7Pop, oHammer, r, mt, o, rest(), r, mt, b7Pop, oHammer)
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.DISCO_OCTAVE,
        difficulty = SlapDifficulty.INTERMEDIATE,
        titleUa = "Синкоповані диско-октави",
        titleEn = "Syncopated Disco Octaves",
        styleUa = "Диско-октави",
        styleEn = "Disco Octaves",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val mt = muteThumb(a)
        val mp = mutePop(a)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, o, mt, o, r, mt, o, mp)
          BassSubdivision.TRIPLETS -> listOf(r, mt, o, r, mp, o, mt, r, o, r, mt, o)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, mt, o, r, mt, o, r, mp, r, mt, o, r, mt, o, mp, o)
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.ROCK_SLAP,
        difficulty = SlapDifficulty.INTERMEDIATE,
        titleUa = "Пентатонічний рок-грув",
        titleEn = "Pentatonic Rock Slap",
        styleUa = "Рок-слеп",
        styleEn = "Rock Slap",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val f5 = fifthNote(a, SlapAction.HAMMER_ON)
        val f4 = fourthNote(a, SlapAction.THUMB)
        val b3 = flat3High(a, SlapAction.POP)
        val o = octaveNote(a, SlapAction.POP)
        val mt = muteThumb(a)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, f4, f5, b3, r, mt, o, b3)
          BassSubdivision.TRIPLETS -> listOf(r, f4, f5, r, mt, b3, r, f4, f5, o, b3, mt)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, mt, f4, f5, b3, rest(), r, mt, r, f4, f5, o, mt, b3, o, rest())
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.FUSION,
        difficulty = SlapDifficulty.INTERMEDIATE,
        titleUa = "Хроматичний підчеп",
        titleEn = "Chromatic Pop Turnaround",
        styleUa = "Ф'южн",
        styleEn = "Fusion",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val b7 = flat7Note(a, SlapAction.PULL_OFF)
        val b7Thumb = flat7Note(a, SlapAction.THUMB)
        val mt = muteThumb(a)
        val f5 = fifthNote(a, SlapAction.THUMB)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, o, b7, f5, r, mt, o, b7Thumb)
          BassSubdivision.TRIPLETS -> listOf(r, o, b7, r, mt, f5, r, o, b7, f5, o, mt)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, mt, o, b7, r, f5, mt, o, r, mt, o, b7, f5, r, o, rest())
        }
      },

      // ==================== ADVANCED ====================
      SlapPatternSpec(
        style = BassSlapStyle.FUNK,
        difficulty = SlapDifficulty.ADVANCED,
        titleUa = "Кулеметний слеп (T-×-×-P)",
        titleEn = "Machine-Gun Slap (T-×-×-P)",
        styleUa = "Фанк",
        styleEn = "Funk",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val oHammer = octaveNote(a, SlapAction.HAMMER_ON)
        val b7 = flat7Note(a, SlapAction.POP)
        val b7Pull = flat7Note(a, SlapAction.PULL_OFF)
        val mt = muteThumb(a)
        val mp = mutePop(a)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, mt, mp, o, b7, oHammer, mt, o)
          BassSubdivision.TRIPLETS -> listOf(r, mt, o, mt, mp, o, r, b7, oHammer, o, b7Pull, mt)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, mt, mp, o, mt, mp, r, o, r, mt, b7, oHammer, mt, mp, o, b7Pull)
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.FUSION,
        difficulty = SlapDifficulty.ADVANCED,
        titleUa = "Тріольна каскадна техніка",
        titleEn = "Wooten-Style Slap Cascade",
        styleUa = "Ф'южн",
        styleEn = "Fusion",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val mt = muteThumb(a)
        val mp = mutePop(a)
        val o = octaveNote(a, SlapAction.POP)
        val b7 = flat7Note(a, SlapAction.THUMB)
        val b7Pull = flat7Note(a, SlapAction.PULL_OFF)
        val b3 = flat3High(a, SlapAction.POP)
        val f5 = fifthNote(a, SlapAction.THUMB)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, mt, o, b7Pull, f5, b3, mt, o)
          BassSubdivision.TRIPLETS -> listOf(r, mt, o, r, mp, b3, f5, mt, o, b7, o, b7Pull)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, mt, o, b7Pull, mt, mp, f5, b3, r, mt, mp, o, b7, o, b7Pull, mt)
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.DISCO_OCTAVE,
        difficulty = SlapDifficulty.ADVANCED,
        titleUa = "Швидкий дабл-тамб (T-T-P)",
        titleEn = "Double-Thumb Velocity (T-T-P)",
        styleUa = "Диско-октави",
        styleEn = "Disco Octaves",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val o = octaveNote(a, SlapAction.POP)
        val mt = muteThumb(a)
        val mp = mutePop(a)
        val b7 = flat7Note(a, SlapAction.POP)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, r, o, mt, r, b7, o, mp)
          BassSubdivision.TRIPLETS -> listOf(r, mt, o, r, r, o, mt, mp, o, r, b7, o)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, r, mt, o, r, r, mp, o, mt, r, b7, o, r, mt, mp, o)
        }
      },
      SlapPatternSpec(
        style = BassSlapStyle.ROCK_SLAP,
        difficulty = SlapDifficulty.ADVANCED,
        titleUa = "Агресивний кросовер 4-х струн",
        titleEn = "4-String Crossover Attack",
        styleUa = "Рок-слеп",
        styleEn = "Rock Slap",
      ) { a, sub ->
        val r = rootNote(a, SlapAction.THUMB)
        val f4 = fourthNote(a, SlapAction.THUMB)
        val f5 = fifthNote(a, SlapAction.HAMMER_ON)
        val b3 = flat3High(a, SlapAction.POP)
        val o = octaveNote(a, SlapAction.POP)
        val mt = muteThumb(a)
        val mp = mutePop(a)
        when (sub) {
          BassSubdivision.EIGHTHS -> listOf(r, f4, f5, b3, mt, o, mp, r)
          BassSubdivision.TRIPLETS -> listOf(r, f4, f5, mt, mp, b3, r, mt, o, f5, b3, mp)
          BassSubdivision.SIXTEENTHS ->
            listOf(r, mt, f4, f5, b3, mt, mp, o, r, f4, f5, b3, mt, o, mp, r)
        }
      },
    )
}
