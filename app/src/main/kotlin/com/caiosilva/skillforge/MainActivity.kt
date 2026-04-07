package com.caiosilva.skillforge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.caiosilva.skillforge.core.designsystem.SkillForgeTheme
import com.caiosilva.skillforge.feature.challenges.ChallengeScreen
import com.caiosilva.skillforge.feature.home.CategoryDetailScreen
import com.caiosilva.skillforge.feature.home.HomeScreen
import com.caiosilva.skillforge.navigation.CategoryRoute
import com.caiosilva.skillforge.navigation.ChallengeRoute
import com.caiosilva.skillforge.navigation.HomeRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkillForgeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                onCategoryClick = { categoryId ->
                                    navController.navigate(CategoryRoute(categoryId))
                                },
                            )
                        }

                        composable<CategoryRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<CategoryRoute>()
                            CategoryDetailScreen(
                                categoryId = route.categoryId,
                                onChallengeClick = { challengeId ->
                                    navController.navigate(ChallengeRoute(challengeId))
                                },
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<ChallengeRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<ChallengeRoute>()
                            ChallengeScreen(
                                challengeId = route.challengeId,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
