package cz.cvut.fel.zan_diepoond.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.getSystemService

/**
 * Wrapper nad AlarmManager pro weekly reminder scheduling.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? = context.getSystemService()


    fun scheduleWeeklyReminder() {
        val alarm = alarmManager ?: return
        val intent = buildPendingIntent(PendingIntent.FLAG_UPDATE_CURRENT)

        val triggerAtMillis = System.currentTimeMillis() + AlarmManager.INTERVAL_DAY * 7

        alarm.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            AlarmManager.INTERVAL_DAY * 7,
            intent
        )
    }

    /**
     * Zruší naplánovaný reminder.
     */
    fun cancelWeeklyReminder() {
        val alarm = alarmManager ?: return
        val intent = buildPendingIntent(PendingIntent.FLAG_UPDATE_CURRENT)
        alarm.cancel(intent)
        intent.cancel()
    }

    private fun buildPendingIntent(additionalFlags: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_WEEKLY,
            intent,
            PendingIntent.FLAG_IMMUTABLE or additionalFlags
        )
    }

    companion object {
        private const val REQUEST_CODE_WEEKLY = 1001
    }
}