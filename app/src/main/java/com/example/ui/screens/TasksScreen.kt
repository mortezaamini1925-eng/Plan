package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TaskEntity
import com.example.ui.SamanUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TASK_CATEGORIES
import com.example.ui.components.TaskItemCard
import com.example.util.LocalUsePersianDigits
import com.example.util.localize

private enum class TaskFilter(val label: String) {
    ALL("همه"),
    PENDING("در انتظار"),
    COMPLETED("تکمیل‌شده"),
    URGENT("فوری")
}

@Composable
fun TasksScreen(
    state: SamanUiState,
    onAddTask: () -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val usePersianDigits = LocalUsePersianDigits.current
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(TaskFilter.ALL) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val filteredTasks = remember(state.tasks, searchQuery, activeFilter, selectedCategory) {
        state.tasks.filter { task ->
            val matchesSearch = searchQuery.isBlank() ||
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.description.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (activeFilter) {
                TaskFilter.ALL -> true
                TaskFilter.PENDING -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
                TaskFilter.URGENT -> task.priority == 2 && !task.isCompleted
            }
            val matchesCategory = selectedCategory == null || task.category == selectedCategory
            matchesSearch && matchesFilter && matchesCategory
        }
    }

    val pendingCount = state.tasks.count { !it.isCompleted }
    val completedCount = state.tasks.count { it.isCompleted }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("tasks_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTask,
                modifier = Modifier.testTag("tasks_add_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "افزودن وظیفه جدید")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مدیریت وظایف",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${pendingCount.localize(usePersianDigits)} فعال • ${completedCount.localize(usePersianDigits)} تکمیل",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("جستجو در عنوان یا توضیحات...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "جستجو") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "پاک کردن جستجو")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("tasks_search_input")
            )

            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TaskFilter.entries) { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(filter.label) },
                        modifier = Modifier.testTag("task_filter_${filter.name}")
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("همه دسته‌ها") }
                    )
                }
                items(TASK_CATEGORIES) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (filteredTasks.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Checklist,
                    title = if (state.tasks.isEmpty()) "لیست وظایف شما خالی است" else "وظیفه‌ای با این فیلتر پیدا نشد",
                    subtitle = if (state.tasks.isEmpty()) {
                        "برای شروع، دکمه + را لمس کنید و اولین وظیفه خود را با تاریخ جلالی و یادآور ثبت نمایید."
                    } else {
                        "فیلتر یا عبارت جستجو را تغییر دهید."
                    },
                    actionLabel = "افزودن وظیفه جدید",
                    onAction = onAddTask,
                    testTag = "tasks_empty_add_btn"
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskItemCard(
                            task = task,
                            onToggleComplete = { onToggleTask(task) },
                            onEdit = { onEditTask(task) },
                            onDelete = { onDeleteTask(task) }
                        )
                    }
                }
            }
        }
    }
}
