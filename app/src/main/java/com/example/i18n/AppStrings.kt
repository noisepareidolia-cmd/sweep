package com.example.i18n

import com.example.model.AppLanguage
import com.example.model.ArpeggioStyle
import com.example.model.BassSlapStyle
import com.example.model.BassSubdivision
import com.example.model.PracticeSection
import com.example.model.SlapDifficulty
import com.example.model.StringSpan
import com.example.model.Subdivision

data class LocalizedStrings(
  val appTitle: String,
  val loopSubtitle: (bars: Int) -> String,
  val sectionName: (PracticeSection) -> String,
  val barLabel: String,
  val beatLabel: String,
  val bpmUnit: String,
  val tapTempo: String,
  val play: String,
  val stop: String,
  val randomizeAll: String,
  val randomizeBar: String,
  val lockAll: String,
  val unlockAll: String,
  val clickOn: String,
  val guitarSound: String,
  val bassSound: String,
  val stylePrefix: String,
  val stringsPrefix: String,
  val rhythmPrefix: String,
  val levelPrefix: String,
  val addBar: String,
  val deleteBarDesc: String,
  val lockBarDesc: String,
  val legendDown: String,
  val legendUp: String,
  val legendHammer: String,
  val legendPull: String,
  val legendRoot: String,
  val bassLegendThumb: String,
  val bassLegendPop: String,
  val bassLegendMute: String,
  val bassLegendLegato: String,
  val bassLegendRoot: String,
  val tempoDecreaseDesc: String,
  val tempoIncreaseDesc: String,
  val styleName: (ArpeggioStyle) -> String,
  val spanName: (StringSpan) -> String,
  val subdivisionName: (Subdivision) -> String,
  val subdivisionBadge: (Subdivision) -> String,
  val bassDifficultyName: (SlapDifficulty) -> String,
  val bassStyleName: (BassSlapStyle) -> String,
  val bassSubdivisionName: (BassSubdivision) -> String,
  val bassSubdivisionBadge: (BassSubdivision) -> String,
  val stringsLabel: (Int) -> String,
)

object AppStrings {
  private val ua =
    LocalizedStrings(
      appTitle = "SweepGrid",
      loopSubtitle = { bars ->
        val word =
          when {
            bars == 1 -> "такт"
            bars in 2..4 -> "такти"
            else -> "тактів"
          }
        "Повтор • $bars $word"
      },
      sectionName = { section ->
        when (section) {
          PracticeSection.GUITAR_SWEEP -> "Свіп Гітара"
          PracticeSection.BASS_SLAP -> "Слеп Бас"
        }
      },
      barLabel = "ТАКТ",
      beatLabel = "ДОЛЯ",
      bpmUnit = "BPM",
      tapTempo = "Тап",
      play = "Грати",
      stop = "Стоп",
      randomizeAll = "Все рандом",
      randomizeBar = "Рандом",
      lockAll = "Тримати",
      unlockAll = "Відкрито",
      clickOn = "Клік",
      guitarSound = "Гітара",
      bassSound = "Бас",
      stylePrefix = "Стиль:",
      stringsPrefix = "Струни:",
      rhythmPrefix = "Ритм:",
      levelPrefix = "Рівень:",
      addBar = "+ Додати такт",
      deleteBarDesc = "Видалити такт",
      lockBarDesc = "Закріпити такт",
      legendDown = "↓ вниз",
      legendUp = "↑ вверх",
      legendHammer = "h хаммер",
      legendPull = "p пул",
      legendRoot = "○ тоніка",
      bassLegendThumb = "T слеп",
      bassLegendPop = "P підчеп",
      bassLegendMute = "× глуха",
      bassLegendLegato = "h/p легато",
      bassLegendRoot = "○ тоніка",
      tempoDecreaseDesc = "Зменшити темп",
      tempoIncreaseDesc = "Збільшити темп",
      styleName = { style ->
        when (style) {
          ArpeggioStyle.ALL -> "Усі арпеджіо"
          ArpeggioStyle.MINOR -> "Мінор"
          ArpeggioStyle.MAJOR -> "Мажор"
          ArpeggioStyle.DIMINISHED -> "Зменшений"
          ArpeggioStyle.SEVENTH -> "Септакорди"
          ArpeggioStyle.SUSPENDED -> "Sus2 / Add9"
        }
      },
      spanName = { span -> "${span.stringCount} струни" },
      subdivisionName = { sub ->
        when (sub) {
          Subdivision.TRIPLETS -> "Тріолі (3)"
          Subdivision.SIXTEENTHS -> "16-ті (4)"
          Subdivision.SEXTUPLETS -> "Секстолі (6)"
        }
      },
      subdivisionBadge = { sub ->
        when (sub) {
          Subdivision.TRIPLETS -> "3"
          Subdivision.SIXTEENTHS -> "16"
          Subdivision.SEXTUPLETS -> "6"
        }
      },
      bassDifficultyName = { diff ->
        when (diff) {
          SlapDifficulty.BEGINNER -> "Новачок"
          SlapDifficulty.INTERMEDIATE -> "Середній"
          SlapDifficulty.ADVANCED -> "Профі"
        }
      },
      bassStyleName = { style ->
        when (style) {
          BassSlapStyle.ALL -> "Усі груви"
          BassSlapStyle.FUNK -> "Фанк"
          BassSlapStyle.DISCO_OCTAVE -> "Диско-октави"
          BassSlapStyle.ROCK_SLAP -> "Рок-слеп"
          BassSlapStyle.FUSION -> "Ф'южн"
        }
      },
      bassSubdivisionName = { sub ->
        when (sub) {
          BassSubdivision.EIGHTHS -> "8-мі (2)"
          BassSubdivision.TRIPLETS -> "Тріолі (3)"
          BassSubdivision.SIXTEENTHS -> "16-ті (4)"
        }
      },
      bassSubdivisionBadge = { sub ->
        when (sub) {
          BassSubdivision.EIGHTHS -> "8"
          BassSubdivision.TRIPLETS -> "3"
          BassSubdivision.SIXTEENTHS -> "16"
        }
      },
      stringsLabel = { count -> "$count-стр." },
    )

