package com.example.listify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.listify.ViewModel.ToDoViewModel
import com.example.listify.ui.theme.ListifyTheme
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val viewModel: ToDoViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ListifyTheme { AppNavigationWrapper(viewModel) } }
    }
}