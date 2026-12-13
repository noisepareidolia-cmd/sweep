package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SweepAudioEngine
import com.example.data.UserPreferencesRepository
import com.example.domain.BassSlapGenerator
import com.example.domain.SweepGenerator
import com.example.model.AppLanguage
import com.example.model.ArpeggioStyle
import com.example.model.BassSlapBar
import com.example.model.BassSlapStyle
import com.example.model.BassSubdivision
import com.example.model.PlaybackPosition
import com.example.model.PracticeSection
import com.example.model.SlapDifficulty
import com.example.model.StringSpan
import com.example.model.Subdivision
import com.example.model.SweepBar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SweepUiState(
  val language: AppLanguage = AppLanguage.UA,
  val section: PracticeSection = PracticeSection.GUITAR_SWEEP,
  val isPlaying: Boolean = false,
  val soloBarId: String? = null,
  val clickEnabled: Boolean = true,
  val instrumentEnabled: Boolean = true,
  val playbackPosition: PlaybackPosition = PlaybackPosition(),
  // Guitar Sweep section state
  val bpm: Int = 85,
  val style: ArpeggioStyle = ArpeggioStyle.ALL,
  val stringSpan: StringSpan = StringSpan.THREE_STRINGS,
  val subdivision: Subdivision = Subdivision.SIXTEENTHS,
  val bars: List<SweepBar> = emptyList(),
  // Bass Slap section state
  val bassBpm: Int = 90,
  val bassDifficulty: SlapDifficulty = SlapDifficulty.BEGINNER,
  val bassStyle: BassSlapStyle = BassSlapStyle.ALL,
  val bassSubdivision: BassSubdivision = BassSubdivision.SIXTEENTHS,
  val bassBars: List<BassSlapBar> = emptyList(),
) {
  val activeBpm: Int
    get() = if (section == PracticeSection.GUITAR_SWEEP) bpm else bassBpm

  val activeBarCount: Int
    get() = if (section == PracticeSection.GUITAR_SWEEP) bars.size else bassBars.size

  val allLocked: Boolean
    get() =
      if (section == PracticeSection.GUITAR_SWEEP) {
        bars.isNotEmpty() && bars.all { it.isLocked }
      } else {
        bassBars.isNotEmpty() && bassBars.all { it.isLocked }
      }
}

class SweepViewModel(application: Application) : AndroidViewModel(application) {
  private val prefsRepo = UserPreferencesRepository(application.applicationContext)
  private val audioEngine = SweepAudioEngine()

  private val _uiState =
    MutableStateFlow(
      SweepUiState(
        bars =
          SweepGenerator.generateExercise(
            barCount = 2,
            style = ArpeggioStyle.ALL,
            stringSpan = StringSpan.THREE_STRINGS,
            subdivision = Subdivision.SIXTEENTHS,
          ),
        bassBars =
          BassSlapGenerator.generateExercise(
            barCount = 2,
            difficulty = SlapDifficulty.BEGINNER,
            style = BassSlapStyle.ALL,
            subdivision = BassSubdivision.SIXTEENTHS,
          ),
      )
    )
  val uiState: StateFlow<SweepUiState> = _uiState.asStateFlow()

  private val tapTimestamps = ArrayDeque<Long>()

  init {
    viewModelScope.launch {
      val saved = prefsRepo.prefsFlow.first()
      val initialGuitarBars =
        SweepGenerator.generateExercise(
          barCount = saved.barCount,
          style = saved.style,
          stringSpan = saved.stringSpan,
          subdivision = saved.subdivision,
        )
      val initialBassBars =
        BassSlapGenerator.generateExercise(
          barCount = saved.bassBarCount,
          difficulty = saved.bassDifficulty,
          style = saved.bassStyle,
          subdivision = saved.bassSubdivision,
        )
      _uiState.update {
        it.copy(
          language = saved.language,
          section = saved.section,
          bpm = saved.bpm,
          clickEnabled = saved.clickEnabled,
          instrumentEnabled = saved.guitarEnabled,
          style = saved.style,
          stringSpan = saved.stringSpan,
          subdivision = saved.subdivision,
          bars = initialGuitarBars,
          bassBpm = saved.bassBpm,
          bassDifficulty = saved.bassDifficulty,
          bassStyle = saved.bassStyle,
          bassSubdivision = saved.bassSubdivision,
          bassBars = initialBassBars,
        )
      }
      syncAudioConfig()
    }
  }

  private fun syncAudioConfig() {
    val state = _uiState.value
    audioEngine.updateConfig(
      section = state.section,
      bpm = state.activeBpm,
      clickEnabled = state.clickEnabled,
      instrumentEnabled = state.instrumentEnabled,
      guitarBars = state.bars,
      bassBars = state.bassBars,
      soloBarId = state.soloBarId,
    )
  }

