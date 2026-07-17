package com.example.listify.ViewModel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.listify.Model.ToDo
import com.example.listify.Repo.ToDoRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
class ToDoViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val repository = ToDoRepository()

    var currentUser by mutableStateOf(auth.currentUser)
    var todoList = mutableStateListOf<ToDo>()
    var isLoading by mutableStateOf(false)
    var authError by mutableStateOf<String?>(null)

    private var todosListener: ListenerRegistration? = null

    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent = _uiEvent.asSharedFlow()

    init { startListeningTodos() }

    private fun startListeningTodos() {
        todosListener?.remove()
        val uid = currentUser?.uid ?: return
        isLoading = true
        todosListener = repository.listenToDos(uid) { todos ->
            todoList.clear()
            todoList.addAll(todos)
            isLoading = false
        }
    }

    fun signup(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                currentUser = auth.currentUser
                onResult(true, null)
            } else {
                onResult(false, task.exception?.message)
            }
        }
    }



    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                currentUser = auth.currentUser
                startListeningTodos()
                onResult(true, null)
            } else {
                val exception = task.exception
                val errorMessage = if (exception is FirebaseAuthException) {
                    when (exception.errorCode) {
                        "ERROR_WRONG_PASSWORD",
                        "ERROR_INVALID_CREDENTIAL",
                        "ERROR_INVALID_EMAIL" -> "Incorrect password"
                        "ERROR_USER_NOT_FOUND" -> "No account found with this email"
                        "ERROR_USER_DISABLED" -> "This account has been disabled"
                        "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please try again later"
                        else -> "Incorrect password"
                    }
                } else {
                    "Incorrect password"
                }
                onResult(false, errorMessage)
            }
        }
    }
    fun sendPasswordReset(email: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isBlank()) {
            onResult(false, "Email cannot be empty")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            onResult(false, "Please enter a valid email address")
            return
        }

        auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                android.util.Log.d("PasswordReset", "Reset email request succeeded for $email")
                onResult(true, "Reset link sent to your email")
            } else {
                android.util.Log.e("PasswordReset", "Reset email FAILED for $email", task.exception)
                onResult(false, task.exception?.message ?: "Failed to send reset email")
            }
        }
    }

    fun addTodo(title: String) {
        val uid = currentUser?.uid ?: return
        if (title.isBlank()) return
        viewModelScope.launch { repository.addToDo(uid, title) }
    }

    fun editTodo(id: String, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch { repository.editToDo(id, newTitle) }
    }


    fun deleteTodo(id: String) {
        viewModelScope.launch { repository.deleteToDo(id) }
    }

    fun logout() {
        todosListener?.remove()
        auth.signOut()
        currentUser = null
        todoList.clear()
    }

    override fun onCleared() {
        todosListener?.remove()
        super.onCleared()
    }
}
