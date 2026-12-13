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
import com.example.model.BassSlapBar
import com.example.model.BassTabNote
import com.example.model.SlapAction
import com.example.ui.theme.AccentTealInk
import com.example.ui.theme.AccentVermilion
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkFaint
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaperCard

@Composable
fun BassTablatureCanvas(
  bar: BassSlapBar,
  isActiveBar: Boolean,
  activeNoteIndex: Int,
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val scrollState = rememberScrollState()
  val density = LocalDensity.current

  val labelWidthDp = 28.dp
  val minStepWidthDp = 24.dp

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
          .height(142.dp)
    ) {
      val labelWidth = labelWidthDp.toPx()
      val stepWidth = stepWidthDp.toPx()
      val notesStartX = labelWidth + 4.dp.toPx()

      val beatHeaderY = 4.dp.toPx()
      val slapRowY = 24.dp.toPx()
      val topStringY = 50.dp.toPx()
      val stringGap = 22.dp.toPx()
      val bottomStringY = topStringY + stringGap * 3

      val notesPerBeat = bar.subdivision.notesPerBeat
      val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)

      // 1. Beat numbers & beat dividers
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
          drawBassCenteredText(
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

      // 2. Active playhead highlight
      if (isPlaying && isActiveBar && activeNoteIndex in bar.notes.indices) {
        val activeX = notesStartX + (activeNoteIndex + 0.5f) * stepWidth
        drawRoundRect(
          color = AccentVermilion.copy(alpha = 0.14f),
          topLeft = Offset(activeX - stepWidth * 0.42f, slapRowY - 3.dp.toPx()),
          size = Size(stepWidth * 0.84f, (bottomStringY - slapRowY) + 16.dp.toPx()),
          cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
      }

      // 3. Draw 4 bass strings (G D A E) with thicker gauges
      val barStartX = labelWidth - 2.dp.toPx()
      val barEndX = notesStartX + notesCount * stepWidth + 2.dp.toPx()

      drawLine(
        color = InkBlack,
        start = Offset(barStartX, topStringY),
        end = Offset(barStartX, bottomStringY),
        strokeWidth = 2.2.dp.toPx(),
      )
      drawLine(
        color = InkBlack,
        start = Offset(barEndX, topStringY),
        end = Offset(barEndX, bottomStringY),
        strokeWidth = 1.8.dp.toPx(),
      )

      for (s in 0 until 4) {
        val y = topStringY + s * stringGap
        val gauge = (1.25f + s * 0.25f).dp.toPx()
        drawLine(
          color = InkCharcoal.copy(alpha = 0.88f),
          start = Offset(barStartX, y),
          end = Offset(barEndX, y),
          strokeWidth = gauge,
        )
        drawBassCenteredText(
          textMeasurer = textMeasurer,
          text = BassTabNote.STRING_NAMES[s],
          center = Offset(11.dp.toPx(), y),
          style =
            TextStyle(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = InkBlack,
            ),
        )
      }

      // 4. Hammer-on / Pull-off slur arcs
      for (i in 1 until bar.notes.size) {
        val prev = bar.notes[i - 1]
        val curr = bar.notes[i]
        if (
          !prev.isRest &&
            !curr.isRest &&
            curr.stringIndex == prev.stringIndex &&
            (curr.slapAction == SlapAction.HAMMER_ON || curr.slapAction == SlapAction.PULL_OFF)
        ) {
          val x1 = notesStartX + (i - 0.5f) * stepWidth
          val x2 = notesStartX + (i + 0.5f) * stepWidth
          val yString = topStringY + curr.stringIndex * stringGap
          val path =
            Path().apply {
              moveTo(x1 + 2.dp.toPx(), yString - 4.dp.toPx())
              quadraticTo(
                (x1 + x2) / 2f,
                yString - 11.dp.toPx(),
                x2 - 2.dp.toPx(),
                yString - 4.dp.toPx(),
              )
            }
          drawPath(
            path = path,
            color = InkBlack.copy(alpha = 0.85f),
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }

      // 5. Slap Technique Symbols & Fret / Ghost Markers
      bar.notes.forEachIndexed { i, note ->
        val xCenter = notesStartX + (i + 0.5f) * stepWidth
        val isCurrentNote = isPlaying && isActiveBar && i == activeNoteIndex

        val (slapSymbol, slapColor) =
          when (note.slapAction) {
            SlapAction.THUMB, SlapAction.MUTE_THUMB -> "T" to AccentVermilion
            SlapAction.POP, SlapAction.MUTE_POP -> "P" to AccentTealInk
            SlapAction.HAMMER_ON -> "h" to InkMuted
            SlapAction.PULL_OFF -> "p" to InkMuted
            SlapAction.REST -> "·" to InkFaint
          }

        drawBassCenteredText(
          textMeasurer = textMeasurer,
          text = slapSymbol,
          center = Offset(xCenter, slapRowY + 5.dp.toPx()),
          style =
            TextStyle(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = if (isCurrentNote && !note.isRest) AccentVermilion else slapColor,
            ),
        )

        if (!note.isRest) {
          val yString = topStringY + note.stringIndex.coerceIn(0, 3) * stringGap
          val label = if (note.isMuted) "×" else note.fret.toString()
          val badgeW = if (label.length > 1) 18.dp.toPx() else 13.dp.toPx()
          val badgeH = 15.dp.toPx()

          if (isCurrentNote) {
            drawRoundRect(
              color = AccentVermilion,
              topLeft = Offset(xCenter - badgeW / 2f, yString - badgeH / 2f),
              size = Size(badgeW, badgeH),
              cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
          } else {
            drawRect(
              color = PaperCard,
              topLeft = Offset(xCenter - badgeW / 2f, yString - badgeH / 2f),
              size = Size(badgeW, badgeH),
            )
            if (note.isRoot && !note.isMuted) {
              drawCircle(
                color = InkBlack,
                radius = if (label.length > 1) 9.5.dp.toPx() else 8.dp.toPx(),
                center = Offset(xCenter, yString),
                style = Stroke(width = 1.2.dp.toPx()),
              )
            }
          }

          drawBassCenteredText(
            textMeasurer = textMeasurer,
            text = label,
            center = Offset(xCenter, yString),
            style =
              TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight =
                  if (isCurrentNote || note.isRoot || note.isMuted) FontWeight.Bold
                  else FontWeight.SemiBold,
                fontSize = 12.sp,
                color =
                  when {
                    isCurrentNote -> PaperCard
                    note.isMuted -> InkMuted
                    else -> InkBlack
                  },
              ),
          )
        }
      }
    }
  }
}

private fun DrawScope.drawBassCenteredText(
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
