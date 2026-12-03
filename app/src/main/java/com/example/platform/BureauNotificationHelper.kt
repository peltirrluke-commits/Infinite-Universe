package com.example.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.BureauIncidentSpec
import kotlin.math.abs

object BureauNotificationHelper {
    const val CHANNEL_ID = "bureau_incidents_channel"
    private const val CHANNEL_NAME = "Bureau Incident Reports"
    private const val CHANNEL_DESC = "Deadpan Observatory-09 citations and cross-room anomaly alerts."

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val existing = manager.getNotificationChannel(CHANNEL_ID)
                if (existing == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = CHANNEL_DESC
                    }
                    manager.createNotificationChannel(channel)
                }
            } catch (_: Exception) {
                // Safe no-op in test or restricted environments
            }
        }
    }

    fun canPostNotifications(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postIncidentNotification(context: Context, spec: BureauIncidentSpec): Boolean {
        if (!canPostNotifications(context)) return false
        return try {
            ensureChannel(context)
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("incident_code", spec.code)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                abs(spec.code.hashCode()),
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val bigText = buildString {
                append(spec.novaCitation)
                append("\n\nTask: ")
                append(spec.resolutionTask)
                append("\n")
                append(spec.footerLabel)
            }
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("${spec.headerLabel} — ${spec.title}")
                .setContentText(spec.novaCitation)
                .setSubText(spec.footerLabel)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .setBigContentTitle("${spec.headerLabel}: ${spec.title}")
                        .bigText(bigText)
                        .setSummaryText(spec.footerLabel)
                )
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            NotificationManagerCompat.from(context).notify(
                10_000 + (abs(spec.code.hashCode()) % 9_000),
                notification
            )
            true
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
