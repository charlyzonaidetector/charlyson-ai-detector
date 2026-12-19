package com.example.core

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
import com.example.model.ForensicAnalysisResult
import com.example.model.ForensicVerdict
import com.example.model.MediaScanType

object NotificationHelper {
    private const val CHANNEL_ID = "charlyzon_scan_results"
    private const val CHANNEL_NAME = "Scan Results & Scam Alerts"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when your photo, video, voice, or scam check finishes"
                }
                mgr.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showScanReadyNotification(context: Context, result: ForensicAnalysisResult) {
        val appContext = context.applicationContext
        ensureChannel(appContext)
        if (!hasNotificationPermission(appContext)) return

        val itemWord = when (result.mediaType) {
            MediaScanType.PHOTO -> "photo"
            MediaScanType.VIDEO -> "video"
            MediaScanType.AUDIO -> "voice note"
            MediaScanType.DOCUMENT -> "document"
            MediaScanType.MPESA_SCREENSHOT -> "M-Pesa screenshot"
            MediaScanType.LINK -> "link"
            MediaScanType.TEXT -> "message"
            MediaScanType.PHONE_NUMBER -> "phone number"
        }

        val verdictText = when (result.verdict) {
            ForensicVerdict.REAL -> "REAL"
            ForensicVerdict.AI_FAKE -> "AI FAKE"
            ForensicVerdict.SCAM_ALERT -> "KNOWN SCAM"
            ForensicVerdict.SUSPICIOUS -> "SUSPICIOUS"
        }

        val body = if (result.mediaType == MediaScanType.PHONE_NUMBER) {
            "Your check is ready - Phone format only. I cannot check if the owner is real."
        } else {
            "Your check is ready - This $itemWord is $verdictText (${result.aiProbability}% risk)"
        }

        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            1001,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("CHARLYZON AI SUPER DETECTOR")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext)
                .notify((System.currentTimeMillis() and 0x7FFF).toInt(), notification)
        }
    }

    fun showOfflineSyncedNotification(context: Context, syncedCount: Int) {
        if (syncedCount <= 0) return
        val appContext = context.applicationContext
        ensureChannel(appContext)
        if (!hasNotificationPermission(appContext)) return

        val body = "$syncedCount offline forensic check(s) synced safely now that you are online."
        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            1002,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("CHARLYZON Offline Sync Complete")
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext).notify(2026, notification)
        }
    }
}
