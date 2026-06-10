package com.example.myapplication.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(entities = [TaskEntity::class], version = 1, exportSchema = true)
@ConstructedBy(TodoDatabaseConstructor::class)
abstract class TodoDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
}

/**
 * Construtor gerado pelo Room (KSP) para cada plataforma. O `expect` não tem `actual`
 * escrito à mão — o processador do Room provê a implementação por target.
 */
@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object TodoDatabaseConstructor : RoomDatabaseConstructor<TodoDatabase> {
    override fun initialize(): TodoDatabase
}
