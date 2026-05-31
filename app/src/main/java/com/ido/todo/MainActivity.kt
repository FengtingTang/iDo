package com.ido.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ido.todo.data.TodoDatabase
import com.ido.todo.data.TodoRepository
import com.ido.todo.ui.TodoAppScreen
import com.ido.todo.ui.TodoViewModel
import com.ido.todo.ui.TodoViewModelFactory
import com.ido.todo.ui.theme.IDoTodoTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TodoViewModel by viewModels {
        val database = TodoDatabase.getInstance(this)
        TodoViewModelFactory(
            TodoRepository(
                database = database,
                dao = database.todoDao()
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
            IDoTodoTheme(themeMode = uiState.themeMode) {
                TodoAppScreen(viewModel = viewModel)
            }
        }
    }
}
