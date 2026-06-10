package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.repository.TaskRepository

/** Insere ou atualiza uma tarefa e devolve o id resultante. */
class SaveTaskUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(task: Task): Long = repository.upsert(task)
}
