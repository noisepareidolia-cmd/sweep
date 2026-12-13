package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppStrings
import com.example.i18n.LocalizedStrings
import com.example.model.AppLanguage
import com.example.model.ArpeggioStyle
import com.example.model.BassSlapStyle
import com.example.model.BassSubdivision
import com.example.model.PracticeSection
import com.example.model.SlapDifficulty
import com.example.model.StringSpan
import com.example.model.Subdivision
import com.example.ui.components.NotebookPaperBackground
import com.example.ui.components.SketchyButton
import com.example.ui.components.sketchyBox
import com.example.ui.theme.AccentVermilion
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperCard
import com.example.ui.theme.PaperPressed

@Composable
fun SweepTrainerScreen(
  uiState: SweepUiState,
  onLanguageChange: (AppLanguage) -> Unit,
  onSelectSection: (PracticeSection) -> Unit,
  onBpmChange: (Int) -> Unit,
  onBpmAdjust: (Int) -> Unit,
  onTapTempo: () -> Unit,
  onTogglePlay: () -> Unit,
  onTogglePlayBar: (String) -> Unit,
  onRandomizeAll: () -> Unit,
  onToggleLockAll: () -> Unit,
  onToggleClick: () -> Unit,
  onToggleInstrumentSound: () -> Unit,
  // Guitar sweep callbacks
  onStyleChange: (ArpeggioStyle) -> Unit,
  onStringSpanChange: (StringSpan) -> Unit,
  onSubdivisionChange: (Subdivision) -> Unit,
  onRandomizeBar: (String) -> Unit,
  onToggleBarLock: (String) -> Unit,
  onChangeBarSubdivision: (String, Subdivision) -> Unit,
  onAddBar: () -> Unit,
  onRemoveBar: (String) -> Unit,
  // Bass slap callbacks
  onBassDifficultyChange: (SlapDifficulty) -> Unit,
  onBassStyleChange: (BassSlapStyle) -> Unit,
  onBassSubdivisionChange: (BassSubdivision) -> Unit,
  onRandomizeBassBar: (String) -> Unit,
  onToggleBassBarLock: (String) -> Unit,
  onChangeBassBarSubdivision: (String, BassSubdivision) -> Unit,
  onAddBassBar: () -> Unit,
  onRemoveBassBar: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = AppStrings.forLanguage(uiState.language)

  if (uiState.section == PracticeSection.BASS_SLAP) {
    BackHandler { onSelectSection(PracticeSection.GUITAR_SWEEP) }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    bottomBar = {
      BottomSectionBar(
        strings = strings,
        activeSection = uiState.section,
        onSelectSection = onSelectSection,
      )
    },
  ) { innerPadding ->
    NotebookPaperBackground(modifier = Modifier.fillMaxSize()) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(bottom = innerPadding.calculateBottomPadding()),
        contentAlignment = Alignment.TopCenter,
      ) {
        LazyColumn(
          modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // 1. Header Bar
          item {
            HeaderSection(
              strings = strings,
              language = uiState.language,
              barCount = uiState.activeBarCount,
              isPlaying = uiState.isPlaying,
              activeBar =
                (uiState.playbackPosition.barIndex + 1).coerceIn(
                  1,
                  uiState.activeBarCount.coerceAtLeast(1),
                ),
              activeBeat = uiState.playbackPosition.beatInBar + 1,
              totalBeats = uiState.playbackPosition.totalBeatsInBar,
              onLanguageChange = onLanguageChange,
            )
          }

          // 2. Shared Tempo & Transport Control Panel
          item {
            TempoAndTransportCard(
              strings = strings,
              section = uiState.section,
              bpm = uiState.activeBpm,
              isPlaying = uiState.isPlaying,
              allLocked = uiState.allLocked,
              clickEnabled = uiState.clickEnabled,
              instrumentEnabled = uiState.instrumentEnabled,
              onBpmChange = onBpmChange,
              onBpmAdjust = onBpmAdjust,
              onTapTempo = onTapTempo,
              onTogglePlay = onTogglePlay,
              onRandomizeAll = onRandomizeAll,
              onToggleLockAll = onToggleLockAll,
              onToggleClick = onToggleClick,
              onToggleInstrumentSound = onToggleInstrumentSound,
            )
          }

          if (uiState.section == PracticeSection.GUITAR_SWEEP) {
            // 3A. Guitar Sweep Filters
            item {
              GuitarSweepFilterControls(
                strings = strings,
                selectedStyle = uiState.style,
                selectedSpan = uiState.stringSpan,
                selectedSubdivision = uiState.subdivision,
                onStyleChange = onStyleChange,
                onStringSpanChange = onStringSpanChange,
                onSubdivisionChange = onSubdivisionChange,
              )
            }

            // 4A. Guitar Tablature Bar Cards
            itemsIndexed(items = uiState.bars, key = { _, bar -> bar.id }) { index, bar ->
              val isActiveBar = uiState.isPlaying && uiState.playbackPosition.barIndex == index
              val isSolo = uiState.isPlaying && uiState.soloBarId == bar.id
              SweepBarCard(
                bar = bar,
                strings = strings,
                language = uiState.language,
                canDelete = uiState.bars.size > 1,
                isActiveBar = isActiveBar,
                isSoloPlaying = isSolo,
                activeNoteIndex = uiState.playbackPosition.noteIndex,
                isPlaying = uiState.isPlaying,
                onTogglePlayBar = { onTogglePlayBar(bar.id) },
                onRandomizeBar = { onRandomizeBar(bar.id) },
                onToggleLock = { onToggleBarLock(bar.id) },
                onChangeSubdivision = { sub -> onChangeBarSubdivision(bar.id, sub) },
                onRemoveBar = { onRemoveBar(bar.id) },
              )
            }

            // 5A. Guitar Add Bar & Legend
            item {
              Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                if (uiState.bars.size < 4) {
                  SketchyButton(
                    onClick = onAddBar,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "add_bar_button",
                  ) {
                    Text(
                      text = "${strings.addBar} (${uiState.bars.size}/4)",
                      style = MaterialTheme.typography.titleMedium,
                      color = InkBlack,
                    )
                  }
                }
                GuitarTabLegendCard(strings = strings)
              }
            }
          } else {
            // 3B. Bass Slap Filters (Difficulty Levels + Groove Style + Rhythm)
            item {
              BassSlapFilterControls(
                strings = strings,
                selectedDifficulty = uiState.bassDifficulty,
                selectedStyle = uiState.bassStyle,
                selectedSubdivision = uiState.bassSubdivision,
                onDifficultyChange = onBassDifficultyChange,
                onStyleChange = onBassStyleChange,
                onSubdivisionChange = onBassSubdivisionChange,
              )
            }

            // 4B. Bass Slap 4-String Tablature Cards
            itemsIndexed(items = uiState.bassBars, key = { _, bar -> bar.id }) { index, bar ->
              val isActiveBar = uiState.isPlaying && uiState.playbackPosition.barIndex == index
              val isSolo = uiState.isPlaying && uiState.soloBarId == bar.id
              BassSlapBarCard(
                bar = bar,
                strings = strings,
                language = uiState.language,
                canDelete = uiState.bassBars.size > 1,
                isActiveBar = isActiveBar,
                isSoloPlaying = isSolo,
                activeNoteIndex = uiState.playbackPosition.noteIndex,
                isPlaying = uiState.isPlaying,
                onTogglePlayBar = { onTogglePlayBar(bar.id) },
                onRandomizeBar = { onRandomizeBassBar(bar.id) },
                onToggleLock = { onToggleBassBarLock(bar.id) },
                onChangeSubdivision = { sub -> onChangeBassBarSubdivision(bar.id, sub) },
                onRemoveBar = { onRemoveBassBar(bar.id) },
              )
            }

            // 5B. Bass Add Bar & Legend
            item {
              Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                if (uiState.bassBars.size < 4) {
                  SketchyButton(
                    onClick = onAddBassBar,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "bass_add_bar_button",
                  ) {
                    Text(
                      text = "${strings.addBar} (${uiState.bassBars.size}/4)",
                      style = MaterialTheme.typography.titleMedium,
                      color = InkBlack,
                    )
                  }
                }
                BassSlapLegendCard(strings = strings)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BottomSectionBar(
  strings: LocalizedStrings,
  activeSection: PracticeSection,
  onSelectSection: (PracticeSection) -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(PaperBackground)
        .navigationBarsPadding()
        .padding(horizontal = 14.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      PracticeSection.entries.forEach { section ->
        val selected = section == activeSection
        SketchyButton(
          onClick = { onSelectSection(section) },
          filled = selected,
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
          testTag = "section_${section.name.lowercase()}_tab",
        ) {
          Icon(
            imageVector =
              if (section == PracticeSection.GUITAR_SWEEP) Icons.Default.GraphicEq
              else Icons.Default.Bolt,
            contentDescription = null,
            tint = if (selected) PaperCard else InkBlack,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = strings.sectionName(section),
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = if (selected) PaperCard else InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun HeaderSection(
  strings: LocalizedStrings,
  language: AppLanguage,
  barCount: Int,
  isPlaying: Boolean,
  activeBar: Int,
  activeBeat: Int,
  totalBeats: Int,
  onLanguageChange: (AppLanguage) -> Unit,
) {
  val dotColor by
    animateColorAsState(
      targetValue = if (isPlaying) AccentVermilion else PaperCard,
      label = "status_dot",
    )

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f).padding(end = 6.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(dotColor)
            .sketchyBox(backgroundColor = dotColor, borderColor = InkBlack, strokeWidth = 1.3.dp, overhang = 0.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Column {
        Text(
          text = strings.appTitle,
          fontFamily = CaveatFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 27.sp,
          lineHeight = 27.sp,
          color = InkBlack,
          maxLines = 1,
          softWrap = false,
        )
        Text(
          text = strings.loopSubtitle(barCount),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
          color = InkMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier =
          Modifier
            .sketchyBox(backgroundColor = PaperCard, borderColor = InkBlack, strokeWidth = 1.2.dp, overhang = 1.5.dp)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AppLanguage.entries.forEach { lang ->
          val selected = lang == language
          Box(
            modifier =
              Modifier
                .defaultMinSize(minWidth = 28.dp, minHeight = 30.dp)
                .background(if (selected) InkBlack else Color.Transparent)
                .clickable { onLanguageChange(lang) }
                .testTag("lang_${lang.code.lowercase()}_button")
                .padding(horizontal = 6.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = lang.code,
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              color = if (selected) PaperCard else InkBlack,
            )
          }
        }
      }

      Column(
        modifier =
          Modifier
            .sketchyBox(backgroundColor = PaperCard, borderColor = InkBlack, strokeWidth = 1.2.dp, overhang = 1.5.dp)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.End,
      ) {
        Text(
          text = "${strings.barLabel} $activeBar/$barCount",
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 9.5.sp,
          lineHeight = 12.sp,
          color = InkBlack,
          maxLines = 1,
        )
        Text(
          text = "${strings.beatLabel} $activeBeat/$totalBeats",
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 9.5.sp,
          lineHeight = 12.sp,
          color = if (isPlaying) AccentVermilion else InkMuted,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun TempoAndTransportCard(
  strings: LocalizedStrings,
  section: PracticeSection,
  bpm: Int,
  isPlaying: Boolean,
  allLocked: Boolean,
  clickEnabled: Boolean,
  instrumentEnabled: Boolean,
  onBpmChange: (Int) -> Unit,
  onBpmAdjust: (Int) -> Unit,
  onTapTempo: () -> Unit,
  onTogglePlay: () -> Unit,
  onRandomizeAll: () -> Unit,
  onToggleLockAll: () -> Unit,
  onToggleClick: () -> Unit,
  onToggleInstrumentSound: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .sketchyBox(
          backgroundColor = PaperCard,
          borderColor = InkBlack,
          strokeWidth = 1.6.dp,
          overhang = 4.dp,
          doubleEdge = true,
        )
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          text = bpm.toString(),
          fontFamily = CaveatFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 36.sp,
          lineHeight = 36.sp,
          color = InkBlack,
          modifier = Modifier.testTag("bpm_value_text"),
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
          text = strings.bpmUnit,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = InkMuted,
          modifier = Modifier.padding(bottom = 5.dp),
        )
      }

      Slider(
        value = bpm.toFloat(),
        onValueChange = { onBpmChange(it.toInt()) },
        valueRange = 30f..240f,
        colors =
          SliderDefaults.colors(
            thumbColor = InkBlack,
            activeTrackColor = InkBlack,
            inactiveTrackColor = PaperPressed,
          ),
        modifier = Modifier.weight(1f).testTag("bpm_slider"),
      )

      SketchyButton(
        onClick = { onBpmAdjust(-5) },
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        testTag = "bpm_minus_button",
      ) {
        Icon(
          imageVector = Icons.Default.Remove,
          contentDescription = strings.tempoDecreaseDesc,
          tint = InkBlack,
          modifier = Modifier.size(18.dp),
        )
      }

      SketchyButton(
        onClick = { onBpmAdjust(5) },
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        testTag = "bpm_plus_button",
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = strings.tempoIncreaseDesc,
          tint = InkBlack,
          modifier = Modifier.size(18.dp),
        )
      }

      SketchyButton(
        onClick = onTapTempo,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        testTag = "tap_tempo_button",
      ) {
        Icon(
          imageVector = Icons.Default.TouchApp,
          contentDescription = null,
          tint = InkBlack,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = strings.tapTempo,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
          color = InkBlack,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      SketchyButton(
        onClick = onTogglePlay,
        filled = true,
        modifier = Modifier.weight(1f),
        testTag = "play_stop_button",
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
          contentDescription = null,
          tint = PaperCard,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isPlaying) strings.stop else strings.play,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = PaperCard,
          maxLines = 1,
        )
      }

      SketchyButton(
        onClick = onRandomizeAll,
        filled = false,
        modifier = Modifier.weight(1f),
        testTag = "randomize_all_button",
      ) {
        Icon(
          imageVector = Icons.Default.Shuffle,
          contentDescription = null,
          tint = InkBlack,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = strings.randomizeAll,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = InkBlack,
          maxLines = 1,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SketchyButton(
        onClick = onToggleLockAll,
        filled = allLocked,
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        testTag = "lock_all_button",
      ) {
        Icon(
          imageVector = if (allLocked) Icons.Default.Lock else Icons.Default.LockOpen,
          contentDescription = null,
          tint = if (allLocked) PaperCard else InkBlack,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = if (allLocked) strings.lockAll else strings.unlockAll,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
          color = if (allLocked) PaperCard else InkBlack,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      SketchyButton(
        onClick = onToggleClick,
        filled = clickEnabled,
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        testTag = "click_toggle_button",
      ) {
        Icon(
          imageVector =
            if (clickEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
          contentDescription = null,
          tint = if (clickEnabled) PaperCard else InkBlack,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = strings.clickOn,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
          color = if (clickEnabled) PaperCard else InkBlack,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      SketchyButton(
        onClick = onToggleInstrumentSound,
        filled = instrumentEnabled,
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        testTag = "instrument_toggle_button",
      ) {
        Icon(
          imageVector = Icons.Default.MusicNote,
          contentDescription = null,
          tint = if (instrumentEnabled) PaperCard else InkBlack,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text =
            if (section == PracticeSection.GUITAR_SWEEP) strings.guitarSound
            else strings.bassSound,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
          color = if (instrumentEnabled) PaperCard else InkBlack,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
