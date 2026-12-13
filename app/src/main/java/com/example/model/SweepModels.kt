package com.example.model

enum class AppLanguage(val code: String) {
  UA("UA"),
  EN("EN"),
}

enum class PracticeSection {
  GUITAR_SWEEP,
  BASS_SLAP,
}

enum class ArpeggioStyle {
  ALL,
  MINOR,
  MAJOR,
  DIMINISHED,
  SEVENTH,
  SUSPENDED,
}

enum class StringSpan(val stringCount: Int) {
  THREE_STRINGS(3),
  FOUR_STRINGS(4),
  FIVE_STRINGS(5),
  SIX_STRINGS(6),
}

enum class Subdivision(val notesPerBeat: Int) {
  TRIPLETS(3),
  SIXTEENTHS(4),
  SEXTUPLETS(6),
}

enum class PickAction {
  SWEEP_DOWN,
  SWEEP_UP,
  HAMMER_ON,
  PULL_OFF,
}

data class TabNote(
  val stringIndex: Int, // 0 = high e, 1 = B, 2 = G, 3 = D, 4 = A, 5 = low E
  val fret: Int,
  val pickAction: PickAction,
  val isRoot: Boolean = false,
) {
  fun midiNote(): Int = OPEN_STRING_MIDI[stringIndex] + fret

  companion object {
    val OPEN_STRING_MIDI = intArrayOf(64, 59, 55, 50, 45, 40)
    val STRING_NAMES = listOf("e", "B", "G", "D", "A", "E")
  }
}

data class SweepBar(
  val id: String,
  val barNumber: Int,
  val chordName: String,
  val qualityUa: String,
  val qualityEn: String,
  val contourUa: String,
  val contourEn: String,
  val stringCount: Int,
  val subdivision: Subdivision,
  val notes: List<TabNote>,
  val isLocked: Boolean = false,
)

// --- BASS SLAP MODELS ---

enum class SlapDifficulty {
  BEGINNER,
  INTERMEDIATE,
  ADVANCED,
}

enum class BassSlapStyle {
  ALL,
  FUNK,
  DISCO_OCTAVE,
  ROCK_SLAP,
  FUSION,
}

enum class BassSubdivision(val notesPerBeat: Int) {
  EIGHTHS(2),
  TRIPLETS(3),
  SIXTEENTHS(4),
}

enum class SlapAction {
  THUMB,
  POP,
  MUTE_THUMB,
  MUTE_POP,
  HAMMER_ON,
  PULL_OFF,
  REST,
}

data class BassTabNote(
  val stringIndex: Int, // 0 = G, 1 = D, 2 = A, 3 = E
  val fret: Int, // -1 for muted ghost note or rest
  val slapAction: SlapAction,
  val isRoot: Boolean = false,
) {
  val isRest: Boolean
    get() = slapAction == SlapAction.REST

  val isMuted: Boolean
    get() = slapAction == SlapAction.MUTE_THUMB || slapAction == SlapAction.MUTE_POP

  fun midiNote(): Int =
    if (fret < 0) OPEN_STRING_MIDI[stringIndex.coerceIn(0, 3)]
    else OPEN_STRING_MIDI[stringIndex.coerceIn(0, 3)] + fret

  companion object {
    val OPEN_STRING_MIDI = intArrayOf(43, 38, 33, 28) // G2, D2, A1, E1
    val STRING_NAMES = listOf("G", "D", "A", "E")
  }
}

data class BassSlapBar(
  val id: String,
  val barNumber: Int,
  val keyLabel: String,
  val styleUa: String,
  val styleEn: String,
  val patternUa: String,
  val patternEn: String,
  val difficulty: SlapDifficulty,
  val subdivision: BassSubdivision,
  val notes: List<BassTabNote>,
  val isLocked: Boolean = false,
)

data class PlaybackPosition(
  val barIndex: Int = 0,
  val noteIndex: Int = 0,
  val beatInBar: Int = 0,
  val totalBeatsInBar: Int = 4,
)
