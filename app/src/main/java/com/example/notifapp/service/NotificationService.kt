package com.example.notifapp.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo // Added import
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.notifapp.R
import com.example.notifapp.notification.NotificationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationService : Service() {

    private lateinit var notificationHelper: NotificationHelper
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    companion object {
        private const val INTERVAL = 10000L // 10 seconds
        private const val SERVICE_NOTIFICATION_ID = 2 // Different from content notification
        private const val SERVICE_CHANNEL_ID = "notifapp_service_channel"
        private const val SERVICE_CHANNEL_NAME = "NotifApp Background Service"
    }

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
        createServiceNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val serviceNotification = createServiceNotification()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // API 29+
            // For Android 14 (API 34) and higher, foregroundServiceType is mandatory
            // and must match one declared in the manifest.
            // For Android 10-13 (API 29-33), it's good practice.
            startForeground(SERVICE_NOTIFICATION_ID, serviceNotification, ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING)
        } else {
            startForeground(SERVICE_NOTIFICATION_ID, serviceNotification)
        }

        runnable = Runnable {
            sendWatchTimeNotification()
            handler.postDelayed(runnable, INTERVAL)
        }
        handler.post(runnable)

        return START_STICKY // If the service is killed, restart it
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable) // Stop the recurring task
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null // We don't provide binding
    }

    private fun createServiceNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                SERVICE_CHANNEL_ID,
                SERVICE_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW // Low importance for foreground service notification
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createServiceNotification(): Notification {
        // This is the persistent notification for the foreground service
        return NotificationCompat.Builder(this, SERVICE_CHANNEL_ID)
            .setContentTitle("NotifApp Active")
            .setContentText("Sending periodic time notifications.")
            .setSmallIcon(R.mipmap.ic_launcher) // Replace with your app's icon
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun sendWatchTimeNotification() {
        val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        notificationHelper.showNotification("Current Time: $currentTime")
    }
}
