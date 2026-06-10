package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acesso aos dados de tarefas. Vive no domínio e fala apenas em [Task];
 * a implementação concreta (Room + sync remoto) mora na camada de dados.
 */
interface TaskRepository {

    val tasks: Flow<List<Task>>

    fun observeTask(id: Long): Flow<Task?>

    suspend fun getTask(id: Long): Task?

    suspend fun setDone(id: Long, isDone: Boolean)

    /** Insere ou atualiza a tarefa e devolve o id resultante. */
    suspend fun upsert(task: Task): Long

    suspend fun delete(task: Task)

    /** Reinsere uma tarefa excluída (usado pelo "Desfazer"), preservando o id. */
    suspend fun restore(task: Task): Long
}
