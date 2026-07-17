package com.example.listify

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.listify.ViewModel.ToDoViewModel

@Composable
fun AppNavigationWrapper(viewModel: ToDoViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onFinished = {
                val nextRoute = if (viewModel.currentUser != null) "todo" else "login"
                navController.navigate(nextRoute) {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("todo") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onGoToSignup = { navController.navigate("signup") },
                onGoToForgotPassword = { navController.navigate("forgot_password") },
                viewModel = viewModel
            )
        }
        composable("signup") {
            SignupScreen(
                onSignupSuccess = {
                    navController.navigate("todo") {
                        popUpTo("signup") { inclusive = true }
                    }
                },
                onGoToLogin = {
                    navController.navigate("login") {
                        popUpTo("signup") { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }
        composable("forgot_password") {
            ForgotPasswordScreen(
                viewModel = viewModel,
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable("todo") {
            ToDoScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("todo") { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }
    }
}