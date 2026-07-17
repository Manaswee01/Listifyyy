package com.example.listify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.listify.Model.ToDo
import com.example.listify.ViewModel.ToDoViewModel
import com.example.listify.ui.theme.ListifyTheme

// Palette
private val BgTop = Color(0xFFFFF0F5)
private val BgBottom = Color(0xFFFCE4EC)
private val PrimaryPink = Color(0xFFEC407A)
private val AccentPink = Color(0xFFF48FB1)
private val DeepPink = Color(0xFFD81B60)
private val CardWhite = Color(0xFFFFFFFF)

@Composable
fun ToDoScreen(
    onLogout: () -> Unit,
    viewModel: ToDoViewModel = viewModel()
) {
    val currentUser = viewModel.currentUser
    if (currentUser == null) {
        onLogout()
        return
    }

    val todos = viewModel.todoList

    ToDoContent(
        todos = todos,
        onLogout = {
            viewModel.logout()
            onLogout()
        },
        onAddTodo = { taskText -> viewModel.addTodo(taskText) },
        onDeleteTodo = { todoId -> viewModel.deleteTodo(todoId) },
        onEditTodo = { todoId, newTitle -> viewModel.editTodo(todoId, newTitle) }
    )
}

@Composable
fun ToDoContent(
    todos: List<ToDo>,
    onLogout: () -> Unit,
    onAddTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onEditTodo: (String, String) -> Unit
) {
    var taskText by remember { mutableStateOf("") }
    var editingTodo by remember { mutableStateOf<ToDo?>(null) }
    var editText by remember { mutableStateOf("") }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
            .statusBarsPadding() // pushes content below the phone's status bar
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🌸", fontSize = 22.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "LISTIFY",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    color = DeepPink
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("🌸", fontSize = 22.sp)
            }

            Surface(
                onClick = { showLogoutConfirm = true },
                shape = RoundedCornerShape(14.dp),
                color = CardWhite,
                shadowElevation = 3.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentPink)
            ) {
                Text(
                    text = "Logout",
                    color = PrimaryPink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "your cute little task list ✨",
            fontSize = 13.sp,
            color = DeepPink.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(20.dp), clip = false)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = taskText,
                    onValueChange = { taskText = it },
                    placeholder = { Text("Add a task 🌸") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPink,
                        unfocusedBorderColor = Color(0xFFF3C6D6),
                        cursorColor = PrimaryPink
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (taskText.isNotBlank()) {
                            onAddTodo(taskText)
                            taskText = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
                ) {
                    Text("Add", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (todos.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(todos, key = { it.id }) { todo ->
                    TaskCard(
                        todo = todo,
                        onEditClick = {
                            editingTodo = todo
                            editText = todo.title
                        },
                        onDeleteClick = { onDeleteTodo(todo.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    editingTodo?.let { todo ->
        AlertDialog(
            onDismissRequest = { editingTodo = null },
            shape = RoundedCornerShape(20.dp),
            title = { Text("Edit Task 🌸", color = DeepPink, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPink,
                        unfocusedBorderColor = Color(0xFFF3C6D6)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editText.isNotBlank()) onEditTodo(todo.id, editText)
                    editingTodo = null
                }) { Text("Save", color = PrimaryPink, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingTodo = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
    
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            shape = RoundedCornerShape(20.dp),
            title = { Text("Leaving already? 🌸", color = DeepPink, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    onLogout()
                }) { Text("Logout", color = PrimaryPink, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
private fun TaskCard(
    todo: ToDo,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text("🌷", fontSize = 18.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = todo.title,
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                color = Color(0xFF4A4A4A)
            )
            IconButton(onClick = onEditClick, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = AccentPink)
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = PrimaryPink)
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🌸", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No tasks yet!",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = DeepPink
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Add your first task above 💕",
            fontSize = 13.sp,
            color = DeepPink.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ToDoScreenPreview() {
    val sampleTodos = listOf(
        ToDo(id = "1", title = "Buy flowers 🌸"),
        ToDo(id = "2", title = "Bake a cake 🎂"),
        ToDo(id = "3", title = "Read a book 📖")
    )
    ListifyTheme {
        ToDoContent(
            todos = sampleTodos,
            onLogout = {},
            onAddTodo = {},
            onDeleteTodo = {},
            onEditTodo = { _, _ -> }
        )
    }
}