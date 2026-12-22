package com.example.notifications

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
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import java.util.concurrent.TimeUnit

/**
 * عامل تذكير الغياب: يرسل إشعاراً لطيفاً بعد 3 أيام من عدم فتح التطبيق.
 */
class AbsenceReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1002,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.absence_notification_title))
            .setContentText(context.getString(R.string.absence_notification_body))
            .setColor(0xFFA855F7.toInt())
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked before delivery
        }

        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "whisper_absence_reminder"
        const val NOTIFICATION_ID = 7702
        const val UNIQUE_WORK_NAME = "whisper_absence_reminder_work"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.absence_notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.absence_notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}

object AbsenceReminderScheduler {

    private const val THREE_DAYS_HOURS = 72L

    /**
     * يعيد جدولة التذكير ليطلق بعد 3 أيام من الآن (يُلغى ويُعاد عند كل فتح للتطبيق).
     */
    fun resetAndSchedule(context: Context) {
        AbsenceReminderWorker.ensureChannel(context)
        val request = OneTimeWorkRequestBuilder<AbsenceReminderWorker>()
            .setInitialDelay(THREE_DAYS_HOURS, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            AbsenceReminderWorker.UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(AbsenceReminderWorker.UNIQUE_WORK_NAME)
    }
}
