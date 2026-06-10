package com.example.myapplication.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.usecase.DeleteTaskUseCase
import com.example.myapplication.domain.usecase.ObserveTasksUseCase
import com.example.myapplication.domain.usecase.RestoreTaskUseCase
import com.example.myapplication.domain.usecase.ToggleTaskDoneUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskListViewModel(
    observeTasks: ObserveTasksUseCase,
    private val toggleTaskDone: ToggleTaskDoneUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val restoreTask: RestoreTaskUseCase,
) : ViewModel() {

    val uiState: StateFlow<TaskListUiState> = observeTasks()
        .map { TaskListUiState(tasks = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskListUiState(),
        )

    private val _effects = Channel<TaskListEffect>(Channel.BUFFERED)
    val effects: Flow<TaskListEffect> = _effects.receiveAsFlow()

    fun onEvent(intent: TaskListIntent) {
        when (intent) {
            TaskListIntent.AddTask ->
                sendEffect(TaskListEffect.NavigateToNewTask)

            is TaskListIntent.OpenTask ->
                sendEffect(TaskListEffect.NavigateToTask(intent.id))

            is TaskListIntent.ToggleDone ->
                viewModelScope.launch { toggleTaskDone(intent.task) }

            is TaskListIntent.Delete ->
                viewModelScope.launch {
                    deleteTask(intent.task)
                    _effects.send(TaskListEffect.ShowUndoDelete(intent.task))
                }

            is TaskListIntent.Restore ->
                viewModelScope.launch { restoreTask(intent.task) }
        }
    }

    private fun sendEffect(effect: TaskListEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
