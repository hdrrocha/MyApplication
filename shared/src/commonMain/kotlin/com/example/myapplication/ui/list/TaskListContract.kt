package com.example.myapplication.ui.list

import com.example.myapplication.domain.model.Task

/** Estado único e imutável da tela de lista. */
data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
)

/** Ações que a UI envia ao [TaskListViewModel] (entrada única via `onEvent`). */
sealed interface TaskListIntent {
    data object AddTask : TaskListIntent
    data class OpenTask(val id: Long) : TaskListIntent
    data class ToggleDone(val task: Task) : TaskListIntent
    data class Delete(val task: Task) : TaskListIntent
    data class Restore(val task: Task) : TaskListIntent
}

/** Efeitos one-shot (navegação, snackbar) — não fazem parte do estado. */
sealed interface TaskListEffect {
    data object NavigateToNewTask : TaskListEffect
    data class NavigateToTask(val id: Long) : TaskListEffect
    data class ShowUndoDelete(val task: Task) : TaskListEffect
}
