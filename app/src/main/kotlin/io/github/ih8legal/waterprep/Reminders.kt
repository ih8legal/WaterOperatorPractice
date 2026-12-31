package io.github.ih8legal.waterprep

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import io.github.ih8legal.waterprep.data.Library
import io.github.ih8legal.waterprep.study.Plan
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/** The daily reminder. Android forgets alarms on a restart or update, so [ReminderReceiver] sets the next one again then. */
object Reminders {
    const val NOTIFICATION = 1
    private const val CHANNEL = "daily"
    private const val RING = "io.github.ih8legal.waterprep.REMIND"

    /** The next time that it's [minute] minutes after midnight on the clock. */
    fun next(now: ZonedDateTime, minute: Int): ZonedDateTime {
        val time = LocalTime.of(minute / 60, minute % 60)
        val today = now.toLocalDate().atTime(time).atZone(now.zone)
        return if (today.isAfter(now)) today else now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
    }

    /** Sets the next reminder in place of any earlier one. With null, there is none. */
    fun set(context: Context, minute: Int?) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val ring =
            PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, ReminderReceiver::class.java).setAction(RING),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        alarms.cancel(ring)
        if (minute == null) return
        val at = next(ZonedDateTime.now(), minute).toInstant().toEpochMilli()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, ring)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, ring) // May come some minutes late.
        }
    }

    fun allowed(context: Context): Boolean {
        val manager = NotificationManagerCompat.from(context)
        createChannel(context)
        return manager.areNotificationsEnabled() &&
            manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    private fun createChannel(context: Context) =
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(CHANNEL, "Daily reminder", NotificationManager.IMPORTANCE_DEFAULT))

    fun received(context: Context, action: String?) {
        val saved = Library.store(context).load()
        val minute = saved.reminder ?: return
        set(context, minute)
        if (action != RING) return
        val left = Plan.of(Library.daily(Library.questions(context), saved), saved.memories, LocalDate.now().toEpochDay(), saved.testDay).size
        if (left > 0) show(context, left)
    }

    private fun show(context: Context, left: Int) {
        if (!allowed(context)) return
        val open =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val notification =
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_reminder)
                .setContentTitle("Time to practice")
                .setContentText(if (left == 1) "1 question is waiting for today" else "$left questions are waiting for today")
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION, notification)
        } catch (_: SecurityException) {
            // The permission was taken away in this very moment.
        }
    }
}

/** Gets the reminder's alarm, and is told when the phone restarts, the app is updated or the clock changes. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Reminders.received(context, intent.action)
}
