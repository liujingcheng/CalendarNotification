//
//   Calendar Notifications Plus
//   Copyright (C) 2026
//
//   This program is free software; you can redistribute it and/or modify
//   it under the terms of the GNU General Public License as published by
//   the Free Software Foundation; either version 3 of the License, or
//   (at your option) any later version.
//

package com.github.quarck.calnotify.notification

import android.app.IntentService
import android.content.Intent
import com.github.quarck.calnotify.Consts
import com.github.quarck.calnotify.logs.DevLog

/** Stops the currently playing Xiaomi alarm fallback without dismissing its notification. */
class NotificationActionStopAlarmService : IntentService("NotificationActionStopAlarmService") {

    override fun onHandleIntent(intent: Intent?) {
        val id = intent?.getIntExtra(Consts.INTENT_NOTIFICATION_ID_KEY, -1) ?: return
        // Older notifications were posted without a notification ID.
        if (id == -1) XiaomiAlarmSoundFallback.stop() else XiaomiAlarmSoundFallback.stop(id)
        DevLog.info(LOG_TAG, "Alarm sound stopped from notification action")
    }

    companion object {
        private const val LOG_TAG = "NotificationStopAlarm"
    }
}
