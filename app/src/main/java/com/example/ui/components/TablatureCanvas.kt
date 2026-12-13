package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PickAction
import com.example.model.SweepBar
import com.example.model.TabNote
import com.example.ui.theme.AccentTealInk
import com.example.ui.theme.AccentVermilion
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkFaint
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperCard

@Composable
fun TablatureCanvas(
  bar: SweepBar,
  isActiveBar: Boolean,
  activeNoteIndex: Int,
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val scrollState = rememberScrollState()
  val density = LocalDensity.current

  val labelWidthDp = 28.dp
  val minStepWidthDp = 26.dp

  BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    val availableWidthDp = maxWidth
    val notesCount = bar.notes.size.coerceAtLeast(1)
    val contentAreaDp = (availableWidthDp - labelWidthDp - 8.dp).coerceAtLeast(120.dp)
    val stepWidthDp =
      remember(contentAreaDp, notesCount) {
        val evenWidth = contentAreaDp / notesCount
        if (evenWidth > minStepWidthDp) evenWidth else minStepWidthDp
      }
    val totalWidthDp = labelWidthDp + (stepWidthDp * notesCount) + 8.dp

    // Auto-scroll smoothly to keep active note visible on wide bars
    LaunchedEffect(isPlaying, isActiveBar, activeNoteIndex) {
      if (isPlaying && isActiveBar && totalWidthDp > availableWidthDp) {
        with(density) {
          val noteX = (labelWidthDp + stepWidthDp * (activeNoteIndex + 0.5f)).toPx()
          val viewportW = availableWidthDp.toPx()
          val targetScroll = (noteX - viewportW * 0.5f).toInt().coerceAtLeast(0)
          scrollState.animateScrollTo(targetScroll)
        }
      }
    }

    Canvas(
      modifier =
        Modifier
          .horizontalScroll(scrollState)
          .width(totalWidthDp)
          .height(174.dp)
    ) {
      val labelWidth = labelWidthDp.toPx()
      val stepWidth = stepWidthDp.toPx()
      val notesStartX = labelWidth + 4.dp.toPx()

      val beatHeaderY = 4.dp.toPx()
      val pickRowY = 23.dp.toPx()
      val topStringY = 50.dp.toPx()
      val stringGap = 19.dp.toPx()
      val bottomStringY = topStringY + stringGap * 5

      val notesPerBeat = bar.subdivision.notesPerBeat
      val activeTopString = 0
      val activeBottomString = (bar.stringCount - 1).coerceIn(0, 5)

      // 1. Vertical beat divider dashed lines & beat numbers (1, 2, 3, 4)
      val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)
      for (i in 0 until notesCount) {
        val xCenter = notesStartX + (i + 0.5f) * stepWidth
        if (i % notesPerBeat == 0) {
          val beatNum = (i / notesPerBeat) + 1
          val beatLeftX = notesStartX + i * stepWidth
          if (i > 0) {
            drawLine(
              color = InkFaint.copy(alpha = 0.65f),
              start = Offset(beatLeftX, topStringY - 6.dp.toPx()),
              end = Offset(beatLeftX, bottomStringY + 6.dp.toPx()),
              strokeWidth = 1.dp.toPx(),
              pathEffect = dashEffect,
            )
          }
          drawCenteredText(
            textMeasurer = textMeasurer,
            text = beatNum.toString(),
            center = Offset(xCenter, beatHeaderY + 6.dp.toPx()),
            style =
              TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = InkMuted,
              ),
          )
        }
      }

      // 2. Active Playhead Column Highlight
      if (isPlaying && isActiveBar && activeNoteIndex in bar.notes.indices) {
        val activeX = notesStartX + (activeNoteIndex + 0.5f) * stepWidth
        drawRoundRect(
          color = AccentVermilion.copy(alpha = 0.14f),
          topLeft = Offset(activeX - stepWidth * 0.42f, pickRowY - 3.dp.toPx()),
          size = Size(stepWidth * 0.84f, (bottomStringY - pickRowY) + 16.dp.toPx()),
          cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
      }

      // 3. Draw 6 guitar strings + string names (e B G D A E)
      val barStartX = labelWidth - 2.dp.toPx()
      val barEndX = notesStartX + notesCount * stepWidth + 2.dp.toPx()

      // Left double barline (TAB clef anchor)
      drawLine(
        color = InkBlack,
        start = Offset(barStartX, topStringY),
        end = Offset(barStartX, bottomStringY),
        strokeWidth = 2.dp.toPx(),
      )
      drawLine(
        color = InkBlack,
        start = Offset(barEndX, topStringY),
        end = Offset(barEndX, bottomStringY),
        strokeWidth = 1.6.dp.toPx(),
      )

      for (s in 0 until 6) {
        val y = topStringY + s * stringGap
        val isStringActive = s in activeTopString..activeBottomString
        val lineColor = if (isStringActive) InkCharcoal.copy(alpha = 0.85f) else InkFaint.copy(alpha = 0.65f)
        val gauge = (0.9f + s * 0.16f).dp.toPx()

        drawLine(
          color = lineColor,
          start = Offset(barStartX, y),
          end = Offset(barEndX, y),
          strokeWidth = gauge,
        )

        drawCenteredText(
          textMeasurer = textMeasurer,
          text = TabNote.STRING_NAMES[s],
          center = Offset(11.dp.toPx(), y),
          style =
            TextStyle(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = if (isStringActive) FontWeight.Bold else FontWeight.Normal,
              fontSize = 12.sp,
              color = if (isStringActive) InkBlack else InkFaint,
            ),
        )
      }

      // 4. Consecutive Sweep Brackets above notes (groups >= 2 of SWEEP_DOWN or SWEEP_UP)
      var idx = 0
      while (idx < bar.notes.size) {
        val action = bar.notes[idx].pickAction
        if (action == PickAction.SWEEP_DOWN || action == PickAction.SWEEP_UP) {
          var endIdx = idx
          while (endIdx + 1 < bar.notes.size && bar.notes[endIdx + 1].pickAction == action) {
            endIdx++
          }
          if (endIdx > idx) {
            val x1 = notesStartX + (idx + 0.5f) * stepWidth
            val x2 = notesStartX + (endIdx + 0.5f) * stepWidth
            val bracketY = pickRowY + 13.dp.toPx()
            val bracketColor =
              if (action == PickAction.SWEEP_DOWN) AccentVermilion.copy(alpha = 0.75f)
              else AccentTealInk.copy(alpha = 0.75f)
            drawLine(
              color = bracketColor,
              start = Offset(x1, bracketY),
              end = Offset(x2, bracketY),
              strokeWidth = 1.6.dp.toPx(),
              cap = StrokeCap.Round,
            )
            // Small diagonal directional arrow tick at end of sweep bracket
            val tipY = if (action == PickAction.SWEEP_DOWN) bracketY + 3.dp.toPx() else bracketY - 3.dp.toPx()
            drawLine(
              color = bracketColor,
              start = Offset(x2 - 3.dp.toPx(), tipY),
              end = Offset(x2, bracketY),
              strokeWidth = 1.6.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          idx = endIdx + 1
        } else {
          idx++
        }
      }

      // 5. Draw Hammer-On / Pull-Off Slur Arcs between consecutive notes on same string
      for (i in 1 until bar.notes.size) {
        val prev = bar.notes[i - 1]
        val curr = bar.notes[i]
        if (
          curr.stringIndex == prev.stringIndex &&
            (curr.pickAction == PickAction.HAMMER_ON || curr.pickAction == PickAction.PULL_OFF)
        ) {
          val x1 = notesStartX + (i - 0.5f) * stepWidth
          val x2 = notesStartX + (i + 0.5f) * stepWidth
          val yString = topStringY + curr.stringIndex * stringGap
          val arcLift = if (curr.stringIndex == 0) -11.dp.toPx() else -10.dp.toPx()
          val path =
            Path().apply {
              moveTo(x1 + 2.dp.toPx(), yString - 4.dp.toPx())
              quadraticTo((x1 + x2) / 2f, yString + arcLift, x2 - 2.dp.toPx(), yString - 4.dp.toPx())
            }
          drawPath(
            path = path,
            color = InkBlack.copy(alpha = 0.8f),
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }

      // 6. Draw Pick Direction Symbols & Fret Numbers
      bar.notes.forEachIndexed { i, note ->
        val xCenter = notesStartX + (i + 0.5f) * stepWidth
        val yString = topStringY + note.stringIndex * stringGap
        val isCurrentNote = isPlaying && isActiveBar && i == activeNoteIndex

        // Pick symbol in pick row
        val (pickSymbol, pickColor) =
          when (note.pickAction) {
            PickAction.SWEEP_DOWN -> "↓" to AccentVermilion
            PickAction.SWEEP_UP -> "↑" to AccentTealInk
            PickAction.HAMMER_ON -> "h" to InkMuted
            PickAction.PULL_OFF -> "p" to InkMuted
          }

        drawCenteredText(
          textMeasurer = textMeasurer,
          text = pickSymbol,
          center = Offset(xCenter, pickRowY + 5.dp.toPx()),
          style =
            TextStyle(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = if (isCurrentNote) AccentVermilion else pickColor,
            ),
        )

        // Fret number background halo / active badge
        val fretStr = note.fret.toString()
        val badgeW = if (fretStr.length > 1) 18.dp.toPx() else 13.dp.toPx()
        val badgeH = 15.dp.toPx()

        if (isCurrentNote) {
          drawRoundRect(
            color = AccentVermilion,
            topLeft = Offset(xCenter - badgeW / 2f, yString - badgeH / 2f),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
          )
        } else {
          // Cream paper mask so string line doesn't cut through fret digit
          drawRect(
            color = PaperCard,
            topLeft = Offset(xCenter - badgeW / 2f, yString - badgeH / 2f),
            size = Size(badgeW, badgeH),
          )
          // Root note circle indicator
          if (note.isRoot) {
            drawCircle(
              color = InkBlack,
              radius = if (fretStr.length > 1) 9.5.dp.toPx() else 8.dp.toPx(),
              center = Offset(xCenter, yString),
              style = Stroke(width = 1.2.dp.toPx()),
            )
          }
        }

        drawCenteredText(
          textMeasurer = textMeasurer,
          text = fretStr,
          center = Offset(xCenter, yString),
          style =
            TextStyle(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = if (isCurrentNote || note.isRoot) FontWeight.Bold else FontWeight.SemiBold,
              fontSize = 12.sp,
              color = if (isCurrentNote) PaperCard else InkBlack,
            ),
        )
      }
    }
  }
}

private fun DrawScope.drawCenteredText(
  textMeasurer: TextMeasurer,
  text: String,
  center: Offset,
  style: TextStyle,
) {
  val measured = textMeasurer.measure(text = text, style = style)
  val topLeft =
    Offset(
      x = center.x - measured.size.width / 2f,
      y = center.y - measured.size.height / 2f,
    )
  drawText(textLayoutResult = measured, topLeft = topLeft)
}
