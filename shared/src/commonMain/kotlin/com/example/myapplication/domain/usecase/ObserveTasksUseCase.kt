package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

/** Observa todas as tarefas (não concluídas primeiro, depois as mais recentes). */
class ObserveTasksUseCase(
    private val repository: TaskRepository,
) {
    operator fun invoke(): Flow<List<Task>> = repository.tasks
}
