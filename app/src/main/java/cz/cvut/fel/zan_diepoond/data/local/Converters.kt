package cz.cvut.fel.zan_diepoond.data.local

import androidx.room.TypeConverter
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchStatus

/**
 * TypeConvertery pro Room.
 *
 */
class Converters {

    /**
     * Převede enum na String pro uložení do DB.
     * WatchStatus.WATCHING → "WATCHING"
     */
    @TypeConverter
    fun fromWatchStatus(status: WatchStatus): String = status.name

    /**
     * Převede String načtený z DB zpět na enum.
     * "WATCHING" → WatchStatus.WATCHING
     *
     * @throws IllegalArgumentException pokud value neodpovídá žádné enum hodnotě
     */
    @TypeConverter
    fun toWatchStatus(value: String): WatchStatus = WatchStatus.valueOf(value)
}