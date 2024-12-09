package com.zpi.musicassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.zpi.musicassistant.navigation.NavigationHost
import com.zpi.musicassistant.settings.SettingsViewModel
import com.zpi.musicassistant.ui.theme.MusicAssistantTheme
import com.zpi.musicassistant.utils.Player
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.viewmodels.MessageViewModel
import com.zpi.musicassistant.viewmodels.TriggersViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.system.exitProcess


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private val songsViewModel: SongsViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val messageViewModel: MessageViewModel by viewModels()
    private val triggersViewModel: TriggersViewModel by viewModels()
    private lateinit var player: Player

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        val lifecycleObserver = AppLifecycleObserver(songsViewModel, mainViewModel)
        lifecycle.addObserver(lifecycleObserver)

        player = Player()

        enableEdgeToEdge()
        setContent {
            MusicAssistantTheme(dynamicColor = false) {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationHost(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        navController = navController,
                        mainViewModel = mainViewModel,
                        songsViewModel = songsViewModel,
                        settingsViewModel = settingsViewModel,
                        messageViewModel = messageViewModel,
                        triggersViewModel = triggersViewModel,
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player.disconnect()
    }

    fun clearCacheAndExit() {
        val context = this@MainActivity
        lifecycleScope.launch {
            try {
                val cacheDir = context.cacheDir
                cacheDir?.deleteRecursively()
                val filesDir = context.filesDir
                filesDir.deleteRecursively()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            finishAndRemoveTask()
            exitProcess(0)
        }
    }
}

class AppLifecycleObserver(
    private val songsViewModel: SongsViewModel,
    private val mainViewModel: MainViewModel
) : LifecycleObserver {

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun onAppBackgrounded() {
        songsViewModel.disconnect()
        songsViewModel.saveCache()
        mainViewModel.saveCache()
    }
}
