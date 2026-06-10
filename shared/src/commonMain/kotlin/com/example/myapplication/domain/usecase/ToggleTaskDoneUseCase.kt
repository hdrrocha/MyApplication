package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.repository.TaskRepository
import com.example.myapplication.domain.model.Task

/** Alterna o estado de conclusão de uma tarefa. */
class ToggleTaskDoneUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(task: Task) = repository.setDone(task.id, !task.isDone)
}
