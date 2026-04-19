package cz.cvut.fel.zan_diepoond

import android.app.Application
import cz.cvut.fel.zan_diepoond.di.AppContainer

/**
 * Application class aplikace Movie Watchlist.
 *
 * Vytváří se jednou při startu aplikace.
 * Inicializuje DI container, který drží singletons pro celou aplikaci.
 *
 * Registrována v AndroidManifest.xml přes android:name=".MovieWatchlistApp".
 */
class MovieWatchlistApp : Application() {

    /**
     * DI container - vytvoří se v onCreate() a žije po celou dobu aplikace.
     *
     * Přístup z Activity/ViewModel:
     *   (applicationContext as MovieWatchlistApp).container
     */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}