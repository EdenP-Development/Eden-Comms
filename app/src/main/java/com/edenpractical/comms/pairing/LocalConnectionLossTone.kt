package com.edenpractical.comms.pairing

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper

/** Main-thread only, best-effort local notification. No microphone or audio routing changes. */
internal class LocalConnectionLossTone(context: Context) {
    private val app = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var tone: ToneGenerator? = null
    private val release = Runnable { stop() }

    fun play() {
        stop()
        try {
            val audio = app.getSystemService(AudioManager::class.java) ?: return
            val notifications = app.getSystemService(NotificationManager::class.java) ?: return
            if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL ||
                audio.getStreamVolume(AudioManager.STREAM_NOTIFICATION) == 0 ||
                notifications.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
            ) return
            val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60)
            tone = generator
            if (generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 300)) {
                handler.postDelayed(release, 400)
            } else stop()
        } catch (_: RuntimeException) {
            stop()
        }
    }

    fun stop() {
        handler.removeCallbacks(release)
        val old = tone
        tone = null
        try { old?.stopTone() } catch (_: RuntimeException) { }
        try { old?.release() } catch (_: RuntimeException) { }
    }
}
