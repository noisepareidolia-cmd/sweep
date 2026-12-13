package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.ArpeggioStyle
import com.example.model.BassSlapStyle
import com.example.model.BassSubdivision
import com.example.model.PracticeSection
import com.example.model.SlapDifficulty
import com.example.model.StringSpan
import com.example.model.Subdivision
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sweepgrid_prefs")

data class UserPrefs(
  val language: AppLanguage = AppLanguage.UA,
  val section: PracticeSection = PracticeSection.GUITAR_SWEEP,
  val bpm: Int = 85,
  val clickEnabled: Boolean = true,
  val guitarEnabled: Boolean = true,
  val style: ArpeggioStyle = ArpeggioStyle.ALL,
  val stringSpan: StringSpan = StringSpan.THREE_STRINGS,
  val subdivision: Subdivision = Subdivision.SIXTEENTHS,
  val barCount: Int = 2,
  val bassBpm: Int = 90,
  val bassDifficulty: SlapDifficulty = SlapDifficulty.BEGINNER,
  val bassStyle: BassSlapStyle = BassSlapStyle.ALL,
  val bassSubdivision: BassSubdivision = BassSubdivision.SIXTEENTHS,
  val bassBarCount: Int = 2,
)

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val LANGUAGE = stringPreferencesKey("language")
    val SECTION = stringPreferencesKey("section")
    val BPM = intPreferencesKey("bpm")
    val CLICK_ENABLED = booleanPreferencesKey("click_enabled")
    val GUITAR_ENABLED = booleanPreferencesKey("guitar_enabled")
    val STYLE = stringPreferencesKey("style")
    val STRING_SPAN = stringPreferencesKey("string_span")
    val SUBDIVISION = stringPreferencesKey("subdivision")
    val BAR_COUNT = intPreferencesKey("bar_count")
    val BASS_BPM = intPreferencesKey("bass_bpm")
    val BASS_DIFFICULTY = stringPreferencesKey("bass_difficulty")
    val BASS_STYLE = stringPreferencesKey("bass_style")
    val BASS_SUBDIVISION = stringPreferencesKey("bass_subdivision")
    val BASS_BAR_COUNT = intPreferencesKey("bass_bar_count")
  }

  val prefsFlow: Flow<UserPrefs> =
    context.dataStore.data.map { prefs ->
      UserPrefs(
        language =
          runCatching { AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.UA.name) }
            .getOrDefault(AppLanguage.UA),
        section =
          runCatching {
              PracticeSection.valueOf(prefs[Keys.SECTION] ?: PracticeSection.GUITAR_SWEEP.name)
            }
            .getOrDefault(PracticeSection.GUITAR_SWEEP),
        bpm = (prefs[Keys.BPM] ?: 85).coerceIn(30, 240),
        clickEnabled = prefs[Keys.CLICK_ENABLED] ?: true,
        guitarEnabled = prefs[Keys.GUITAR_ENABLED] ?: true,
        style =
          runCatching { ArpeggioStyle.valueOf(prefs[Keys.STYLE] ?: ArpeggioStyle.ALL.name) }
            .getOrDefault(ArpeggioStyle.ALL),
        stringSpan =
          runCatching {
              StringSpan.valueOf(prefs[Keys.STRING_SPAN] ?: StringSpan.THREE_STRINGS.name)
            }
            .getOrDefault(StringSpan.THREE_STRINGS),
        subdivision =
          runCatching {
              Subdivision.valueOf(prefs[Keys.SUBDIVISION] ?: Subdivision.SIXTEENTHS.name)
            }
            .getOrDefault(Subdivision.SIXTEENTHS),
        barCount = (prefs[Keys.BAR_COUNT] ?: 2).coerceIn(1, 4),
        bassBpm = (prefs[Keys.BASS_BPM] ?: 90).coerceIn(30, 240),
        bassDifficulty =
          runCatching {
              SlapDifficulty.valueOf(prefs[Keys.BASS_DIFFICULTY] ?: SlapDifficulty.BEGINNER.name)
            }
            .getOrDefault(SlapDifficulty.BEGINNER),
        bassStyle =
          runCatching { BassSlapStyle.valueOf(prefs[Keys.BASS_STYLE] ?: BassSlapStyle.ALL.name) }
            .getOrDefault(BassSlapStyle.ALL),
        bassSubdivision =
          runCatching {
              BassSubdivision.valueOf(
                prefs[Keys.BASS_SUBDIVISION] ?: BassSubdivision.SIXTEENTHS.name
              )
            }
            .getOrDefault(BassSubdivision.SIXTEENTHS),
        bassBarCount = (prefs[Keys.BASS_BAR_COUNT] ?: 2).coerceIn(1, 4),
      )
    }

  suspend fun updateLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun updateSection(section: PracticeSection) {
    context.dataStore.edit { it[Keys.SECTION] = section.name }
  }

  suspend fun updateBpm(bpm: Int) {
    context.dataStore.edit { it[Keys.BPM] = bpm.coerceIn(30, 240) }
  }

  suspend fun updateClickEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.CLICK_ENABLED] = enabled }
  }

  suspend fun updateGuitarEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.GUITAR_ENABLED] = enabled }
  }

  suspend fun updateStyle(style: ArpeggioStyle) {
    context.dataStore.edit { it[Keys.STYLE] = style.name }
  }

  suspend fun updateStringSpan(span: StringSpan) {
    context.dataStore.edit { it[Keys.STRING_SPAN] = span.name }
  }

  suspend fun updateSubdivision(subdivision: Subdivision) {
    context.dataStore.edit { it[Keys.SUBDIVISION] = subdivision.name }
  }

  suspend fun updateBarCount(count: Int) {
    context.dataStore.edit { it[Keys.BAR_COUNT] = count.coerceIn(1, 4) }
  }

  suspend fun updateBassBpm(bpm: Int) {
    context.dataStore.edit { it[Keys.BASS_BPM] = bpm.coerceIn(30, 240) }
  }

  suspend fun updateBassDifficulty(difficulty: SlapDifficulty) {
    context.dataStore.edit { it[Keys.BASS_DIFFICULTY] = difficulty.name }
  }

  suspend fun updateBassStyle(style: BassSlapStyle) {
    context.dataStore.edit { it[Keys.BASS_STYLE] = style.name }
  }

  suspend fun updateBassSubdivision(subdivision: BassSubdivision) {
    context.dataStore.edit { it[Keys.BASS_SUBDIVISION] = subdivision.name }
  }

  suspend fun updateBassBarCount(count: Int) {
    context.dataStore.edit { it[Keys.BASS_BAR_COUNT] = count.coerceIn(1, 4) }
  }
}
