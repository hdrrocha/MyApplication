package com.example.myapplication.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myapplication.data.TODO_DB_FILENAME
import com.example.myapplication.data.TodoDatabase
import com.example.myapplication.data.buildTodoDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual val platformModule: Module = module {
    single<TodoDatabase> { buildTodoDatabase(iosDatabaseBuilder()) }
}

@OptIn(ExperimentalForeignApi::class)
private fun iosDatabaseBuilder(): RoomDatabase.Builder<TodoDatabase> {
    val documents = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val dbPath = requireNotNull(documents?.path) + "/" + TODO_DB_FILENAME
    return Room.databaseBuilder<TodoDatabase>(name = dbPath)
}
