package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalizedStrings
import com.example.model.AppLanguage
import com.example.model.BassSlapBar
import com.example.model.BassSlapStyle
import com.example.model.BassSubdivision
import com.example.model.SlapDifficulty
import com.example.ui.components.BassTablatureCanvas
import com.example.ui.components.SketchyButton
import com.example.ui.components.SketchyDropdown
import com.example.ui.components.sketchyBox
import com.example.ui.theme.AccentTealInk
import com.example.ui.theme.AccentVermilion
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperCard
import com.example.ui.theme.PaperSurfaceAlt

@Composable
fun BassSlapFilterControls(
  strings: LocalizedStrings,
  selectedDifficulty: SlapDifficulty,
  selectedStyle: BassSlapStyle,
  selectedSubdivision: BassSubdivision,
  onDifficultyChange: (SlapDifficulty) -> Unit,
  onStyleChange: (BassSlapStyle) -> Unit,
  onSubdivisionChange: (BassSubdivision) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    // Difficulty Levels Row (Beginner / Intermediate / Pro)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = strings.levelPrefix,
        style = MaterialTheme.typography.labelMedium,
        color = InkMuted,
      )
      SlapDifficulty.entries.forEach { difficulty ->
        val selected = difficulty == selectedDifficulty
        SketchyButton(
          onClick = { onDifficultyChange(difficulty) },
          filled = selected,
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
          testTag = "bass_difficulty_${difficulty.name.lowercase()}_button",
        ) {
          Text(
            text = strings.bassDifficultyName(difficulty),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            color = if (selected) PaperCard else InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    // Groove Style + Rhythm Feel
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      SketchyDropdown(
        labelPrefix = strings.stylePrefix,
        selectedLabel = strings.bassStyleName(selectedStyle),
        items = BassSlapStyle.entries,
        itemLabel = strings.bassStyleName,
        onSelect = onStyleChange,
        modifier = Modifier.weight(1.1f),
        testTag = "bass_style_dropdown",
      )

      SketchyDropdown(
        labelPrefix = strings.rhythmPrefix,
        selectedLabel = strings.bassSubdivisionName(selectedSubdivision),
        items = BassSubdivision.entries,
        itemLabel = strings.bassSubdivisionName,
        onSelect = onSubdivisionChange,
        modifier = Modifier.weight(0.9f),
        testTag = "bass_subdivision_dropdown",
      )
    }
  }
}

@Composable
fun BassSlapBarCard(
  bar: BassSlapBar,
  strings: LocalizedStrings,
  language: AppLanguage,
  canDelete: Boolean,
  isActiveBar: Boolean,
  activeNoteIndex: Int,
  isPlaying: Boolean,
  onRandomizeBar: () -> Unit,
  onToggleLock: () -> Unit,
  onChangeSubdivision: (BassSubdivision) -> Unit,
  onRemoveBar: () -> Unit,
) {
  var subMenuOpen by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .sketchyBox(
          backgroundColor = PaperCard,
          borderColor = if (isActiveBar) AccentVermilion else InkBlack,
          strokeWidth = if (isActiveBar) 2.dp else 1.5.dp,
          overhang = 4.dp,
        )
        .testTag("bass_bar_card_${bar.barNumber}")
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text =
            if (language == AppLanguage.UA) "Такт ${bar.barNumber}" else "Bar ${bar.barNumber}",
          fontFamily = CaveatFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 24.sp,
          color = InkBlack,
        )

        Box(
          modifier =
            Modifier
              .background(InkBlack)
              .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
          Text(
            text = bar.keyLabel,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = PaperCard,
          )
        }

        Box {
          Box(
            modifier =
              Modifier
                .defaultMinSize(minWidth = 36.dp, minHeight = 32.dp)
                .sketchyBox(backgroundColor = PaperSurfaceAlt, borderColor = InkBlack, strokeWidth = 1.1.dp, overhang = 1.dp)
                .clickable { subMenuOpen = true }
                .padding(horizontal = 7.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "${strings.bassSubdivisionBadge(bar.subdivision)} ▾",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = InkBlack,
            )
          }
          DropdownMenu(
            expanded = subMenuOpen,
            onDismissRequest = { subMenuOpen = false },
            modifier = Modifier.background(PaperCard),
          ) {
            BassSubdivision.entries.forEach { sub ->
              DropdownMenuItem(
                text = { Text(strings.bassSubdivisionName(sub), color = InkBlack) },
                onClick = {
                  subMenuOpen = false
                  onChangeSubdivision(sub)
                },
              )
            }
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        IconButton(
          onClick = onToggleLock,
          modifier = Modifier.size(48.dp).testTag("bass_bar_lock_${bar.barNumber}"),
        ) {
          Icon(
            imageVector = if (bar.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
            contentDescription = strings.lockBarDesc,
            tint = if (bar.isLocked) AccentVermilion else InkMuted,
            modifier = Modifier.size(18.dp),
          )
        }

        SketchyButton(
          onClick = onRandomizeBar,
          contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
          modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
          testTag = "bass_bar_random_${bar.barNumber}",
        ) {
          Icon(
            imageVector = Icons.Default.Shuffle,
            contentDescription = null,
            tint = InkBlack,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = strings.randomizeBar,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            color = InkBlack,
          )
        }

        if (canDelete) {
          IconButton(
            onClick = onRemoveBar,
            modifier = Modifier.size(48.dp).testTag("bass_bar_delete_${bar.barNumber}"),
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = strings.deleteBarDesc,
              tint = InkBlack,
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }
    }

    val styleLabel = if (language == AppLanguage.UA) bar.styleUa else bar.styleEn
    val patternLabel = if (language == AppLanguage.UA) bar.patternUa else bar.patternEn
    val diffLabel = strings.bassDifficultyName(bar.difficulty)
    Text(
      text = "$diffLabel • $styleLabel • $patternLabel",
      style = MaterialTheme.typography.labelSmall,
      color = InkMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    BassTablatureCanvas(
      bar = bar,
      isActiveBar = isActiveBar,
      activeNoteIndex = activeNoteIndex,
      isPlaying = isPlaying,
    )
  }
}

@Composable
fun BassSlapLegendCard(strings: LocalizedStrings) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .sketchyBox(backgroundColor = PaperSurfaceAlt, borderColor = InkBlack, strokeWidth = 1.1.dp, overhang = 2.dp)
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = strings.bassLegendThumb,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = AccentVermilion,
    )
    Text(
      text = strings.bassLegendPop,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = AccentTealInk,
    )
    Text(
      text = strings.bassLegendMute,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 11.sp,
      color = InkMuted,
    )
    Text(
      text = strings.bassLegendLegato,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 11.sp,
      color = InkBlack,
    )
    Text(
      text = strings.bassLegendRoot,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 11.sp,
      color = InkBlack,
    )
  }
}
