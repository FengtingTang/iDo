package com.ido.todo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ido.todo.R
import com.ido.todo.data.DailyCompletionCount
import com.ido.todo.data.TodoEntity
import com.ido.todo.data.TodoPriority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoAppScreen(viewModel: TodoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message.toText(context))
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
        ),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.statusBars,
                title = {
                    Column {
                        Text(
                            text = stringResource(
                                if (uiState.currentScreen == AppScreen.TASKS) R.string.app_title
                                else R.string.stats_title
                            ),
                            fontWeight = FontWeight.SemiBold
                        )
                        val subtitle = if (uiState.currentScreen == AppScreen.TASKS) {
                            stringResource(
                                R.string.summary_active_completed,
                                uiState.activeCount,
                                uiState.completedCount
                            )
                        } else {
                            stringResource(
                                R.string.summary_total_created_completed,
                                uiState.totalCreated,
                                uiState.totalCompletedEver
                            )
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.alpha(0.8f)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.navigateTo(AppScreen.TASKS) }) {
                        Text(stringResource(R.string.tab_tasks))
                    }
                    TextButton(onClick = { viewModel.navigateTo(AppScreen.STATS) }) {
                        Text(stringResource(R.string.tab_stats))
                    }
                    TextButton(onClick = viewModel::cycleThemeMode) {
                        Text(stringResource(uiState.themeMode.labelRes()))
                    }
                    if (uiState.currentScreen == AppScreen.TASKS) {
                        AnimatedVisibility(visible = uiState.completedCount > 0) {
                            TextButton(onClick = viewModel::clearCompleted) {
                                Text(stringResource(R.string.clear_completed))
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (uiState.currentScreen == AppScreen.TASKS) {
                FloatingActionButton(onClick = viewModel::openCreateEditor) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.add_task)
                    )
                }
            }
        }
    ) { padding ->
        if (uiState.currentScreen == AppScreen.TASKS) {
            TaskContent(
                uiState = uiState,
                modifier = Modifier.padding(padding),
                onSearchChange = viewModel::onSearchQueryChange,
                onFilterChange = viewModel::onFilterChange,
                onToggleCompleted = viewModel::toggleCompleted,
                onEdit = viewModel::openEditEditor,
                onDelete = viewModel::deleteTodo
            )
        } else {
            StatsContent(
                uiState = uiState,
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (uiState.currentScreen == AppScreen.TASKS && uiState.isEditorOpen) {
        TodoEditorSheet(
            uiState = uiState,
            onTitleChange = viewModel::onTitleInputChange,
            onNoteChange = viewModel::onNoteInputChange,
            onPriorityChange = viewModel::onPriorityInputChange,
            onDueDateChange = viewModel::onDueDateInputChange,
            onDismiss = viewModel::closeEditor,
            onSave = viewModel::saveTodo
        )
    }
}

@Composable
private fun TaskContent(
    uiState: TodoUiState,
    modifier: Modifier = Modifier,
    onSearchChange: (String) -> Unit,
    onFilterChange: (TodoFilter) -> Unit,
    onToggleCompleted: (TodoEntity) -> Unit,
    onEdit: (TodoEntity) -> Unit,
    onDelete: (TodoEntity) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.search_label)) },
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TodoFilter.entries.forEach { filter ->
                FilterChip(
                    selected = uiState.filter == filter,
                    onClick = { onFilterChange(filter) },
                    label = { Text(stringResource(filter.labelRes())) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.filteredTodos.isEmpty()) {
            EmptyState(
                isSearch = uiState.searchQuery.isNotBlank() || uiState.filter != TodoFilter.ALL,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.filteredTodos,
                    key = { it.id }
                ) { todo ->
                    TodoItemCard(
                        todo = todo,
                        onToggleCompleted = { onToggleCompleted(todo) },
                        onEdit = { onEdit(todo) },
                        onDelete = { onDelete(todo) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(90.dp))
                }
            }
        }
    }
}

@Composable
private fun StatsContent(
    uiState: TodoUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatsCard(
                title = stringResource(R.string.stats_total_created),
                value = uiState.totalCreated.toString(),
                modifier = Modifier.weight(1f)
            )
            StatsCard(
                title = stringResource(R.string.stats_total_completed),
                value = uiState.totalCompletedEver.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        val completionRate = if (uiState.totalCreated == 0) 0
        else (uiState.totalCompletedEver * 100 / uiState.totalCreated)

        StatsCard(
            title = stringResource(R.string.stats_completion_rate),
            value = "$completionRate%",
            modifier = Modifier.fillMaxWidth()
        )

        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.stats_chart_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                CompletionBarChart(data = uiState.weeklyCompletionCounts)
            }
        }
    }
}

