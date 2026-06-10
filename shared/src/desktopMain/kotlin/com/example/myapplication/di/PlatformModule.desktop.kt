package com.example.myapplication.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication.data.TODO_DB_FILENAME
import com.example.myapplication.data.TodoDatabase
import com.example.myapplication.data.buildTodoDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

actual val platformModule: Module = module {
    single<TodoDatabase> { buildTodoDatabase(desktopDatabaseBuilder()) }
}

private fun desktopDatabaseBuilder(): RoomDatabase.Builder<TodoDatabase> {
    val appDir = File(System.getProperty("user.home"), ".kmptasklistcloud").apply { mkdirs() }
    val dbFile = File(appDir, TODO_DB_FILENAME)
    return Room.databaseBuilder<TodoDatabase>(name = dbFile.absolutePath)
}
