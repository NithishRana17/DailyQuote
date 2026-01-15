package com.example.dailyquote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dailyquote.core.Constants
import com.example.dailyquote.data.auth.SessionManager
import com.example.dailyquote.ui.auth.AuthViewModel
import com.example.dailyquote.ui.auth.LoginScreen
import com.example.dailyquote.ui.auth.SignUpScreen
import com.example.dailyquote.ui.components.BottomNavBar
import com.example.dailyquote.ui.components.NavDestination
import com.example.dailyquote.ui.screens.collections.CollectionsScreen
import com.example.dailyquote.ui.screens.profile.ProfileScreen
import com.example.dailyquote.ui.screens.profile.ProfileViewModel
import com.example.dailyquote.ui.screens.quotes.QuotesScreen
import com.example.dailyquote.ui.theme.DailyQuoteTheme
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.dailyquote.data.preferences.UserPreferencesRepository
import com.example.dailyquote.data.preferences.UserPreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Immersive mode
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        }
        
        val sessionManager = SessionManager.getInstance(applicationContext)
        val userPreferencesRepository = UserPreferencesRepository(applicationContext)
        
        setContent {
            val isDarkMode by sessionManager.isDarkMode.collectAsState()
            val userPreferences by userPreferencesRepository.userPreferencesFlow.collectAsState(
                initial = UserPreferences(1.0f, 0, 9, 0)
            )
            
            DailyQuoteTheme(
                darkTheme = isDarkMode,
                fontScale = userPreferences.fontScale,
                accentColorIndex = userPreferences.accentColorIndex
            ) {
                DailyQuoteApp()
            }
        }
    }
}

@Composable
fun DailyQuoteApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.uiState.collectAsState()
    
    var currentDestination by rememberSaveable { mutableStateOf(NavDestination.QUOTES) }
    var showAuth by rememberSaveable { mutableStateOf(false) }
    
    // Determine start destination
    val startDestination = if (authState.isLoading) {
        Constants.Routes.QUOTES // Show quotes while checking auth
    } else if (showAuth && !authState.isLoggedIn) {
        Constants.Routes.LOGIN
    } else {
        Constants.Routes.QUOTES
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth screens
        composable(Constants.Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate(Constants.Routes.SIGN_UP) },
                onNavigateBack = { 
                    if (!navController.popBackStack()) {
                        // If stack is empty (e.g. started on Login), go to Quotes/Home
                        showAuth = false
                        navController.navigate(Constants.Routes.QUOTES) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onLoginSuccess = { 
                    showAuth = false
                    navController.navigate(Constants.Routes.QUOTES) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Constants.Routes.SIGN_UP) {
            SignUpScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignUpSuccess = { navController.popBackStack() }
            )
        }
        
        // Main screens with bottom nav
        composable(Constants.Routes.QUOTES) {
            MainScaffold(
                currentDestination = NavDestination.QUOTES,
                onDestinationSelected = { dest ->
                    currentDestination = dest
                    navController.navigate(dest.route) {
                        popUpTo(Constants.Routes.QUOTES) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToAuth = {
                    showAuth = true
                    navController.navigate(Constants.Routes.LOGIN)
                }
            ) {
                QuotesScreen(
                    onNavigateToAuth = {
                        showAuth = true
                        navController.navigate(Constants.Routes.LOGIN) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToCollections = {
                        currentDestination = NavDestination.COLLECTIONS
                        navController.navigate(Constants.Routes.COLLECTIONS) {
                            popUpTo(Constants.Routes.QUOTES) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
        
        composable(Constants.Routes.COLLECTIONS) {
            MainScaffold(
                currentDestination = NavDestination.COLLECTIONS,
                onDestinationSelected = { dest ->
                    currentDestination = dest
                    navController.navigate(dest.route) {
                        popUpTo(Constants.Routes.QUOTES) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToAuth = {
                    showAuth = true
                    navController.navigate(Constants.Routes.LOGIN) {
                        launchSingleTop = true
                    }
                }
            ) {
                CollectionsScreen(
                    onNavigateToAuth = {
                        showAuth = true
                        navController.navigate(Constants.Routes.LOGIN) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
        
        composable(Constants.Routes.PROFILE) {
            MainScaffold(
                currentDestination = NavDestination.PROFILE,
                onDestinationSelected = { dest ->
                    currentDestination = dest
                    navController.navigate(dest.route) {
                        popUpTo(Constants.Routes.QUOTES) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToAuth = {
                    showAuth = true
                    navController.navigate(Constants.Routes.LOGIN)
                }
            ) {
                ProfileScreen(
                    onSignOut = {
                        navController.navigate(Constants.Routes.QUOTES) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToAuth = {
                        showAuth = true
                        navController.navigate(Constants.Routes.LOGIN)
                    }
                )
            }
        }
    }
}

@Composable
private fun MainScaffold(
    currentDestination: NavDestination,
    onDestinationSelected: (NavDestination) -> Unit,
    onNavigateToAuth: () -> Unit,
    content: @Composable () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavBar(
                currentDestination = currentDestination,
                onDestinationSelected = onDestinationSelected
            )
        }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 16.dp)
        ) {
            content()
        }
    }
}
