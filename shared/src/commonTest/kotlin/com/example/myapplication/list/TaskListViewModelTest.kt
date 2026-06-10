package com.example.myapplication.list

import app.cash.turbine.test
import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.usecase.DeleteTaskUseCase
import com.example.myapplication.domain.usecase.ObserveTasksUseCase
import com.example.myapplication.domain.usecase.RestoreTaskUseCase
import com.example.myapplication.domain.usecase.ToggleTaskDoneUseCase
import com.example.myapplication.fake.FakeTaskRepository
import com.example.myapplication.ui.list.TaskListEffect
import com.example.myapplication.ui.list.TaskListIntent
import com.example.myapplication.ui.list.TaskListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaskListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private fun viewModel(repo: FakeTaskRepository) = TaskListViewModel(
        observeTasks = ObserveTasksUseCase(repo),
        toggleTaskDone = ToggleTaskDoneUseCase(repo),
        deleteTask = DeleteTaskUseCase(repo),
        restoreTask = RestoreTaskUseCase(repo),
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun uiState_reflectsRepositoryTasks() = runTest(dispatcher) {
        val repo = FakeTaskRepository().apply { setTasks(listOf(Task(id = 1, title = "A"))) }
        val vm = viewModel(repo)

        vm.uiState.test {
            assertEquals(emptyList(), awaitItem().tasks) // initialValue
            assertEquals(listOf(Task(id = 1, title = "A")), awaitItem().tasks)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun addTask_emitsNavigateToNewTask() = runTest(dispatcher) {
        val vm = viewModel(FakeTaskRepository())

        vm.effects.test {
            vm.onEvent(TaskListIntent.AddTask)
            assertEquals(TaskListEffect.NavigateToNewTask, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun delete_removesTask_andEmitsUndo() = runTest(dispatcher) {
        val task = Task(id = 7, title = "Comprar pão")
        val repo = FakeTaskRepository().apply { setTasks(listOf(task)) }
        val vm = viewModel(repo)

        vm.effects.test {
            vm.onEvent(TaskListIntent.Delete(task))
            assertEquals(TaskListEffect.ShowUndoDelete(task), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertTrue(repo.deleted.contains(task))
    }

    @Test
    fun toggleDone_invertsState() = runTest(dispatcher) {
        val task = Task(id = 3, title = "X", isDone = false)
        val repo = FakeTaskRepository().apply { setTasks(listOf(task)) }
        val vm = viewModel(repo)

        vm.onEvent(TaskListIntent.ToggleDone(task))
        testScheduler.advanceUntilIdle()

        assertEquals(listOf(3L to true), repo.toggled)
    }
}
