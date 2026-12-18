package com.clone.facetime.core.service

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.clone.facetime.FaceTimeApp
import com.clone.facetime.MainActivity

/**
 * Android 14–17 compliant Foreground Service.
 * Must be started from foreground UI after CAMERA / RECORD_AUDIO permissions are granted.
 */
class CallForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START_PROJECTION -> {
                val peerName = intent.getStringExtra(EXTRA_PEER_NAME) ?: "FaceTime Call"
                val types = ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    buildCallNotification(peerName, "Sharing screen…"),
                    types
                )
            }
            else -> {
                val peerName = intent?.getStringExtra(EXTRA_PEER_NAME) ?: "FaceTime Call"
                val includeCamera = intent?.getBooleanExtra(EXTRA_VIDEO, true) ?: true
                val types = if (includeCamera) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA or
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                } else {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                }
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    buildCallNotification(peerName, if (includeCamera) "Video call active" else "Audio call active"),
                    types
                )
            }
        }
        return START_STICKY
    }

    private fun buildCallNotification(title: String, subtitle: String) =
        NotificationCompat.Builder(this, FaceTimeApp.CALL_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_call_outgoing)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "End",
                PendingIntent.getBroadcast(
                    this,
                    1,
                    Intent(ACTION_END_FROM_NOTIF).setPackage(packageName),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()

    companion object {
        const val NOTIFICATION_ID = 2601
        const val ACTION_START = "com.clone.facetime.action.START_CALL"
        const val ACTION_START_PROJECTION = "com.clone.facetime.action.START_PROJECTION"
        const val ACTION_STOP = "com.clone.facetime.action.STOP_CALL"
        const val ACTION_END_FROM_NOTIF = "com.clone.facetime.action.END_FROM_NOTIF"
        const val EXTRA_PEER_NAME = "peer_name"
        const val EXTRA_VIDEO = "is_video"

        fun start(context: Context, peerName: String, isVideo: Boolean) {
            val intent = Intent(context, CallForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_PEER_NAME, peerName)
                putExtra(EXTRA_VIDEO, isVideo)
            }
            context.startForegroundService(intent)
        }

        fun promoteForScreenShare(context: Context, peerName: String) {
            val intent = Intent(context, CallForegroundService::class.java).apply {
                action = ACTION_START_PROJECTION
                putExtra(EXTRA_PEER_NAME, peerName)
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, CallForegroundService::class.java).apply { action = ACTION_STOP }
            )
        }
    }
}