  fun setLanguage(language: AppLanguage) {
    _uiState.update { it.copy(language = language) }
    viewModelScope.launch { prefsRepo.updateLanguage(language) }
  }

  fun selectSection(section: PracticeSection) {
    if (_uiState.value.section == section) return
    audioEngine.stop()
    tapTimestamps.clear()
    _uiState.update {
      it.copy(
        section = section,
        isPlaying = false,
        soloBarId = null,
        playbackPosition = PlaybackPosition(),
      )
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateSection(section) }
  }

  fun setActiveBpm(newBpm: Int) {
    val clamped = newBpm.coerceIn(30, 240)
    val isGuitar = _uiState.value.section == PracticeSection.GUITAR_SWEEP
    _uiState.update { state ->
      if (isGuitar) state.copy(bpm = clamped) else state.copy(bassBpm = clamped)
    }
    syncAudioConfig()
    viewModelScope.launch {
      if (isGuitar) prefsRepo.updateBpm(clamped) else prefsRepo.updateBassBpm(clamped)
    }
  }

  fun adjustActiveBpm(delta: Int) {
    setActiveBpm(_uiState.value.activeBpm + delta)
  }

  fun tapTempo() {
    val now = System.currentTimeMillis()
    if (tapTimestamps.isNotEmpty() && now - tapTimestamps.last() > 2000L) {
      tapTimestamps.clear()
    }
    tapTimestamps.addLast(now)
    while (tapTimestamps.size > 5) {
      tapTimestamps.removeFirst()
    }
    if (tapTimestamps.size >= 2) {
      val intervals =
        tapTimestamps.zipWithNext { a, b -> b - a }.filter { it in 200L..2200L }
      if (intervals.isNotEmpty()) {
        val avgMs = intervals.average()
        val computedBpm = (60_000.0 / avgMs).toInt().coerceIn(30, 240)
        setActiveBpm(computedBpm)
      }
    }
  }

  fun togglePlay() {
    val currentlyPlaying = _uiState.value.isPlaying
    if (currentlyPlaying) {
      audioEngine.stop()
      _uiState.update {
        it.copy(isPlaying = false, soloBarId = null, playbackPosition = PlaybackPosition())
      }
    } else {
      _uiState.update { it.copy(isPlaying = true, soloBarId = null) }
      syncAudioConfig()
      audioEngine.start(viewModelScope) { pos ->
        _uiState.update { it.copy(playbackPosition = pos) }
      }
    }
  }

  fun togglePlayBar(barId: String) {
    val state = _uiState.value
    if (state.isPlaying && state.soloBarId == barId) {
      audioEngine.stop()
      _uiState.update {
        it.copy(isPlaying = false, soloBarId = null, playbackPosition = PlaybackPosition())
      }
    } else {
      _uiState.update { it.copy(isPlaying = true, soloBarId = barId) }
      syncAudioConfig()
      audioEngine.start(viewModelScope) { pos ->
        _uiState.update { it.copy(playbackPosition = pos) }
      }
    }
  }

