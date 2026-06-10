package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.repository.TaskRepository

/** Reinsere uma tarefa excluída (ação "Desfazer"), preservando o id. */
class RestoreTaskUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(task: Task): Long = repository.restore(task)
}
