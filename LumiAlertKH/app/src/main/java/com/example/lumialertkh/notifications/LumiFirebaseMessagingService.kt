package com.example.lumialertkh.notifications

import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.lumialertkh.MainActivity
import com.example.lumialertkh.R
import com.example.lumialertkh.data.remote.ApiClient
import com.example.lumialertkh.data.remote.DeviceTokenRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class LumiFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        if (FirebaseAuth.getInstance().currentUser == null) {
            return
        }
        serviceScope.launch {
            try {
                ApiClient.notificationApi.registerDeviceToken(DeviceTokenRequest(token))
            } catch (exception: Exception) {
                Log.w(TAG, "Could not register the refreshed FCM token", exception)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: return

        if (!NotificationPreferences.areAlertsEnabled(this)) {
            return
        }

        LumiNotificationChannels.create(this)
        val contentIntent = PendingIntent.getActivity(
            this,
            message.data["notificationId"]?.hashCode() ?: 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                message.data["reportId"]?.let { putExtra("reportId", it) }
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, LumiNotificationChannels.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        try {
            NotificationManagerCompat.from(this)
                .notify(message.data["notificationId"]?.hashCode() ?: System.currentTimeMillis().toInt(), notification)
        } catch (exception: SecurityException) {
            Log.w(TAG, "Notification permission is not granted", exception)
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "LumiFcmService"
    }
}
