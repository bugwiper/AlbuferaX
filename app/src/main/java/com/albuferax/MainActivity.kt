package com.albuferax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.albuferax.ui.calculator.CalculatorScreen
import com.albuferax.ui.theme.AlbuferaXTheme
import dagger.hilt.android.AndroidEntryPoint

object Screen {
    const val CALCULATOR = "calculator"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            AlbuferaXTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Screen.CALCULATOR
                ) {
                    composable(Screen.CALCULATOR) {
                        CalculatorScreen()
                    }
                }
            }
        }
    }
}
