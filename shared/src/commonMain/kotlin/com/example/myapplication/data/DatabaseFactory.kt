package com.example.myapplication.data

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

/** Nome do arquivo do banco local, compartilhado por todas as plataformas. */
const val TODO_DB_FILENAME = "todo.db"

/**
 * Finaliza um [RoomDatabase.Builder] já apontando para o arquivo correto da plataforma,
 * usando o driver SQLite empacotado (mesmo binário em Android/iOS/Desktop).
 */
fun buildTodoDatabase(builder: RoomDatabase.Builder<TodoDatabase>): TodoDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
