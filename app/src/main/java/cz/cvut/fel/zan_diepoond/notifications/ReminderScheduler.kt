package cz.cvut.fel.zan_diepoond.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.getSystemService

/**
 * Wrapper nad AlarmManager.
 *
 * Plánuje dva typy alarmů:
 * - weekly reminder: opakovaný, jednou za týden (reálná funkce aplikace)
 * - test reminder: jednorázový, ~10 s dopředu (pro předvedení notifikace)
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? = context.getSystemService()

    /**
     * Naplánuje opakovanou týdenní připomínku.
     * Používá setInexactRepeating - šetří baterii, přesnost není potřeba.
     */
    fun scheduleWeeklyReminder() {
        val alarm = alarmManager ?: return
        val intent = buildPendingIntent(REQUEST_CODE_WEEKLY, PendingIntent.FLAG_UPDATE_CURRENT)

        val triggerAtMillis = System.currentTimeMillis() + AlarmManager.INTERVAL_DAY * 7

        alarm.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            AlarmManager.INTERVAL_DAY * 7,
            intent
        )
    }

    /**
     * Zruší naplánovanou týdenní připomínku.
     */
    fun cancelWeeklyReminder() {
        val alarm = alarmManager ?: return
        val intent = buildPendingIntent(REQUEST_CODE_WEEKLY, PendingIntent.FLAG_UPDATE_CURRENT)
        alarm.cancel(intent)
        intent.cancel()
    }

    /**
     * Naplánuje JEDNORÁZOVÝ testovací alarm cca 10 s dopředu.
     *
     * Slouží k předvedení notifikace na prezentaci. Projde úplně stejným
     * řetězcem (AlarmManager -> ReminderReceiver -> notifikace)
     *
     * Používá set() (jednorázový, nepřesný alarm)
     */
    fun scheduleTestReminder() {
        val alarm = alarmManager ?: return
        val intent = buildPendingIntent(REQUEST_CODE_TEST, PendingIntent.FLAG_UPDATE_CURRENT)

        val triggerAtMillis = System.currentTimeMillis() + TEST_DELAY_MILLIS

        alarm.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, intent)
    }

    /**
     * Sestaví PendingIntent mířící na ReminderReceiver.
     *
     * @param requestCode odlišuje weekly vs. test alarm - se stejným kódem
     *                    by se alarmy navzájem přepisovaly
     */
    private fun buildPendingIntent(requestCode: Int, additionalFlags: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or additionalFlags
        )
    }

    companion object {
        private const val REQUEST_CODE_WEEKLY = 1001
        private const val REQUEST_CODE_TEST = 1002
        private const val TEST_DELAY_MILLIS = 10_000L
    }
}