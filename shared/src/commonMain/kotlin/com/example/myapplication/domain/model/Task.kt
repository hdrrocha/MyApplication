package com.example.myapplication.domain.model

/**
 * Modelo de domínio de uma tarefa — independente de Room/persistência.
 *
 * [id] = 0 representa uma tarefa ainda não persistida; [createdAt] = 0 sinaliza que o
 * instante de criação ainda não foi atribuído (a camada de dados o define ao salvar).
 */
data class Task(
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = 0L,
)
