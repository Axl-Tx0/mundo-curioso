package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.MundoCuriosoApp
import com.example.R
import com.example.data.model.NotificationDispatchLogEntity
import com.example.domain.SchedulePolicyEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

object NotificationScheduler {

    const val CHANNEL_CHILD = "mundo_curioso_child"
    const val CHANNEL_MOM = "mundo_curioso_mom"

    const val EXTRA_RECIPIENT = "extra_recipient"
    const val EXTRA_SLOT_HOUR = "extra_slot_hour"
    const val EXTRA_ROUTE = "extra_route"

    const val RECIPIENT_CHILD = "CHILD"
    const val RECIPIENT_MOM = "MOM"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val childChannel = NotificationChannel(
                CHANNEL_CHILD,
                "Retos de Mimo",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Recordatorios amigables de lunes a viernes a las 12:00, 15:00, 18:00 y 21:00."
            }
            val momChannel = NotificationChannel(
                CHANNEL_MOM,
                "Resumen para Mamá",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Aviso nocturno opcional para mamá cuando quedan retos asignados pendientes."
            }
            manager.createNotificationChannel(childChannel)
            manager.createNotificationChannel(momChannel)
        }
    }

    fun scheduleAll(context: Context, momHour: Int = 22) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Child exact 3-hour slots: 12, 15, 18, 21
        for (hour in SchedulePolicyEngine.CHILD_REMINDER_HOURS) {
            val triggerAt = SchedulePolicyEngine.nextOccurrenceMillis(hour, 0)
            val pi = buildPendingIntent(context, hour, RECIPIENT_CHILD, requestCode = 1000 + hour)
            scheduleAlarmSafe(alarmManager, triggerAt, pi)
        }

        // Mom summary slot (12..22, default 22:00)
        val safeMomHour = momHour.coerceIn(12, 22)
        val momTriggerAt = SchedulePolicyEngine.nextOccurrenceMillis(safeMomHour, 0)
        val momPi = buildPendingIntent(context, safeMomHour, RECIPIENT_MOM, requestCode = 2000 + safeMomHour)
        scheduleAlarmSafe(alarmManager, momTriggerAt, momPi)
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (hour in SchedulePolicyEngine.CHILD_REMINDER_HOURS) {
            val pi = buildPendingIntent(context, hour, RECIPIENT_CHILD, requestCode = 1000 + hour)
            alarmManager.cancel(pi)
        }
        for (hour in 12..22) {
            val momPi = buildPendingIntent(context, hour, RECIPIENT_MOM, requestCode = 2000 + hour)
            alarmManager.cancel(momPi)
        }
    }

    private fun scheduleAlarmSafe(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                    } else {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
                else -> {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            }
        } catch (_: SecurityException) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }

    private fun pendingIntentFlags(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

    private fun buildPendingIntent(
        context: Context,
        slotHour: Int,
        recipient: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_SLOT_HOUR, slotHour)
            putExtra(EXTRA_RECIPIENT, recipient)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            pendingIntentFlags()
        )
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? MundoCuriosoApp ?: return
        val pendingResult = goAsync()
        val slotHour = intent.getIntExtra(NotificationScheduler.EXTRA_SLOT_HOUR, 12)
        val recipient = intent.getStringExtra(NotificationScheduler.EXTRA_RECIPIENT) ?: NotificationScheduler.RECIPIENT_CHILD

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.preferencesStore.preferencesFlow.first()
                if (!prefs.remindersEnabled) return@launch

                val today = LocalDate.now()
                val dateKey = today.toString()
                val dao = app.database.mundoDao()
                val exception = dao.getCalendarException(dateKey)

                if (recipient == NotificationScheduler.RECIPIENT_CHILD) {
                    if (!SchedulePolicyEngine.isChildSlotAllowed(today, slotHour, exception)) return@launch
                    val dispatchKey = SchedulePolicyEngine.buildDispatchKey(today, slotHour, recipient)
                    if (dao.getNotificationDispatch(dispatchKey) != null) return@launch

                    val slot = SchedulePolicyEngine.buildDailySlotsForDate(today)
                        .firstOrNull { it.slotHour == slotHour } ?: return@launch

                    showNotification(
                        context = context,
                        channelId = NotificationScheduler.CHANNEL_CHILD,
                        notificationId = 1000 + slotHour,
                        title = "Mundo Curioso • ${slot.title}",
                        body = slot.notificationMessage,
                        targetRoute = slot.route
                    )
                    dao.insertNotificationDispatch(
                        NotificationDispatchLogEntity(
                            dispatchKey = dispatchKey,
                            dateKey = dateKey,
                            slotHour = slotHour,
                            recipient = recipient,
                            message = slot.notificationMessage,
                            dispatchedAt = System.currentTimeMillis()
                        )
                    )
                } else {
                    if (!SchedulePolicyEngine.isMomAlertAllowed(today, prefs.momAlertHour, exception)) return@launch
                    val dispatchKey = SchedulePolicyEngine.buildDispatchKey(today, prefs.momAlertHour, recipient)
                    if (dao.getNotificationDispatch(dispatchKey) != null) return@launch

                    val slots = SchedulePolicyEngine.buildDailySlotsForDate(today)
                    val progress = dao.getChallengesForDate(dateKey)
                    val examToday = dao.getDailyExamForDate(dateKey)

                    val msg = SchedulePolicyEngine.buildMomPendingSummaryMessage(
                        date = today,
                        scheduledSlots = slots,
                        progressForDate = progress,
                        hasCompletedExamToday = examToday != null,
                        dailyExamEnabled = prefs.dailyExamEnabled,
                        exception = exception
                    ) ?: return@launch

                    showNotification(
                        context = context,
                        channelId = NotificationScheduler.CHANNEL_MOM,
                        notificationId = 2000 + prefs.momAlertHour,
                        title = "Resumen para Mamá",
                        body = msg,
                        targetRoute = "familia"
                    )
                    dao.insertNotificationDispatch(
                        NotificationDispatchLogEntity(
                            dispatchKey = dispatchKey,
                            dateKey = dateKey,
                            slotHour = prefs.momAlertHour,
                            recipient = recipient,
                            message = msg,
                            dispatchedAt = System.currentTimeMillis()
                        )
                    )
                }
                // Reschedule next occurrence cleanly
                NotificationScheduler.scheduleAll(context, prefs.momAlertHour)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        targetRoute: String
    ) {
        NotificationScheduler.ensureChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NotificationScheduler.EXTRA_ROUTE, targetRoute)
        }
        val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            piFlags
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId, notification)
    }
}

class BootAndTimezoneReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? MundoCuriosoApp ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.preferencesStore.preferencesFlow.first()
                if (prefs.remindersEnabled) {
                    NotificationScheduler.scheduleAll(context, prefs.momAlertHour)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
