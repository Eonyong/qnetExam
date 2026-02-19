package com.qnetexam.qnetexan.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qnetexam.qnetexan.data.repository.QuestionRepository
import com.qnetexam.qnetexan.ui.category.CategorySelectionScreen
import com.qnetexam.qnetexan.ui.flashcard.FlashcardScreen
import com.qnetexam.qnetexan.ui.flashcard.FlashcardViewModel
import com.qnetexam.qnetexan.ui.flashcard.FlashcardViewModelFactory
import com.qnetexam.qnetexan.ui.category.HomeViewModel
import com.qnetexam.qnetexan.ui.category.HomeViewModelFactory
import com.qnetexam.qnetexan.ui.main.MainScreen
import com.qnetexam.qnetexan.ui.mocktest.MockTestScreen
import com.qnetexam.qnetexan.ui.mocktest.MockTestViewModel
import com.qnetexam.qnetexan.ui.mocktest.MockTestViewModelFactory
import com.qnetexam.qnetexan.ui.settings.NotificationSettingsScreen
import com.qnetexam.qnetexan.ui.subject.SubjectSelectionScreen
import com.qnetexam.qnetexan.ui.subject.SubjectViewModel
import com.qnetexam.qnetexan.ui.subject.SubjectViewModelFactory

sealed class Screen(val route: String) {
    object SubjectSelection : Screen("subject_selection")
    object Main : Screen("main/{subject}") {
        fun createRoute(subject: String) = "main/$subject"
    }
    object CategorySelection : Screen("category_selection/{subject}") {
        fun createRoute(subject: String) = "category_selection/$subject"
    }
    object Flashcard : Screen("flashcard/{subject}?category={category}&showOnlyFavorites={showOnlyFavorites}&randomOrder={randomOrder}") {
        fun createRoute(subject: String, category: String?, showOnlyFavorites: Boolean, randomOrder: Boolean): String {
            val cat = category ?: "null"
            return "flashcard/$subject?category=$cat&showOnlyFavorites=$showOnlyFavorites&randomOrder=$randomOrder"
        }
    }
    object MockTest : Screen("mock_test/{subject}") {
        fun createRoute(subject: String) = "mock_test/$subject"
    }
    object NotificationSettings : Screen("notification_settings")
}

@Composable
fun AppNavigation(repository: QuestionRepository) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController, 
        startDestination = Screen.SubjectSelection.route,
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left) },
        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left) },
        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right) }
    ) {
        
        composable(Screen.SubjectSelection.route) {
            val subjectViewModel: SubjectViewModel = viewModel(factory = SubjectViewModelFactory(repository))
            SubjectSelectionScreen(
                viewModel = subjectViewModel,
                onSubjectSelected = { subject ->
                    navController.navigate(Screen.Main.createRoute(subject))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.NotificationSettings.route)
                }
            )
        }

        composable(
            route = Screen.Main.route,
            arguments = listOf(navArgument("subject") { type = NavType.StringType })
        ) { backStackEntry ->
            val subject = backStackEntry.arguments?.getString("subject") ?: ""
            MainScreen(
                subject = subject,
                onNavigateToFlashcards = { category, showOnlyFavorites, randomOrder ->
                    navController.navigate(Screen.Flashcard.createRoute(subject, category, showOnlyFavorites, randomOrder))
                },
                onNavigateToCategorySelection = {
                    navController.navigate(Screen.CategorySelection.createRoute(subject))
                },
                onNavigateToMockTest = {
                    navController.navigate(Screen.MockTest.createRoute(subject))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.NotificationSettings.route)
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.CategorySelection.route,
            arguments = listOf(navArgument("subject") { type = NavType.StringType })
        ) { backStackEntry ->
            val subject = backStackEntry.arguments?.getString("subject") ?: ""
            val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository, subject))
            CategorySelectionScreen(
                viewModel = homeViewModel,
                onNavigateToFlashcards = { category, showOnlyFavorites, randomOrder ->
                    navController.navigate(Screen.Flashcard.createRoute(subject, category, showOnlyFavorites, randomOrder))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Flashcard.route,
            arguments = listOf(
                navArgument("subject") { type = NavType.StringType },
                navArgument("category") { type = NavType.StringType; nullable = true },
                navArgument("showOnlyFavorites") { type = NavType.BoolType; defaultValue = false },
                navArgument("randomOrder") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val subject = backStackEntry.arguments?.getString("subject") ?: ""
            val category = backStackEntry.arguments?.getString("category")?.takeIf { it != "null" }
            val showOnlyFavorites = backStackEntry.arguments?.getBoolean("showOnlyFavorites") ?: false
            val randomOrder = backStackEntry.arguments?.getBoolean("randomOrder") ?: false

            val flashcardViewModel: FlashcardViewModel = viewModel(
                factory = FlashcardViewModelFactory(
                    repository = repository,
                    subject = subject,
                    category = category,
                    showOnlyFavorites = showOnlyFavorites,
                    randomOrder = randomOrder
                )
            )
            FlashcardScreen(viewModel = flashcardViewModel, onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.MockTest.route,
            arguments = listOf(navArgument("subject") { type = NavType.StringType })
        ) { backStackEntry ->
            val subject = backStackEntry.arguments?.getString("subject") ?: ""
            val mockTestViewModel: MockTestViewModel = viewModel(
                factory = MockTestViewModelFactory(repository, subject)
            )
            MockTestScreen(viewModel = mockTestViewModel, onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.NotificationSettings.route) {
            NotificationSettingsScreen(
                repository = repository,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
