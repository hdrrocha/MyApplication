package com.example.myapplication.di

import com.example.myapplication.data.TaskDao
import com.example.myapplication.data.TodoDatabase
import com.example.myapplication.data.remote.LocalOnlyRemoteTaskDataSource
import com.example.myapplication.data.remote.RemoteTaskDataSource
import com.example.myapplication.data.repository.TaskRepositoryImpl
import com.example.myapplication.domain.repository.TaskRepository
import com.example.myapplication.domain.usecase.DeleteTaskUseCase
import com.example.myapplication.domain.usecase.GetTaskUseCase
import com.example.myapplication.domain.usecase.ObserveTasksUseCase
import com.example.myapplication.domain.usecase.RestoreTaskUseCase
import com.example.myapplication.domain.usecase.SaveTaskUseCase
import com.example.myapplication.domain.usecase.ToggleTaskDoneUseCase
import com.example.myapplication.ui.detail.TaskDetailViewModel
import com.example.myapplication.ui.list.TaskListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/** Qualificador do CoroutineScope de nível de aplicação (auto-save da tela de detalhe). */
val applicationScopeQualifier = named("applicationScope")

val dataModule = module {
    single<TaskDao> { get<TodoDatabase>().taskDao() }
    single<RemoteTaskDataSource> { LocalOnlyRemoteTaskDataSource() }
    single<TaskRepository> { TaskRepositoryImpl(dao = get(), remote = get()) }
    single<CoroutineScope>(applicationScopeQualifier) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}

val domainModule = module {
    factory { ObserveTasksUseCase(get()) }
    factory { GetTaskUseCase(get()) }
    factory { SaveTaskUseCase(get()) }
    factory { DeleteTaskUseCase(get()) }
    factory { RestoreTaskUseCase(get()) }
    factory { ToggleTaskDoneUseCase(get()) }
}

val viewModelModule = module {
    viewModel { TaskListViewModel(get(), get(), get(), get()) }
    viewModel {
        TaskDetailViewModel(
            getTask = get(),
            saveTask = get(),
            deleteTask = get(),
            applicationScope = get(applicationScopeQualifier),
            savedStateHandle = get(),
        )
    }
}

/** Inicializa o Koin. Cada plataforma pode acrescentar config (ex.: androidContext). */
fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(platformModule, dataModule, domainModule, viewModelModule)
    }
}
