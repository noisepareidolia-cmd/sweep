package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SweepTrainerScreen
import com.example.ui.SweepViewModel
import com.example.ui.theme.SweepGridTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
    )
    setContent {
      SweepGridTheme {
        val viewModel: SweepViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        SweepTrainerScreen(
          uiState = uiState,
          onLanguageChange = viewModel::setLanguage,
          onSelectSection = viewModel::selectSection,
          onBpmChange = viewModel::setActiveBpm,
          onBpmAdjust = viewModel::adjustActiveBpm,
          onTapTempo = viewModel::tapTempo,
          onTogglePlay = viewModel::togglePlay,
          onTogglePlayBar = viewModel::togglePlayBar,
          onRandomizeAll = viewModel::randomizeActiveAll,
          onToggleLockAll = viewModel::toggleLockAll,
          onToggleClick = viewModel::toggleClick,
          onToggleInstrumentSound = viewModel::toggleInstrumentSound,
          onStyleChange = viewModel::setStyle,
          onStringSpanChange = viewModel::setStringSpan,
          onSubdivisionChange = viewModel::setSubdivision,
          onRandomizeBar = viewModel::randomizeBar,
          onToggleBarLock = viewModel::toggleBarLock,
          onChangeBarSubdivision = viewModel::changeBarSubdivision,
          onAddBar = viewModel::addBar,
          onRemoveBar = viewModel::removeBar,
          onBassDifficultyChange = viewModel::setBassDifficulty,
          onBassStyleChange = viewModel::setBassStyle,
          onBassSubdivisionChange = viewModel::setBassSubdivision,
          onRandomizeBassBar = viewModel::randomizeBassBar,
          onToggleBassBarLock = viewModel::toggleBassBarLock,
          onChangeBassBarSubdivision = viewModel::changeBassBarSubdivision,
          onAddBassBar = viewModel::addBassBar,
          onRemoveBassBar = viewModel::removeBassBar,
        )
      }
    }
  }
}
