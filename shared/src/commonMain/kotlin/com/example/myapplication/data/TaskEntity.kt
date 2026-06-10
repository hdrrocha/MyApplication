package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Uma única tarefa persistida localmente.
 *
 * [id] = 0 representa uma tarefa ainda não inserida (o Room gera o id ao inserir).
 * [createdAt] = 0 indica que o repositório ainda vai atribuir o instante de criação.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = 0L,
)
