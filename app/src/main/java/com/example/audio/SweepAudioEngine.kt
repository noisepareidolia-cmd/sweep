package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.BassSlapBar
import com.example.model.PickAction
import com.example.model.PlaybackPosition
import com.example.model.PracticeSection
import com.example.model.SlapAction
import com.example.model.SweepBar
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SweepAudioEngine {
  companion object {
    private const val SAMPLE_RATE = 44100
  }

  private var playbackJob: Job? = null

  @Volatile private var activeSection: PracticeSection = PracticeSection.GUITAR_SWEEP
  @Volatile private var currentBpm: Int = 90
  @Volatile private var clickEnabled: Boolean = true
  @Volatile private var instrumentEnabled: Boolean = true
  @Volatile private var guitarBars: List<SweepBar> = emptyList()
  @Volatile private var bassBars: List<BassSlapBar> = emptyList()
  @Volatile private var soloBarId: String? = null

  fun updateConfig(
    section: PracticeSection,
    bpm: Int,
    clickEnabled: Boolean,
    instrumentEnabled: Boolean,
    guitarBars: List<SweepBar>,
    bassBars: List<BassSlapBar>,
    soloBarId: String? = null,
  ) {
    this.activeSection = section
    this.currentBpm = bpm.coerceIn(30, 240)
    this.clickEnabled = clickEnabled
    this.instrumentEnabled = instrumentEnabled
    this.guitarBars = guitarBars
    this.bassBars = bassBars
    this.soloBarId = soloBarId
  }

  fun start(
    scope: CoroutineScope,
    onPositionChanged: (PlaybackPosition) -> Unit,
  ) {
    stop()
    playbackJob =
      scope.launch(Dispatchers.Default) {
        val minBufBytes =
          AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
          )
        val bufferSize = maxOf(minBufBytes, 4096)

        val audioTrack =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        val activeVoices = mutableListOf<SynthVoice>()
        var clickVoice: ClickVoice? = null

        try {
          audioTrack.play()
          var barIndex = 0
          var noteIndex = 0

          while (isActive) {
            val section = activeSection
            val samplesPerNote: Int

            if (section == PracticeSection.GUITAR_SWEEP) {
              val bars = guitarBars
              if (bars.isEmpty()) {
                kotlinx.coroutines.delay(50)
                continue
              }
              val targetSoloId = soloBarId
              if (targetSoloId != null) {
                val soloIdx = bars.indexOfFirst { it.id == targetSoloId }
                if (soloIdx >= 0) barIndex = soloIdx
              }
              if (barIndex >= bars.size) barIndex = 0
              val bar = bars[barIndex]
              if (bar.notes.isEmpty()) {
                barIndex = (barIndex + 1) % bars.size
                noteIndex = 0
                continue
              }
              if (noteIndex >= bar.notes.size) noteIndex = 0

              val note = bar.notes[noteIndex]
              val notesPerBeat = bar.subdivision.notesPerBeat
              val totalBeats = (bar.notes.size / notesPerBeat).coerceAtLeast(1)
              val beatInBar = (noteIndex / notesPerBeat).coerceAtMost(totalBeats - 1)

              onPositionChanged(
                PlaybackPosition(
                  barIndex = barIndex,
                  noteIndex = noteIndex,
                  beatInBar = beatInBar,
                  totalBeatsInBar = totalBeats,
                )
              )

              if (instrumentEnabled) {
                val freq = 440.0 * 2.0.pow((note.midiNote() - 69) / 12.0)
                val isSlur =
                  note.pickAction == PickAction.HAMMER_ON || note.pickAction == PickAction.PULL_OFF
                if (activeVoices.size >= 4) activeVoices.removeAt(0)
                activeVoices.add(GuitarVoice(freq, if (isSlur) 0.55f else 0.78f))
              }

              if (clickEnabled && noteIndex % notesPerBeat == 0) {
                clickVoice = ClickVoice(isAccent = noteIndex == 0)
              }

              val samplesPerBeat = (SAMPLE_RATE * 60.0) / currentBpm.toDouble()
              samplesForNote(samplesPerBeat, notesPerBeat).also { samplesPerNote = it }

              writeAudioChunk(audioTrack, samplesPerNote, activeVoices, clickVoice) {
                clickVoice = null
              }

              noteIndex++
              if (noteIndex >= bar.notes.size) {
                noteIndex = 0
                val currentSolo = soloBarId
                if (currentSolo != null) {
                  val soloIdx = bars.indexOfFirst { it.id == currentSolo }
                  barIndex = if (soloIdx >= 0) soloIdx else (barIndex + 1) % bars.size
                } else {
                  barIndex = (barIndex + 1) % bars.size
                }
              }
            } else {
              val bars = bassBars
              if (bars.isEmpty()) {
                kotlinx.coroutines.delay(50)
                continue
              }
              val targetSoloId = soloBarId
              if (targetSoloId != null) {
                val soloIdx = bars.indexOfFirst { it.id == targetSoloId }
                if (soloIdx >= 0) barIndex = soloIdx
              }
              if (barIndex >= bars.size) barIndex = 0
              val bar = bars[barIndex]
              if (bar.notes.isEmpty()) {
                barIndex = (barIndex + 1) % bars.size
                noteIndex = 0
                continue
              }
              if (noteIndex >= bar.notes.size) noteIndex = 0

              val note = bar.notes[noteIndex]
              val notesPerBeat = bar.subdivision.notesPerBeat
              val totalBeats = (bar.notes.size / notesPerBeat).coerceAtLeast(1)
              val beatInBar = (noteIndex / notesPerBeat).coerceAtMost(totalBeats - 1)

              onPositionChanged(
                PlaybackPosition(
                  barIndex = barIndex,
                  noteIndex = noteIndex,
                  beatInBar = beatInBar,
                  totalBeatsInBar = totalBeats,
                )
              )

              if (instrumentEnabled && !note.isRest) {
                if (activeVoices.size >= 3) activeVoices.removeAt(0)
                when (note.slapAction) {
                  SlapAction.MUTE_THUMB, SlapAction.MUTE_POP -> {
                    activeVoices.add(
                      SlapMuteVoice(isPop = note.slapAction == SlapAction.MUTE_POP)
                    )
                  }
                  SlapAction.POP -> {
                    val freq = 440.0 * 2.0.pow((note.midiNote() - 69) / 12.0)
                    activeVoices.add(BassVoice(freq, isPop = true, gain = 0.92f))
                  }
                  SlapAction.THUMB, SlapAction.HAMMER_ON, SlapAction.PULL_OFF -> {
                    val freq = 440.0 * 2.0.pow((note.midiNote() - 69) / 12.0)
                    val isSlur =
                      note.slapAction == SlapAction.HAMMER_ON || note.slapAction == SlapAction.PULL_OFF
                    activeVoices.add(
                      BassVoice(freq, isPop = false, gain = if (isSlur) 0.72f else 0.96f)
                    )
                  }
                  SlapAction.REST -> Unit
                }
              }

              if (clickEnabled && noteIndex % notesPerBeat == 0) {
                clickVoice = ClickVoice(isAccent = noteIndex == 0)
              }

              val samplesPerBeat = (SAMPLE_RATE * 60.0) / currentBpm.toDouble()
              samplesPerNote = samplesForNote(samplesPerBeat, notesPerBeat)

              writeAudioChunk(audioTrack, samplesPerNote, activeVoices, clickVoice) {
                clickVoice = null
              }

              noteIndex++
              if (noteIndex >= bar.notes.size) {
                noteIndex = 0
                val currentSolo = soloBarId
                if (currentSolo != null) {
                  val soloIdx = bars.indexOfFirst { it.id == currentSolo }
                  barIndex = if (soloIdx >= 0) soloIdx else (barIndex + 1) % bars.size
                } else {
                  barIndex = (barIndex + 1) % bars.size
                }
              }
            }
          }
        } finally {
          runCatching {
            audioTrack.pause()
            audioTrack.flush()
            audioTrack.stop()
            audioTrack.release()
          }
        }
      }
  }

  private fun samplesForNote(samplesPerBeat: Double, notesPerBeat: Int): Int =
    (samplesPerBeat / notesPerBeat.toDouble()).toInt().coerceAtLeast(440)

  private fun writeAudioChunk(
    audioTrack: AudioTrack,
    samplesCount: Int,
    activeVoices: MutableList<SynthVoice>,
    clickVoice: ClickVoice?,
    onClickFinished: () -> Unit,
  ) {
    val pcmChunk = ShortArray(samplesCount)
    var localClick = clickVoice
    for (s in 0 until samplesCount) {
      var mix = 0f

      val voiceIter = activeVoices.iterator()
      while (voiceIter.hasNext()) {
        val voice = voiceIter.next()
        mix += voice.nextSample()
        if (voice.isFinished()) {
          voiceIter.remove()
        }
      }

      localClick?.let { click ->
        mix += click.nextSample()
        if (click.isFinished()) {
          localClick = null
          onClickFinished()
        }
      }

      val clamped = (mix * 18000f).coerceIn(-32767f, 32767f).toInt().toShort()
      pcmChunk[s] = clamped
    }
    audioTrack.write(pcmChunk, 0, pcmChunk.size)
  }

  fun stop() {
    playbackJob?.cancel()
    playbackJob = null
  }

  private interface SynthVoice {
    fun nextSample(): Float
    fun isFinished(): Boolean
  }

  private class GuitarVoice(
    freqHz: Double,
    private val gain: Float,
  ) : SynthVoice {
    private val delayLineSize = (SAMPLE_RATE / freqHz).toInt().coerceIn(20, 2000)
    private val ringBuffer = FloatArray(delayLineSize)
    private var cursor = 0
    private var sampleAge = 0
    private val maxSamples = (SAMPLE_RATE * 0.85).toInt()
    private var prevSample = 0f

    init {
      for (i in 0 until delayLineSize) {
        val noise = (Random.nextFloat() * 2f - 1f)
        val filtered = 0.5f * noise + 0.5f * prevSample
        ringBuffer[i] = filtered
        prevSample = filtered
      }
    }

    override fun nextSample(): Float {
      val current = ringBuffer[cursor]
      val nextIdx = (cursor + 1) % delayLineSize
      val next = ringBuffer[nextIdx]
      val averaged = 0.496f * (current + next)
      ringBuffer[cursor] = averaged
      cursor = nextIdx
      sampleAge++
      val envelope =
        if (sampleAge > maxSamples - 1000) {
          ((maxSamples - sampleAge).coerceAtLeast(0)) / 1000f
        } else {
          1f
        }
      return current * gain * envelope
    }

    override fun isFinished(): Boolean = sampleAge >= maxSamples
  }

  private class BassVoice(
    private val freqHz: Double,
    private val isPop: Boolean,
    private val gain: Float,
  ) : SynthVoice {
    private val delayLineSize = (SAMPLE_RATE / freqHz).toInt().coerceIn(24, 3000)
    private val ringBuffer = FloatArray(delayLineSize)
    private var cursor = 0
    private var sampleAge = 0
    private val maxSamples = (SAMPLE_RATE * if (isPop) 0.55 else 0.70).toInt()
    private var prevSample = 0f

    init {
      // Richer harmonic excitation for slap thumb punch or bright pop snap
      for (i in 0 until delayLineSize) {
        val phase = 2.0 * PI * i / delayLineSize
        val fundamental = sin(phase).toFloat() * 0.55f
        val secondHarm = sin(phase * 2.0).toFloat() * 0.35f
        val thirdHarm = sin(phase * 3.0).toFloat() * (if (isPop) 0.30f else 0.18f)
        val noise = (Random.nextFloat() * 2f - 1f) * (if (isPop) 0.65f else 0.32f)
        val raw = fundamental + secondHarm + thirdHarm + noise
        val smoothed = if (isPop) raw else (0.65f * raw + 0.35f * prevSample)
        ringBuffer[i] = smoothed.coerceIn(-1f, 1f)
        prevSample = smoothed
      }
    }

    override fun nextSample(): Float {
      val current = ringBuffer[cursor]
      val nextIdx = (cursor + 1) % delayLineSize
      val next = ringBuffer[nextIdx]
      val damping = if (isPop) 0.494f else 0.497f
      ringBuffer[cursor] = damping * (current + next)
      cursor = nextIdx

      val t = sampleAge.toDouble() / SAMPLE_RATE
      // Subtle metallic slap transient in first 18ms so low bass cuts through phone speakers
      val slapTransient =
        if (sampleAge < 800) {
          val clickFreq = if (isPop) 1900.0 else 580.0
          sin(2.0 * PI * clickFreq * t).toFloat() * exp(-t * 140.0).toFloat() * 0.42f
        } else {
          0f
        }

      sampleAge++
      val fade =
        if (sampleAge > maxSamples - 1000) {
          ((maxSamples - sampleAge).coerceAtLeast(0)) / 1000f
        } else {
          1f
        }
      return (current + slapTransient) * gain * fade
    }

    override fun isFinished(): Boolean = sampleAge >= maxSamples
  }

  private class SlapMuteVoice(private val isPop: Boolean) : SynthVoice {
    private var age = 0
    private val totalSamples = (SAMPLE_RATE * 0.045).toInt()
    private var lp = 0f

    override fun nextSample(): Float {
      val t = age.toDouble() / SAMPLE_RATE
      val env = exp(-t * 95.0).toFloat()
      val noise = Random.nextFloat() * 2f - 1f
      lp = if (isPop) (0.7f * noise + 0.3f * lp) else (0.35f * noise + 0.65f * lp)
      val bodyFreq = if (isPop) 420.0 else 145.0
      val thud = sin(2.0 * PI * bodyFreq * t).toFloat() * 0.5f
      age++
      return (lp * 0.55f + thud) * env * 0.85f
    }

    override fun isFinished(): Boolean = age >= totalSamples
  }

  private class ClickVoice(isAccent: Boolean) {
    private val freq = if (isAccent) 1320.0 else 880.0
    private val amplitude = if (isAccent) 0.95f else 0.65f
    private var age = 0
    private val totalSamples = (SAMPLE_RATE * 0.028).toInt()

    fun nextSample(): Float {
      val t = age.toDouble() / SAMPLE_RATE
      val env = exp(-t * 140.0).toFloat()
      val wave = sin(2.0 * PI * freq * t).toFloat()
      age++
      return wave * env * amplitude
    }

    fun isFinished(): Boolean = age >= totalSamples
  }
}
