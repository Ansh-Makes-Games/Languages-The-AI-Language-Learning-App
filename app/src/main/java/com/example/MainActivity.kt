package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.CourseLesson
import com.example.ui.screens.*
import com.example.ui.theme.LanguagesTheme

sealed interface AppScreen {
    object Dashboard : AppScreen
    object Explore : AppScreen
    object Srs : AppScreen
    object Playground : AppScreen
    object Search : AppScreen
    object Settings : AppScreen
    data class ActiveLesson(val lesson: CourseLesson) : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemViewModel: LanguageViewModel = viewModel()
            val userConfig by systemViewModel.userConfig.collectAsState()

            LanguagesTheme(
                selectedTheme = userConfig.selectedTheme,
                isDyslexicMode = userConfig.isDyslexicMode,
                textScale = userConfig.textScale,
                darkModeOption = userConfig.darkModeOption
            ) {
                // Stack-based state router
                var screenStack by remember { mutableStateOf<List<AppScreen>>(listOf(AppScreen.Dashboard)) }
                val currentScreen = screenStack.lastOrNull() ?: AppScreen.Dashboard

                // Auto Back pressing routing callbacks
                BackHandler(enabled = screenStack.size > 1) {
                    screenStack = screenStack.dropLast(1)
                }

                val navigateTo: (AppScreen) -> Unit = { screen ->
                    screenStack = screenStack + screen
                }

                val navigateBack: () -> Unit = {
                    if (screenStack.size > 1) {
                        screenStack = screenStack.dropLast(1)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            is AppScreen.Dashboard -> {
                                DashboardScreen(
                                    viewModel = systemViewModel,
                                    onNavigateToExplore = { navigateTo(AppScreen.Explore) },
                                    onNavigateToLesson = { lesson -> 
                                        systemViewModel.startLesson(lesson)
                                        navigateTo(AppScreen.ActiveLesson(lesson)) 
                                    },
                                    onNavigateToSrs = { navigateTo(AppScreen.Srs) },
                                    onNavigateToPlayground = { navigateTo(AppScreen.Playground) },
                                    onNavigateToSearch = { navigateTo(AppScreen.Search) },
                                    onNavigateToSettings = { navigateTo(AppScreen.Settings) }
                                )
                            }
                            is AppScreen.Explore -> {
                                CourseExploreScreen(
                                    viewModel = systemViewModel,
                                    onNavigateBack = navigateBack
                                )
                            }
                            is AppScreen.Srs -> {
                                SrsFlashcardsScreen(
                                    viewModel = systemViewModel,
                                    onNavigateBack = navigateBack
                                )
                            }
                            is AppScreen.Playground -> {
                                CodePlaygroundScreen(
                                    viewModel = systemViewModel,
                                    onNavigateBack = navigateBack
                                )
                            }
                            is AppScreen.Search -> {
                                SearchLibraryScreen(
                                    viewModel = systemViewModel,
                                    onNavigateBack = navigateBack
                                )
                            }
                            is AppScreen.Settings -> {
                                SettingsScreen(
                                    viewModel = systemViewModel,
                                    onNavigateBack = navigateBack
                                )
                            }
                            is AppScreen.ActiveLesson -> {
                                LessonScreen(
                                    viewModel = systemViewModel,
                                    onNavigateBack = navigateBack
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
