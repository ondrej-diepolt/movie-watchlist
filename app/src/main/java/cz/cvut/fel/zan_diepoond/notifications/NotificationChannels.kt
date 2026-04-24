package cz.cvut.fel.zan_diepoond.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService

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
            "Weekly reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Weekly reminders to keep your watchlist up to date"
        }

        manager.createNotificationChannel(remindersChannel)
    }
}