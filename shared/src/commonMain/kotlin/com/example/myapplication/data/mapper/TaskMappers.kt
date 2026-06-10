package com.example.myapplication.data.mapper

import com.example.myapplication.data.TaskEntity
import com.example.myapplication.domain.model.Task

/** Converte a entidade Room em modelo de domínio. */
fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    isDone = isDone,
    createdAt = createdAt,
)

/** Converte o modelo de domínio na entidade Room persistível. */
fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    isDone = isDone,
    createdAt = createdAt,
)