  private val en =
    LocalizedStrings(
      appTitle = "SweepGrid",
      loopSubtitle = { bars ->
        val word = if (bars == 1) "bar" else "bars"
        "Loop • $bars $word"
      },
      sectionName = { section ->
        when (section) {
          PracticeSection.GUITAR_SWEEP -> "Guitar Sweep"
          PracticeSection.BASS_SLAP -> "Bass Slap"
        }
      },
      barLabel = "BAR",
      beatLabel = "BEAT",
      bpmUnit = "BPM",
      tapTempo = "Tap",
      play = "Play",
      stop = "Stop",
      randomizeAll = "Randomize",
      randomizeBar = "Random",
      lockAll = "Locked",
      unlockAll = "Lock",
      clickOn = "Click",
      guitarSound = "Guitar",
      bassSound = "Bass",
      stylePrefix = "Style:",
      stringsPrefix = "Strings:",
      rhythmPrefix = "Feel:",
      levelPrefix = "Level:",
      addBar = "+ Add bar",
      deleteBarDesc = "Remove bar",
      lockBarDesc = "Lock bar",
      legendDown = "↓ down",
      legendUp = "↑ up",
      legendHammer = "h hammer",
      legendPull = "p pull",
      legendRoot = "○ root",
      bassLegendThumb = "T thumb",
      bassLegendPop = "P pop",
      bassLegendMute = "× ghost",
      bassLegendLegato = "h/p slur",
      bassLegendRoot = "○ root",
      tempoDecreaseDesc = "Decrease tempo",
      tempoIncreaseDesc = "Increase tempo",
      styleName = { style ->
        when (style) {
          ArpeggioStyle.ALL -> "All Shapes"
          ArpeggioStyle.MINOR -> "Minor"
          ArpeggioStyle.MAJOR -> "Major"
          ArpeggioStyle.DIMINISHED -> "Diminished"
          ArpeggioStyle.SEVENTH -> "7th / Maj7"
          ArpeggioStyle.SUSPENDED -> "Sus2 / Add9"
        }
      },
      spanName = { span -> "${span.stringCount} Strings" },
      subdivisionName = { sub ->
        when (sub) {
          Subdivision.TRIPLETS -> "Triplets (3)"
          Subdivision.SIXTEENTHS -> "16ths (4)"
          Subdivision.SEXTUPLETS -> "Sextuplets (6)"
        }
      },
      subdivisionBadge = { sub ->
        when (sub) {
          Subdivision.TRIPLETS -> "3"
          Subdivision.SIXTEENTHS -> "16"
          Subdivision.SEXTUPLETS -> "6"
        }
      },
      bassDifficultyName = { diff ->
        when (diff) {
          SlapDifficulty.BEGINNER -> "Beginner"
          SlapDifficulty.INTERMEDIATE -> "Intermediate"
          SlapDifficulty.ADVANCED -> "Pro"
        }
      },
      bassStyleName = { style ->
        when (style) {
          BassSlapStyle.ALL -> "All Grooves"
          BassSlapStyle.FUNK -> "Funk"
          BassSlapStyle.DISCO_OCTAVE -> "Disco Octaves"
          BassSlapStyle.ROCK_SLAP -> "Rock Slap"
          BassSlapStyle.FUSION -> "Fusion"
        }
      },
      bassSubdivisionName = { sub ->
        when (sub) {
          BassSubdivision.EIGHTHS -> "8ths (2)"
          BassSubdivision.TRIPLETS -> "Triplets (3)"
          BassSubdivision.SIXTEENTHS -> "16ths (4)"
        }
      },
      bassSubdivisionBadge = { sub ->
        when (sub) {
          BassSubdivision.EIGHTHS -> "8"
          BassSubdivision.TRIPLETS -> "3"
          BassSubdivision.SIXTEENTHS -> "16"
        }
      },
      stringsLabel = { count -> "${count}-str" },
    )

  fun forLanguage(language: AppLanguage): LocalizedStrings =
    when (language) {
      AppLanguage.UA -> ua
      AppLanguage.EN -> en
    }
}
