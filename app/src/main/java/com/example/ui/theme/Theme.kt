package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SweepNotebookColorScheme =
  lightColorScheme(
    primary = InkBlack,
    onPrimary = PaperCard,
    primaryContainer = PaperSurfaceAlt,
    onPrimaryContainer = InkBlack,
    secondary = AccentVermilion,
    onSecondary = PaperCard,
    secondaryContainer = PaperPressed,
    onSecondaryContainer = InkCharcoal,
    tertiary = AccentTealInk,
    onTertiary = PaperCard,
    background = PaperBackground,
    onBackground = InkBlack,
    surface = PaperCard,
    onSurface = InkBlack,
    surfaceVariant = PaperSurfaceAlt,
    onSurfaceVariant = InkMuted,
    outline = InkBlack,
    outlineVariant = PaperRuleLine,
  )

@Composable
fun SweepGridTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = SweepNotebookColorScheme,
    typography = SweepGridTypography,
    content = content,
  )
}
