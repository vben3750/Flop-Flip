package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Subtle tactile feedback engine for pan charging notches, recoil release,
 * cancel zone feedback, bumpers, glass shatter, portals, and victory fanfare.
 * Works cleanly even when audio is muted so every flip feels physical.
 */
class HapticManager(context: Context) {
    @Volatile var enabled: Boolean = true
    @Volatile var appBackgrounded: Boolean = false

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    private fun canVibrate(): Boolean = enabled && !appBackgrounded && vibrator?.hasVibrator() == true

    private fun oneShot(ms: Long, amp: Int) {
        if (!canVibrate()) return
        try {
            val v = vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms.coerceAtLeast(1L), amp.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        } catch (_: Throwable) {
        }
    }

    private fun waveform(timings: LongArray, amps: IntArray) {
        if (!canVibrate()) return
        try {
            val v = vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(timings, -1)
            }
        } catch (_: Throwable) {
        }
    }

    fun tickCharge(stepIndex: Int) {
        val step = stepIndex.coerceIn(0, 7)
        val ms = 7L + (step / 2)
        val amp = 36 + step * 14
        oneShot(ms, amp)
    }

    fun flipRelease(power: Float) {
        val p = power.coerceIn(0f, 1f)
        val ms = (16 + p * 18).toLong()
        val amp = (95 + p * 115).toInt()
        oneShot(ms, amp)
    }

    fun cancelPulse() {
        waveform(longArrayOf(0, 10, 26, 12), intArrayOf(0, 80, 0, 55))
    }

    fun impact(intensity: Float) {
        if (intensity < 0.22f) return
        val ms = (9 + intensity * 12).toLong()
        val amp = (45 + intensity * 95).toInt()
        oneShot(ms, amp)
    }

    fun bumperPop() {
        oneShot(22L, 190)
    }

    fun glassBreak() {
        waveform(longArrayOf(0, 14, 16, 10, 14, 8), intArrayOf(0, 165, 0, 120, 0, 75))
    }

    fun portalWarp() {
        waveform(longArrayOf(0, 16, 20, 22), intArrayOf(0, 120, 0, 175))
    }

    fun winCelebration(stars: Int) {
        when {
            stars >= 3 -> waveform(longArrayOf(0, 18, 40, 22, 40, 34), intArrayOf(0, 120, 0, 160, 0, 220))
            stars == 2 -> waveform(longArrayOf(0, 18, 45, 26), intArrayOf(0, 115, 0, 175))
            else -> oneShot(28L, 145)
        }
    }

    fun playChargeTick(stepIndex: Int) = tickCharge(stepIndex)
    fun playFlipRelease(power: Float = 0.65f) = flipRelease(power)
    fun playCancel() = cancelPulse()
    fun playImpact(intensity: Float) = impact(intensity)
    fun playBumper() = bumperPop()
    fun playGlassShatter() = glassBreak()
    fun playPortalWarp() = portalWarp()
    fun playWin(stars: Int = 3) = winCelebration(stars)
}
