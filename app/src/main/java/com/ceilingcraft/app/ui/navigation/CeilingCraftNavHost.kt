package com.ceilingcraft.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ceilingcraft.app.R
import com.ceilingcraft.app.data.preferences.ThemeMode
import com.ceilingcraft.app.ui.screens.admin.AdminContactSettingsScreen
import com.ceilingcraft.app.ui.screens.admin.AdminDashboardScreen
import com.ceilingcraft.app.ui.screens.admin.AdminDesignFormScreen
import com.ceilingcraft.app.ui.screens.admin.AdminLoginScreen
import com.ceilingcraft.app.ui.screens.calculator.CalculatorScreen
import com.ceilingcraft.app.ui.screens.detail.DesignDetailScreen
import com.ceilingcraft.app.ui.screens.dxf.DxfImportScreen
import com.ceilingcraft.app.ui.screens.favorites.FavoritesScreen
import com.ceilingcraft.app.ui.screens.home.HomeScreen
import com.ceilingcraft.app.ui.screens.onboarding.OnboardingScreen
import com.ceilingcraft.app.ui.screens.search.SearchScreen
import com.ceilingcraft.app.ui.screens.settings.SettingsScreen
import com.ceilingcraft.app.ui.screens.splash.SplashScreen
import com.ceilingcraft.app.ui.screens.video.VideoPlayerScreen
import com.ceilingcraft.app.ui.theme.CeilingCraftMotion
import com.ceilingcraft.app.ui.theme.rememberAnimationsEnabled

@Composable
fun CeilingCraftNavHost(
    onboardingCompleted: Boolean,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOnboardingComplete: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val animationsEnabled = rememberAnimationsEnabled()
    val transitionDuration = if (animationsEnabled) CeilingCraftMotion.ScreenTransitionMs else 0

    val topLevelRoutes = BottomNavItems.map { it.screen.route }.toSet()
    val showBottomBar = currentDestination?.route in topLevelRoutes

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    BottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.screen.route
                        } == true
                        val label = stringResource(item.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(transitionDuration)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(transitionDuration),
                        initialOffset = { it / 10 }
                    )
            },
            exitTransition = { fadeOut(tween(transitionDuration)) },
            popEnterTransition = { fadeIn(tween(transitionDuration)) },
            popExitTransition = {
                fadeOut(tween(transitionDuration)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(transitionDuration),
                        targetOffset = { it / 10 }
                    )
            }
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onFinished = {
                        val target = if (onboardingCompleted) Screen.Home.route else Screen.Onboarding.route
                        navController.navigate(target) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        onOnboardingComplete()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onDesignClick = { designId ->
                        navController.navigate(Screen.DesignDetail.createRoute(designId))
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchScreen(
                    onDesignClick = { designId ->
                        navController.navigate(Screen.DesignDetail.createRoute(designId))
                    }
                )
            }

            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    onDesignClick = { designId ->
                        navController.navigate(Screen.DesignDetail.createRoute(designId))
                    },
                    onExploreClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Calculator.route) {
                CalculatorScreen(
                    onImportDxfClick = {
                        navController.navigate(Screen.DxfImport.route)
                    }
                )
            }

            composable(Screen.DxfImport.route) {
                DxfImportScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onOpenAdmin = {
                        navController.navigate(Screen.AdminLogin.route)
                    }
                )
            }

            composable(Screen.AdminLogin.route) {
                AdminLoginScreen(
                    onBack = { navController.popBackStack() },
                    onLoginSuccess = {
                        navController.navigate(Screen.AdminDashboard.route) {
                            popUpTo(Screen.AdminLogin.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.AdminDashboard.route) {
                AdminDashboardScreen(
                    onBack = { navController.popBackStack() },
                    onAddDesign = {
                        navController.navigate(Screen.AdminDesignForm.createRoute(null))
                    },
                    onEditDesign = { id ->
                        navController.navigate(Screen.AdminDesignForm.createRoute(id))
                    },
                    onContactSettings = {
                        navController.navigate(Screen.AdminContactSettings.route)
                    }
                )
            }

            composable(Screen.AdminContactSettings.route) {
                AdminContactSettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.AdminDesignForm.route,
                arguments = listOf(
                    navArgument("designId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val designId = backStackEntry.arguments?.getString("designId")
                AdminDesignFormScreen(
                    designId = designId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.DesignDetail.route,
                arguments = listOf(navArgument("designId") { type = NavType.StringType })
            ) {
                DesignDetailScreen(
                    onBack = { navController.popBackStack() },
                    onWatchVideo = { designId ->
                        navController.navigate(Screen.VideoPlayer.createRoute(designId))
                    },
                    onRelatedClick = { relatedId ->
                        navController.navigate(Screen.DesignDetail.createRoute(relatedId))
                    }
                )
            }

            composable(
                route = Screen.VideoPlayer.route,
                arguments = listOf(navArgument("designId") { type = NavType.StringType })
            ) { backStackEntry ->
                val designId = backStackEntry.arguments?.getString("designId").orEmpty()
                VideoPlayerScreen(
                    designId = designId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
