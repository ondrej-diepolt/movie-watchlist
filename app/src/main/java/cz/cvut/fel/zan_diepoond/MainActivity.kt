package cz.cvut.fel.zan_diepoond

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.cvut.fel.zan_diepoond.ui.navigation.AppRoot
import cz.cvut.fel.zan_diepoond.ui.theme.MovieWatchlistTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieWatchlistTheme {
                AppRoot()
            }
        }
    }
}