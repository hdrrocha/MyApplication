package com.example.myapplication.fake

import com.example.myapplication.data.TaskDao
import com.example.myapplication.data.TaskEntity
import com.example.myapplication.data.remote.RemoteTaskDataSource
import com.example.myapplication.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

/** DAO em memória para testar a [com.example.myapplication.data.repository.TaskRepositoryImpl]. */
class FakeTaskDao : TaskDao {

    private val items = MutableStateFlow<List<TaskEntity>>(emptyList())

    override fun observeAll(): Flow<List<TaskEntity>> = items

    override fun observeById(id: Long): Flow<TaskEntity?> =
        items.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getById(id: Long): TaskEntity? =
        items.value.firstOrNull { it.id == id }

    override suspend fun upsert(task: TaskEntity): Long {
        val id = if (task.id == 0L) (items.value.maxOfOrNull { it.id } ?: 0L) + 1 else task.id
        val saved = task.copy(id = id)
        items.value = items.value.filterNot { it.id == id } + saved
        return id
    }

    override suspend fun setDone(id: Long, isDone: Boolean) {
        items.value = items.value.map { if (it.id == id) it.copy(isDone = isDone) else it }
    }

    override suspend fun insert(task: TaskEntity): Long {
        items.value = items.value.filterNot { it.id == task.id } + task
        return task.id
    }

    override suspend fun delete(task: TaskEntity) {
        items.value = items.value.filterNot { it.id == task.id }
    }
}

/** Espião do sync remoto: registra as chamadas de push para asserções. */
class RecordingRemoteTaskDataSource : RemoteTaskDataSource {
    val upserts = mutableListOf<Task>()
    val deletes = mutableListOf<Long>()

    override fun observeRemote(): Flow<List<Task>> = emptyFlow()

    override suspend fun pushUpsert(task: Task) {
        upserts += task
    }

    override suspend fun pushDelete(taskId: Long) {
        deletes += taskId
    }
}
