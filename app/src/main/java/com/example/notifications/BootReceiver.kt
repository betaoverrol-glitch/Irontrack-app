package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.IronTrackDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = IronTrackDatabase.getInstance(context).userSettingsDao().getSettingsOnce()
                if (settings != null) {
                    ReminderScheduler.syncReminders(context, settings)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
