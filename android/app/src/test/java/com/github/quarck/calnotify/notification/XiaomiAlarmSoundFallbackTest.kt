package com.github.quarck.calnotify.notification

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class XiaomiAlarmSoundFallbackTest {
    @Test
    fun `ordinary notification 118 ms before an alarm cannot suppress it`() {
        val gate = NotificationSoundGate()
        assertTrue(gate.shouldPlay(1000L, isAlarm = false))
        assertFalse(gate.shouldPlay(1050L, isAlarm = false))
        assertTrue(gate.shouldPlay(1118L, isAlarm = true))
        assertFalse(gate.shouldPlay(1200L, isAlarm = false))
        assertFalse(gate.shouldPlay(1300L, isAlarm = true))
        assertTrue(gate.shouldPlay(2119L, isAlarm = true))
    }

    @Test
    fun `simultaneous alarms share playback until the last one is removed`() {
        val alarms = RingingAlarms()
        alarms.start(29, 1000L)
        assertTrue(alarms.join(30, 1118L))
        assertFalse(alarms.removeLast(28))
        assertFalse(alarms.removeLast(29))
        assertFalse(alarms.removeLast(29))
        assertTrue(alarms.removeLast(30))
        assertFalse(alarms.join(31, 1150L))
    }

    @Test
    fun `notification monitor keeps only active alarms and a later burst starts fresh`() {
        val alarms = RingingAlarms()
        alarms.start(29, 1000L)
        assertTrue(alarms.join(30, 1800L))
        assertTrue(alarms.retainActive { it == 30 })
        assertEquals(setOf(30), alarms.ids)
        assertFalse(alarms.join(31, 2100L))
        alarms.start(31, 2100L)
        assertEquals(setOf(31), alarms.ids)
        assertFalse(alarms.retainActive { false })
    }


    @Test
    fun `enables fallback only for Xiaomi manufacturer`() {
        assertTrue(XiaomiAlarmSoundFallback.isXiaomiDevice("Xiaomi"))
        assertTrue(XiaomiAlarmSoundFallback.isXiaomiDevice("xiaomi"))
        assertFalse(XiaomiAlarmSoundFallback.isXiaomiDevice("Google"))
        assertFalse(XiaomiAlarmSoundFallback.isXiaomiDevice(null))
    }

    @Test
    fun `limits fallback alarm sound to two minutes`() {
        assertEquals(120_000L, XiaomiAlarmSoundFallback.MAX_PLAY_DURATION_MS)
    }

    @Test
    fun `checks promptly for dismissed alarm notification`() {
        assertEquals(1_000L, XiaomiAlarmSoundFallback.NOTIFICATION_MONITOR_INITIAL_DELAY_MS)
        assertEquals(250L, XiaomiAlarmSoundFallback.NOTIFICATION_MONITOR_INTERVAL_MS)
    }
}
