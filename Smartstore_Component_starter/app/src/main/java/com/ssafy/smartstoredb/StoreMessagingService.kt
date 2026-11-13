package com.ssafy.smartstoredb

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ssafy.smartstoredb.activity.LoginActivity

class StoreMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.data["title"] ?: message.notification?.title
        val body = message.data["body"] ?: message.notification?.body
        val content = listOfNotNull(title, body).filter { it.isNotBlank() }.joinToString("\n")
        if (content.isEmpty()) return
        ApplicationClass.sharedPreferencesUtil.addNotice(content)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return

        val openHome = PendingIntent.getActivity(this, 0, Intent(this, LoginActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title ?: "스마트스토어")
            .setContentText(body ?: title)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body ?: title))
            .setContentIntent(openHome)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java)
            .notify(message.messageId ?: java.util.UUID.randomUUID().toString(), 0, notification)
    }

    companion object {
        private const val CHANNEL = "store_updates"

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                    NotificationChannel(CHANNEL, "스토어 알림", NotificationManager.IMPORTANCE_DEFAULT))
            }
        }
    }
}
