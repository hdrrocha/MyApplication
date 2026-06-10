package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.repository.TaskRepository

/** Exclui uma tarefa. */
class DeleteTaskUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(task: Task) = repository.delete(task)
}
