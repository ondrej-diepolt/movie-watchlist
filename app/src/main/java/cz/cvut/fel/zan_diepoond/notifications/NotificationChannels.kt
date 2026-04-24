package cz.cvut.fel.zan_diepoond.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService
import cz.cvut.fel.zan_diepoond.R

/**
 * Definice notifikačních kanálů aplikace.
 */
object NotificationChannels {

    const val CHANNEL_REMINDERS = "reminders"

    /**
     * Vytvoří všechny potřebné notifikační kanály.
     */
    fun createAll(context: Context) {
        val manager = context.getSystemService<NotificationManager>() ?: return

        val remindersChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.notification_channel_reminders),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_reminders_desc)
        }

        manager.createNotificationChannel(remindersChannel)
    }
}