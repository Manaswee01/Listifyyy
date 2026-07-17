package com.example.listify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.listify.ViewModel.ToDoViewModel
import com.example.listify.ui.theme.ListifyTheme

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToSignup: () -> Unit,
    onGoToForgotPassword: () -> Unit,
    viewModel: ToDoViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    LoginContent(
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        passwordVisible = passwordVisible,
        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
        errorMsg = errorMsg,
        loading = loading,
        onLoginClick = {
            if (email.isBlank() || password.isBlank()) {
                errorMsg = "Please fill in all fields"
            } else {
                errorMsg = ""
                loading = true
                viewModel.login(email, password) { success, error ->
                    loading = false
                    if (success) {
                        showSuccessDialog = true
                    } else {
                        errorMsg = error ?: "Login failed"
                    }
                }
            }
        },
        onGoToSignup = onGoToSignup,
        onGoToForgotPassword = onGoToForgotPassword
    )

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Success") },
            text = { Text("Logged in successfully") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onLoginSuccess()
                }) { Text("OK") }
            }
        )
    }
}

@Composable
fun LoginContent(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean = false,
    onTogglePasswordVisible: () -> Unit = {},
    errorMsg: String,
    loading: Boolean,
    onLoginClick: () -> Unit,
    onGoToSignup: () -> Unit,
    onGoToForgotPassword: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCE4EC))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Listify",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE91E63),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "🌸 Welcome Back",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFFEC407A)
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisible) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg, color = Color.Red)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onLoginClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF48FB1)),
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Text(if (loading) "Logging in..." else "Login")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onGoToForgotPassword) {
            Text("Forgot password?", color = Color(0xFFEC407A))
        }

        TextButton(onClick = onGoToSignup) {
            Text("Don't have an account? Sign up", color = Color(0xFFEC407A))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    ListifyTheme {
        LoginContent(
            email = "user@example.com",
            onEmailChange = {},
            password = "password123",
            onPasswordChange = {},
            errorMsg = "",
            loading = false,
            onLoginClick = {},
            onGoToSignup = {},
            onGoToForgotPassword = {}
        )
    }
}