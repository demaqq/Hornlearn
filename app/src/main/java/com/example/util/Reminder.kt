package com.example.util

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
import androidx.work.*
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.repository.LanguageRepository
import com.example.i18n.stringsFor
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** At most one quiet reminder a day, off by default, and skipped when the learner has already practised. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val progress = AppDatabase.getInstance(applicationContext).userProgressDao().getUserProgress()
        if (progress == null || progress.lastActiveDate == LocalDate.now().toString()) return Result.success()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            return Result.success()
        val s = stringsFor(LanguageRepository(applicationContext).getNativeLanguage().id)
        if (Build.VERSION.SDK_INT >= 26) applicationContext.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(CHANNEL, s.reminder, NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(applicationContext, 0, Intent(applicationContext, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        NotificationManagerCompat.from(applicationContext).notify(
            1, NotificationCompat.Builder(applicationContext, CHANNEL).setSmallIcon(R.drawable.ic_reminder)
                .setContentTitle("HornLearn").setContentText(s.reminderText).setStyle(NotificationCompat.BigTextStyle().bigText(s.reminderText))
                .setContentIntent(open).setAutoCancel(true).build()
        )
        return Result.success()
    }

    companion object {
        private const val CHANNEL = "daily_reminder"
        private const val HOUR = 19

        fun delayUntilNext(now: LocalDateTime): Duration {
            val today = now.toLocalDate().atTime(HOUR, 0)
            return Duration.between(now, if (now.isBefore(today)) today else today.plusDays(1))
        }

        /**
         * [keep] leaves a reminder that is already set alone. Updating it on every launch would count the wait to
         * seven o'clock from when it was first set, so opening the app in the afternoon could remind at once.
         */
        fun set(context: Context, on: Boolean, keep: Boolean = false) {
            val work = WorkManager.getInstance(context)
            if (!on) { work.cancelUniqueWork(CHANNEL); return }
            work.enqueueUniquePeriodicWork(
                CHANNEL, if (keep) ExistingPeriodicWorkPolicy.KEEP else ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                    .setInitialDelay(delayUntilNext(LocalDateTime.now()).toMinutes(), TimeUnit.MINUTES).build()
            )
        }
    }
}
