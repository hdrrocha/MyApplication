package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication.data.TODO_DB_FILENAME
import com.example.myapplication.data.TodoDatabase
import com.example.myapplication.data.buildTodoDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<TodoDatabase> { buildTodoDatabase(androidDatabaseBuilder(androidContext())) }
}

private fun androidDatabaseBuilder(context: Context): RoomDatabase.Builder<TodoDatabase> {
    val dbFile = context.getDatabasePath(TODO_DB_FILENAME)
    return Room.databaseBuilder<TodoDatabase>(
        context = context.applicationContext,
        name = dbFile.absolutePath,
    )
}
