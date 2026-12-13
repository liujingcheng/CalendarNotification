package com.github.quarck.calnotify.notification

import com.github.quarck.calnotify.Consts

/** An alarm can follow an ordinary sound immediately, but not vice versa. */
internal class NotificationSoundGate {
    private var lastSound: Long? = null
    private var lastAlarm: Long? = null

    @Synchronized
    fun shouldPlay(now: Long, isAlarm: Boolean): Boolean {
        val previous = if (isAlarm) lastAlarm else lastSound
        if (previous != null && now - previous <= Consts.MIN_INTERVAL_BETWEEN_SOUNDS) return false
        lastSound = now
        if (isAlarm) lastAlarm = now
        return true
    }
}
