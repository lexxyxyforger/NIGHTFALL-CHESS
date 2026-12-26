package com.nightfall.chess.ui.notifications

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
import com.nightfall.chess.MainActivity
import com.nightfall.chess.R
import com.nightfall.chess.data.local.prefs.UserSettings

object LocalNotificationHelper {
    private const val CHANNEL_ID = "nightfall_offline_reminders"

    fun hasSystemPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    fun ensureChannel(context: Context) {
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    "Nightfall Chess Local Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Offline reminders for daily puzzles, streaks, events & match completion."
                }
            mgr.createNotificationChannel(channel)
        }
    }

    fun postOfflineAlert(
        context: Context,
        settings: UserSettings,
        categoryEnabled: Boolean,
        notificationId: Int,
        title: String,
        body: String,
    ): Boolean {
        if (!categoryEnabled || !hasSystemPermission(context)) return false
        ensureChannel(context)
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi =
            PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val builder =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.nf_emblem_badge)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pi)
        if (!settings.notificationSounds || !settings.playSounds) {
            builder.setSilent(true)
        }
        mgr.notify(notificationId, builder.build())
        return true
    }
}
