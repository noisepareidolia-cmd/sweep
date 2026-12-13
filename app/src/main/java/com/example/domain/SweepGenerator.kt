package com.example.domain

import com.example.model.ArpeggioStyle
import com.example.model.PickAction
import com.example.model.StringSpan
import com.example.model.Subdivision
import com.example.model.SweepBar
import com.example.model.TabNote
import java.util.UUID
import kotlin.random.Random

private data class ShapeSlot(
  val stringIndex: Int,
  val fretOffset: Int,
  val isRoot: Boolean = false,
)

private data class SweepTemplate(
  val style: ArpeggioStyle,
  val span: StringSpan,
  val suffix: String,
  val qualityUa: String,
  val qualityEn: String,
  val minAnchor: Int,
  val maxAnchor: Int,
  val ascendingSlots: List<ShapeSlot>, // ordered from thickest string to thinnest + apex extension
)

private enum class SweepContour(
  val titleUa: String,
  val titleEn: String,
) {
  PYRAMID("Піраміда (вниз-вверх)", "Pyramid (Down-Up)"),
  INVERTED("Інверсія (вверх-вниз)", "Inverted (Up-Down)"),
  DOUBLE_APEX("Подвійний акцент", "Double Turnaround"),
  STAGGERED("Ламаний свіп", "Staggered Sweep"),
}

object SweepGenerator {

  private val NOTE_NAMES = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")

