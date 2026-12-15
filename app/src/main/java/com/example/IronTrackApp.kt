package com.example

import android.app.Application
import com.example.data.local.IronTrackDatabase
import com.example.data.repository.IronTrackRepository
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class IronTrackApp : Application() {
    val database: IronTrackDatabase by lazy { IronTrackDatabase.getInstance(this) }
    val repository: IronTrackRepository by lazy { IronTrackRepository(database, this) }
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.createNotificationChannel(this)
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
