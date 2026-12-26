package com.nightfall.chess.ui.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.nightfall.chess.MainActivity
import com.nightfall.chess.NightfallApp
import com.nightfall.chess.R
import com.nightfall.chess.core.update.UpdateManifest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object UpdateNotificationManager {
    const val CHANNEL_ID = "nightfall_updates"
    const val CHANNEL_NAME = "Nightfall Updates"
    const val NOTIFICATION_ID = 4100
    const val EXTRA_OPEN_UPDATE_CENTER = "com.nightfall.chess.OPEN_UPDATE_CENTER"
    const val EXTRA_VERSION_CODE = "com.nightfall.chess.UPDATE_VERSION_CODE"
    const val ACTION_LATER = "com.nightfall.chess.ACTION_UPDATE_LATER"

    fun ensureChannel(context: Context) {
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Notifies when a verified NIGHTFALL CHESS release is published on GitHub."
                }
            mgr.createNotificationChannel(channel)
        }
    }

    fun showUpdateAvailableNotification(
        context: Context,
        manifest: UpdateManifest,
        silent: Boolean = false,
    ): Boolean {
        if (!LocalNotificationHelper.hasSystemPermission(context)) return false
        ensureChannel(context)
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false

        val viewIntent =
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_UPDATE_CENTER, true)
                putExtra(EXTRA_VERSION_CODE, manifest.versionCode)
            }
        val viewPendingIntent =
            PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                viewIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val laterIntent =
            Intent(context, UpdateActionReceiver::class.java).apply {
                action = ACTION_LATER
                putExtra(EXTRA_VERSION_CODE, manifest.versionCode)
            }
        val laterPendingIntent =
            PendingIntent.getBroadcast(
                context,
                NOTIFICATION_ID + 1,
                laterIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val headline = "Version ${manifest.versionName} is ready."
        val expanded =
            if (manifest.releaseNotes.isEmpty()) {
                "$headline Discover new features and improvements."
            } else {
                "$headline\n" + manifest.releaseNotes.take(3).joinToString("\n") { "- $it" }
            }

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_update_notification)
                .setContentTitle("NIGHTFALL CHESS — A new update is available!")
                .setContentText("$headline Discover new features and improvements.")
                .setStyle(NotificationCompat.BigTextStyle().bigText(expanded))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(viewPendingIntent)
                .addAction(0, "View Update", viewPendingIntent)
                .addAction(0, "Later", laterPendingIntent)
                .setSilent(silent)
                .build()

        mgr.notify(NOTIFICATION_ID, notification)
        return true
    }

    fun dismiss(context: Context) {
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        mgr.cancel(NOTIFICATION_ID)
    }
}

class UpdateActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != UpdateNotificationManager.ACTION_LATER) return
        val versionCode = intent.getLongExtra(UpdateNotificationManager.EXTRA_VERSION_CODE, 0L)
        UpdateNotificationManager.dismiss(context)
        val pendingResult = goAsync()
        val app = context.applicationContext as? NightfallApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (app != null && versionCode > 0L) {
                    app.container.settingsDataStore.update { cur ->
                        cur.copy(
                            dismissedUpdateVersionCode = maxOf(cur.dismissedUpdateVersionCode, versionCode),
                            lastNotifiedVersionCode = maxOf(cur.lastNotifiedVersionCode, versionCode),
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
