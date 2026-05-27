package com.albuferax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.albuferax.ui.calculator.CalculatorScreen
import com.albuferax.ui.detail.DetailScreen
import com.albuferax.ui.theme.AlbuferaXTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

object Screen {
    const val CALCULATOR = "calculator"
}

@Serializable
data class DetailRoute(val calculationId: Long)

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
                            onNavigateToDetail = { id -> navController.navigate(DetailRoute(id)) }
                        )
                    }
                    composable<DetailRoute> { backStackEntry ->
                        val route: DetailRoute = backStackEntry.toRoute()
                        DetailScreen(onNavigateBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
