package cz.cvut.fel.zan_diepoond.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import cz.cvut.fel.zan_diepoond.data.local.dao.GenreDao
import cz.cvut.fel.zan_diepoond.data.local.dao.MovieDao
import cz.cvut.fel.zan_diepoond.data.local.dao.WatchlistDao
import cz.cvut.fel.zan_diepoond.data.local.entity.GenreEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieEntity
import cz.cvut.fel.zan_diepoond.data.local.entity.MovieGenreCrossRef
import cz.cvut.fel.zan_diepoond.data.local.entity.WatchlistEntryEntity

/**
 * Hlavní Room databáze aplikace.
 *
 * Agreguje všechny entity, DAOs a TypeConvertery.
 * Drží se jako singleton - jedna instance na celou aplikaci.
 *
 */
@Database(
    entities = [
        MovieEntity::class,
        WatchlistEntryEntity::class,
        GenreEntity::class,
        MovieGenreCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun genreDao(): GenreDao

    companion object {
        private const val DB_NAME = "movie_watchlist.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Thread-safe získání instance.
         * pokud instance už existuje, jinak synchronizovaně vytvoříme.
         */
        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}