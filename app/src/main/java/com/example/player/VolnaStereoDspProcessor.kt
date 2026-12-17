package com.example.player

import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

@Immutable
data class AudioMeterSnapshot(
    val bassEnergy: Float = 0f,
    val midEnergy: Float = 0f,
    val peakEnergy: Float = 0f,
    val bars: List<Float> = List(12) { 0f }
)

/**
 * Real-time zero-allocation 16-bit PCM Stereo DSP AudioProcessor for ExoPlayer:
 * - Warm Sub-Bass Low-Shelf Boost with punch tightening and headroom compensation
 * - 3D Spatializer (Mid-Side width expansion + bitmask acoustic crossfeed reflection buffer)
 * - Left / Right channel balance slider (-1f..+1f)
 * - Mono downmix mode (for single-earbud listening)
 * - ReplayGain-style adaptive loudness normalization & fast soft limiter
 * - Zero-allocation cached coefficients & primitive scratch buffers for minimal GC pressure
 */
@OptIn(UnstableApi::class)
object VolnaStereoDspProcessor : BaseAudioProcessor() {

    private const val CROSSFEED_BUF_SIZE = 32
    private const val CROSSFEED_MASK = CROSSFEED_BUF_SIZE - 1
    private const val INV_SHORT_MAX = 1f / 32768f
    private const val BAR_COUNT = 12

    @Volatile
    var stereoBalance: Float = 0f // -1.0f = full Left, 0f = center, +1.0f = full Right
        private set

    @Volatile
    var monoEnabled: Boolean = false
        private set

    @Volatile
    var normalizeVolumeEnabled: Boolean = false
        private set

    @Volatile
    var preampGainDb: Float = 0f
        private set

    @Volatile
    var bassBoostStrength: Int = 0
        private set

    @Volatile
    var spatialEnabled: Boolean = false
        private set

    @Volatile
    var spatialStrength: Int = 450
        private set

    // Filter state (accessed on playback audio thread)
    private var bassLpL = 0f
    private var bassLpR = 0f
    private var mudLpL = 0f
    private var mudLpR = 0f
    private var crossLpL = 0f
    private var crossLpR = 0f
    private val delayBufL = FloatArray(CROSSFEED_BUF_SIZE)
    private val delayBufR = FloatArray(CROSSFEED_BUF_SIZE)
    private var delayWriteIdx = 0

    // Cached coefficients to eliminate per-buffer pow() / trig work
    private var cachedSampleRate = -1f
    private var cachedBassAlpha = 0f
    private var cachedMudAlpha = 0f
    private var cachedCrossLpAlpha = 0f
    private var cachedDelaySamples = 14
    private var cachedPreampDb = Float.NaN
    private var cachedBaseDbGain = 1f

    // Precomputed bar curve weights to avoid per-frame divisions
    private val barLowWeights = FloatArray(BAR_COUNT) { i ->
        if (i < 4) 0.85f + 0.15f * (1f - i / 11f) else if (i < 8) 0.45f else 0f
    }
    private val barMidWeights = FloatArray(BAR_COUNT) { i ->
        if (i < 4) 0f else if (i < 8) 0.65f else 0.70f + 0.30f * (i / 11f)
    }

    private var smoothedNormGain = 1.0f
    private var smoothedBass = 0f
    private var smoothedMid = 0f
    private var lastMeterUpdateMs = 0L

    private val emptyMeter = AudioMeterSnapshot()
    private val _meter = MutableStateFlow(emptyMeter)
    val meter: StateFlow<AudioMeterSnapshot> = _meter.asStateFlow()

    fun updateSettings(
        balance: Float = stereoBalance,
        mono: Boolean = monoEnabled,
        normalize: Boolean = normalizeVolumeEnabled,
        preampDb: Float = preampGainDb,
        bassStrength: Int = bassBoostStrength,
        spatial3dEnabled: Boolean = spatialEnabled,
        spatial3dStrength: Int = spatialStrength
    ) {
        stereoBalance = balance.coerceIn(-1f, 1f)
        monoEnabled = mono
        normalizeVolumeEnabled = normalize
        preampGainDb = preampDb.coerceIn(-6f, 6f)
        bassBoostStrength = bassStrength.coerceIn(0, 1000)
        spatialEnabled = spatial3dEnabled
        spatialStrength = spatial3dStrength.coerceIn(0, 1000)
    }

    fun resetMeter() {
        smoothedBass = 0f
        smoothedMid = 0f
        if (_meter.value !== emptyMeter) {
            _meter.value = emptyMeter
        }
    }