  fun toggleClick() {
    val next = !_uiState.value.clickEnabled
    _uiState.update { it.copy(clickEnabled = next) }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateClickEnabled(next) }
  }

  fun toggleInstrumentSound() {
    val next = !_uiState.value.instrumentEnabled
    _uiState.update { it.copy(instrumentEnabled = next) }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateGuitarEnabled(next) }
  }

  fun toggleLockAll() {
    _uiState.update { state ->
      val targetLock = !state.allLocked
      if (state.section == PracticeSection.GUITAR_SWEEP) {
        state.copy(bars = state.bars.map { it.copy(isLocked = targetLock) })
      } else {
        state.copy(bassBars = state.bassBars.map { it.copy(isLocked = targetLock) })
      }
    }
    syncAudioConfig()
  }

  fun randomizeActiveAll() {
    if (_uiState.value.section == PracticeSection.GUITAR_SWEEP) {
      randomizeGuitarAll()
    } else {
      randomizeBassAll()
    }
  }

  // --- GUITAR SWEEP ACTIONS ---

  private fun randomizeGuitarAll() {
    _uiState.update { state ->
      val baseBars =
        if (state.allLocked) state.bars.map { it.copy(isLocked = false) } else state.bars
      val newBars =
        SweepGenerator.generateExercise(
          barCount = baseBars.size,
          style = state.style,
          stringSpan = state.stringSpan,
          subdivision = state.subdivision,
          existingBars = baseBars,
        )
      state.copy(bars = newBars)
    }
    syncAudioConfig()
  }

  fun toggleBarLock(barId: String) {
    _uiState.update { state ->
      state.copy(
        bars =
          state.bars.map { bar ->
            if (bar.id == barId) bar.copy(isLocked = !bar.isLocked) else bar
          }
      )
    }
    syncAudioConfig()
  }

  fun randomizeBar(barId: String) {
    _uiState.update { state ->
      var updatedSoloId = state.soloBarId
      val newBars =
        state.bars.map { bar ->
          if (bar.id == barId) {
            val fresh =
              SweepGenerator.generateBar(
                barNumber = bar.barNumber,
                style = state.style,
                stringSpan = state.stringSpan,
                subdivision = bar.subdivision,
                isLocked = false,
                previousChordName = bar.chordName,
              )
            if (state.soloBarId == barId) updatedSoloId = fresh.id
            fresh
          } else {
            bar
          }
        }
      state.copy(bars = newBars, soloBarId = updatedSoloId)
    }
    syncAudioConfig()
  }

  fun changeBarSubdivision(barId: String, subdivision: Subdivision) {
    _uiState.update { state ->
      var updatedSoloId = state.soloBarId
      val newBars =
        state.bars.map { bar ->
          if (bar.id == barId) {
            val fresh =
              SweepGenerator.generateBar(
                barNumber = bar.barNumber,
                style = state.style,
                stringSpan = state.stringSpan,
                subdivision = subdivision,
                isLocked = bar.isLocked,
              )
            if (state.soloBarId == barId) updatedSoloId = fresh.id
            fresh
          } else {
            bar
          }
        }
      state.copy(bars = newBars, soloBarId = updatedSoloId)
    }
    syncAudioConfig()
  }

  fun setStyle(style: ArpeggioStyle) {
    _uiState.update { state ->
      val newBars =
        SweepGenerator.generateExercise(
          barCount = state.bars.size,
          style = style,
          stringSpan = state.stringSpan,
          subdivision = state.subdivision,
          existingBars = state.bars,
        )
      state.copy(style = style, bars = newBars)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateStyle(style) }
  }

  fun setStringSpan(span: StringSpan) {
    _uiState.update { state ->
      val newBars =
        SweepGenerator.generateExercise(
          barCount = state.bars.size,
          style = state.style,
          stringSpan = span,
          subdivision = state.subdivision,
          existingBars = state.bars,
        )
      state.copy(stringSpan = span, bars = newBars)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateStringSpan(span) }
  }

  fun setSubdivision(subdivision: Subdivision) {
    _uiState.update { state ->
      val newBars =
        SweepGenerator.generateExercise(
          barCount = state.bars.size,
          style = state.style,
          stringSpan = state.stringSpan,
          subdivision = subdivision,
          existingBars = state.bars,
        )
      state.copy(subdivision = subdivision, bars = newBars)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateSubdivision(subdivision) }
  }

  fun addBar() {
    val currentCount = _uiState.value.bars.size
    if (currentCount >= 4) return
    _uiState.update { state ->
      val newBar =
        SweepGenerator.generateBar(
          barNumber = currentCount + 1,
          style = state.style,
          stringSpan = state.stringSpan,
          subdivision = state.subdivision,
          previousChordName = state.bars.lastOrNull()?.chordName,
        )
      state.copy(bars = state.bars + newBar)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateBarCount(_uiState.value.bars.size) }
  }

  fun removeBar(barId: String) {
    if (_uiState.value.bars.size <= 1) return
    val removingSolo = _uiState.value.soloBarId == barId
    if (removingSolo) audioEngine.stop()
    _uiState.update { state ->
      val remaining =
        state.bars.filterNot { it.id == barId }.mapIndexed { idx, bar ->
          bar.copy(barNumber = idx + 1)
        }
      state.copy(
        bars = remaining,
        isPlaying = if (removingSolo) false else state.isPlaying,
        soloBarId = if (removingSolo) null else state.soloBarId,
        playbackPosition = PlaybackPosition(),
      )
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateBarCount(_uiState.value.bars.size) }
  }

  // --- BASS SLAP ACTIONS ---

  private fun randomizeBassAll() {
    _uiState.update { state ->
      val baseBars =
        if (state.allLocked) state.bassBars.map { it.copy(isLocked = false) }
        else state.bassBars
      val newBars =
        BassSlapGenerator.generateExercise(
          barCount = baseBars.size,
          difficulty = state.bassDifficulty,
          style = state.bassStyle,
          subdivision = state.bassSubdivision,
          existingBars = baseBars,
        )
      state.copy(bassBars = newBars)
    }
    syncAudioConfig()
  }

  fun setBassDifficulty(difficulty: SlapDifficulty) {
    _uiState.update { state ->
      val newBars =
        BassSlapGenerator.generateExercise(
          barCount = state.bassBars.size,
          difficulty = difficulty,
          style = state.bassStyle,
          subdivision = state.bassSubdivision,
          existingBars = state.bassBars,
        )
      state.copy(bassDifficulty = difficulty, bassBars = newBars)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateBassDifficulty(difficulty) }
  }

  fun setBassStyle(style: BassSlapStyle) {
    _uiState.update { state ->
      val newBars =
        BassSlapGenerator.generateExercise(
          barCount = state.bassBars.size,
          difficulty = state.bassDifficulty,
          style = style,
          subdivision = state.bassSubdivision,
          existingBars = state.bassBars,
        )
      state.copy(bassStyle = style, bassBars = newBars)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateBassStyle(style) }
  }

  fun setBassSubdivision(subdivision: BassSubdivision) {
    _uiState.update { state ->
      val newBars =
        BassSlapGenerator.generateExercise(
          barCount = state.bassBars.size,
          difficulty = state.bassDifficulty,
          style = state.bassStyle,
          subdivision = subdivision,
          existingBars = state.bassBars,
        )
      state.copy(bassSubdivision = subdivision, bassBars = newBars)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateBassSubdivision(subdivision) }
  }

  fun randomizeBassBar(barId: String) {
    _uiState.update { state ->
      var updatedSoloId = state.soloBarId
      val newBars =
        state.bassBars.map { bar ->
          if (bar.id == barId) {
            val fresh =
              BassSlapGenerator.generateBar(
                barNumber = bar.barNumber,
                difficulty = state.bassDifficulty,
                style = state.bassStyle,
                subdivision = bar.subdivision,
                isLocked = false,
                previousKey = bar.keyLabel,
              )
            if (state.soloBarId == barId) updatedSoloId = fresh.id
            fresh
          } else {
            bar
          }
        }
      state.copy(bassBars = newBars, soloBarId = updatedSoloId)
    }
    syncAudioConfig()
  }

  fun toggleBassBarLock(barId: String) {
    _uiState.update { state ->
      state.copy(
        bassBars =
          state.bassBars.map { bar ->
            if (bar.id == barId) bar.copy(isLocked = !bar.isLocked) else bar
          }
      )
    }
    syncAudioConfig()
  }

  fun changeBassBarSubdivision(barId: String, subdivision: BassSubdivision) {
    _uiState.update { state ->
      var updatedSoloId = state.soloBarId
      val newBars =
        state.bassBars.map { bar ->
          if (bar.id == barId) {
            val fresh =
              BassSlapGenerator.generateBar(
                barNumber = bar.barNumber,
                difficulty = state.bassDifficulty,
                style = state.bassStyle,
                subdivision = subdivision,
                isLocked = bar.isLocked,
              )
            if (state.soloBarId == barId) updatedSoloId = fresh.id
            fresh
          } else {
            bar
          }
        }
      state.copy(bassBars = newBars, soloBarId = updatedSoloId)
    }
    syncAudioConfig()
  }

  fun addBassBar() {
    val currentCount = _uiState.value.bassBars.size
    if (currentCount >= 4) return
    _uiState.update { state ->
      val newBar =
        BassSlapGenerator.generateBar(
          barNumber = currentCount + 1,
          difficulty = state.bassDifficulty,
          style = state.bassStyle,
          subdivision = state.bassSubdivision,
          previousKey = state.bassBars.lastOrNull()?.keyLabel,
        )
      state.copy(bassBars = state.bassBars + newBar)
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateBassBarCount(_uiState.value.bassBars.size) }
  }

  fun removeBassBar(barId: String) {
    if (_uiState.value.bassBars.size <= 1) return
    val removingSolo = _uiState.value.soloBarId == barId
    if (removingSolo) audioEngine.stop()
    _uiState.update { state ->
      val remaining =
        state.bassBars.filterNot { it.id == barId }.mapIndexed { idx, bar ->
          bar.copy(barNumber = idx + 1)
        }
      state.copy(
        bassBars = remaining,
        isPlaying = if (removingSolo) false else state.isPlaying,
        soloBarId = if (removingSolo) null else state.soloBarId,
        playbackPosition = PlaybackPosition(),
      )
    }
    syncAudioConfig()
    viewModelScope.launch { prefsRepo.updateBassBarCount(_uiState.value.bassBars.size) }
  }

  override fun onCleared() {
    audioEngine.stop()
    super.onCleared()
  }
}
