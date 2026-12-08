package com.thienanz.drinkordare.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Bộ tổng hợp âm thanh PCM 16-bit thuần Kotlin cho các hiệu ứng nút bấm và âm thanh hồi hộp khi chơi.
 */
internal object SoundSynth {

    const val SAMPLE_RATE = 22050

    fun buttonClick(): ShortArray {
        val durationSec = 0.042
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 620.0 - 340.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 95.0) * attackRamp(i, 45)
            val tone = sin(phase) * 0.85 + sin(phase * 2.0) * 0.15
            samples[i] = toPcm16(tone * env * 0.42)
        }
        return samples
    }

    fun cardSelect(): ShortArray {
        val durationSec = 0.065
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 720.0 + 280.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 58.0) * attackRamp(i, 45)
            val tone = sin(phase) * 0.8 + sin(phase * 1.5) * 0.2
            samples[i] = toPcm16(tone * env * 0.40)
        }
        return samples
    }

    fun cardFlip(): ShortArray {
        val durationSec = 0.125
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        val rng = Random(42)
        var phase = 0.0
        var lastNoise = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 260.0 + 420.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE

            // Lọc thông thấp nhẹ cho tiếng giấy lật tự nhiên
            val rawNoise = rng.nextDouble() * 2.0 - 1.0
            lastNoise = lastNoise * 0.72 + rawNoise * 0.28

            val whooshEnv = sin(PI * progress) * exp(-t * 14.0)
            val snapEnv = exp(-t * 48.0) * attackRamp(i, 30)
            val mixed = lastNoise * whooshEnv * 0.55 + sin(phase) * snapEnv * 0.55
            samples[i] = toPcm16(mixed * 0.46)
        }
        return samples
    }

    fun wheelTick(): ShortArray {
        val durationSec = 0.026
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 1180.0 - 720.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 160.0) * attackRamp(i, 20)
            val tone = sin(phase) * 0.75 + sin(phase * 2.6) * 0.25
            samples[i] = toPcm16(tone * env * 0.45)
        }
        return samples
    }

    fun wheelSpinStart(): ShortArray {
        val durationSec = 0.24
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 180.0 + 360.0 * progress * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * progress) * exp(-t * 3.5)
            val tone = sin(phase) * 0.7 + sin(phase * 2.0) * 0.3
            samples[i] = toPcm16(tone * env * 0.38)
        }
        return samples
    }

    fun suspenseStart(): ShortArray {
        val durationSec = 0.56
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        // Hợp âm thứ căng thẳng (D3 + A3 + Eb4) nâng nhẹ tạo cảm giác hồi hộp
        var p1 = 0.0
        var p2 = 0.0
        var p3 = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val glide = 1.0 + 0.03 * progress
            p1 += 2.0 * PI * (146.83 * glide) / SAMPLE_RATE
            p2 += 2.0 * PI * (220.00 * glide) / SAMPLE_RATE
            p3 += 2.0 * PI * (311.13 * glide) / SAMPLE_RATE

            val env = attackRamp(i, 900) * exp(-t * 3.2)
            val pulse = 0.85 + 0.15 * sin(2.0 * PI * 7.0 * t)
            val mixed = (sin(p1) * 0.45 + sin(p2) * 0.32 + sin(p3) * 0.28) * env * pulse
            samples[i] = toPcm16(mixed * 0.48)
        }
        return samples
    }

    fun dramaticReveal(): ShortArray {
        val notes = listOf(
            0.00 to 523.25, // C5
            0.08 to 659.25, // E5
            0.16 to 783.99  // G5
        )
        return renderSequence(
            totalDurationSec = 0.48,
            notes = notes,
            noteDecay = 9.5,
            bassFreq = 130.81, // C3 thump
            amplitude = 0.46
        )
    }

    fun celebrationFanfare(): ShortArray {
        val notes = listOf(
            0.00 to 523.25, // C5
            0.09 to 659.25, // E5
            0.18 to 783.99, // G5
            0.28 to 1046.50 // C6
        )
        return renderSequence(
            totalDurationSec = 0.68,
            notes = notes,
            noteDecay = 7.2,
            bassFreq = 261.63,
            amplitude = 0.48
        )
    }

    fun actionDone(): ShortArray {
        val notes = listOf(
            0.00 to 587.33, // D5
            0.07 to 880.00  // A5
        )
        return renderSequence(
            totalDurationSec = 0.28,
            notes = notes,
            noteDecay = 14.0,
            bassFreq = null,
            amplitude = 0.42
        )
    }

    fun actionSkip(): ShortArray {
        val durationSec = 0.16
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 420.0 - 160.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 18.0) * attackRamp(i, 80)
            samples[i] = toPcm16(sin(phase) * env * 0.36)
        }
        return samples
    }

    fun countdownTick(urgent: Boolean): ShortArray {
        val durationSec = if (urgent) 0.085 else 0.042
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        val baseFreq = if (urgent) 1046.5 else 680.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            phase += 2.0 * PI * baseFreq / SAMPLE_RATE
            val env = exp(-t * (if (urgent) 42.0 else 85.0)) * attackRamp(i, 35)
            val tone = if (urgent) {
                sin(phase) * 0.72 + sin(phase * 1.5) * 0.28
            } else {
                sin(phase)
            }
            samples[i] = toPcm16(tone * env * (if (urgent) 0.46 else 0.30))
        }
        return samples
    }

    fun timeExpired(): ShortArray {
        val durationSec = 0.34
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 330.0 - 170.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 7.0) * attackRamp(i, 100)
            val buzzer = sin(phase) * 0.65 + sin(phase * 2.0) * 0.25 + sin(phase * 3.0) * 0.10
            samples[i] = toPcm16(buzzer * env * 0.42)
        }
        return samples
    }

    fun errorBuzz(): ShortArray {
        val durationSec = 0.15
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 185.0 - 45.0 * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val doublePulse = if (progress in 0.38..0.52) 0.25 else 1.0
            val env = exp(-t * 16.0) * attackRamp(i, 50) * doublePulse
            val tone = sin(phase) * 0.7 + sin(phase * 2.0) * 0.3
            samples[i] = toPcm16(tone * env * 0.38)
        }
        return samples
    }

    private fun renderSequence(
        totalDurationSec: Double,
        notes: List<Pair<Double, Double>>,
        noteDecay: Double,
        bassFreq: Double?,
        amplitude: Double
    ): ShortArray {
        val count = (SAMPLE_RATE * totalDurationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var sum = 0.0
            for ((startSec, freq) in notes) {
                val localT = t - startSec
                if (localT >= 0.0) {
                    val env = exp(-localT * noteDecay) * attackRamp((localT * SAMPLE_RATE).toInt(), 60)
                    val wave = sin(2.0 * PI * freq * localT) * 0.78 +
                        sin(4.0 * PI * freq * localT) * 0.22
                    sum += wave * env * 0.45
                }
            }
            if (bassFreq != null) {
                val bassEnv = exp(-t * 6.5) * attackRamp(i, 120)
                sum += sin(2.0 * PI * bassFreq * t) * bassEnv * 0.38
            }
            samples[i] = toPcm16(sum * amplitude / 0.48)
        }
        return samples
    }

    private fun attackRamp(sampleIndex: Int, rampSamples: Int): Double {
        if (rampSamples <= 0 || sampleIndex >= rampSamples) return 1.0
        return (sampleIndex.toDouble() / rampSamples).coerceIn(0.0, 1.0)
    }

    private fun toPcm16(normalized: Double): Short {
        val clamped = normalized.coerceIn(-1.0, 1.0)
        return (clamped * Short.MAX_VALUE).toInt().toShort()
    }
}