  private val TEMPLATES =
    listOf(
      // --- 3-STRING SHAPES ---
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.THREE_STRINGS,
        suffix = "m",
        qualityUa = "Мінорний тризвук",
        qualityEn = "Minor Triad",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 2, isRoot = true),
            ShapeSlot(1, 1),
            ShapeSlot(0, 0),
            ShapeSlot(0, 5, isRoot = true),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.THREE_STRINGS,
        suffix = "m",
        qualityUa = "Мінор (обернення)",
        qualityEn = "Minor Inversion",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 0),
            ShapeSlot(1, 1, isRoot = true),
            ShapeSlot(0, -1),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.THREE_STRINGS,
        suffix = "m",
        qualityUa = "Мінор (широкий)",
        qualityEn = "Minor Wide",
        minAnchor = 4,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 0, isRoot = true),
            ShapeSlot(1, -1),
            ShapeSlot(0, -2),
            ShapeSlot(0, 3, isRoot = true),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MAJOR,
        span = StringSpan.THREE_STRINGS,
        suffix = "",
        qualityUa = "Мажорний тризвук",
        qualityEn = "Major Triad",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 0),
            ShapeSlot(1, 1, isRoot = true),
            ShapeSlot(0, 0),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MAJOR,
        span = StringSpan.THREE_STRINGS,
        suffix = "",
        qualityUa = "Мажор (E-форма)",
        qualityEn = "Major (E-Shape)",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 2, isRoot = true),
            ShapeSlot(1, 2),
            ShapeSlot(0, 0),
            ShapeSlot(0, 5, isRoot = true),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.DIMINISHED,
        span = StringSpan.THREE_STRINGS,
        suffix = "dim7",
        qualityUa = "Зменшений тризвук",
        qualityEn = "Diminished Triad",
        minAnchor = 4,
        maxAnchor = 16,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 1, isRoot = true),
            ShapeSlot(1, 0),
            ShapeSlot(0, -2),
            ShapeSlot(0, 1),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SUSPENDED,
        span = StringSpan.THREE_STRINGS,
        suffix = "sus2",
        qualityUa = "Sus2 арпеджіо",
        qualityEn = "Sus2 Arpeggio",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 2, isRoot = true),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0),
            ShapeSlot(0, 5, isRoot = true),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SEVENTH,
        span = StringSpan.THREE_STRINGS,
        suffix = "m7",
        qualityUa = "Мінорний септакорд",
        qualityEn = "Minor 7th Shell",
        minAnchor = 4,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(2, 0),
            ShapeSlot(1, 1, isRoot = true),
            ShapeSlot(0, -2),
            ShapeSlot(0, 3),
          ),
      ),

      // --- 4-STRING SHAPES ---
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.FOUR_STRINGS,
        suffix = "m",
        qualityUa = "Мінор (4 струни)",
        qualityEn = "Minor (4-String)",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, 0),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.FOUR_STRINGS,
        suffix = "m",
        qualityUa = "Мінор (A-форма)",
        qualityEn = "Minor (A-Shape)",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 2),
            ShapeSlot(2, 2, isRoot = true),
            ShapeSlot(1, 1),
            ShapeSlot(0, 0),
            ShapeSlot(0, 5, isRoot = true),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MAJOR,
        span = StringSpan.FOUR_STRINGS,
        suffix = "",
        qualityUa = "Мажор (C-форма)",
        qualityEn = "Major (C-Shape)",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 2),
            ShapeSlot(2, 0),
            ShapeSlot(1, 1, isRoot = true),
            ShapeSlot(0, 0),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MAJOR,
        span = StringSpan.FOUR_STRINGS,
        suffix = "",
        qualityUa = "Мажор (E-форма)",
        qualityEn = "Major (E-Shape)",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, 1),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 4),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.DIMINISHED,
        span = StringSpan.FOUR_STRINGS,
        suffix = "dim7",
        qualityUa = "Зменшений септ.",
        qualityEn = "Diminished 7th",
        minAnchor = 3,
        maxAnchor = 16,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 1, isRoot = true),
            ShapeSlot(2, -1),
            ShapeSlot(1, 1),
            ShapeSlot(0, -1, isRoot = true),
            ShapeSlot(0, 2),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SEVENTH,
        span = StringSpan.FOUR_STRINGS,
        suffix = "maj7",
        qualityUa = "Великий мажорний 7",
        qualityEn = "Major 7th",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, 1),
            ShapeSlot(1, 0),
            ShapeSlot(0, -1),
            ShapeSlot(0, 4),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SEVENTH,
        span = StringSpan.FOUR_STRINGS,
        suffix = "7",
        qualityUa = "Домінантсепт 7",
        qualityEn = "Dominant 7th",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 0),
            ShapeSlot(2, 1),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 4),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SUSPENDED,
        span = StringSpan.FOUR_STRINGS,
        suffix = "sus2",
        qualityUa = "Sus2 (4 струни)",
        qualityEn = "Sus2 (4-String)",
        minAnchor = 3,
        maxAnchor = 16,
        ascendingSlots =
          listOf(
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, -1),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 2),
          ),
      ),

      // --- 5-STRING SHAPES ---
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.FIVE_STRINGS,
        suffix = "m",
        qualityUa = "Мінор (5 струн)",
        qualityEn = "Minor (5-String)",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 0, isRoot = true),
            ShapeSlot(3, 2),
            ShapeSlot(2, 2, isRoot = true),
            ShapeSlot(1, 1),
            ShapeSlot(0, 0),
            ShapeSlot(0, 5, isRoot = true),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.FIVE_STRINGS,
        suffix = "m",
        qualityUa = "Мінор (C-форма)",
        qualityEn = "Minor (C-Shape)",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 3, isRoot = true),
            ShapeSlot(3, 1),
            ShapeSlot(2, 0),
            ShapeSlot(1, 1, isRoot = true),
            ShapeSlot(0, -1),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MAJOR,
        span = StringSpan.FIVE_STRINGS,
        suffix = "",
        qualityUa = "Мажор (5 струн)",
        qualityEn = "Major (5-String)",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 0, isRoot = true),
            ShapeSlot(3, 2),
            ShapeSlot(2, 2, isRoot = true),
            ShapeSlot(1, 2),
            ShapeSlot(0, 0),
            ShapeSlot(0, 5, isRoot = true),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MAJOR,
        span = StringSpan.FIVE_STRINGS,
        suffix = "",
        qualityUa = "Мажор (C-форма)",
        qualityEn = "Major (C-Shape)",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 3, isRoot = true),
            ShapeSlot(3, 2),
            ShapeSlot(2, 0),
            ShapeSlot(1, 1, isRoot = true),
            ShapeSlot(0, 0),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.DIMINISHED,
        span = StringSpan.FIVE_STRINGS,
        suffix = "dim7",
        qualityUa = "Зменшений (5 стр.)",
        qualityEn = "Dim7 (5-String)",
        minAnchor = 3,
        maxAnchor = 16,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 0, isRoot = true),
            ShapeSlot(3, 1),
            ShapeSlot(2, -1),
            ShapeSlot(1, 1),
            ShapeSlot(0, -1),
            ShapeSlot(0, 2),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SEVENTH,
        span = StringSpan.FIVE_STRINGS,
        suffix = "m7",
        qualityUa = "Мінор 7 (5 струн)",
        qualityEn = "Minor 7 (5-String)",
        minAnchor = 4,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 0, isRoot = true),
            ShapeSlot(3, -2),
            ShapeSlot(2, 0),
            ShapeSlot(1, 1),
            ShapeSlot(0, 0),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SEVENTH,
        span = StringSpan.FIVE_STRINGS,
        suffix = "maj7",
        qualityUa = "Мажор 7 (5 струн)",
        qualityEn = "Major 7 (5-String)",
        minAnchor = 3,
        maxAnchor = 15,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 3, isRoot = true),
            ShapeSlot(3, 2),
            ShapeSlot(2, 0),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SUSPENDED,
        span = StringSpan.FIVE_STRINGS,
        suffix = "sus2",
        qualityUa = "Sus2 (5 струн)",
        qualityEn = "Sus2 (5-String)",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(4, 0, isRoot = true),
            ShapeSlot(3, 2),
            ShapeSlot(2, 2, isRoot = true),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0),
            ShapeSlot(0, 5, isRoot = true),
          ),
      ),

      // --- 6-STRING SHAPES ---
      SweepTemplate(
        style = ArpeggioStyle.MINOR,
        span = StringSpan.SIX_STRINGS,
        suffix = "m",
        qualityUa = "Мінор (6 струн)",
        qualityEn = "Minor (6-String)",
        minAnchor = 2,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(5, 0, isRoot = true),
            ShapeSlot(4, 2),
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, 0),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.MAJOR,
        span = StringSpan.SIX_STRINGS,
        suffix = "",
        qualityUa = "Мажор (6 струн)",
        qualityEn = "Major (6-String)",
        minAnchor = 2,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(5, 0, isRoot = true),
            ShapeSlot(4, 2),
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, 1),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 4),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.DIMINISHED,
        span = StringSpan.SIX_STRINGS,
        suffix = "dim7",
        qualityUa = "Зменшений (6 стр.)",
        qualityEn = "Dim7 (6-String)",
        minAnchor = 3,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(5, 0, isRoot = true),
            ShapeSlot(4, 1),
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, 0),
            ShapeSlot(1, -1),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SEVENTH,
        span = StringSpan.SIX_STRINGS,
        suffix = "m7",
        qualityUa = "Мінор 7 (6 струн)",
        qualityEn = "Minor 7 (6-String)",
        minAnchor = 2,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(5, 0, isRoot = true),
            ShapeSlot(4, 2),
            ShapeSlot(3, 0),
            ShapeSlot(2, 0),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 3),
          ),
      ),
      SweepTemplate(
        style = ArpeggioStyle.SUSPENDED,
        span = StringSpan.SIX_STRINGS,
        suffix = "sus2",
        qualityUa = "Sus2 (6 струн)",
        qualityEn = "Sus2 (6-String)",
        minAnchor = 2,
        maxAnchor = 14,
        ascendingSlots =
          listOf(
            ShapeSlot(5, 0, isRoot = true),
            ShapeSlot(4, 2),
            ShapeSlot(3, 2, isRoot = true),
            ShapeSlot(2, -1),
            ShapeSlot(1, 0),
            ShapeSlot(0, 0, isRoot = true),
            ShapeSlot(0, 2),
          ),
      ),
    )

  fun generateExercise(
    barCount: Int,
    style: ArpeggioStyle,
    stringSpan: StringSpan,
    subdivision: Subdivision,
    existingBars: List<SweepBar> = emptyList(),
  ): List<SweepBar> {
    return (0 until barCount).map { idx ->
      val existing = existingBars.getOrNull(idx)
      if (existing != null && existing.isLocked) {
        existing.copy(barNumber = idx + 1)
      } else {
        generateBar(
          barNumber = idx + 1,
          style = style,
          stringSpan = stringSpan,
          subdivision = subdivision,
          previousChordName = existing?.chordName,
        )
      }
    }
  }

  fun generateBar(
    barNumber: Int,
    style: ArpeggioStyle,
    stringSpan: StringSpan,
    subdivision: Subdivision,
    isLocked: Boolean = false,
    previousChordName: String? = null,
  ): SweepBar {
    val candidates =
      TEMPLATES.filter { template ->
        template.span == stringSpan && (style == ArpeggioStyle.ALL || template.style == style)
      }
    val template = candidates.random()

    // Pick a random anchor fret (avoiding exact repeat if possible)
    var anchor = Random.nextInt(template.minAnchor, template.maxAnchor + 1)
    var chordName = computeChordName(template, anchor)
    if (previousChordName != null && chordName == previousChordName) {
      val shifted =
        if (anchor + 2 <= template.maxAnchor) anchor + 2 else (anchor - 2).coerceAtLeast(template.minAnchor)
      anchor = shifted
      chordName = computeChordName(template, anchor)
    }

    val contour = SweepContour.entries.random()
    val rawPoints = buildContourPoints(template.ascendingSlots, anchor, contour, subdivision)
    val notes = assignPickActions(rawPoints)

    return SweepBar(
      id = UUID.randomUUID().toString(),
      barNumber = barNumber,
      chordName = chordName,
      qualityUa = template.qualityUa,
      qualityEn = template.qualityEn,
      contourUa = contour.titleUa,
      contourEn = contour.titleEn,
      stringCount = stringSpan.stringCount,
      subdivision = subdivision,
      notes = notes,
      isLocked = isLocked,
    )
  }

  private fun computeChordName(template: SweepTemplate, anchor: Int): String {
    val rootSlot = template.ascendingSlots.firstOrNull { it.isRoot } ?: template.ascendingSlots.first()
    val midi = TabNote.OPEN_STRING_MIDI[rootSlot.stringIndex] + anchor + rootSlot.fretOffset
    val noteName = NOTE_NAMES[((midi % 12) + 12) % 12]
    return "$noteName${template.suffix}"
  }

  private fun buildContourPoints(
    slots: List<ShapeSlot>,
    anchor: Int,
    contour: SweepContour,
    subdivision: Subdivision,
  ): List<Pair<ShapeSlot, Int>> {
    // slots has N-1 single-string ascending steps + 2 notes on high e (lower, extension)
    // Example 3-str: [G, B, e1, e2] (4 entries)
    // Example 6-str: [E, A, D, G, B, e1, e2] (7 entries)
    val base = slots.map { it to (anchor + it.fretOffset).coerceIn(1, 22) }
    val body = base.dropLast(2) // lower strings (e.g. G, B for 3-str; E..B for 6-str)
    val eLow = base[base.size - 2]
    val eHigh = base[base.size - 1]

    val sequence =
      when (contour) {
        SweepContour.PYRAMID -> {
          // Ascend all strings -> hammer extension -> pull back -> descend inner strings
          body + eLow + eHigh + eLow + body.drop(1).reversed()
        }
        SweepContour.INVERTED -> {
          // Start high e extension -> pull -> descend all strings -> ascend inner strings
          listOf(eHigh, eLow) + body.reversed() + body.drop(1) + eLow
        }
        SweepContour.DOUBLE_APEX -> {
          // Ascend -> double hammer/pull flourish at apex -> descend
          body + eLow + eHigh + eLow + eHigh + eLow + body.drop(1).reversed()
        }
        SweepContour.STAGGERED -> {
          // Sweep up, step back 1 string on the way up, hit apex, sweep back down
          if (body.size >= 2) {
            val mid = body.take(body.size - 1)
            val tail = body.last()
            mid + tail + body[body.size - 2] + tail + eLow + eHigh + eLow + body.drop(1).reversed()
          } else {
            body + eLow + eHigh + eLow
          }
        }
      }

    // Pad or snap sequence length to clean musical beat multiples for the chosen subdivision
    val notesPerBeat = subdivision.notesPerBeat
    val targetBeats =
      when {
        sequence.size <= notesPerBeat * 2 -> 2
        sequence.size <= notesPerBeat * 3 -> 3
        else -> 4
      }
    val targetLength = targetBeats * notesPerBeat

    return if (sequence.size == targetLength) {
      sequence
    } else if (sequence.size < targetLength) {
      // Extend cleanly using an extra turnaround or repeating the loop smoothly
      val padded = sequence.toMutableList()
      while (padded.size < targetLength) {
        val remaining = targetLength - padded.size
        if (remaining >= 2 && padded.last().first.stringIndex == eLow.first.stringIndex) {
          padded.add(eHigh)
          padded.add(eLow)
        } else {
          // Mirror back smoothly from current position
          val nextIdx = padded.size % sequence.size
          val candidate = sequence[nextIdx]
          if (candidate == padded.last()) {
            padded.add(sequence[(nextIdx + 1) % sequence.size])
          } else {
            padded.add(candidate)
          }
        }
      }
      padded
    } else {
      sequence.take(targetLength)
    }
  }

  private fun assignPickActions(points: List<Pair<ShapeSlot, Int>>): List<TabNote> {
    if (points.isEmpty()) return emptyList()
    if (points.size == 1) {
      val (slot, fret) = points[0]
      return listOf(TabNote(slot.stringIndex, fret, PickAction.SWEEP_DOWN, slot.isRoot))
    }

    return points.mapIndexed { idx, (slot, fret) ->
      val prev = points.getOrNull(idx - 1)
      val next = points.getOrNull(idx + 1)

      val action =
        when {
          prev == null -> {
            val nextStr = next!!.first.stringIndex
            when {
              nextStr < slot.stringIndex -> PickAction.SWEEP_DOWN
              nextStr > slot.stringIndex -> PickAction.SWEEP_UP
              slot.stringIndex <= 1 -> PickAction.SWEEP_UP
              else -> PickAction.SWEEP_DOWN
            }
          }
          prev.first.stringIndex == slot.stringIndex -> {
            when {
              fret > prev.second -> PickAction.HAMMER_ON
              fret < prev.second -> PickAction.PULL_OFF
              else -> PickAction.SWEEP_UP
            }
          }
          slot.stringIndex < prev.first.stringIndex -> {
            // Sweeping toward high e (thin strings)
            // If next note reverses back toward thick strings (and isn't a slur on same string), use UP stroke at apex
            if (next != null && next.first.stringIndex > slot.stringIndex) {
              PickAction.SWEEP_UP
            } else {
              PickAction.SWEEP_DOWN
            }
          }
          else -> {
            // Sweeping toward low E (thick strings)
            // If next note reverses back toward thin strings, use DOWN stroke at bottom apex
            if (next != null && next.first.stringIndex < slot.stringIndex) {
              PickAction.SWEEP_DOWN
            } else {
              PickAction.SWEEP_UP
            }
          }
        }

      TabNote(
        stringIndex = slot.stringIndex,
        fret = fret,
        pickAction = action,
        isRoot = slot.isRoot,
      )
    }
  }
}
