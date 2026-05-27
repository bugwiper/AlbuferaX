package com.albuferax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
        super.onCreate(savedInstanceState)
        setContent {
            AlbuferaXTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Screen.CALCULATOR
                ) {
                    composable(Screen.CALCULATOR) {
                        CalculatorScreen(
                            onNavigateToDetail = { /* Phase 3 detail screen: plan 03-03 */ }
                        )
                    }
                    // Phase 3 will add: composable(Screen.DETAIL) { ... }
                }
            }
        }
    }
}
