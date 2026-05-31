package com.ido.todo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ido.todo.data.DailyCompletionCount
import com.ido.todo.data.TodoEntity
import com.ido.todo.data.TodoPriority
import com.ido.todo.data.TodoRepository
import com.ido.todo.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    TASKS,
    STATS
}

enum class UiMessage {
    TITLE_REQUIRED,
    TASK_ADDED,
    TASK_UPDATED,
    TASK_MARKED_ACTIVE,
    TASK_MARKED_COMPLETED,
    TASK_DELETED,
    COMPLETED_CLEARED,
    THEME_CHANGED
}

data class TodoUiState(
    val todos: List<TodoEntity> = emptyList(),
    val searchQuery: String = "",
    val filter: TodoFilter = TodoFilter.ALL,
    val isEditorOpen: Boolean = false,
    val editingTodo: TodoEntity? = null,
    val titleInput: String = "",
    val noteInput: String = "",
    val priorityInput: TodoPriority = TodoPriority.MEDIUM,
    val dueDateInput: Long? = null,
    val currentScreen: AppScreen = AppScreen.TASKS,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val totalCreated: Int = 0,
    val totalCompletedEver: Int = 0,
    val dailyCompletionCounts: List<DailyCompletionCount> = emptyList()
) {
    val filteredTodos: List<TodoEntity>
        get() = todos.filter { todo ->
            val byFilter = when (filter) {
                TodoFilter.ALL -> true
                TodoFilter.ACTIVE -> !todo.isCompleted
                TodoFilter.COMPLETED -> todo.isCompleted
            }

            val bySearch = searchQuery.isBlank() ||
                todo.title.contains(searchQuery, ignoreCase = true) ||
                todo.note.contains(searchQuery, ignoreCase = true)

            byFilter && bySearch
        }

    val activeCount: Int
        get() = todos.count { !it.isCompleted }

    val completedCount: Int
        get() = todos.count { it.isCompleted }

    val weeklyCompletionCounts: List<DailyCompletionCount>
        get() = dailyCompletionCounts.takeLast(7)
}

class TodoViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiMessage>()
    val events: SharedFlow<UiMessage> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.todos,
                repository.stats,
                repository.dailyCompletionCounts
            ) { todos, stats, dailyCounts ->
                Triple(todos, stats, dailyCounts)
            }.collect { (todos, stats, dailyCounts) ->
                _uiState.update {
                    it.copy(
                        todos = todos,
                        totalCreated = stats.totalCreated,
                        totalCompletedEver = stats.totalCompleted,
                        dailyCompletionCounts = dailyCounts
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterChange(filter: TodoFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun cycleThemeMode() {
        _uiState.update { it.copy(themeMode = it.themeMode.next()) }
        viewModelScope.launch {
            _events.emit(UiMessage.THEME_CHANGED)
        }
    }

    fun openCreateEditor() {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingTodo = null,
                titleInput = "",
                noteInput = "",
                priorityInput = TodoPriority.MEDIUM,
                dueDateInput = null
            )
        }
    }

    fun openEditEditor(todo: TodoEntity) {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingTodo = todo,
                titleInput = todo.title,
                noteInput = todo.note,
                priorityInput = TodoPriority.fromValue(todo.priority),
                dueDateInput = todo.dueDateMillis
            )
        }
    }

    fun closeEditor() {
        _uiState.update { it.copy(isEditorOpen = false, editingTodo = null) }
    }

    fun onTitleInputChange(value: String) {
        _uiState.update { it.copy(titleInput = value) }
    }

    fun onNoteInputChange(value: String) {
        _uiState.update { it.copy(noteInput = value) }
    }

    fun onPriorityInputChange(priority: TodoPriority) {
        _uiState.update { it.copy(priorityInput = priority) }
    }

    fun onDueDateInputChange(dueDateMillis: Long?) {
        _uiState.update { it.copy(dueDateInput = dueDateMillis) }
    }

    fun saveTodo() {
        val current = uiState.value
        if (current.titleInput.isBlank()) {
            viewModelScope.launch {
                _events.emit(UiMessage.TITLE_REQUIRED)
            }
            return
        }

        viewModelScope.launch {
            val editing = current.editingTodo
            if (editing == null) {
                repository.addTodo(
                    title = current.titleInput,
                    note = current.noteInput,
                    priority = current.priorityInput,
                    dueDateMillis = current.dueDateInput
                )
                _events.emit(UiMessage.TASK_ADDED)
            } else {
                repository.updateTodo(
                    id = editing.id,
                    title = current.titleInput,
                    note = current.noteInput,
                    isCompleted = editing.isCompleted,
                    completedAtMillis = editing.completedAtMillis,
                    priority = current.priorityInput,
                    createdAt = editing.createdAt,
                    dueDateMillis = current.dueDateInput
                )
                _events.emit(UiMessage.TASK_UPDATED)
            }
            closeEditor()
        }
    }

    fun toggleCompleted(todo: TodoEntity) {
        viewModelScope.launch {
            repository.toggleCompleted(todo)
            _events.emit(
                if (todo.isCompleted) UiMessage.TASK_MARKED_ACTIVE else UiMessage.TASK_MARKED_COMPLETED
            )
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch {
            repository.deleteTodo(todo)
            _events.emit(UiMessage.TASK_DELETED)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.deleteCompleted()
            _events.emit(UiMessage.COMPLETED_CLEARED)
        }
    }
}
