/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter and
 * https://github.com/android/wear-os-samples/tree/main/ComposeAdvanced to find the most up to date
 * changes to the libraries and their usages.
 */

package com.zpi.musicassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.zpi.musicassistant.screens.MainScreen
//import com.zpi.musicassistant.screens.PermissionHandler
import com.zpi.musicassistant.theme.MusicAssistantTheme
import com.zpi.musicassistant.viewmodels.ConnectionViewModel
import com.zpi.musicassistant.viewmodels.SongsViewModel
import com.zpi.musicassistant.viewmodels.TriggersViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val connectionViewModel: ConnectionViewModel by viewModels()
    private val songsViewModel: SongsViewModel by viewModels()
    private val triggersViewModel: TriggersViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            MusicAssistantTheme {
                MainScreen(connectionViewModel, songsViewModel, triggersViewModel)
//                PermissionHandler(
//                    onPermissionsGranted = {
//                        // This will be called when all required permissions are granted
//                        triggersViewModel.registerForTriggers()
//                    }
//                ) {
//                    MainScreen(connectionViewModel, songsViewModel, triggersViewModel)
//                }
            }
        }
    }
}