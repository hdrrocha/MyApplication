package com.example.myapplication.data.remote

import com.example.myapplication.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Sincronização remota das tarefas. A interface vive no domínio de dados e é agnóstica
 * ao backend; a implementação Firestore (GitLive) entra na Fase 6, em Android/iOS.
 *
 * Por padrão tudo é no-op ([LocalOnlyRemoteTaskDataSource]) — o app funciona offline e
 * o Desktop fica local-only nesta fase.
 */
interface RemoteTaskDataSource {

    /** Stream das tarefas no backend; vazio quando não há sync. */
    fun observeRemote(): Flow<List<Task>>

    /** Propaga uma inserção/atualização para o backend. */
    suspend fun pushUpsert(task: Task)

    /** Propaga uma exclusão para o backend. */
    suspend fun pushDelete(taskId: Long)
}

/** Implementação sem rede: o app opera apenas com o Room local. */
class LocalOnlyRemoteTaskDataSource : RemoteTaskDataSource {
    override fun observeRemote(): Flow<List<Task>> = emptyFlow()
    override suspend fun pushUpsert(task: Task) = Unit
    override suspend fun pushDelete(taskId: Long) = Unit
}
