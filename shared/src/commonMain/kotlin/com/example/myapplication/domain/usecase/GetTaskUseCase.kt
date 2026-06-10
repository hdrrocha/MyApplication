package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.repository.TaskRepository

/** Busca uma tarefa pelo id, ou null se não existir. */
class GetTaskUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(id: Long): Task? = repository.getTask(id)
}
