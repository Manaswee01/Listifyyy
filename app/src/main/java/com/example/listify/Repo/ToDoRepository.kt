package com.example.listify.Repo

import com.example.listify.Model.ToDo
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class ToDoRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("todos")

    fun listenToDos(uid: String, onUpdate: (List<ToDo>) -> Unit): ListenerRegistration {
        return collection.whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }
                val todos = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ToDo::class.java)?.copy(id = doc.id)
                }
                onUpdate(todos)
            }
    }

    suspend fun addToDo(uid: String, title: String) {
        val newTodo = ToDo(userId = uid, title = title, isCompleted = false)
        collection.add(newTodo).await()
    }

    suspend fun deleteToDo(id: String) {
        collection.document(id).delete().await()
    }

    suspend fun editToDo(id: String, newTitle: String) {
        collection.document(id).update("title", newTitle).await()
    }
}