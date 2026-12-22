package com.pivo.app.update

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.pivo.app.MainActivity
import com.pivo.app.R

object PivoNotifier {
    enum class Kind(val categoryPrefix: String, val baseId: Int) {
        CHAT("chat", 1000),
        UPDATE("update", 2000),
        REELS("reels", 3000),
        SYSTEM("system", 4000)
    }

    fun show(
        context: Context,
        kind: Kind,
        title: String,
        body: String,
        tag: String = kind.categoryPrefix
    ) {
        val channelId = PivoNotificationSounds.activeChannelId(context, kind.categoryPrefix)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("notif_kind", kind.categoryPrefix)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            kind.baseId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(tag, kind.baseId + (body.hashCode() and 0xFF), notification)
    }
}
