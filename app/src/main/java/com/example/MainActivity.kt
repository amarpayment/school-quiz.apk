package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.data.model.AppLanguage
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GameViewModel

sealed class Screen(val route: String, val titleBn: String, val titleEn: String, val icon: ImageVector) {
    data object Welcome : Screen("welcome", "স্বাগতম", "Welcome", Icons.Default.Home)
    data object ProfileSetup : Screen("profile_setup", "প্রোফাইল তৈরি", "Profile Setup", Icons.Default.Person)
    data object Home : Screen("home", "হোম", "Home", Icons.Default.Home)
    data object Textbooks : Screen("textbooks", "পাঠ্যবই", "Textbooks", Icons.Default.MenuBook)
    data object Puzzles : Screen("puzzles", "পাজল", "Puzzles", Icons.Default.Extension)
    data object Challenges : Screen("challenges", "চ্যালেঞ্জ", "Challenges", Icons.Default.EmojiEvents)
    data object Badges : Screen("badges", "অর্জন", "Badges", Icons.Default.Stars)
    data object Profile : Screen("profile", "প্রোফাইল", "Profile", Icons.Default.AccountCircle)
    data object Play : Screen("play", "খেলা", "Play", Icons.Default.PlayArrow)
    data object Admin : Screen("admin", "অ্যাডমিন", "Admin", Icons.Default.Build)
}

val BottomNavItems = listOf(
    Screen.Home,
    Screen.Textbooks,
    Screen.Puzzles,
    Screen.Challenges,
    Screen.Profile
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val userProfile by viewModel.userProfile.collectAsState()
            val isDark = userProfile?.isDarkMode ?: androidx.compose.foundation.isSystemInDarkTheme()
            val currentTheme = userProfile?.themeId ?: "rainbow"

            MyApplicationTheme(
                darkTheme = isDark,
                themeId = currentTheme
            ) {
                MainAppNavHost(viewModel)
            }
        }
    }
}

@Composable
fun MainAppNavHost(viewModel: GameViewModel = viewModel()) {
    val navController = rememberNavController()
    val userProfile by viewModel.userProfile.collectAsState()

    if (userProfile == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.testTag("loading_progress"))
        }
        return
    }

    val isBangla = userProfile?.language != AppLanguage.ENGLISH

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val startDestination = if (userProfile!!.name.isNotBlank()) {
        Screen.Home.route
    } else {
        Screen.Welcome.route
    }

    val showBottomBar = currentRoute in BottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    BottomNavItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = if (isBangla) screen.titleBn else screen.titleEn
                                )
                            },
                            label = {
                                Text(
                                    text = if (isBangla) screen.titleBn else screen.titleEn,
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier.testTag("nav_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onStart = {
                        if (userProfile != null && userProfile!!.name.isNotBlank()) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.ProfileSetup.route)
                        }
                    }
                )
            }

            composable(Screen.ProfileSetup.route) {
                ProfileSetupScreen(
                    viewModel = viewModel,
                    onComplete = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToPlay = { _, _, _ ->
                        navController.navigate(Screen.Play.route)
                    },
                    onNavigateToCategory = {
                        navController.navigate(Screen.Puzzles.route)
                    },
                    onNavigateToChallenges = {
                        navController.navigate(Screen.Challenges.route)
                    },
                    onNavigateToAchievements = {
                        navController.navigate(Screen.Badges.route)
                    },
                    onNavigateToProfile = {
                        navController.navigate(Screen.Profile.route)
                    },
                    onNavigateToTextbooks = {
                        navController.navigate(Screen.Textbooks.route)
                    }
                )
            }

            composable(Screen.Textbooks.route) {
                TextbookExplorerScreen(
                    viewModel = viewModel,
                    onNavigateToPlay = { _, _, _ ->
                        navController.navigate(Screen.Play.route)
                    }
                )
            }

            composable(Screen.Puzzles.route) {
                PuzzleBrowseScreen(
                    viewModel = viewModel,
                    onNavigateToPlay = { _, _, _ ->
                        navController.navigate(Screen.Play.route)
                    }
                )
            }

            composable(Screen.Challenges.route) {
                ChallengeScreen(
                    viewModel = viewModel,
                    onNavigateToPlay = { _, _, _ ->
                        navController.navigate(Screen.Play.route)
                    }
                )
            }

            composable(Screen.Badges.route) {
                AchievementsAndShopScreen(
                    viewModel = viewModel
                )
            }

            composable(Screen.Profile.route) {
                ProfileAndSettingsScreen(
                    viewModel = viewModel,
                    onNavigateToAdmin = {
                        navController.navigate(Screen.Admin.route)
                    }
                )
            }

            composable(Screen.Play.route) {
                PuzzlePlayScreen(
                    viewModel = viewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Admin.route) {
                AdminPanelScreen(
                    viewModel = viewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
