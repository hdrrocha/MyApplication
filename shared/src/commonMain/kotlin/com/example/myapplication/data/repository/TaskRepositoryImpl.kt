package com.example.myapplication.data.repository

import com.example.myapplication.data.TaskDao
import com.example.myapplication.data.mapper.toDomain
import com.example.myapplication.data.mapper.toEntity
import com.example.myapplication.data.remote.RemoteTaskDataSource
import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

/**
 * Implementação do [TaskRepository]. Room é a fonte de verdade da UI; cada escrita é
 * propagada ao [RemoteTaskDataSource] (no-op quando local-only). Esconde o [TaskDao] e
 * converte entre a entidade persistida e o modelo de domínio [Task].
 */
class TaskRepositoryImpl(
    private val dao: TaskDao,
    private val remote: RemoteTaskDataSource,
) : TaskRepository {

    override val tasks: Flow<List<Task>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeTask(id: Long): Flow<Task?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getTask(id: Long): Task? = dao.getById(id)?.toDomain()

    override suspend fun setDone(id: Long, isDone: Boolean) {
        dao.setDone(id, isDone)
        dao.getById(id)?.toDomain()?.let { remote.pushUpsert(it) }
    }

    override suspend fun upsert(task: Task): Long {
        // Tarefa nova ainda sem instante de criação: define agora para a ordenação.
        val toSave = if (task.createdAt == 0L) {
            task.copy(createdAt = Clock.System.now().toEpochMilliseconds())
        } else {
            task
        }
        val id = dao.upsert(toSave.toEntity())
        remote.pushUpsert(toSave.copy(id = id))
        return id
    }

    override suspend fun delete(task: Task) {
        dao.delete(task.toEntity())
        remote.pushDelete(task.id)
    }

    override suspend fun restore(task: Task): Long {
        val id = dao.insert(task.toEntity())
        remote.pushUpsert(task)
        return id
    }
}
