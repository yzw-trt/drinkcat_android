package com.drinkcat.app.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.drinkcat.app.MainActivity
import com.drinkcat.app.R
import com.drinkcat.app.domain.CelebrationCopy

object NotificationHelper {
    const val CHANNEL_REMINDER = "hydration_reminders"
    const val CHANNEL_CELEBRATION = "goal_celebration"
    private const val ID_REMINDER = 1001
    private const val ID_CELEBRATION = 1002

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REMINDER,
                context.getString(R.string.notification_channel_reminder),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notification_channel_reminder_desc)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_CELEBRATION,
                context.getString(R.string.notification_channel_celebration),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notification_channel_celebration_desc)
            },
        )
    }

    fun showReminder(context: Context, intervalMin: Int) {
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_stat_drinkcat)
            .setContentTitle("喝水提醒")
            .setContentText("已超过约 ${intervalMin} 分钟未记录喝水，记得补充水分。")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("已超过约 ${intervalMin} 分钟未记录喝水，记得补充水分。喝水喵在等你回来喝一口～"),
            )
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        notifyIfAllowed(context, ID_REMINDER, notification)
    }

    fun showCelebration(context: Context, copy: CelebrationCopy) {
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_CELEBRATION)
            .setSmallIcon(R.drawable.ic_stat_drinkcat)
            .setContentTitle(copy.title)
            .setContentText("给认真照顾自己的你点个赞，今日饮水目标已满格～")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${copy.headline}\n给认真照顾自己的你点个赞，今日饮水目标已满格～"),
            )
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        notifyIfAllowed(context, ID_CELEBRATION, notification)
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun notifyIfAllowed(context: Context, id: Int, notification: android.app.Notification) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Android 13+ 未授予通知权限时静默跳过
        }
    }
}
