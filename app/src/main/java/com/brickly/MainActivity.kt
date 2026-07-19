package com.brickly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.brickly.navigation.NavGraph
import com.brickly.ui.splash.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var filamentHolder: FilamentHolder? = null
    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        filamentHolder = FilamentHolder()

        splashScreen.setKeepOnScreenCondition { !splashViewModel.ready.value }

        setContent {
            val startDestination by splashViewModel.startDestination.collectAsState()
            val holder = remember { filamentHolder!! }
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(
                        startDestination = startDestination,
                        filamentHolder = holder
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        filamentHolder?.destroy()
        super.onDestroy()
    }
}