@Composable
private fun StatsCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CompletionBarChart(data: List<DailyCompletionCount>) {
    if (data.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = stringResource(R.string.stats_chart_empty))
        }
        return
    }

    val maxCount = (data.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    val barColor = MaterialTheme.colorScheme.primary

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val barSpacing = 16.dp.toPx()
            val barWidth = ((size.width - (barSpacing * (data.size + 1))) / data.size)
                .coerceAtLeast(12.dp.toPx())
            val maxHeight = size.height * 0.85f

            data.forEachIndexed { index, item ->
                val left = barSpacing + index * (barWidth + barSpacing)
                val heightRatio = item.count.toFloat() / maxCount.toFloat()
                val barHeight = maxHeight * heightRatio
                val top = size.height - barHeight

                drawRoundRect(
                    color = barColor,
                    topLeft = androidx.compose.ui.geometry.Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { item ->
                Text(
                    text = item.day.takeLast(5),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

@Composable
private fun EmptyState(isSearch: Boolean, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (isSearch) Icons.Filled.Search else Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (isSearch) R.string.empty_search else R.string.empty_default
                ),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun TodoItemCard(
    todo: TodoEntity,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (todo.isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = todo.isCompleted,
                    onCheckedChange = { onToggleCompleted() }
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = todo.title,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )

                    if (todo.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = todo.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_task))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_task))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            stringResource(
                                R.string.priority_prefix,
                                stringResource(TodoPriority.fromValue(todo.priority).labelRes())
                            )
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Flag,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )

                todo.dueDateMillis?.let { dueDate ->
                    AssistChip(
                        onClick = {},
                        label = { Text(formatDate(dueDate)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Event,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoEditorSheet(
    uiState: TodoUiState,
    onTitleChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onPriorityChange: (TodoPriority) -> Unit,
    onDueDateChange: (Long?) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(
                    if (uiState.editingTodo == null) R.string.editor_create_title else R.string.editor_edit_title
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.titleInput,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.editor_task_title_label)) },
                placeholder = { Text(stringResource(R.string.editor_task_title_placeholder)) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.noteInput,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.editor_note_label)) },
                placeholder = { Text(stringResource(R.string.editor_note_placeholder)) },
                minLines = 3,
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(stringResource(R.string.editor_priority_label), style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TodoPriority.entries.forEach { priority ->
                    FilterChip(
                        selected = uiState.priorityInput == priority,
                        onClick = { onPriorityChange(priority) },
                        label = { Text(stringResource(priority.labelRes())) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { showDatePicker = true }) {
                    Icon(Icons.Filled.Event, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(uiState.dueDateInput?.let { formatDate(it) } ?: stringResource(R.string.editor_set_due_date))
                }

                if (uiState.dueDateInput != null) {
                    TextButton(onClick = { onDueDateChange(null) }) {
                        Text(stringResource(R.string.editor_clear_due_date))
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (uiState.editingTodo == null) R.string.editor_save else R.string.editor_update
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = uiState.dueDateInput)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDueDateChange(pickerState.selectedDateMillis)
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun UiMessage.toText(context: android.content.Context): String {
    return context.getString(
        when (this) {
            UiMessage.TITLE_REQUIRED -> R.string.msg_title_required
            UiMessage.TASK_ADDED -> R.string.msg_task_added
            UiMessage.TASK_UPDATED -> R.string.msg_task_updated
            UiMessage.TASK_MARKED_ACTIVE -> R.string.msg_task_marked_active
            UiMessage.TASK_MARKED_COMPLETED -> R.string.msg_task_marked_completed
            UiMessage.TASK_DELETED -> R.string.msg_task_deleted
            UiMessage.COMPLETED_CLEARED -> R.string.msg_completed_cleared
            UiMessage.THEME_CHANGED -> R.string.msg_theme_changed
        }
    )
}

private fun TodoFilter.labelRes(): Int {
    return when (this) {
        TodoFilter.ALL -> R.string.filter_all
        TodoFilter.ACTIVE -> R.string.filter_active
        TodoFilter.COMPLETED -> R.string.filter_completed
    }
}

private fun TodoPriority.labelRes(): Int {
    return when (this) {
        TodoPriority.LOW -> R.string.priority_low
        TodoPriority.MEDIUM -> R.string.priority_medium
        TodoPriority.HIGH -> R.string.priority_high
    }
}

private fun com.ido.todo.ui.theme.AppThemeMode.labelRes(): Int {
    return when (this) {
        com.ido.todo.ui.theme.AppThemeMode.SYSTEM -> R.string.theme_system
        com.ido.todo.ui.theme.AppThemeMode.LIGHT -> R.string.theme_light
        com.ido.todo.ui.theme.AppThemeMode.DARK -> R.string.theme_dark
    }
}

private fun formatDate(timeMillis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Date(timeMillis))
}
