package com.example.myapplication.fake

import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Repositório em memória para testar ViewModels e use cases sem Room. */
class FakeTaskRepository : TaskRepository {

    private val tasksFlow = MutableStateFlow<List<Task>>(emptyList())

    val toggled = mutableListOf<Pair<Long, Boolean>>()
    val deleted = mutableListOf<Task>()
    val restored = mutableListOf<Task>()
    val upserted = mutableListOf<Task>()

    fun setTasks(tasks: List<Task>) {
        tasksFlow.value = tasks
    }

    override val tasks: Flow<List<Task>> = tasksFlow

    override fun observeTask(id: Long): Flow<Task?> =
        tasksFlow.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getTask(id: Long): Task? =
        tasksFlow.value.firstOrNull { it.id == id }

    override suspend fun setDone(id: Long, isDone: Boolean) {
        toggled += id to isDone
        tasksFlow.value = tasksFlow.value.map {
            if (it.id == id) it.copy(isDone = isDone) else it
        }
    }

    override suspend fun upsert(task: Task): Long {
        upserted += task
        val id = if (task.id == 0L) (tasksFlow.value.maxOfOrNull { it.id } ?: 0L) + 1 else task.id
        val saved = task.copy(id = id)
        tasksFlow.value = tasksFlow.value.filterNot { it.id == id } + saved
        return id
    }

    override suspend fun delete(task: Task) {
        deleted += task
        tasksFlow.value = tasksFlow.value.filterNot { it.id == task.id }
    }

    override suspend fun restore(task: Task): Long {
        restored += task
        tasksFlow.value = tasksFlow.value + task
        return task.id
    }
}
