package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.PaperCard
import com.example.ui.theme.PaperPressed
import com.example.ui.theme.PaperRuleLine

@Composable
fun NotebookPaperBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(modifier = modifier.fillMaxSize().background(PaperBackground)) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val spacingPx = 28.dp.toPx()
      var y = spacingPx
      while (y < size.height) {
        drawLine(
          color = PaperRuleLine,
          start = Offset(0f, y),
          end = Offset(size.width, y),
          strokeWidth = 1.dp.toPx(),
        )
        y += spacingPx
      }
    }
    content()
  }
}

fun Modifier.sketchyBox(
  backgroundColor: Color = PaperCard,
  borderColor: Color = InkBlack,
  strokeWidth: Dp = 1.4.dp,
  overhang: Dp = 3.dp,
  doubleEdge: Boolean = false,
): Modifier =
  this.background(backgroundColor).drawBehind {
    val stroke = strokeWidth.toPx()
    val over = overhang.toPx()
    val w = size.width
    val h = size.height

    // Top edge
    drawLine(borderColor, Offset(-over, 0f), Offset(w + over, 0f), stroke)
    // Bottom edge
    drawLine(borderColor, Offset(-over, h), Offset(w + over, h), stroke)
    // Left edge
    drawLine(borderColor, Offset(0f, -over), Offset(0f, h + over), stroke)
    // Right edge
    drawLine(borderColor, Offset(w, -over), Offset(w, h + over), stroke)

    if (doubleEdge) {
      val gap = 2.6.dp.toPx()
      val thin = stroke * 0.6f
      drawLine(borderColor.copy(alpha = 0.7f), Offset(over, -gap), Offset(w - over, -gap), thin)
      drawLine(borderColor.copy(alpha = 0.7f), Offset(over, h + gap), Offset(w - over, h + gap), thin)
    }
  }

@Composable
fun SketchyButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  filled: Boolean = false,
  enabled: Boolean = true,
  contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
  testTag: String = "",
  content: @Composable RowScope.() -> Unit,
) {
  val bg = if (filled) InkBlack else PaperCard
  val border = if (enabled) InkBlack else InkMuted
  val interactionSource = remember { MutableInteractionSource() }

  Row(
    modifier =
      modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .sketchyBox(backgroundColor = bg, borderColor = border)
        .clip(RectangleShape)
        .clickable(
          enabled = enabled,
          role = Role.Button,
          interactionSource = interactionSource,
          indication = ripple(color = if (filled) PaperCard else PaperPressed),
          onClick = onClick,
        )
        .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
        .padding(contentPadding),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
    content = content,
  )
}

@Composable
fun <T> SketchyDropdown(
  labelPrefix: String,
  selectedLabel: String,
  items: List<T>,
  itemLabel: (T) -> String,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "",
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    Row(
      modifier =
        Modifier
          .defaultMinSize(minHeight = 48.dp)
          .sketchyBox(backgroundColor = PaperCard, borderColor = InkBlack)
          .clickable(role = Role.DropdownList, onClick = { expanded = true })
          .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
          .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = if (labelPrefix.isNotEmpty()) "$labelPrefix $selectedLabel" else selectedLabel,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
        color = InkBlack,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Icon(
        imageVector = Icons.Default.KeyboardArrowDown,
        contentDescription = null,
        tint = InkBlack,
        modifier = Modifier.padding(start = 4.dp),
      )
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.background(PaperCard).sketchyBox(backgroundColor = PaperCard, borderColor = InkBlack, overhang = 0.dp),
    ) {
      items.forEach { item ->
        DropdownMenuItem(
          text = {
            Text(
              text = itemLabel(item),
              style = MaterialTheme.typography.bodyMedium,
              color = InkBlack,
            )
          },
          onClick = {
            expanded = false
            onSelect(item)
          },
        )
      }
    }
  }
}
