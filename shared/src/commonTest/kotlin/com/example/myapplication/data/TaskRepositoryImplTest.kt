package com.example.myapplication.data

import com.example.myapplication.data.repository.TaskRepositoryImpl
import com.example.myapplication.domain.model.Task
import com.example.myapplication.fake.FakeTaskDao
import com.example.myapplication.fake.RecordingRemoteTaskDataSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaskRepositoryImplTest {

    @Test
    fun upsert_assignsCreatedAt_forNewTask_andPushesRemote() = runTest {
        val dao = FakeTaskDao()
        val remote = RecordingRemoteTaskDataSource()
        val repo = TaskRepositoryImpl(dao, remote)

        val id = repo.upsert(Task(title = "Estudar KMP"))

        val stored = dao.getById(id)
        assertTrue(stored != null && stored.createdAt > 0L, "createdAt deve ser atribuído")
        assertEquals(1, remote.upserts.size)
        assertEquals(id, remote.upserts.first().id)
    }

    @Test
    fun upsert_keepsExistingCreatedAt() = runTest {
        val dao = FakeTaskDao()
        val repo = TaskRepositoryImpl(dao, RecordingRemoteTaskDataSource())

        val id = repo.upsert(Task(title = "A", createdAt = 1234L))

        assertEquals(1234L, dao.getById(id)?.createdAt)
    }

    @Test
    fun delete_removesLocally_andPushesRemoteDelete() = runTest {
        val dao = FakeTaskDao()
        val remote = RecordingRemoteTaskDataSource()
        val repo = TaskRepositoryImpl(dao, remote)
        val id = repo.upsert(Task(title = "A"))

        repo.delete(Task(id = id, title = "A", createdAt = 1L))

        assertEquals(null, dao.getById(id))
        assertEquals(listOf(id), remote.deletes)
    }
}
