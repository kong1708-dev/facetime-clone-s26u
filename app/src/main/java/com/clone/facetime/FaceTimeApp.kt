package com.clone.facetime

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class FaceTimeApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createCallNotificationChannel()
    }

    private fun createCallNotificationChannel() {
        val channel = NotificationChannel(
            CALL_CHANNEL_ID,
            getString(R.string.call_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.call_channel_desc)
            setSound(null, null)
            enableVibration(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    companion object {
        const val CALL_CHANNEL_ID = "facetime_clone_calls"
    }
}