    private fun resetDspState() {
        bassLpL = 0f
        bassLpR = 0f
        mudLpL = 0f
        mudLpR = 0f
        crossLpL = 0f
        crossLpR = 0f
        delayBufL.fill(0f)
        delayBufR.fill(0f)
        delayWriteIdx = 0
    }

    private fun ensureCachedCoefficients(sampleRate: Float, preampDb: Float) {
        if (cachedSampleRate != sampleRate) {
            cachedSampleRate = sampleRate
            val twoPiOverSr = (2.0 * PI / sampleRate).toFloat()
            val wBass = twoPiOverSr * 105f
            val wMud = twoPiOverSr * 240f
            val wCross = twoPiOverSr * 1900f
            cachedBassAlpha = wBass / (1f + wBass)
            cachedMudAlpha = wMud / (1f + wMud)
            cachedCrossLpAlpha = wCross / (1f + wCross)
            cachedDelaySamples = (sampleRate * 0.00032f).toInt().coerceIn(6, CROSSFEED_BUF_SIZE - 2)
        }
        if (cachedPreampDb != preampDb) {
            cachedPreampDb = preampDb
            cachedBaseDbGain = if (preampDb != 0f) 10f.pow(preampDb / 20f) else 1f
        }
    }

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            return AudioFormat.NOT_SET
        }
        if (inputAudioFormat.channelCount !in 1..2) {
            return AudioFormat.NOT_SET
        }
        resetDspState()
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val channels = inputAudioFormat.channelCount
        val sampleRate = inputAudioFormat.sampleRate.coerceAtLeast(8000).toFloat()
        val outputBuffer = replaceOutputBuffer(remaining)

        val curPreamp = preampGainDb
        ensureCachedCoefficients(sampleRate, curPreamp)
        val bassAlpha = cachedBassAlpha
        val mudAlpha = cachedMudAlpha
        val crossLpAlpha = cachedCrossLpAlpha
        val delaySamples = cachedDelaySamples
        val baseDbGain = cachedBaseDbGain

        val bal = stereoBalance.coerceIn(-1f, 1f)
        val leftGainBase = if (bal > 0f) (1f - bal).coerceIn(0f, 1f) else 1f
        val rightGainBase = if (bal < 0f) (1f + bal).coerceIn(0f, 1f) else 1f
        val mono = monoEnabled
        val norm = normalizeVolumeEnabled

        val bassAmt = (bassBoostStrength / 1000f).coerceIn(0f, 1f)
        val applyBass = bassAmt > 0.005f
        val bassShelfGain = bassAmt * 1.45f
        val mudCutAmt = bassAmt * 0.14f
        val bassHeadroom = if (applyBass) 1f / (1f + 0.14f * bassAmt) else 1f

        val virtAmt = if (spatialEnabled && !mono && channels == 2) {
            (spatialStrength / 1000f).coerceIn(0f, 1f)
        } else 0f
        val applySpatial = virtAmt > 0.005f
        val stereoWidth = 1f + virtAmt * 0.68f
        val crossfeedMix = virtAmt * 0.15f
        val spatialHeadroom = if (applySpatial) 1f / (1f + 0.10f * virtAmt) else 1f

        val normGain = if (norm) smoothedNormGain else 1f
        val extraHeadroom = bassHeadroom * spatialHeadroom
        val combinedGainL = leftGainBase * baseDbGain * normGain * extraHeadroom
        val combinedGainR = rightGainBase * baseDbGain * normGain * extraHeadroom

        val meterActive = _meter.subscriptionCount.value > 0
        val sampleAudio = norm || meterActive

        var sumSq = 0f
        var lowPassSum = 0f
        var diffSum = 0f
        var prevSample = 0f
        var frameCount = 0

        if (channels == 2) {
            val frames = remaining shr 2
            frameCount = frames
            for (i in 0 until frames) {
                val rawL = inputBuffer.short * INV_SHORT_MAX
                val rawR = inputBuffer.short * INV_SHORT_MAX

                var inL: Float
                var inR: Float
                if (mono) {
                    val m = (rawL + rawR) * 0.5f
                    inL = m
                    inR = m
                } else {
                    inL = rawL
                    inR = rawR
                }

                if (applyBass) {
                    bassLpL += bassAlpha * (inL - bassLpL)
                    bassLpR += bassAlpha * (inR - bassLpR)
                    mudLpL += mudAlpha * (inL - mudLpL)
                    mudLpR += mudAlpha * (inR - mudLpR)

                    inL += bassLpL * bassShelfGain - (mudLpL - bassLpL) * mudCutAmt
                    inR += bassLpR * bassShelfGain - (mudLpR - bassLpR) * mudCutAmt
                }

                if (applySpatial) {
                    val mid = (inL + inR) * 0.5f
                    val side = (inL - inR) * 0.5f * stereoWidth
                    val widenedL = mid + side
                    val widenedR = mid - side

                    val readIdx = (delayWriteIdx - delaySamples) and CROSSFEED_MASK
                    val delL = delayBufL[readIdx]
                    val delR = delayBufR[readIdx]
                    delayBufL[delayWriteIdx] = widenedL
                    delayBufR[delayWriteIdx] = widenedR
                    delayWriteIdx = (delayWriteIdx + 1) and CROSSFEED_MASK

                    crossLpL += crossLpAlpha * (delR - crossLpL)
                    crossLpR += crossLpAlpha * (delL - crossLpR)
                    inL = widenedL + crossLpL * crossfeedMix
                    inR = widenedR + crossLpR * crossfeedMix
                }

                val outL = softLimit(inL * combinedGainL)
                val outR = softLimit(inR * combinedGainR)

                outputBuffer.putShort((outL * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                outputBuffer.putShort((outR * 32767f).toInt().coerceIn(-32768, 32767).toShort())

                if (sampleAudio) {
                    val midMono = (outL + outR) * 0.5f
                    sumSq += midMono * midMono
                    val delta = midMono - prevSample
                    prevSample = midMono
                    lowPassSum += abs(midMono)
                    diffSum += abs(delta)
                }
            }
        } else {
            val frames = remaining shr 1
            frameCount = frames
            val monoGain = baseDbGain * normGain * bassHeadroom
            for (i in 0 until frames) {
                var raw = inputBuffer.short * INV_SHORT_MAX
                if (applyBass) {
                    bassLpL += bassAlpha * (raw - bassLpL)
                    mudLpL += mudAlpha * (raw - mudLpL)
                    raw += bassLpL * bassShelfGain - (mudLpL - bassLpL) * mudCutAmt
                }
                val out = softLimit(raw * monoGain)
                outputBuffer.putShort((out * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                if (sampleAudio) {
                    sumSq += out * out
                    val delta = out - prevSample
                    prevSample = out
                    lowPassSum += abs(out)
                    diffSum += abs(delta)
                }
            }
        }

        if (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer)
        }
        outputBuffer.flip()

        if (frameCount > 0 && sampleAudio) {
            val invFrames = 1f / frameCount
            if (norm) {
                val rms = sqrt(sumSq * invFrames).coerceIn(0f, 1f)
                val targetGain = if (rms > 0.015f) (0.24f / rms).coerceIn(0.65f, 1.85f) else 1f
                smoothedNormGain = smoothedNormGain * 0.94f + targetGain * 0.06f
            } else {
                smoothedNormGain = 1f
            }

            if (meterActive) {
                val now = android.os.SystemClock.elapsedRealtime()
                if (now - lastMeterUpdateMs >= 40L) {
                    lastMeterUpdateMs = now
                    val rawEnergy = (lowPassSum * invFrames) * 2.4f
                    val highDelta = (diffSum * invFrames) * 3.2f
                    val bassRaw = (rawEnergy - highDelta * 0.35f).coerceIn(0f, 1f)
                    val midRaw = (rawEnergy * 0.65f + highDelta * 0.55f).coerceIn(0f, 1f)

                    smoothedBass = max(bassRaw, smoothedBass * 0.72f)
                    smoothedMid = max(midRaw, smoothedMid * 0.74f)
                    val peak = max(smoothedBass, smoothedMid).coerceIn(0f, 1f)

                    val barsList = ArrayList<Float>(BAR_COUNT)
                    for (i in 0 until BAR_COUNT) {
                        val v = (smoothedBass * barLowWeights[i] + smoothedMid * barMidWeights[i]).coerceIn(0.06f, 1f)
                        barsList.add(v)
                    }
                    _meter.value = AudioMeterSnapshot(
                        bassEnergy = smoothedBass,
                        midEnergy = smoothedMid,
                        peakEnergy = peak,
                        bars = barsList
                    )
                }
            }
        } else if (!norm) {
            smoothedNormGain = 1f
        }
    }

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        smoothedNormGain = 1f
        resetDspState()
    }

    override fun onReset() {
        smoothedNormGain = 1f
        resetDspState()
        resetMeter()
    }

    private fun softLimit(x: Float): Float {
        if (x in -0.92f..0.92f) return x
        val sign = if (x >= 0f) 1f else -1f
        val ax = abs(x)
        val excess = ax - 0.92f
        val compressed = 0.92f + (0.08f * (excess / (excess + 0.18f)))
        return sign * min(0.995f, compressed)
    }
}
