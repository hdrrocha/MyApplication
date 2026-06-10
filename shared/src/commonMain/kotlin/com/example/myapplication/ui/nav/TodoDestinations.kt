package com.example.myapplication.ui.nav

import com.example.myapplication.ui.detail.TaskDetailViewModel

/** Rotas e nomes de argumentos da navegação. */
object TodoDestinations {
    const val LIST_ROUTE = "list"

    const val TASK_ID_ARG = "taskId"
    const val DETAIL_ROUTE = "detail"
    const val DETAIL_ROUTE_WITH_ARG = "$DETAIL_ROUTE/{$TASK_ID_ARG}"

    /** Rota para uma tarefa existente (ou nova, quando [id] = NEW_TASK_ID). */
    fun detail(id: Long): String = "$DETAIL_ROUTE/$id"

    /** Rota para criar uma nova tarefa. */
    fun newTask(): String = detail(TaskDetailViewModel.NEW_TASK_ID)
}
